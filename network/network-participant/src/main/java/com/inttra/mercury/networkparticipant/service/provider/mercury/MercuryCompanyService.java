package com.inttra.mercury.networkparticipant.service.provider.mercury;

import com.google.common.base.Strings;
import com.google.common.base.Supplier;
import com.google.inject.Inject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.geography.model.Country;
import com.inttra.mercury.geography.services.GeographyService;
import com.inttra.mercury.model.Identifier;
import com.inttra.mercury.networkparticipant.model.Address;
import com.inttra.mercury.networkparticipant.model.Contact;
import com.inttra.mercury.networkparticipant.model.Entitlement;
import com.inttra.mercury.networkparticipant.model.ModuleType;
import com.inttra.mercury.networkparticipant.model.NetworkFunction;
import com.inttra.mercury.networkparticipant.model.NetworkFunctionCodeType;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.model.NetworkParticipantIdentifierType;
import com.inttra.mercury.networkparticipant.model.ParticipantHierarchy;
import com.inttra.mercury.networkparticipant.model.ParticipantModule;
import com.inttra.mercury.networkparticipant.model.company.CompanyCreationRequest;
import com.inttra.mercury.networkparticipant.model.company.CompanyRole;
import com.inttra.mercury.networkparticipant.persistence.EntitlementsDao;
import com.inttra.mercury.networkparticipant.persistence.NetworkParticipantDao;
import com.inttra.mercury.util.CollectionSupport;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.text.WordUtils;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Optional;

@Slf4j
public class MercuryCompanyService {

    private static final int MAX_LENGTH_NP_NAME = 35;
    private static final String WHITE_SPACE_SEPARATOR = " ";
    private static final String EMPTY_SEPARATOR = "";
    private final NetworkParticipantDao networkParticipantDao;
    private final EntitlementsDao entitlementsDao;
    private final GeographyService geographyService;

    public static final String INDIA_COUNTRY_CODE = "IN";
    public static final String BRAZIL_COUNTRY_CODE = "BR";
    public static final String INDIA_GST_REGULAR_EXPRESSION = "\\d{2}[A-Z]{5}\\d{4}[A-Z]{1}[A-Z\\d]{1}[Z]{1}[A-Z\\d]{1}";
    public static final int MAX_LENGTH_GOVERNMENT_TAX_ID = 35;
    public static final int MAX_LENGTH_SCAC_CODE = 35;

    @Inject
    public MercuryCompanyService(NetworkParticipantDao networkParticipantDao,
                                 EntitlementsDao entitlementsDao,
                                 GeographyService geographyService) {
        this.networkParticipantDao = networkParticipantDao;
        this.entitlementsDao = entitlementsDao;
        this.geographyService = geographyService;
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

        // Only for carrier roles, set SCAC code after validation
        if ((companyCreationRequest.getCompanyRole() == CompanyRole.Carrier_VO || companyCreationRequest.getCompanyRole() == CompanyRole.Carrier_NVO)
                && !Strings.isNullOrEmpty(companyCreationRequest.getScacCode())) {
            // Trim leading/trailing spaces before validation and assignment
            String trimmedScac = companyCreationRequest.getScacCode().trim();
            if (trimmedScac.contains(" ")) {
                log.error("company creation- scacCode '{}' contains spaces for companyId '{}'",
                        trimmedScac, networkParticipant.getInttraCompanyId());
                throw new IllegalArgumentException("SCAC Code must not contain spaces.");
            }
            String upperCaseValue = trimmedScac.toUpperCase();
            if (checkIfIdentifierValueExists(upperCaseValue, NetworkParticipantIdentifierType.scacCode)) {
                log.error("company creation- Duplicate or null SCAC code '{}' for companyId '{}'",
                        upperCaseValue, networkParticipant.getInttraCompanyId());
                throw new IllegalArgumentException("Duplicate values are not allowed.");
            }
            networkParticipant.setIdentifier(Collections.singletonList(Identifier.<NetworkParticipantIdentifierType>builder()
                    .type(NetworkParticipantIdentifierType.scacCode)
                    .value(upperCaseValue)
                    .effectiveFromUtc(new Date())
                    .build()));
        }

        //Build Tax ID Idendifiers
        if(!Strings.isNullOrEmpty(companyCreationRequest.getGovernmentId())) {
            networkParticipant.setIdentifier(Collections.singletonList(Identifier.<NetworkParticipantIdentifierType>builder()
                    .type(NetworkParticipantIdentifierType.governmentTaxId)
                    .value(companyCreationRequest.getGovernmentId())
                    .effectiveFromUtc(new Date())
                    .build()));
        }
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
        if (geographyService.isValidGeolocationId(address.getGeoLocationId())) {
            return networkParticipantDao.updateCompanyAddress(address, networkParticipantId);
        } else {
            throw new IllegalArgumentException("Invalid geolocation ID");
        }
    }

    public NetworkParticipant getNetworkParticipantById(Integer networkParticipantId) {
        if (networkParticipantId==null){
            return null;
        }
        return networkParticipantDao.getNetworkParticipantById(networkParticipantId);
    }

    public NetworkParticipant getActiveNetworkParticipantByIdOrThrow(Integer networkParticipantId, String errorMsg) {
        NetworkParticipant networkParticipant = networkParticipantDao.getNetworkParticipantById(networkParticipantId);
        if(networkParticipant == null || !"active".equalsIgnoreCase(networkParticipant.getStatus())) {
            throw new IllegalArgumentException(errorMsg);
        }
        return networkParticipant;
    }

    public NetworkParticipant getNetworkParticipantByInttraCompanyId(String inttraCompanyId) {
        return networkParticipantDao.getNetworkParticipantByInttraCompanyId(inttraCompanyId);
    }

    public void prepNetworkParticipant(NetworkParticipant networkParticipant) {
        if(networkParticipant != null) {
            // prep Network Participant Name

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
            String[] npNames = WordUtils.wrap(networkParticipant.getName(), MAX_LENGTH_NP_NAME, "|", true).split("\\|");
            if(npNames != null) {
                networkParticipant.setName1(npNames.length > 0 ? npNames[0] : null);
                networkParticipant.setName2(npNames.length > 1 ? npNames[1] : null);
            }
        }
    }

    public void upsertNetworkIdentifier(InttraPrincipal inttraPrincipal,  Identifier<NetworkParticipantIdentifierType> identifier, NetworkParticipant networkParticipant) {
        identifier.setParentId(networkParticipant.getId());
        identifier.setLastModifiedBy(inttraPrincipal.getName());
        identifier.setLastModifiedDateUtc(new Date());

        if(identifier.getEffectiveFromUtc() == null) {
            identifier.setEffectiveFromUtc(new Date());
        }
        validateNetworkIdentifiers(Collections.singletonList(identifier), networkParticipant);
        networkParticipantDao.upsertNetworkIdentifier(identifier);
    }
    public Optional<NetworkParticipant> getParentNetworkParticipant(int networkParticipantId){
        return networkParticipantDao.getParentNetworkParticipant(networkParticipantId);
    }

    public ParticipantHierarchy getParticipantHierarchy(int inttraCompanyId, int companyLevel){
        return networkParticipantDao.getParticipantHierarchy(inttraCompanyId, companyLevel);
    }
    public List<ParticipantHierarchy> getAllChildren(int parentNetworkParticipantId){
        return networkParticipantDao.getAllChildrenByNetworkParticipantId(parentNetworkParticipantId);
    }
    public List<ParticipantHierarchy> getAllParents(int inttraParentCompany){
        return networkParticipantDao.getAllParents(inttraParentCompany);
    }

    public int insertParent(int inttraParentCompany, int inttraCompany, int companyLevel){
        return networkParticipantDao.insertParent(inttraParentCompany, inttraCompany, companyLevel);
    }
    public void removeParent(int inttraCompany, int companyLevel){
        networkParticipantDao.removeParent(inttraCompany, companyLevel);
    }
    public void updateGlobalParent(int networkParticipantId, Integer globalNetworkParticipantId) {
        networkParticipantDao.updateGlobalParent(networkParticipantId, globalNetworkParticipantId);
    }

    public Identifier<NetworkParticipantIdentifierType> getIdentifier(int networkParticipantId, NetworkParticipantIdentifierType networkParticipantIdentifierType) {
        return networkParticipantDao.getIdentifier(networkParticipantId, networkParticipantIdentifierType.name());
    }

    private void validateNetworkIdentifiers(List<Identifier<NetworkParticipantIdentifierType>> identifiers, NetworkParticipant networkParticipant) {
        if(identifiers != null && !identifiers.isEmpty()) {
            identifiers.forEach(identifier -> {
                identifierMustHaveValue(identifier); // Identifiers cannot be null/empty
                switch (identifier.getType()) {
                    case governmentTaxId:
                        validateGovernmentIdTaxId(identifier, networkParticipant);
                        break;

                        // No additional validations required here.
                    case carrierId:
                    case inttraCompanyId:
                    case externalCompanyId:
                    case scacCode: {
                        validateSCACCode(identifier, networkParticipant);
                        break;
                    }
                    default:
                        break;

                }
            });
        }
    }

    private void identifierMustHaveValue(Identifier<NetworkParticipantIdentifierType> identifier) {
        if(identifier == null || Strings.isNullOrEmpty(identifier.getValue())) {
            throw new IllegalArgumentException(String.format("Identifier %s cannot be empty/null", identifier.getType().name()));
        }
    }

    private void validateGovernmentIdTaxId(Identifier<NetworkParticipantIdentifierType> identifier, NetworkParticipant networkParticipant) {
        if(identifier != null && NetworkParticipantIdentifierType.governmentTaxId.equals(identifier.getType())) {
            Optional<Country> primaryCountry = geographyService.getCountryByName(networkParticipant.getCustomerPrimaryCountry());
            String countryUNLocCode = primaryCountry.map(Country::getISOAlpha2Code).orElse("");
            switch (countryUNLocCode) {
                case INDIA_COUNTRY_CODE:
                    if(!identifier.getValue().matches(INDIA_GST_REGULAR_EXPRESSION)){
                        throw new IllegalArgumentException("Invalid GST Value.");
                    }
                    break;

                case BRAZIL_COUNTRY_CODE:
                    identifierMustHaveValue(identifier);
                    break;
                default:
                    break; // No Validation for all other countries.
            }

            if(identifier.getValue().length() > MAX_LENGTH_GOVERNMENT_TAX_ID) {
                throw new IllegalArgumentException(String.format("Government Tax Id cannot exceed %s characters", MAX_LENGTH_GOVERNMENT_TAX_ID));
            }

            if (checkIfIdentifierValueExists(identifier.getValue(), identifier.getType())) {
                throw new IllegalArgumentException("Null and Duplicate values are not allowed.");
            }
        }
    }

    private void validateSCACCode(Identifier<NetworkParticipantIdentifierType> identifier, NetworkParticipant networkParticipant) {
        if (identifier != null && NetworkParticipantIdentifierType.scacCode.equals(identifier.getType())) {
            // Check if company is active
            if(networkParticipant.getStatus() == null || !"active".equalsIgnoreCase(networkParticipant.getStatus())) {
                log.error("Attempted to add SCAC code '{}' for inactive companyId '{}'",
                        identifier.getValue(), networkParticipant.getInttraCompanyId());
                throw new IllegalArgumentException("SCAC code cannot be added for inactive companies.");
            }

            // Check if company has carrier functions
            if (!(networkParticipant.hasCarrierFunctions())) {
                log.error("Attempted to add SCAC code '{}' for non-carrier companyId '{}'",
                        identifier.getValue(), networkParticipant.getInttraCompanyId());
                throw new IllegalArgumentException("SCAC code is not allowed for non-carrier roles.");
            }

            // Trim leading/trailing spaces before validation
            String trimmedValue = identifier.getValue().trim();
            if (trimmedValue.contains(" ")) {
                log.error("SCAC code '{}' contains spaces for companyId '{}'",
                        trimmedValue, networkParticipant.getInttraCompanyId());
                throw new IllegalArgumentException("SCAC Code must not contain spaces.");
            }
            // Check SCAC code length
            if (trimmedValue.length() > MAX_LENGTH_SCAC_CODE) {
                log.error("SCAC code '{}' exceeds max length {} for companyId '{}'",
                        trimmedValue, MAX_LENGTH_SCAC_CODE, networkParticipant.getInttraCompanyId());
                throw new IllegalArgumentException("SCAC Code cannot exceed 35 characters.");
            }

            // Check if SCAC code is alphanumeric
            if (!trimmedValue.matches("^[a-zA-Z0-9]+$")) {
                log.error("SCAC code '{}' is not alphanumeric for companyId '{}'",
                        trimmedValue, networkParticipant.getInttraCompanyId());
                throw new IllegalArgumentException("SCAC Code must be alphanumeric.");
            }

            // Convert SCAC code to uppercase
            String upperCaseValue = trimmedValue.toUpperCase();
            identifier.setValue(upperCaseValue);

            // Check for duplicate or null SCAC code
            if (checkIfIdentifierValueExists(upperCaseValue, identifier.getType())) {
                log.error("Duplicate or null SCAC code '{}' for companyId '{}'",
                        upperCaseValue, networkParticipant.getInttraCompanyId());
                throw new IllegalArgumentException("Duplicate values are not allowed.");
            }
        }
    }

    public boolean checkIfIdentifierValueExists(String value, NetworkParticipantIdentifierType networkParticipantIdentifierType){
        return 0 < networkParticipantDao.getIdentifierCount(value, networkParticipantIdentifierType.name());
    }

    public Supplier<Optional<NetworkParticipant>> getLoggedInUserNetworkParticipantSupplier(InttraPrincipal inttraPrincipal) {
        if (inttraPrincipal.getNetworkParticipantId() != null && inttraPrincipal.getNetworkParticipantId() > 0) {
            return () -> Optional.ofNullable(networkParticipantDao.getNetworkParticipantById(inttraPrincipal.getNetworkParticipantId()));
        }
        return () -> Optional.ofNullable(networkParticipantDao.getNetworkParticipantByInttraCompanyId(inttraPrincipal.getCompanyId().toString()));
    }

    public boolean checkIfParentChildRelationshipExists(int parentNetworkParticipantId, int childNetworkParticipantId) {
        if(parentNetworkParticipantId == childNetworkParticipantId) {
            return true;
        }
        return CollectionSupport.collectionHas(networkParticipantDao.getChildrenNetworkParticipantIds(parentNetworkParticipantId), childNetworkParticipantId);
    }

    public Contact updateCompanyContact(InttraPrincipal inttraPrincipal,Contact contactToUpdate, int networkParticipantIdToUpdate) {
        contactToUpdate.setNetworkParticipantId(networkParticipantIdToUpdate);
        contactToUpdate.setLastModifiedBy(inttraPrincipal.getId());
        return networkParticipantDao.updateCompanyContact(contactToUpdate,networkParticipantIdToUpdate) ;
    }
}
