package com.inttra.mercury.registration.service;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.model.Identifier;
import com.inttra.mercury.networkparticipant.model.Address;
import com.inttra.mercury.networkparticipant.model.Contact;
import com.inttra.mercury.networkparticipant.model.Entitlement;
import com.inttra.mercury.networkparticipant.model.ModuleType;
import com.inttra.mercury.networkparticipant.model.NetworkFunction;
import com.inttra.mercury.networkparticipant.model.NetworkFunctionCodeType;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.model.NetworkParticipantIdentifierType;
import com.inttra.mercury.networkparticipant.model.ParticipantModule;
import com.inttra.mercury.networkparticipant.service.NetworkParticipantService;
import com.inttra.mercury.registration.persistence.inttra.InttraCompanyDao;
import com.inttra.mercury.registration.persistence.inttra.model.ESAddress;
import com.inttra.mercury.registration.persistence.inttra.model.ESCompany;
import com.inttra.mercury.registration.persistence.inttra.model.ESContact;
import lombok.extern.slf4j.Slf4j;
import org.mybatis.guice.transactional.Transactional;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;

@Slf4j
public class MercuryCompanyAdapter {

    private final InttraCompanyDao inttraCompanyDao;
    private final NetworkParticipantService networkParticipantService;

    @Inject
    public MercuryCompanyAdapter(InttraCompanyDao inttraCompanyDao, NetworkParticipantService networkParticipantService){
        this.inttraCompanyDao = inttraCompanyDao;
        this.networkParticipantService = networkParticipantService;
    }

    @Transactional
    public void createAccount(InttraPrincipal loggedInUser, String inttraCompanyId) {
        try {
            log.info("Network Participant creation started for companyId: " + inttraCompanyId);
            NetworkParticipant networkParticipant = buildNetworkParticipant(loggedInUser,inttraCompanyId);
            NetworkParticipant newNetworkParticipant = networkParticipantService.addNetworkParticipant(networkParticipant);
            log.info("Entitlements for : " + inttraCompanyId);
            getBaseEntitlements(newNetworkParticipant.getId()).forEach(entitlement -> networkParticipantService.addEntitlement(entitlement));
            log.info("Network Participant creation ended for companyId: " + inttraCompanyId);
        }
        catch (Exception ex) {
            log.error("Error while creating company in Networks: ESCompanyId:  " + inttraCompanyId , ex);
        }
    }

    private NetworkParticipant buildNetworkParticipant(InttraPrincipal loggedInUser, String inttraCompanyId) {
        NetworkParticipant networkParticipant = NetworkParticipant.builder()
                .inttraCompanyId(Integer.valueOf(inttraCompanyId))
                .createdDateUtc(new Date())
                .createdBy(loggedInUser.calcFullName())
                .lastModifiedDateUtc(new Date())
                .lastModifiedBy(loggedInUser.calcFullName())
                .status("Active")
                .build();
        buildCompanyInfo(networkParticipant);
        buildCompanyAddress(networkParticipant);
        buildCompanyContact(networkParticipant);
        buildParticipantModules(networkParticipant);
        return networkParticipant;
    }


    private void buildParticipantModules(NetworkParticipant networkParticipant) {
        if(networkParticipant.getModuleStatus() == null) {
            networkParticipant.setModuleStatus(new ArrayList<>());
        }
        networkParticipant.getModuleStatus().add(ParticipantModule.builder()
                .module(ModuleType.Booking.name())
                .migrated(3) // default to 3 - Superset.(ANSI, EDIFACT & WEB).
                .build());
    }

    private void buildCompanyInfo(NetworkParticipant networkParticipant) {
        ESCompany esCompany = inttraCompanyDao.getESCompany(Long.valueOf(networkParticipant.getInttraCompanyId()));
        if (esCompany == null) {
            throw new IllegalArgumentException("No company found for inttraCompanyId: " + networkParticipant.getInttraCompanyId());
        }
        networkParticipant.setNetworkFunction(Collections.singletonList(NetworkFunction.builder()
                .functionCode(NetworkFunctionCodeType.valueOf(esCompany.getCompanyFunction()))
                .active(true)
                .lastModifiedDateUtc(new Date())
                .lastModifiedBy(networkParticipant.getLastModifiedBy())
                .build()));
        networkParticipant.setName(esCompany.getCompanyName());
        networkParticipant.setRegistered(true);
        networkParticipant.setHeadquarter(esCompany.getParentId() == null); // Headquarter when parentid == null
        networkParticipant.setGlobalId(esCompany.getGlobalId() != null ? esCompany.getGlobalId().toString() : null);

        //NetworkParticipantIdentifiers
        buildNetworkParticipantIdentifiers(networkParticipant, esCompany);
    }

    private void buildCompanyContact(NetworkParticipant networkParticipant) {
        List<ESContact> esContactList = inttraCompanyDao.getESCompanyContact(Long.valueOf(networkParticipant.getInttraCompanyId()));
        if (esContactList == null || esContactList.isEmpty()) {
            throw new IllegalArgumentException("Company Contact cannot be empty for inttraCompanyId: " + networkParticipant.getInttraCompanyId());
        }
        ESContact esContact = esContactList.get(0);
        networkParticipant.setContact(Contact.builder()
                .firstName(esContact.getFirstName())
                .surname(esContact.getSurName())
                .emailAddress(esContact.getEmailAddress())
                .primaryPhone(esContact.getPrimaryPhone())
                .mobilePhone(esContact.getMobilePhone())
                .fax(esContact.getFax())
                .position(esContact.getPosition())
                .department(esContact.getDepartment())
                .preferredLanguage(esContact.getPrefLanguage())
                .lastModifiedDateUtc(new Date())
                .lastModifiedBy(networkParticipant.getLastModifiedBy())
                .build());
    }

    private void buildCompanyAddress(NetworkParticipant networkParticipant) {
        List<ESAddress> esAddressList = inttraCompanyDao.getESCompanyAddress(Long.valueOf(networkParticipant.getInttraCompanyId()));
        if (esAddressList == null || esAddressList.isEmpty()) {
            throw new IllegalArgumentException("Company Address cannot be empty for inttraCompanyId: " + networkParticipant.getInttraCompanyId());
        }
        ESAddress esAddress = esAddressList.get(0);
        networkParticipant.setAddress(Collections.singletonList(Address.builder()
                .street1(esAddress.getStreet1())
                .street2(esAddress.getStreet2())
                .street3(esAddress.getStreet3())
                .postalCode(esAddress.getPostalCode())
                .city(esAddress.getCity())
                .subdivision(esAddress.getSubDivision())
                .country(esAddress.getCountryName())
                .type(Address.AddressType.Primary)
                .lastModifiedDateUtc(new Date())
                .lastModifiedBy(networkParticipant.getLastModifiedBy())
                .build()));
    }

    private void buildNetworkParticipantIdentifiers(NetworkParticipant networkParticipant, ESCompany esCompany) {
        List<Identifier<NetworkParticipantIdentifierType>> identifierList = new ArrayList<>();
        identifierList.add(Identifier.<NetworkParticipantIdentifierType>builder()
                .type(NetworkParticipantIdentifierType.inttraCompanyId)
                .value(networkParticipant.getInttraCompanyId().toString())
                .effectiveFromUtc(new Date())
                .build());

        if (!Strings.isNullOrEmpty(esCompany.getScac())) {
            identifierList.add(Identifier.<NetworkParticipantIdentifierType>builder()
                    .type(NetworkParticipantIdentifierType.scacCode)
                    .value(esCompany.getScac())
                    .effectiveFromUtc(new Date())
                    .build());
        }

        if (esCompany.getCarrierId() != null && esCompany.getCarrierId() != 0) {
            identifierList.add(Identifier.<NetworkParticipantIdentifierType>builder()
                    .type(NetworkParticipantIdentifierType.carrierId)
                    .value(esCompany.getCarrierId().toString())
                    .effectiveFromUtc(new Date())
                    .build());
        }
        networkParticipant.setIdentifier(identifierList);
    }

    private List<Entitlement> getBaseEntitlements(int networkParticipantId) {
        List<Entitlement> baseEntitlements = new ArrayList<>();

        baseEntitlements.add(Entitlement.builder()
                .module(ModuleType.Booking)
                .networkParticipantId(networkParticipantId)
                .effectiveStartDateUtc(new Date())
                .build());


        baseEntitlements.add(Entitlement.builder()
                .module(ModuleType.Network)
                .networkParticipantId(networkParticipantId)
                .effectiveStartDateUtc(new Date())
                .build());

        baseEntitlements.add(Entitlement.builder()
                .module(ModuleType.OceanSchedule)
                .networkParticipantId(networkParticipantId)
                .effectiveStartDateUtc(new Date())
                .build());

        return baseEntitlements;
    }



}
