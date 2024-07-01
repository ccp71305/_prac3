package com.inttra.mercury.audittrail.persistance;

import com.google.inject.Inject;
import com.inttra.mercury.audittrail.model.AuditTrail;
import com.inttra.mercury.audittrail.model.AuditTrails;
import com.inttra.mercury.audittrail.persistance.mapper.AuditTrailMapper;
import com.inttra.mercury.audittrail.persistance.mapper.AuditTrailReadOnlyMapper;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

@Slf4j
public class AuditTrailDao {

    @Inject
    private AuditTrailMapper auditTrailMapper;

    @Inject
    private AuditTrailReadOnlyMapper auditTrailReadOnlyMapper;


    public void insertIntoAuditTrail(AuditTrail auditTrail) {
        auditTrailMapper.insertIntoAuditTrail(auditTrail);
    }

    public List<AuditTrail> getAuditTrails(String entityType, String entityId) {
        return auditTrailMapper.getAuditTrails(entityType, entityId, 0, 0);
    }

    public AuditTrails findAuditTrails(List<String> entityTypes, String entityId, int limit, int offset) {
        long totalCount = auditTrailReadOnlyMapper.findAuditTrailTotalCount(entityTypes, entityId);
        List<AuditTrail> results = auditTrailReadOnlyMapper.findAuditTrails(entityTypes, entityId, limit, offset);
        return AuditTrails.builder().total(totalCount).batchsize(results.size()).results(results).build();
    }
}
