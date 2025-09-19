package com.leadai.schemadiscovery.controller;

import com.leadai.schemadiscovery.dto.DataSourceRequest;
import com.leadai.schemadiscovery.model.DataSource;
import com.leadai.schemadiscovery.service.DataSourceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/data-sources")
@RequiredArgsConstructor
@Tag(name = "Data Source Management", description = "APIs for managing data sources and schema discovery")
public class DataSourceController {

    private final DataSourceService dataSourceService;

    @Operation(
        summary = "Discover schema from external data source",
        description = "Connects to an external data source and discovers its schema (tables/collections and fields/columns)"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Schema successfully discovered", 
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = DataSource.class))),
        @ApiResponse(responseCode = "400", description = "Invalid connection string or request"),
        @ApiResponse(responseCode = "401", description = "Unauthorized"),
        @ApiResponse(responseCode = "403", description = "Forbidden - requires ADMIN role"),
        @ApiResponse(responseCode = "500", description = "Internal server error or connection failure")
    })
    @PostMapping("/discover")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<DataSource> discoverDataSource(@Valid @RequestBody DataSourceRequest request) {
        DataSource dataSource = dataSourceService.connectAndDiscoverSchema(
                request.getConnectionString(),
                request.getName(),
                request.getType()
        );
        return new ResponseEntity<>(dataSource, HttpStatus.CREATED);
    }
}