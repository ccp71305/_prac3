package com.inttra.mercury.connections.service;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.ObjectWriter;
import com.fasterxml.jackson.dataformat.csv.CsvMapper;
import com.fasterxml.jackson.dataformat.csv.CsvSchema;
import com.google.common.base.Strings;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.connections.model.carrierconnections.CarrierConnectionRequest;
import com.inttra.mercury.connections.model.carrierconnections.ConnectionRequestStatusType;
import com.inttra.mercury.connections.model.connectionrules.DataField;
import com.inttra.mercury.connections.model.connectionrules.DataFieldType;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.util.CollectionSupport;
import com.inttra.mercury.util.CommonConstants;
import com.inttra.mercury.validator.AccountValidator;

import jakarta.ws.rs.ForbiddenException;
import jakarta.ws.rs.NotFoundException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collectors;

import static com.inttra.mercury.connections.model.carrierconnections.ConnectionRequestStatusType.APPROVED;
import static com.inttra.mercury.connections.model.carrierconnections.ConnectionRequestStatusType.DECLINED;
import static com.inttra.mercury.connections.model.carrierconnections.ConnectionRequestStatusType.DE_MAPPED;
import static com.inttra.mercury.connections.model.carrierconnections.ConnectionRequestStatusType.PENDING_ADDITIONAL_INFO;
import static com.inttra.mercury.connections.model.carrierconnections.ConnectionRequestStatusType.PENDING_APPROVAL;
import static com.inttra.mercury.connections.model.carrierconnections.ConnectionRequestStatusType.PENDING_DECLINE;
import static com.inttra.mercury.connections.utils.LegacyRoleConstants.CARRIER_ACCOUNT_APPROVAL_VIEW;
import static com.inttra.mercury.connections.utils.LegacyRoleConstants.CARRIER_STAFF;
import static com.inttra.mercury.util.CommonConstants.CARRIER_ACCOUNT_APPROVAL_LEGACY_ROLE;
import static com.inttra.mercury.util.CommonConstants.CARRIER_SECURITY_ADMINISTRATOR_LEGACY_ROLE;
import static com.inttra.mercury.util.CommonConstants.CARRIER_SUPER_USER_LEGACY_ROLE;
import static com.inttra.mercury.util.CommonConstants.COMPANY_USER_ADMIN_ROLE;
import static com.inttra.mercury.util.CommonConstants.INTTRA_COMPANY_ID;
import static com.inttra.mercury.util.CommonConstants.NETWORK_ADMIN_ROLE;

public class Utils {

    public static final String INDIA_COUNTRY_CODE = "IN";
    public static final String BRAZIL_COUNTRY_CODE = "BR";
    public static final String INDIA_GST_REGULAR_EXPRESSION = "\\d{2}[A-Z]{5}\\d{4}[A-Z]{1}[A-Z\\d]{1}[Z]{1}[A-Z\\d]{1}";
    public static final String BASIC_REGEX_VALIDATION = "(.+)(\\@)(.+)(\\.)(.+)";

    /**
     * Basic email validation regex Eg: a@b.c
     */
    public static final String CONTACT_EMAIL_FORMAT_REG_EX = "^(.+)@(.+)(\\..+)$";

    // Basic Phone number regex (+) Numbers
    public static final String CONTACT_NUMBER_VALIDATION = "^(\\+){0,1}([0-9]){1,15}$";

    public final static List<ConnectionRequestStatusType> STATUSES_ALLOWED_FOR_APPROVAL = Arrays.asList(PENDING_APPROVAL, PENDING_ADDITIONAL_INFO, DE_MAPPED, DECLINED);
    public final static List<ConnectionRequestStatusType> STATUSES_ALLOWED_FOR_DECLINE = Arrays.asList(PENDING_APPROVAL, PENDING_ADDITIONAL_INFO);
    public final static List<ConnectionRequestStatusType> STATUSES_ALLOWED_FOR_PENDING_ADD_INFO = Arrays.asList(PENDING_APPROVAL, PENDING_ADDITIONAL_INFO);
    public final static List<ConnectionRequestStatusType> STATUSES_ALLOWED_FOR_DE_MAP = Arrays.asList(APPROVED, PENDING_DECLINE);

    public final static List<String> CARRIER_APPROVAL_ROLES = Arrays.asList(COMPANY_USER_ADMIN_ROLE, CARRIER_ACCOUNT_APPROVAL_LEGACY_ROLE,
            CARRIER_SECURITY_ADMINISTRATOR_LEGACY_ROLE, CARRIER_SUPER_USER_LEGACY_ROLE);

    public final static List<String> CARRIER_VIEW_ROLES = Arrays.asList(COMPANY_USER_ADMIN_ROLE,
            CARRIER_ACCOUNT_APPROVAL_LEGACY_ROLE,
            CARRIER_ACCOUNT_APPROVAL_VIEW,
            CARRIER_SECURITY_ADMINISTRATOR_LEGACY_ROLE,
            CARRIER_SUPER_USER_LEGACY_ROLE,
            CARRIER_STAFF);
    /**
     * Validate LoggedIn user for Legacy User(id)
     * This validation should be added to the operations where legacy DB/Code is invoked.
     * @param loggedInUser
     */
    public static void validateLoggedInUserForLegacyOperations(InttraPrincipal loggedInUser) {
        if (loggedInUser.getLegacyId() == null || loggedInUser.getLegacyId() <= 0) {
            throw new ForbiddenException("LoggedIn User does not have Legacy User (id), hence cannot perform this operation");
        }
    }

    public static boolean hasCarrierApprovalRoles(InttraPrincipal loggedInUser) {
        return CARRIER_APPROVAL_ROLES.stream()
                .anyMatch(allowedRole -> CollectionSupport.collectionHas(loggedInUser.getAllRoles(), allowedRole));
    }

    public static void validateLoggedInUser(InttraPrincipal loggedInUser, NetworkParticipant networkParticipant, List<String> additionalAllowedRoles) {
        Map<String, String> rolesCompanyIdMap = new HashMap<>();
        rolesCompanyIdMap.put(NETWORK_ADMIN_ROLE, INTTRA_COMPANY_ID);
        rolesCompanyIdMap.put(COMPANY_USER_ADMIN_ROLE, networkParticipant.getInttraCompanyId().toString());
        if(additionalAllowedRoles!=null) {
            for (String role : additionalAllowedRoles) {
                rolesCompanyIdMap.put(role, networkParticipant.getInttraCompanyId().toString());
            }
        }
        AccountValidator.validateUserAuthorization(loggedInUser, rolesCompanyIdMap);
    }

    public static NetworkParticipant validateAndGetNetworkParticipantAsCustomer(Supplier<Optional<NetworkParticipant>> networkParticipantSupplier) {
        NetworkParticipant networkParticipant = networkParticipantSupplier.get()
                .orElseThrow(() -> new NotFoundException("Participant not found for the id: "));
        validateNetworkParticipantAsCustomer(networkParticipant);
        return networkParticipant;
    }

    public static void validateNetworkParticipantAsCustomer(NetworkParticipant networkParticipant) {
        if(!networkParticipant.hasCustomerFunctions()) {
            throw new IllegalArgumentException("Invalid roles - NetworkParticipant has does not have Customer Roles : " + networkParticipant.getId());
        }
    }

    public static NetworkParticipant validateAndGetNetworkParticipantAsCarrier(Supplier<Optional<NetworkParticipant>> networkParticipantSupplier) {
        NetworkParticipant networkParticipant = networkParticipantSupplier.get()
                .orElseThrow(() -> new NotFoundException("Participant not found for the id: "));
        validateNetworkParticipantAsCarrier(networkParticipant);
        return networkParticipant;
    }

    public static void validateNetworkParticipantAsCarrier(NetworkParticipant networkParticipant) {
        if(!networkParticipant.hasCarrierFunctions()) {
            throw new IllegalArgumentException("Invalid roles - NetworkParticipant has no Carrier Roles : " + networkParticipant.getId());
        }
    }

    public static NetworkParticipant validateLoggedInUserAsAdmin(InttraPrincipal loggedInUser, Supplier<Optional<NetworkParticipant>> networkParticipantSupplier) {
        NetworkParticipant networkParticipant = networkParticipantSupplier.get().orElseThrow(() -> new NotFoundException("Participant not found"));
        validateLoggedInUserAsAdmin(loggedInUser, networkParticipant);
        return networkParticipant;
    }

    public static void validateLoggedInUserAsINTTRAAdmin(InttraPrincipal loggedInUser) {
        Map<String, String> rolesCompanyIdMap = new HashMap<>();
        rolesCompanyIdMap.put(NETWORK_ADMIN_ROLE, INTTRA_COMPANY_ID);
        AccountValidator.validateUserAuthorization(loggedInUser, rolesCompanyIdMap);
    }


    public static void validateLoggedInUserAsAdmin(InttraPrincipal loggedInUser, NetworkParticipant networkParticipant) {
        Map<String, String> rolesCompanyIdMap = new HashMap<>();
        rolesCompanyIdMap.put(NETWORK_ADMIN_ROLE, INTTRA_COMPANY_ID);
        rolesCompanyIdMap.put(COMPANY_USER_ADMIN_ROLE, networkParticipant.getInttraCompanyId().toString());
        AccountValidator.validateUserAuthorization(loggedInUser, rolesCompanyIdMap);
    }

    public static void validateLoggedInUserAsAdmin(InttraPrincipal loggedInUser,List<Integer> relatedInttraCompanyIdList) {
        Map<String, String> rolesCompanyIdMap = new HashMap<>();
        rolesCompanyIdMap.put(NETWORK_ADMIN_ROLE, INTTRA_COMPANY_ID);
        relatedInttraCompanyIdList.stream().filter(inttraCompanyId -> inttraCompanyId != null && inttraCompanyId > 0)
                .forEach(inttraCompanyId -> {
                    rolesCompanyIdMap.put(COMPANY_USER_ADMIN_ROLE, inttraCompanyId.toString());
                });
        AccountValidator.validateUserAuthorization(loggedInUser, rolesCompanyIdMap);
    }

    /**
     * Logged In User must either be an Inttra Admin
     * Or must have carrier approval roles.
     * @param loggedInUser
     * @param carrierNpSupplier
     */
    public static void validateUserHasCarrierViewRolesForCompany(InttraPrincipal loggedInUser, Supplier<Optional<NetworkParticipant>> carrierNpSupplier) {
        NetworkParticipant networkParticipant = carrierNpSupplier.get().orElseThrow(() -> new NotFoundException("Participant not found"));
        validateNetworkParticipantAsCarrier(networkParticipant);
        Map<String, String> rolesCompanyIdMap = new HashMap<>();
        rolesCompanyIdMap.put(NETWORK_ADMIN_ROLE, INTTRA_COMPANY_ID);
        CARRIER_VIEW_ROLES.forEach(role -> rolesCompanyIdMap.put(role,networkParticipant.getInttraCompanyId().toString()));
        AccountValidator.validateUserAuthorization(loggedInUser, rolesCompanyIdMap);
    }

    public static NetworkParticipant validateLoggedInUserAsInttraAdminOrCustomerAdmin(InttraPrincipal loggedInUser, Supplier<Optional<NetworkParticipant>> networkParticipantSupplier) {
        NetworkParticipant networkParticipant = networkParticipantSupplier.get().orElseThrow(() -> new NotFoundException("Participant not found"));
        validateLoggedInUserAsAdmin(loggedInUser, networkParticipant);
        return networkParticipant;
    }

    /**
     * Validation access. Allowed for
     * 1. INTTRA Admin
     * 2. User should belong to the Same company
     * 3. User should be part of the parent company
     */
    public static void validateLoggedInUserForAccess(InttraPrincipal loggedInUser, int networkParticipantId, Supplier<List<Integer>> childNetworkParticipantIdListSupplier) {
        if(loggedInUser.getCompanyId().equals(CommonConstants.INTTRA_COMPANY_ID_INTEGER)) {
            validateLoggedInUserAsINTTRAAdmin(loggedInUser);
        }
        else {
            // User should belong to same company
            if(loggedInUser.getNetworkParticipantId() == networkParticipantId) {
                return;
            }

            List<Integer> childCompanyNetworkParticipantIds = childNetworkParticipantIdListSupplier.get();
            if(childCompanyNetworkParticipantIds != null && childCompanyNetworkParticipantIds.contains(networkParticipantId)) {
                return;
            }
            throw new ForbiddenException("User is not authorized to perform this action");
        }
    }

    public static void addSharedAliasDataFieldToConnectionRequest(CarrierConnectionRequest carrierConnectionRequest, String sharedAlias) {
        if (!Strings.isNullOrEmpty(sharedAlias)) {
            DataField dataField = DataField.builder()
                    .fieldName(DataField.SHARED_ALIAS.getFieldName())
                    .displayName(DataField.SHARED_ALIAS.getDisplayName())
                    .fieldType(DataFieldType.Static)
                    .fieldValue(sharedAlias)
                    .build();
            addDataFieldToCarrierConnectionRequest(carrierConnectionRequest, dataField);
        }
    }

    public static void addCompanyAliasDataFieldToConnectionRequest(CarrierConnectionRequest carrierConnectionRequest, String companyAlias) {
        if (!Strings.isNullOrEmpty(companyAlias)) {
            DataField dataField = DataField.builder()
                    .fieldName(DataField.COMPANY_ALIAS.getFieldName())
                    .displayName(DataField.COMPANY_ALIAS.getDisplayName())
                    .fieldType(DataFieldType.Static)
                    .fieldValue(companyAlias)
                    .build();
            addDataFieldToCarrierConnectionRequest(carrierConnectionRequest, dataField);
        }
    }

    public static void addCarrierCommentsDataFieldToConnectionRequest(CarrierConnectionRequest carrierConnectionRequest, String carrierComments) {
        DataField dataField = DataField.builder()
                .fieldName(DataField.CARRIER_COMMENTS.getFieldName())
                .displayName(DataField.CARRIER_COMMENTS.getDisplayName())
                .fieldType(DataFieldType.Static)
                .fieldValue(Strings.nullToEmpty(carrierComments))
                .build();
        addDataFieldToCarrierConnectionRequest(carrierConnectionRequest, dataField);
    }

    private static void addDataFieldToCarrierConnectionRequest(CarrierConnectionRequest carrierConnectionRequest, DataField dataField) {
        if(carrierConnectionRequest != null && dataField != null) {
            Map<String, DataField> dataFieldMap = carrierConnectionRequest.getFields().stream().filter(Objects::nonNull)
                    .map(dField -> (DataField) dField.clone())
                    .collect(Collectors.toMap(DataField::getFieldName, Function.identity()));
            dataFieldMap.put(dataField.getFieldName(), dataField); // will replace the old ones
            carrierConnectionRequest.setFields(new ArrayList<>(dataFieldMap.values()));
        }
    }

    public static ObjectWriter getCsvObjectWriter(Class clazz, boolean withHeader, List<String> customColumns) {
        CsvMapper csvMapper = CsvMapper.csvBuilder()
                .configure(JsonGenerator.Feature.IGNORE_UNKNOWN, true)
                .build();
        CsvSchema schema = CsvSchema.builder()
                .addColumnsFrom(csvMapper.schemaFor(clazz))
                .addColumns(customColumns, CsvSchema.ColumnType.STRING)
                .build();
        return withHeader ? csvMapper.writerFor(clazz).with(schema.withHeader()) : csvMapper.writerFor(clazz).with(schema.withoutHeader());
    }
}
