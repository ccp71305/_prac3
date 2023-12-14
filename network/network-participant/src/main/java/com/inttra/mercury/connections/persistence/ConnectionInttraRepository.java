package com.inttra.mercury.connections.persistence;

import com.google.inject.Singleton;
import com.inttra.mercury.connections.model.carrierconnections.CarrierConnectionRequest;
import com.inttra.mercury.connections.model.connectionrules.DataField;
import com.inttra.mercury.connections.persistence.mapper.ConnectionInttraMapper;
import com.inttra.mercury.connections.persistence.mapper.ConnectionInttraMigrationMapper;
import com.inttra.mercury.connections.persistence.model.inttra.BusinessPartner;
import com.inttra.mercury.connections.persistence.model.inttra.BusinessPartnerDetail;
import com.inttra.mercury.connections.persistence.model.inttra.BusinessPartnerService;
import com.inttra.mercury.connections.persistence.model.inttra.PartnerMapping;
import com.inttra.mercury.connections.persistence.model.inttra.PartnershipRequestAttributeType;
import com.inttra.mercury.connections.persistence.model.inttra.PartnershipRequestConnectionDetail;
import com.inttra.mercury.connections.persistence.model.inttra.Service;
import com.inttra.mercury.networkparticipant.model.ModuleType;

import jakarta.inject.Inject;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Singleton
public class ConnectionInttraRepository {

    private final ConnectionInttraMapper mapper;
    private final ConnectionInttraMigrationMapper migrationMapper;

    @Inject
    public ConnectionInttraRepository(ConnectionInttraMapper mapper, ConnectionInttraMigrationMapper migrationMapper) {
        this.mapper = mapper;
        this.migrationMapper = migrationMapper;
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

    public CarrierConnectionRequest getBusinessPartnershipAsConnectionRequest(Integer customerCompanyId, Integer carrierCompanyId) {
        CarrierConnectionRequest carrierConnectionRequest = migrationMapper.getBusinessPartnershipAsConnectionRequest(customerCompanyId, carrierCompanyId);
        List<DataField> dataFieldList = new ArrayList<>();
        dataFieldList.add(DataField.getInstanceOf(DataField.BOOKING_NUMBER, getAttributeValue(customerCompanyId, carrierCompanyId, PartnershipRequestAttributeType.BookingNumber)));
        dataFieldList.add(DataField.getInstanceOf(DataField.BILL_OF_LADING_NUMBER, getAttributeValue(customerCompanyId, carrierCompanyId, PartnershipRequestAttributeType.BLNumber)));
        dataFieldList.add(DataField.getInstanceOf(DataField.CUSTOMER_NUMBER, getAttributeValue(customerCompanyId, carrierCompanyId, PartnershipRequestAttributeType.CustomerNumber)));
        dataFieldList.add(DataField.getInstanceOf(DataField.CONTRACT_NUMBER, getAttributeValue(customerCompanyId, carrierCompanyId, PartnershipRequestAttributeType.ContractNumber)));
        dataFieldList.add(DataField.getInstanceOf(DataField.TEU_VOLUME, getAttributeValue(customerCompanyId, carrierCompanyId, PartnershipRequestAttributeType.AnnualTEUVolume)));


        // Customer Comments
        dataFieldList.add(DataField.getInstanceOf(DataField.CUSTOMER_COMMENTS, migrationMapper.getCustomerComments(carrierConnectionRequest.getId())));

        // Carrier Comments
        dataFieldList.add(DataField.getInstanceOf(DataField.CARRIER_COMMENTS, migrationMapper.getCarrierComments(carrierConnectionRequest.getId())));

        String customerContactEmail = carrierConnectionRequest.getNotificationEmailAddresses() == null ? null : carrierConnectionRequest.getNotificationEmailAddresses().stream().findFirst().orElse(null);
        dataFieldList.add(DataField.getInstanceOf(DataField.CUSTOMER_CONTACT_EMAIL, customerContactEmail));

        carrierConnectionRequest.setFields(dataFieldList);

        // Add Alias if any
        dataFieldList.add(DataField.getInstanceOf(DataField.COMPANY_ALIAS, migrationMapper.getAlias(customerCompanyId, carrierCompanyId)));

        // Add Shared Alias if any
        dataFieldList.add(DataField.getInstanceOf(DataField.SHARED_ALIAS, migrationMapper.getSharedAlias(customerCompanyId, carrierCompanyId)));

        if(!carrierConnectionRequest.isSendNotification()) {
            carrierConnectionRequest.setNotificationEmailAddresses(new ArrayList<>());
        }

        List<String> serviceCodeList = migrationMapper.getServices(carrierConnectionRequest.getId());
        if(serviceCodeList != null) {
            carrierConnectionRequest.setModules(serviceCodeList.stream().filter(Objects::nonNull).map(legacyServiceCode -> ModuleType.fromLegacyCode(legacyServiceCode))
                    .collect(Collectors.toList()));
        }

        carrierConnectionRequest.setId(0); // set the id to 0 (remove business partner id)
        carrierConnectionRequest.setActive(true);
        return carrierConnectionRequest;
    }

    private String getAttributeValue(Integer customerCompanyId, Integer carrierCompanyId,
                                PartnershipRequestAttributeType partnershipRequestAttributeType) {
         return migrationMapper.getDataFieldAttribute(customerCompanyId, carrierCompanyId, partnershipRequestAttributeType.getCode());
    }

    public List<Integer> getBusinessPartners(Integer customerCompanyId) {
        return migrationMapper.getBusinessPartners(customerCompanyId);
    }

}
