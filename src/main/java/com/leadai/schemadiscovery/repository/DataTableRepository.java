package com.leadai.schemadiscovery.repository;

import com.leadai.schemadiscovery.model.DataTable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DataTableRepository extends MongoRepository<DataTable, String> {
    List<DataTable> findByDataSourceId(String dataSourceId);
}