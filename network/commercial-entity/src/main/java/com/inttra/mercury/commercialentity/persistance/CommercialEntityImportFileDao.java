package com.inttra.mercury.commercialentity.persistance;

import com.inttra.mercury.commercialentity.model.CommercialEntityFileStatus;
import com.inttra.mercury.commercialentity.model.CommercialEntityImportFile;
import com.inttra.mercury.commercialentity.model.EntityPartnerType;
import lombok.extern.slf4j.Slf4j;

import jakarta.inject.Inject;
import java.util.List;
import java.util.Optional;

@Slf4j
public class CommercialEntityImportFileDao {

    private final CommercialEntityImportFileMapper mapper;

    @Inject
    public CommercialEntityImportFileDao(CommercialEntityImportFileMapper mapper) {
        this.mapper = mapper;
    }

    public void insertImportFile(CommercialEntityImportFile importFile) {
        mapper.insertImportFile(importFile);
    }

    public Optional<CommercialEntityImportFile> getImportFileById(Integer fileId) {
        return Optional.ofNullable(mapper.getImportFileById(fileId));
    }

    public List<CommercialEntityImportFile> getAllImportFiles(EntityPartnerType entityType, int batchSize, int offset) {
        return mapper.getAllImportFiles(entityType, batchSize, offset);
    }

    public int getImportFilesTotalCount(EntityPartnerType entityType) {
        return mapper.getImportFilesTotalCount(entityType);
    }

    public void updateImportFileStatus(Integer fileId, CommercialEntityFileStatus status) {
        mapper.updateImportFileStatus(fileId, status);
    }
}






