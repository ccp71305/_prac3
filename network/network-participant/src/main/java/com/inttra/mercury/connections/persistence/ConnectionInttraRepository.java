package com.inttra.mercury.connections.persistence;

import com.google.inject.Singleton;
import com.inttra.mercury.connections.model.AuditTrail;
import com.inttra.mercury.connections.model.AuditTrailValues;
import com.inttra.mercury.connections.persistence.mapper.ConnectionInttraMapper;

import javax.inject.Inject;
import java.math.BigDecimal;
import java.util.List;

@Singleton
public class ConnectionInttraRepository {

    private final ConnectionInttraMapper mapper;

    @Inject
    public ConnectionInttraRepository(ConnectionInttraMapper mapper) {
        this.mapper = mapper;
    }

    public void approveConnectionProcedureCall(BigDecimal carrierId, BigDecimal customerId, BigDecimal userId,
                                               String ipAddress, String loginUserName, String serviceId) {
        mapper.approveConnection(carrierId, customerId, userId, ipAddress, loginUserName, serviceId, null);
    }

    public List<String> getConnectionServices(String companyId, String carrierId) {
        return mapper.getConnectionServices(companyId, carrierId);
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
}
