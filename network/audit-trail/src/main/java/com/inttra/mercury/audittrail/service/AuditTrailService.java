package com.inttra.mercury.audittrail.service;

import com.google.inject.Inject;
import com.inttra.mercury.audittrail.model.AuditTrail;
import com.inttra.mercury.audittrail.model.AuditTrails;
import com.inttra.mercury.audittrail.model.EntityType;
import com.inttra.mercury.audittrail.persistance.AuditTrailDao;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class AuditTrailService {

    private AuditTrailDao auditTrailDao;

    @Inject
    public AuditTrailService(AuditTrailDao auditTrailDao) {
        this.auditTrailDao = auditTrailDao;
    }

    public void addAuditTrail(AuditTrail auditTrail) {
        auditTrailDao.insertIntoAuditTrail(auditTrail);
    }

    public void addAuditTrails(List<AuditTrail> auditTrails) {
        auditTrails.forEach(auditTrail -> auditTrailDao.insertIntoAuditTrail(auditTrail));
    }

    public AuditTrails findAuditTrails(EntityType entityType, String entityId, int limit, int offset) {
        List<String> entityTypeList = new ArrayList<>();
        entityTypeList.add(entityType.getTypeCode());
        EntityType.CONNECTED_ENTITY_TYPES_MAP.getOrDefault(entityType, Collections.EMPTY_LIST)
                .forEach(connectedEntityType -> entityTypeList.add(((EntityType)connectedEntityType).getTypeCode()));
        return auditTrailDao.findAuditTrails(entityTypeList, entityId, limit, offset);
    }
}
