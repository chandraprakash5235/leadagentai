package com.leadai.schemadiscovery.service;

import com.leadai.schemadiscovery.model.DataSource;

public interface DataSourceService {
    
    /**
     * Connect to an external data source and discover its schema
     * 
     * @param connectionString Connection string for the external data source
     * @param dataSourceName Name of the data source
     * @param type Type of the data source (e.g., "MONGODB", "POSTGRES")
     * @return The saved DataSource with discovered schema
     */
    DataSource connectAndDiscoverSchema(String connectionString, String dataSourceName, String type);
}