package com.inttra.mercury.connections.persistence;

import com.google.inject.Singleton;
import com.inttra.mercury.connections.persistence.mapper.ConnectionInttraMapper;
import com.inttra.mercury.connections.persistence.model.inttra.PartnerMapping;
import com.inttra.mercury.connections.persistence.model.inttra.Service;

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

    public List<Service> getConnectionServices(String companyId, String carrierId) {
        return mapper.getConnectionServices(companyId, carrierId);
    }

    public List<Service> getConnectionServices(String commaSeperatedServiceIdStr) {
        return mapper.getConnectionServices(commaSeperatedServiceIdStr);
    }

    public void updatePartnerMapping(PartnerMapping partnerMapping) {
        mapper.updatePartnerMapping(partnerMapping);
    }
}
