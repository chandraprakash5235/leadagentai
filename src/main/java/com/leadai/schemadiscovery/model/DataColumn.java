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
@Document(collection = "data_columns")
public class DataColumn {
    
    @Id
    private String id;
    
    private String name;
    
    private String dataType;
    
    private String tableId;
    
    private Boolean isDimension;
    
    private Boolean isMeasure;
}