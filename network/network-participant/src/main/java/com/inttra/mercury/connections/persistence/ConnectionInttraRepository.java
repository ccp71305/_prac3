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


    public List<String> getExistingConnectionForCompanyAlias(CustomerConnection connection) {
        return mapper.getExistingConnectionForCompanyAlias(connection.getCarrierInttraCompanyId(), connection.getCustomerInttraCompanyId(), connection.getCompanyAlias());
    }

    public void approveConnectionProcedureCall(BigDecimal carrierId, BigDecimal customerId, BigDecimal userId,
                                               String ipAddress, String loginUserName) {
        mapper.approveConnection(carrierId, customerId, 1, "", userId, ipAddress, loginUserName,
                                 "", null, 0, "");
    }

    public List<String> getConnectionServices(String companyId, String carrierId) {
        return mapper.getConnectionServices(companyId, carrierId);
    }
}
