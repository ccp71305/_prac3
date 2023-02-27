package com.inttra.mercury.networkparticipant.service.provider.mercury;

import com.google.common.base.Splitter;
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
import com.inttra.mercury.networkparticipant.model.company.CompanyCreationRequest;
import com.inttra.mercury.networkparticipant.model.company.CompanyRole;
import com.inttra.mercury.networkparticipant.persistence.EntitlementsDao;
import com.inttra.mercury.networkparticipant.persistence.NetworkParticipantDao;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Response;
import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
public class MercuryCompanyService {

    private static final int MAX_LENGTH_NP_NAME = 35;
    private static final String WHITE_SPACE_SEPARATOR = " ";
    private static final String EMPTY_SEPARATOR = "";
    private final NetworkParticipantDao networkParticipantDao;
    private final EntitlementsDao entitlementsDao;

    @Inject
    public MercuryCompanyService(NetworkParticipantDao networkParticipantDao,
                                 EntitlementsDao entitlementsDao) {
        this.networkParticipantDao = networkParticipantDao;
        this.entitlementsDao = entitlementsDao;
    }

    public void createNetworkParticipant(InttraPrincipal inttraPrincipal, CompanyCreationRequest companyCreationRequest) {
        log.info(String.format("Network Participant creation started. CompanyId: %s", companyCreationRequest.getInttraCompanyId()));

        try {
            long startTime = System.currentTimeMillis();
            NetworkParticipant newNetworkParticipant = networkParticipantDao.addNetworkParticipant(buildNetworkParticipant(inttraPrincipal, companyCreationRequest));
            getBaseEntitlements(newNetworkParticipant.getId()).forEach(entitlement -> entitlementsDao.addEntitlement(entitlement));
            log.info(String.format("Time taken to create NetworkParticipant %s is %s ms", companyCreationRequest.getInttraCompanyId(), System.currentTimeMillis() - startTime));
        }
        catch (Exception ex) {
            log.error(String.format("Error during NetworkParticipant creation. CompanyName: %s, CompanyId: %s", companyCreationRequest.getCompanyName(), companyCreationRequest.getInttraCompanyId()), ex);
            throw new RuntimeException(ex);
        }

    }

    private NetworkParticipant buildNetworkParticipant(InttraPrincipal loggedInUser, CompanyCreationRequest companyCreationRequest) {
        NetworkParticipant networkParticipant = NetworkParticipant.builder()
                .inttraCompanyId(Integer.valueOf(companyCreationRequest.getInttraCompanyId()))
                .createdDateUtc(new Date())
                .createdBy(loggedInUser.calcFullName())
                .lastModifiedDateUtc(new Date())
                .lastModifiedBy(loggedInUser.calcFullName())
                .status("Active")
                .build();

        buildCompanyInfo(networkParticipant, companyCreationRequest);
        buildCompanyAddress(networkParticipant, companyCreationRequest);
        buildCompanyContact(networkParticipant, companyCreationRequest);
        buildParticipantModules(networkParticipant);
        prepNetworkParticipant(networkParticipant);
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

    private void buildCompanyContact(NetworkParticipant networkParticipant, CompanyCreationRequest companyCreationRequest) {
        networkParticipant.setContact(Contact.builder()
                .firstName(companyCreationRequest.getFirstName())
                .surname(companyCreationRequest.getLastName())
                .emailAddress(companyCreationRequest.getEmailAddress())
                .primaryPhone(companyCreationRequest.getTelephoneNumber())
                .mobilePhone(companyCreationRequest.getMobileNumber())
                .fax(companyCreationRequest.getFaxNumber())
                .position(companyCreationRequest.getPosition())
                .preferredLanguage(networkParticipantDao.getLanguageName(companyCreationRequest.getPreferredLanguage()))
                .lastModifiedDateUtc(new Date())
                .lastModifiedBy(networkParticipant.getLastModifiedBy())
                .build());
    }

    private void buildCompanyAddress(NetworkParticipant networkParticipant, CompanyCreationRequest companyCreationRequest) {
        networkParticipant.setAddress(Collections.singletonList(Address.builder()
                .street1(companyCreationRequest.getAddress1())
                .street2(companyCreationRequest.getAddress2())
                .street3(companyCreationRequest.getAddress3())
                .postalCode(companyCreationRequest.getPostalCode())
                .city(companyCreationRequest.getCity())
                .subdivision(companyCreationRequest.getStateOrProvince())
                .country(companyCreationRequest.getCountry())
                .type(Address.AddressType.Primary)
                .lastModifiedDateUtc(new Date())
                .lastModifiedBy(networkParticipant.getLastModifiedBy())
                .build()));
    }

    private void buildCompanyInfo(NetworkParticipant networkParticipant, CompanyCreationRequest companyCreationRequest) {

        buildNetworkFunction(networkParticipant,companyCreationRequest.getCompanyRole());
        networkParticipant.setName(companyCreationRequest.getCompanyName());
        networkParticipant.setRegistered(true);
        networkParticipant.setHeadquarter(true); // Todo: Assumption
        networkParticipant.setGlobalId(null);

        //NetworkParticipantIdentifiers
        networkParticipant.setIdentifier(Collections.singletonList(Identifier.<NetworkParticipantIdentifierType>builder()
                .type(NetworkParticipantIdentifierType.inttraCompanyId)
                .value(companyCreationRequest.getInttraCompanyId())
                .effectiveFromUtc(new Date())
                .build()));
    }

    private void buildNetworkFunction(NetworkParticipant networkParticipant,CompanyRole companyRole){
        if(companyRole == null || companyRole.getNetworkFunctionCodeType() == null) {
            throw new IllegalArgumentException("Invalid company role :" +companyRole);
        }
        if(networkParticipant.getNetworkFunction() == null) {
            networkParticipant.setNetworkFunction(new ArrayList<>());
        }
        networkParticipant.getNetworkFunction().add(NetworkFunction.builder().functionCode(companyRole.getNetworkFunctionCodeType())
                .active(true)
                .lastModifiedDateUtc(new Date())
                .lastModifiedBy(networkParticipant.getLastModifiedBy())
                .build());
        if(NetworkFunctionCodeType.Carrier_NVO.equals(companyRole.getNetworkFunctionCodeType())){
            networkParticipant.getNetworkFunction().add(NetworkFunction.builder().functionCode(NetworkFunctionCodeType.Carrier_VO)
                    .active(true)
                    .lastModifiedDateUtc(new Date())
                    .lastModifiedBy(networkParticipant.getLastModifiedBy())
                    .build());
        }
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

        baseEntitlements.add(Entitlement.builder()
                .module(ModuleType.ShippingInstruction)
                .networkParticipantId(networkParticipantId)
                .effectiveStartDateUtc(new Date())
                .build());

        return baseEntitlements;
    }

    public NetworkParticipant updateCompanyStatus(Integer networkparticipantid, InttraPrincipal inttraPrincipal, String status) {
        NetworkParticipant networkParticipant = networkParticipantDao.getNetworkParticipantById(networkparticipantid);
        if (networkParticipant == null) {
            throw new WebApplicationException(String.format("Error while updating Status for company %s, Error: Company not found.", networkparticipantid),
                    Response.Status.BAD_REQUEST);
        }
        // Put status and lastmodified time stamps
        networkParticipant.setStatus(status);
        networkParticipant.setLastModifiedBy(inttraPrincipal.getId());
        networkParticipant.setLastModifiedDateUtc(new Date());

        // Update below set of attributes to null as we will update only Status.
        networkParticipant.setAddress(null);
        networkParticipant.setContact(null);
        networkParticipant.setIdentifier(null);
        networkParticipant.setContact(null);
        networkParticipant.setModuleStatus(null);
        networkParticipant.setNetworkFunction(null);

        return networkParticipantDao.upsertNetworkParticipant(networkParticipant);
    }

    public NetworkParticipant updateCompanyName(NetworkParticipant networkParticipant) {
        prepNetworkParticipant(networkParticipant);
        return networkParticipantDao.updateNetworkParticipantCompanyName(networkParticipant);
    }

    public Address updateCompanyAddress(Address address, Integer networkParticipantId) {
        return networkParticipantDao.updateCompanyAddress(address, networkParticipantId);
    }

    public NetworkParticipant getNetworkParticipantById(Integer networkParticipantId) {
        return networkParticipantDao.getNetworkParticipantById(networkParticipantId);
    }

    public boolean isNetworkParticipantExist(String name) {
        return networkParticipantDao.isNetworkParticipantExist(name);
    }

    public void prepNetworkParticipant(NetworkParticipant networkParticipant) {
        if(networkParticipant != null) {
            // prep Network Participant Name
            Map<Integer, String> npNames = getNetworkParticipantNames(networkParticipant.getName());
            networkParticipant.setName1(npNames.getOrDefault(1, null));
            networkParticipant.setName2(npNames.getOrDefault(2, null));
        }
    }

    /**
     * Split NetworkParticipantName into Name1 and Name2
     * Name1 and Name2  has character limits of 35 characters. They need to be populated from Name field (80) characters.
     * Logic to split
     * 1. Split the name by Space and Size (and call it namePart).Each namePart has name(text) <=35 and a separator (space ore empty)
     * 2. Append each namePart to Name1 until it reaches 35,
     * 3. Append the remaining namePart to Name2 (until it reaches 35)
     * 4. Trim the rest
     * @param npName
     * @return
     */
    private Map<Integer, String> getNetworkParticipantNames(String npName) {
        Map<Integer, String> names = new HashMap<>();
        if(!Strings.isNullOrEmpty(npName)) {
            String name1 = null, name2 = null;
            // Split name by whitespace
            List<Map.Entry<String, String>> namePartWithSeparator = splitNameBySpaceAndSize(npName);
            boolean name1Completed = false;
            for (Map.Entry<String, String> npEntry: namePartWithSeparator){
                if(!name1Completed && (Strings.isNullOrEmpty(name1) || (name1 + npEntry.getKey()).length() < MAX_LENGTH_NP_NAME)) {
                    name1 = Strings.nullToEmpty(name1) + npEntry.getKey() + npEntry.getValue();
                }
                else {
                    name1Completed = true;
                    name2 = Strings.nullToEmpty(name2) + npEntry.getKey() + npEntry.getValue();
                }
            }

            names.put(1, prepNamePart(name1));
            names.put(2, prepNamePart(name2)); // Strip anything beyond 35
        }
        return names;
    }

    private String prepNamePart(String namePart) {
        namePart = Strings.nullToEmpty(namePart).trim(); // check for null & remove extra white space
        namePart = namePart.length() > MAX_LENGTH_NP_NAME ? namePart.substring(0, MAX_LENGTH_NP_NAME) : namePart;
        return namePart;
    }

    /**
     * Split the name by
     * 1. White space
     * 2. Size.
     * @param npName
     * @return List of map entries with name part and separator
     * Separator is white space or empty (when the size of single word is more than 35)
     */
    private List<Map.Entry<String, String>> splitNameBySpaceAndSize(String npName) {
        List<Map.Entry<String, String>> namePartWithSeparator = new ArrayList<Map.Entry<String, String>>();
        if(!Strings.isNullOrEmpty(npName)) {
            for (String namePart: Arrays.stream(StringUtils.split(npName))
                    .filter(nPart -> !Strings.isNullOrEmpty(nPart))
                    .collect(Collectors.toList())) {

                // Split the name part by size
                List<String> nPartSplitBySize = Splitter.fixedLength(MAX_LENGTH_NP_NAME - 1).splitToList(namePart);
                for(int index = 0; index < nPartSplitBySize.size(); index++) {
                    // EMPTY SPACE separator if the index < (size -1)
                    namePartWithSeparator.add(new AbstractMap.SimpleEntry<String, String> (nPartSplitBySize.get(index),
                            (index == nPartSplitBySize.size()-1) ? WHITE_SPACE_SEPARATOR : EMPTY_SEPARATOR));
                }
            }
        }
        return namePartWithSeparator;
    }
}
