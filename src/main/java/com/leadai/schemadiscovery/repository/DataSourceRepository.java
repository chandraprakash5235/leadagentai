package com.leadai.schemadiscovery.repository;

import com.leadai.schemadiscovery.model.DataSource;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DataSourceRepository extends MongoRepository<DataSource, String> {
}