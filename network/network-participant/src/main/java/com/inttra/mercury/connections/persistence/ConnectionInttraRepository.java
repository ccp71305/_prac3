package com.inttra.mercury.connections.persistence;

import com.google.inject.Singleton;
import com.inttra.mercury.connections.persistence.mapper.ConnectionInttraMapper;
import com.inttra.mercury.connections.persistence.model.inttra.BusinessPartner;
import com.inttra.mercury.connections.persistence.model.inttra.BusinessPartnerDetail;
import com.inttra.mercury.connections.persistence.model.inttra.BusinessPartnerService;
import com.inttra.mercury.connections.persistence.model.inttra.PartnerMapping;
import com.inttra.mercury.connections.persistence.model.inttra.PartnershipRequestConnectionDetail;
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

    public BusinessPartner getBusinessPartner(Integer companyId, Integer partnerCompanyId) {
        return mapper.getBusinessPartner(companyId, partnerCompanyId);
    }

    public void upsertBusinessPartner(BusinessPartner businessPartner) {
        if(businessPartner.getBusinessPartnerId() != null && businessPartner.getBusinessPartnerId() > 0) {
            mapper.updateBusinessPartner(businessPartner);
        }
        else{
            mapper.insertBusinessPartner(businessPartner);
        }
    }

    public void upsertBusinessPartnerService(BusinessPartnerService businessPartnerService) {
        if(businessPartnerService.getBusinessPartnerServiceId() != null && businessPartnerService.getBusinessPartnerServiceId() > 0) {
            mapper.updateBusinessPartnerService(businessPartnerService);
        }
        else {
            mapper.insertBusinessPartnerService(businessPartnerService);
        }
    }

    public BusinessPartnerService getBusinessPartnerService(Integer companyId, Integer partnerCompanyId, Integer serviceId) {
        return mapper.getBusinessPartnerService(companyId, partnerCompanyId, serviceId);
    }

    public Long getServiceSubscriptionOfCompanyByServiceId(Integer companyId, Integer serviceId) {
        return mapper.getServiceSubscriptionOfCompanyByServiceId(companyId, serviceId);
    }

    public BusinessPartnerDetail getBusinessPartnerDetail(Long businessPartnerId) {
        return mapper.getBusinessPartnerDetail(businessPartnerId);
    }

    public void upsertBusinessPartnerDetail(BusinessPartnerDetail businessPartnerDetail) {
        if (businessPartnerDetail.getBusinessPartnerDetailId() != null && businessPartnerDetail.getBusinessPartnerDetailId() > 0) {
            mapper.updateBusinessPartnerDetail(businessPartnerDetail);
        }else {
           mapper.insertBusinessPartnerDetail(businessPartnerDetail);
        }
    }

    public void deletePartnerRequestConnectionDetail(Integer customerCompanyId, Integer carrierCompanyId) {
        mapper.deletePartnerRequestConnectionDetail(customerCompanyId, carrierCompanyId);
    }

    public void insertPartnerRequestConnectionDetail(PartnershipRequestConnectionDetail partnershipRequestConnectionDetail) {
        mapper.insertPartnerRequestConnectionDetail(partnershipRequestConnectionDetail);
    }

    public void updateCompanyGovernmentTaxId(Integer companyId, String governmentTaxId) {
        mapper.updateCompanyGovernmentTaxId(companyId, governmentTaxId);
    }

}
