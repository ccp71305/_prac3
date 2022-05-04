package com.inttra.mercury.connections.persistence;

import com.google.inject.Singleton;
import com.inttra.mercury.connections.model.CustomerConnection;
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


    public boolean aliasMappingExists(CustomerConnection connection) {
        return mapper.getAliasMappingCount(connection) > 0;
    }

    public void approveConnectionProcedureCall(BigDecimal carrierId, BigDecimal customerId, BigDecimal userId,
                                               String ipAddress, String loginUserName) {
        mapper.approveConnection(carrierId, customerId, userId, ipAddress, loginUserName,null);
    }

    public List<String> getConnectionServices(String companyId, String carrierId) {
        return mapper.getConnectionServices(companyId, carrierId);
    }
}
