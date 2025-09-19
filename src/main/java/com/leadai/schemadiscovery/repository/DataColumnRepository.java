package com.leadai.schemadiscovery.repository;

import com.leadai.schemadiscovery.model.DataColumn;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DataColumnRepository extends MongoRepository<DataColumn, String> {
    List<DataColumn> findByTableId(String tableId);
}