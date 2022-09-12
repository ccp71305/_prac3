package com.inttra.mercury.connections.persistence;

import com.google.inject.Singleton;
import com.inttra.mercury.connections.persistence.mapper.ConnectionInttraMapper;
import com.inttra.mercury.connections.persistence.model.inttra.PartnerMapping;
import com.inttra.mercury.connections.persistence.model.inttra.Service;

import javax.inject.Inject;
import java.util.List;

@Singleton
public class ConnectionInttraRepository {

    private final ConnectionInttraMapper mapper;

    @Inject
    public ConnectionInttraRepository(ConnectionInttraMapper mapper) {
        this.mapper = mapper;
    }

    public List<Service> getConnectionServices(String companyId, String carrierId) {
        return mapper.getConnectionServices(companyId, carrierId);
    }

    public List<Service> getConnectionServices(List<Integer> serviceIdList) {
        return mapper.getConnectionServicesByIds(serviceIdList);
    }

    public void updatePartnerMapping(PartnerMapping partnerMapping) {
        mapper.updatePartnerMapping(partnerMapping);
    }

    public List<String> getServiceCode(Integer customerInttraCompanyId, Integer carrierInttraCompanyId) {
        return mapper.getServiceCodes(customerInttraCompanyId, carrierInttraCompanyId);
    }

}
