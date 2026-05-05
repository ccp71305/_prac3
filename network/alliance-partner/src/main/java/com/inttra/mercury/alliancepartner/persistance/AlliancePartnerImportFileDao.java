package com.inttra.mercury.alliancepartner.persistance;

import com.inttra.mercury.alliancepartner.model.AlliancePartnerEntityType;
import com.inttra.mercury.alliancepartner.model.AlliancePartnerImportFile;
import com.inttra.mercury.alliancepartner.model.AlliancePartnerImportFileStatus;

import jakarta.inject.Inject;

import java.util.List;
import java.util.Optional;

public class AlliancePartnerImportFileDao {

    private final AlliancePartnerImportFileMapper mapper;

    @Inject
    public AlliancePartnerImportFileDao(AlliancePartnerImportFileMapper mapper) {
        this.mapper = mapper;
    }

    public void insertImportFile(AlliancePartnerImportFile importFile) {
        mapper.insertImportFile(importFile);
    }

    public Optional<AlliancePartnerImportFile> getImportFileById(Integer fileId) {
        return Optional.ofNullable(mapper.getImportFileById(fileId));
    }

    public List<AlliancePartnerImportFile> getAllImportFiles(AlliancePartnerEntityType entityType, int batchSize, int offset) {
        return mapper.getAllImportFiles(entityType, batchSize, offset);
    }

    public int getImportFilesTotalCount(AlliancePartnerEntityType entityType) {
        return mapper.getImportFilesTotalCount(entityType);
    }

    public void updateImportFileStatus(Integer fileId, AlliancePartnerImportFileStatus status) {
        mapper.updateImportFileStatus(fileId, status);
    }
}
