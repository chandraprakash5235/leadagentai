package com.leadai.schemadiscovery.service.impl;

import com.leadai.schemadiscovery.exception.DataSourceConnectionException;
import com.leadai.schemadiscovery.model.DataColumn;
import com.leadai.schemadiscovery.model.DataSource;
import com.leadai.schemadiscovery.model.DataTable;
import com.leadai.schemadiscovery.repository.DataColumnRepository;
import com.leadai.schemadiscovery.repository.DataSourceRepository;
import com.leadai.schemadiscovery.repository.DataTableRepository;
import com.leadai.schemadiscovery.service.DataSourceService;
import com.mongodb.ConnectionString;
import com.mongodb.MongoClientSettings;
import com.mongodb.MongoException;
import com.mongodb.client.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.bson.Document;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.*;

@Service
@Slf4j
@RequiredArgsConstructor
public class DataSourceServiceImpl implements DataSourceService {

    private final DataSourceRepository dataSourceRepository;
    private final DataTableRepository dataTableRepository;
    private final DataColumnRepository dataColumnRepository;

    @Override
    public DataSource connectAndDiscoverSchema(String connectionString, String dataSourceName, String type) {
        log.info("Connecting to external data source: {}", dataSourceName);
        
        // Validate connection string and type
        if (connectionString == null || connectionString.isEmpty()) {
            throw new DataSourceConnectionException("Connection string cannot be empty");
        }
        
        if (!"MONGODB".equals(type)) {
            throw new DataSourceConnectionException("Currently only MongoDB data sources are supported");
        }
        
        try {
            // Create and save the data source
            DataSource dataSource = DataSource.builder()
                    .name(dataSourceName)
                    .connectionString(connectionString)
                    .type(type)
                    .status("CONNECTING")
                    .createdAt(Instant.now())
                    .build();
            
            dataSource = dataSourceRepository.save(dataSource);
            
            // Connect to the external MongoDB
            MongoClient mongoClient = createMongoClient(connectionString);
            
            // Update status to connected
            dataSource.setStatus("CONNECTED");
            dataSource = dataSourceRepository.save(dataSource);
            
            // Discover schema
            discoverMongoDBSchema(mongoClient, dataSource);
            
            // Close the connection
            mongoClient.close();
            
            return dataSource;
            
        } catch (MongoException e) {
            log.error("Failed to connect to MongoDB: {}", e.getMessage());
            throw new DataSourceConnectionException("Failed to connect to MongoDB: " + e.getMessage(), e);
        } catch (Exception e) {
            log.error("Error during schema discovery: {}", e.getMessage());
            throw new DataSourceConnectionException("Error during schema discovery: " + e.getMessage(), e);
        }
    }
    
    private MongoClient createMongoClient(String connectionString) {
        try {
            ConnectionString connString = new ConnectionString(connectionString);
            MongoClientSettings settings = MongoClientSettings.builder()
                    .applyConnectionString(connString)
                    .build();
            return MongoClients.create(settings);
        } catch (Exception e) {
            throw new DataSourceConnectionException("Invalid MongoDB connection string: " + e.getMessage(), e);
        }
    }
    
    private void discoverMongoDBSchema(MongoClient mongoClient, DataSource dataSource) {
        // Get database names
        MongoIterable<String> databaseNames = mongoClient.listDatabaseNames();
        
        for (String dbName : databaseNames) {
            // Skip system databases
            if (dbName.equals("admin") || dbName.equals("local") || dbName.equals("config")) {
                continue;
            }
            
            MongoDatabase database = mongoClient.getDatabase(dbName);
            MongoIterable<String> collectionNames = database.listCollectionNames();
            
            for (String collectionName : collectionNames) {
                log.info("Discovering schema for collection: {}.{}", dbName, collectionName);
                
                // Create data table
                DataTable dataTable = DataTable.builder()
                        .name(dbName + "." + collectionName)
                        .dataSourceId(dataSource.getId())
                        .description("Collection from " + dbName)
                        .build();
                
                dataTable = dataTableRepository.save(dataTable);
                
                // Sample documents to infer schema
                MongoCollection<Document> collection = database.getCollection(collectionName);
                Document sampleDoc = getSampleDocument(collection);
                
                if (sampleDoc != null) {
                    // Extract field names and types
                    Map<String, String> fieldsAndTypes = extractFieldsAndTypes(sampleDoc, "");
                    
                    // Create data columns
                    for (Map.Entry<String, String> entry : fieldsAndTypes.entrySet()) {
                        String fieldName = entry.getKey();
                        String dataType = entry.getValue();
                        
                        boolean isDimension = "STRING".equals(dataType) || "DATE".equals(dataType);
                        boolean isMeasure = "INT32".equals(dataType) || "INT64".equals(dataType) || 
                                           "DOUBLE".equals(dataType) || "DECIMAL".equals(dataType);
                        
                        DataColumn dataColumn = DataColumn.builder()
                                .name(fieldName)
                                .dataType(dataType)
                                .tableId(dataTable.getId())
                                .isDimension(isDimension)
                                .isMeasure(isMeasure)
                                .build();
                        
                        dataColumnRepository.save(dataColumn);
                    }
                }
            }
        }
    }
    
    private Document getSampleDocument(MongoCollection<Document> collection) {
        // Try to get a sample document using $sample aggregation
        try {
            List<Document> samples = collection.aggregate(
                    Arrays.asList(
                            new Document("$sample", new Document("size", 1))
                    )
            ).into(new ArrayList<>());
            
            if (!samples.isEmpty()) {
                return samples.get(0);
            }
        } catch (Exception e) {
            log.warn("Failed to sample document using aggregation: {}", e.getMessage());
        }
        
        // Fallback to findOne if $sample fails
        try {
            return collection.find().first();
        } catch (Exception e) {
            log.warn("Failed to get first document: {}", e.getMessage());
            return null;
        }
    }
    
    private Map<String, String> extractFieldsAndTypes(Document document, String prefix) {
        Map<String, String> fieldsAndTypes = new HashMap<>();
        
        for (Map.Entry<String, Object> entry : document.entrySet()) {
            String fieldName = prefix.isEmpty() ? entry.getKey() : prefix + "." + entry.getKey();
            Object value = entry.getValue();
            
            if (value instanceof Document) {
                // Handle nested document
                fieldsAndTypes.putAll(extractFieldsAndTypes((Document) value, fieldName));
            } else if (value instanceof List) {
                // Handle arrays
                List<?> list = (List<?>) value;
                if (!list.isEmpty()) {
                    Object firstItem = list.get(0);
                    if (firstItem instanceof Document) {
                        // Array of documents - extract schema from first item
                        fieldsAndTypes.putAll(extractFieldsAndTypes((Document) firstItem, fieldName));
                    } else {
                        // Array of primitive values
                        fieldsAndTypes.put(fieldName, mapMongoTypeToString(firstItem));
                    }
                } else {
                    // Empty array - can't determine type
                    fieldsAndTypes.put(fieldName, "UNKNOWN");
                }
            } else {
                // Handle primitive types
                fieldsAndTypes.put(fieldName, mapMongoTypeToString(value));
            }
        }
        
        return fieldsAndTypes;
    }
    
    private String mapMongoTypeToString(Object value) {
        if (value == null) {
            return "NULL";
        } else if (value instanceof String) {
            return "STRING";
        } else if (value instanceof Integer) {
            return "INT32";
        } else if (value instanceof Long) {
            return "INT64";
        } else if (value instanceof Double || value instanceof Float) {
            return "DOUBLE";
        } else if (value instanceof Boolean) {
            return "BOOLEAN";
        } else if (value instanceof Date) {
            return "DATE";
        } else {
            return "OBJECT";
        }
    }
}