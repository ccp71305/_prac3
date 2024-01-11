package com.inttra.mercury.audittrail.persistance;

import com.google.inject.Inject;
import com.inttra.mercury.audittrail.model.AuditTrail;
import com.inttra.mercury.audittrail.persistance.mapper.AuditTrailMapper;
import com.inttra.mercury.audittrail.persistance.mapper.AuditTrailReadOnlyMapper;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class AuditTrailDao {

    @Inject
    private AuditTrailMapper auditTrailMapper;

    @Inject
    private AuditTrailReadOnlyMapper auditTrailReadOnlyMapper;


    public void insertIntoAuditTrail(AuditTrail auditTrail) {
        auditTrailMapper.insertIntoAuditTrail(auditTrail);
    }
}
