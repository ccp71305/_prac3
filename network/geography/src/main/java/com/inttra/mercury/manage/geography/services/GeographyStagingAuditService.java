package com.inttra.mercury.manage.geography.services;

import com.google.inject.Inject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.manage.geography.model.Audit;
import com.inttra.mercury.manage.geography.model.ImportedFileDetails;
import com.inttra.mercury.manage.geography.persistence.GeographyStagingAuditDao;
import lombok.extern.slf4j.Slf4j;

import jakarta.validation.constraints.NotNull;
import java.util.List;
import java.util.Optional;

@Slf4j
public class GeographyStagingAuditService {

    private GeographyStagingAuditDao auditDao;

    @Inject
    public GeographyStagingAuditService(GeographyStagingAuditDao auditDao) {
        this.auditDao = auditDao;
    }

    public List<Audit> findGeographyStagingAudit(@NotNull String auditType, String importStatus, String action,
                                                 String fileName, int limit, int offset) {
        return auditDao.findGeographyStagingAudit(auditType, importStatus, action, fileName, limit, offset);
    }

    public void addGeographyStagingAudit(InttraPrincipal loggedInUser, ImportedFileDetails importedFileDetails, String importStatus) {
        Audit auditEntry = Audit.builder()
                .auditType("FILE")
                .importStatus(importStatus)
                .fileName(importedFileDetails.getFileName())
                .importFileLocation(importedFileDetails.getS3FileLocation())
                .processedById(loggedInUser.getId())
                .processedByName(loggedInUser.calcFullName())
                .build();
        auditDao.addGeographyStagingAudit(auditEntry);
    }

    public void addGeographyStagingAudit(InttraPrincipal loggedInUser, String fileName, String errorText) {
        Audit auditEntry = Audit.builder()
                .auditType("FILE")
                .importStatus("ImportFailed")
                .importStatusReason(errorText)
                .fileName(fileName)
                .processedById(loggedInUser.getId())
                .processedByName(loggedInUser.calcFullName())
                .build();
        auditDao.addGeographyStagingAudit(auditEntry);
    }

    public Optional<Audit> getGeographyStagingAudit(int id) {
        return auditDao.getGeographyStagingAudit(id);
    }

}
