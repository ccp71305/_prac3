package com.inttra.mercury.connections.persistence;

import com.google.inject.Inject;
import com.inttra.mercury.connections.model.AuditTrail;
import com.inttra.mercury.connections.model.AuditTrailValues;
import com.inttra.mercury.connections.persistence.mapper.AuditTrailInttraMapper;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;

@Slf4j
public class AuditTrailInttraDao {

    private AuditTrailInttraMapper mapper;

    @Inject
    public AuditTrailInttraDao(AuditTrailInttraMapper mapper) {
        this.mapper = mapper;
    }

    public void addAuditTrail(AuditTrail auditTrail) {
        mapper.addAuditTrail(auditTrail);
    }

    public void addAuditTrailValues(AuditTrailValues auditTrailValues) {
        mapper.addAuditTrailValues(auditTrailValues);
    }

    public BigDecimal getBusinessPartnerId(BigDecimal companyId, BigDecimal partnerCompanyId) {
        return mapper.getBusinessPartnerId(companyId, partnerCompanyId);
    }

    public BigDecimal getAuditTrailNextSequenceNumber() {
        return BigDecimal.valueOf(mapper.getAuditTrailNextSequenceNumber());
    }

    public void updateBusinessPartnerAudit(String companyId, String partnerCompanyId, BigDecimal userId) {
        mapper.updateBusinessPartnerAudit(companyId, partnerCompanyId, userId);
    }
}
