package com.leadai.schemadiscovery.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class DataSourceRequest {
    
    @NotBlank(message = "Name is required")
    private String name;
    
    @NotBlank(message = "Connection string is required")
    private String connectionString;
    
    @NotBlank(message = "Type is required")
    private String type;
}