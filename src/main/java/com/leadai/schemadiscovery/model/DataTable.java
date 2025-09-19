package com.leadai.schemadiscovery.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "data_tables")
public class DataTable {
    
    @Id
    private String id;
    
    private String name;
    
    private String dataSourceId;
    
    private String description;
}