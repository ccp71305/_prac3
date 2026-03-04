package com.inttra.mercury.webbl.dao;

import com.google.inject.Inject;
import com.inttra.mercury.cloudsdk.database.api.DatabaseRepository;
import com.inttra.mercury.cloudsdk.database.api.QuerySpec;
import com.inttra.mercury.cloudsdk.database.api.id.DefaultCompositeKey;
import com.inttra.mercury.cloudsdk.database.impl.DefaultQuerySpec;
import com.inttra.mercury.cloudsdk.database.model.CloudAttributeValue;
import com.inttra.mercury.webbl.model.BLVersion;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

@Slf4j
public class BLDao {

    private final DatabaseRepository<BLVersion, DefaultCompositeKey<String, String>> repository;

    @Inject
    public BLDao(DatabaseRepository<BLVersion, DefaultCompositeKey<String, String>> repository) {
        this.repository = repository;
    }

    public List<BLVersion> load(String id) {
        QuerySpec querySpec = DefaultQuerySpec.builder()
                .partitionKeyName("id")
                .partitionKeyValue(CloudAttributeValue.ofString(id))
                .queryExpression("id = :hashKeyValue")
                .build();
        return repository.query(querySpec);
    }

    public DatabaseRepository<BLVersion, DefaultCompositeKey<String, String>> getRepository() {
        return repository;
    }
}