package com.inttra.mercury.manage.geography.persistence;

import com.google.inject.Inject;
import com.inttra.mercury.manage.geography.model.Audit;
import com.inttra.mercury.manage.geography.persistence.mapper.GeographyStagingAuditMapper;
import lombok.extern.slf4j.Slf4j;

import jakarta.validation.constraints.NotNull;
import java.util.List;
import java.util.Optional;

@Slf4j
public class GeographyStagingAuditDao {

    private GeographyStagingAuditMapper auditMapper;

    @Inject
    public GeographyStagingAuditDao(GeographyStagingAuditMapper auditMapper) {
        this.auditMapper = auditMapper;
    }

    public List<Audit> findGeographyStagingAudit(@NotNull String auditType, String importStatus, String action,
                                                 String fileName, int limit, int offset) {
        return auditMapper.findGeographyStagingAudit(auditType, importStatus, action, fileName, limit, offset);
    }

    public void addGeographyStagingAudit(Audit audit) {
        auditMapper.insertGeographyStagingAudit(audit);
    }

    public Optional<Audit> getGeographyStagingAudit(int id) {
        return Optional.ofNullable(auditMapper.getGeographyStagingAudit(id));
    }
}
