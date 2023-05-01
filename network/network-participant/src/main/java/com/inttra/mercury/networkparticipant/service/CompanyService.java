package com.inttra.mercury.networkparticipant.service;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.compliance.model.Request.NPComplianceRequest;
import com.inttra.mercury.compliance.model.Response.NPComplianceResponse;
import com.inttra.mercury.compliance.services.ComplianceScreeningService;
import com.inttra.mercury.geography.model.Country;
import com.inttra.mercury.geography.services.GeographyService;
import com.inttra.mercury.model.Identifier;
import com.inttra.mercury.networkparticipant.model.Address;
import com.inttra.mercury.networkparticipant.model.NetworkFunction;
import com.inttra.mercury.networkparticipant.model.NetworkFunctionCodeType;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.model.NetworkParticipantIdentifierType;
import com.inttra.mercury.networkparticipant.model.company.CompanyCreationRequest;
import com.inttra.mercury.networkparticipant.service.provider.inttra.InttraCompanyService;
import com.inttra.mercury.networkparticipant.service.provider.mercury.MercuryCompanyService;
import com.inttra.mercury.rps.model.RpsStatus;
import com.inttra.mercury.util.CollectionSupport;
import lombok.extern.slf4j.Slf4j;
import org.mybatis.guice.transactional.Transactional;

import javax.inject.Inject;
import javax.ws.rs.ForbiddenException;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Response;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static com.inttra.mercury.connections.service.Utils.validateLoggedInUserAsAdmin;

@Slf4j
public class CompanyService {

    private static final String COMPANY_NAME_EXISTS_MSG = "Company name already exists.";
    private static final String COMPANY_IS_CARRIER_MSG = "Carrier company name can not update.";
    private static final String COMPANY_NOT_FOUND_MSG = "Company is not found for given id.";
    private static final String COMPANY_NAME_NOT_VALID_MSG = "Company's current & updated name is same. Please give another new name for Company.";
    private static final String COMPANY_NAME_LENGTH_NOT_VALID_MSG = "Updated company name length is more than 80 character. Please give another name for Company.";
    private static final String ADDRESS_NOT_PART_OF_COMPANY_MSG =  "Address is not matched with company address. Please check.";

    private final InttraCompanyService inttraCompanyService;
    private final MercuryCompanyService mercuryCompanyService;

    public static final String STATUS_ACTIVE = "Active";
    public static final String STATUS_INACTIVE = "Inactive";

    protected ComplianceScreeningService complianceScreeningService;

    protected GeographyService geographyService;

    @Inject
    public CompanyService(InttraCompanyService inttraCompanyService,
                          MercuryCompanyService mercuryCompanyService,
                          ComplianceScreeningService  complianceScreeningService,
                          GeographyService geographyService) {
        this.inttraCompanyService = inttraCompanyService;
        this.mercuryCompanyService = mercuryCompanyService;
        this.complianceScreeningService = complianceScreeningService;
        this.geographyService = geographyService;
    }

    public long getNextInttraCompanyId() {
        return inttraCompanyService.getNextInttraCompanyId();
    }

    @Transactional
    public void createCompany(InttraPrincipal loggedInUser, CompanyCreationRequest companyCreationRequest) {

        /**\
         * For Transactional purposes, Always start in the below order
         * 1. Create Network participant in Networks
         * 2. Create Company in Oracle
         *
         * if NP fails -> NP will be rolled back
         * If Oracle fails -> Oracle  + NP will be rolled back.
         */
        try {
            mercuryCompanyService.createNetworkParticipant(loggedInUser, companyCreationRequest);
            inttraCompanyService.createInttraCompany(loggedInUser, companyCreationRequest);
        }
        catch (Exception ex) {
            log.error("Error during company creation." , ex);
            throw ex;
        }
    }

    @Transactional
    public NetworkParticipant updateCompanyStatus(Integer networkParticipantId, InttraPrincipal inttraPrincipal, String status) {
        try {
            if (status == null || status.isEmpty()) {
                throw new WebApplicationException("Status is required.", Response.Status.BAD_REQUEST);
            }
            if (!(status.equalsIgnoreCase(STATUS_ACTIVE) || status.equalsIgnoreCase(STATUS_INACTIVE))) {
                throw new WebApplicationException(String.format("Invalid value for Status: %s", status), Response.Status.BAD_REQUEST);
            }
            NetworkParticipant networkParticipant = mercuryCompanyService.updateCompanyStatus(networkParticipantId, inttraPrincipal, status);
            inttraCompanyService.updateCompanyStatus(networkParticipant.getInttraCompanyId(), inttraPrincipal, status);
            return networkParticipant;
        } catch (Exception ex) {
            log.error("Error during company status update.", ex);
            throw ex;
        }
    }

    @Transactional
    public NetworkParticipant updateCompanyName(NetworkParticipant networkParticipant, InttraPrincipal inttraPrincipal, boolean ofacOverride) {
        if (networkParticipant != null && networkParticipant.getId() > 0) {
            validateCompanyName(networkParticipant);

            /**
             * Access Validation
             * Validate if the loggedIn User is either inttra admin or company admin
             * Check for parent child relation-ship between the logged-User Np and Networkparticipant that is updated
             */
            NetworkParticipant loggedInUserNp = validateLoggedInUserAsAdmin(inttraPrincipal, mercuryCompanyService.getLoggedInUserNetworkParticipantSupplier(inttraPrincipal));
            validateCompanyRelationship(loggedInUserNp, networkParticipant);

            //ION-889
            if(!ofacOverride) {
                performOfacCheck(networkParticipant, null, "company");
            }

            networkParticipant.setLastModifiedDateUtc(new Date());
            networkParticipant.setLastModifiedBy(inttraPrincipal.getId());

            NetworkParticipant updatedNetworkParticipant = mercuryCompanyService.updateCompanyName(networkParticipant);
            inttraCompanyService.updateCompanyName(networkParticipant, inttraPrincipal);
            return updatedNetworkParticipant;
        }
        throw new WebApplicationException(Response.Status.BAD_REQUEST);
    }

    @Transactional
    public Identifier<NetworkParticipantIdentifierType> createOrUpdateNetworkIdentifier(InttraPrincipal inttraPrincipal, int networkParticipantId, Identifier<NetworkParticipantIdentifierType> identifier) {
        NetworkParticipant networkParticipant = mercuryCompanyService.getNetworkParticipantById(networkParticipantId);
        if(networkParticipant == null) {
            throw new IllegalArgumentException("No NetworkParticipant found with id : " + networkParticipantId);
        }

        mercuryCompanyService.upsertNetworkIdentifier(inttraPrincipal, identifier, networkParticipant);

        /**
         * Only Update Government Tax Id to Oracle.
         * Remaining fields are only applicable to Networks as of March 2023.
         */
        if(NetworkParticipantIdentifierType.governmentTaxId.equals(identifier.getType())) {
            inttraCompanyService.updateGovernmentTaxId(inttraPrincipal, identifier.getValue(), networkParticipant.getInttraCompanyId());
        }

        return mercuryCompanyService.getIdentifier(networkParticipantId, identifier.getType());
    }

    public Address updateCompanyAddress(Address address, Integer networkParticipantId, InttraPrincipal inttraPrincipal, boolean ofacOverride) {

        if (address != null && networkParticipantId != null) {
            NetworkParticipant np = mercuryCompanyService.getNetworkParticipantById(networkParticipantId);
            validateCompanyAddress(address, np);

            /**
             * Access Validation
             * Validate if the loggedIn User is either inttra admin or company admin
             * Check for parent child relation-ship between the logged-User Np and Networkparticipant that is updated
             */
            NetworkParticipant loggedInUserNp = validateLoggedInUserAsAdmin(inttraPrincipal, mercuryCompanyService.getLoggedInUserNetworkParticipantSupplier(inttraPrincipal));
            validateCompanyRelationship(loggedInUserNp, np);


            //ION-889
            if(!ofacOverride) {
                performOfacCheck(np, address, "address");
            }

            address.setLastModifiedDateUtc(new Date());
            address.setLastModifiedBy(inttraPrincipal.getId());

            Address updatedAddress = mercuryCompanyService.updateCompanyAddress(address, networkParticipantId);

            inttraCompanyService.updateCompanyAddress(address, np.getInttraCompanyId());
            return updatedAddress;
        }
        throw new WebApplicationException(Response.Status.BAD_REQUEST);
    }


    private void performOfacCheck(NetworkParticipant networkParticipant,Address address,String updateType) {

            NPComplianceRequest npComplianceRequest =
                    buildNpComplianceRequest(networkParticipant, address, updateType);
            if (null != npComplianceRequest) {
                NPComplianceResponse npComplianceResponse =
                        complianceScreeningService.doCompliance(npComplianceRequest);

                if (npComplianceResponse.getRpsStatus().equals(RpsStatus.HOLD)) {
                    if(updateType.equalsIgnoreCase("company")) {
                        throw new WebApplicationException("Company Name OFAC Check Failed", Response.Status.PRECONDITION_FAILED);
                    }else if(updateType.equalsIgnoreCase("address")){
                        throw new WebApplicationException("Company Address OFAC Check Failed", Response.Status.PRECONDITION_FAILED);
                    }
                }
            }
    }


    private void validateCompanyName(NetworkParticipant networkParticipant) {
        NetworkParticipant np = mercuryCompanyService.getNetworkParticipantById(networkParticipant.getId());
        if (np == null) {
            throw new WebApplicationException(COMPANY_NOT_FOUND_MSG, Response.Status.BAD_REQUEST);
        } else if (isCarrierCompany(np)) {
            throw new WebApplicationException(COMPANY_IS_CARRIER_MSG, Response.Status.BAD_REQUEST);
        } else if (np.getName().equalsIgnoreCase(networkParticipant.getName())){
            throw new WebApplicationException(COMPANY_NAME_NOT_VALID_MSG, Response.Status.BAD_REQUEST);
        } else if (networkParticipant.getName().length() > 80) {
            throw new WebApplicationException(COMPANY_NAME_LENGTH_NOT_VALID_MSG, Response.Status.BAD_REQUEST);
        } else {
            boolean isExist = mercuryCompanyService.isNetworkParticipantExist(networkParticipant.getName());
            if (isExist) {
                throw new WebApplicationException(COMPANY_NAME_EXISTS_MSG, Response.Status.BAD_REQUEST);
            }
        }
    }

    private boolean isCarrierCompany(NetworkParticipant np) {
        List<NetworkFunctionCodeType> companyFunctionCodeTypes = (np.getNetworkFunction() != null) ?
                np.getNetworkFunction().stream().map(NetworkFunction::getFunctionCode).collect(Collectors.toList()) :
                Collections.emptyList();
        return Stream.of(NetworkFunctionCodeType.Carrier_VO, NetworkFunctionCodeType.Carrier_NVO)
                .anyMatch(allowedFunctionType -> CollectionSupport.collectionHas(companyFunctionCodeTypes,
                                                                                 allowedFunctionType));
    }

    private void validateCompanyAddress(Address address, NetworkParticipant np) {

        if (np == null) {
            throw new WebApplicationException(COMPANY_NOT_FOUND_MSG, Response.Status.BAD_REQUEST);
        } else if (!isAddressPartOfCompany(address, np)) {
            throw new WebApplicationException(ADDRESS_NOT_PART_OF_COMPANY_MSG, Response.Status.BAD_REQUEST);
        }
    }

    private boolean isAddressPartOfCompany(Address address, NetworkParticipant np) {
        if (np.getAddress().size() > 0){
            for (Address a: np.getAddress()) {
                if (a.getId() == address.getId()) {
                    return true;
                }
            }
        }
        return false;
    }

    private NPComplianceRequest buildNpComplianceRequest(NetworkParticipant networkParticipant,Address address,String updateType) {

        if(updateType.equalsIgnoreCase("company")) {
            return NPComplianceRequest.builder()
                    .inttraCompanyId(String.valueOf(networkParticipant.getInttraCompanyId()))
                    .companyName(networkParticipant.getName()).build();
        }else if (updateType.equalsIgnoreCase("address") && address!=null){
            Country paramCountry = new Country();
            paramCountry.setStandardName(address.getCountry());
            Country country = geographyService.getCountry(paramCountry);
            if(country != null) {
                String countryCode = country.getISOAlpha2Code();
                return NPComplianceRequest.builder()
                        .inttraCompanyId(String.valueOf(networkParticipant.getInttraCompanyId()))
                        .companyName(networkParticipant.getName())
                        .address(com.inttra.mercury.compliance.model.Request.Address.builder()
                                .addressLine1(address.getStreet1())
                                .addressLine2(address.getStreet2())
                                .addressLine3(address.getStreet3())
                                .cityName(address.getCity())
                                .countryCode(countryCode)
                                .postalCode(address.getPostalCode())
                                .build()).build();
            }
            else{
                throw new WebApplicationException("Invalid Country",Response.Status.BAD_REQUEST);
            }
        }else {
            return null;
        }
    }

    private void validateCompanyRelationship(NetworkParticipant parentNetworkParticipant, NetworkParticipant relatedNetworkParticipant) {
        if(parentNetworkParticipant.isINTTRA()) {
            return;
        }

        if(parentNetworkParticipant.getId() == relatedNetworkParticipant.getId()) {
            return;
        }

        if(mercuryCompanyService.checkIfParentChildRelationshipExists(parentNetworkParticipant.getId(), relatedNetworkParticipant.getId())) {
            return;
        }
        throw new ForbiddenException(String.format("User from %s is not allowed to perform the action on %s", parentNetworkParticipant.getInttraCompanyId(), relatedNetworkParticipant.getInttraCompanyId()));
    }
}
