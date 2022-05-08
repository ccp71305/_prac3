package com.inttra.mercury.connections.service;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.alias.model.ESAlias;
import com.inttra.mercury.alias.service.ParticipantAliasInttraService;
import com.inttra.mercury.connections.model.AuditTrail;
import com.inttra.mercury.connections.model.AuditTrailValues;
import com.inttra.mercury.connections.model.BulkConnectionRequest;
import com.inttra.mercury.connections.model.ConnectionRequest;
import com.inttra.mercury.connections.model.CustomerConnection;
import com.inttra.mercury.connections.persistence.ConnectionInttraRepository;
import com.inttra.mercury.networkparticipant.model.ModuleType;
import com.inttra.mercury.alias.service.SharedAliasInttraService;
import org.apache.commons.lang3.math.NumberUtils;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public class ConnectionInttraService {

    private final ConnectionInttraRepository connectionInttraRepository;
    private final SharedAliasInttraService sharedAliasInttraService;
    private final ParticipantAliasInttraService participantAliasInttraService;
    private static final int BUSINESS_PARTNER_ENTITY_TYPE = 49;
    private static final int SESSION_CONTEXT_TYPE_REG_2_CARRIER = 7;
    private static final String AUDIT_TRAIL_ACTION_UPDATE = "UPDATE";
    private static final String TABLE_ES_ALIAS = "ES_ALIAS";
    private static final String COL_ALIAS = "ALIAS";
    private static final String FIELD_ALIAS = "Company Alias";
    private static final String TABLE_SHARED_ALIAS = "SHARED_ALIAS";
    private static final String FIELD_SHARED_ALIAS = "Shared Alias";
    private static final String	DEFAULT = "Default";
    private static final String	NON_DEFAULT = "NonDefault";
    private static final String USER_ACTION_APPROVED = "approved";


    @Inject
    public ConnectionInttraService(
            ConnectionInttraRepository connectionInttraRepository,
            SharedAliasInttraService sharedAliasInttraService,
            ParticipantAliasInttraService participantAliasInttraService) {
        this.connectionInttraRepository = connectionInttraRepository;
        this.sharedAliasInttraService = sharedAliasInttraService;
        this.participantAliasInttraService = participantAliasInttraService;
    }


    public void approveBulkCustomerConnections(BulkConnectionRequest bulkConnectionRequest) {
        Boolean isDefaultSharedAlias = !Strings.isNullOrEmpty(bulkConnectionRequest.getNewAlias());
        String sharedAlias = isDefaultSharedAlias ? bulkConnectionRequest.getNewAlias(): bulkConnectionRequest.getExistingAlias();
        if(!Strings.isNullOrEmpty(sharedAlias)) {
            sharedAlias = Arrays.stream(sharedAlias.split(",")).filter(Objects::nonNull).map(str -> str.trim()).findFirst().orElse("");
        }
        BigDecimal userId = bulkConnectionRequest.getLoggedInUserId() != null ?
                BigDecimal.valueOf(bulkConnectionRequest.getLoggedInUserId()) : BigDecimal.valueOf(0);
        String loginUserName = bulkConnectionRequest.getLoggedInUserName();
        String ipAddress = getHostAddress();


        for (CustomerConnection connection : bulkConnectionRequest.getConnections()) {

            if (!Strings.isNullOrEmpty(sharedAlias)) {
                saveSharedAlias(sharedAlias, isDefaultSharedAlias, connection, userId, loginUserName, false);
            }

           updateCompanyAlias(connection, false, bulkConnectionRequest.getLoggedInUserName());

            // SharedAlias is default only for first one connection.
            if (isDefaultSharedAlias) {
                isDefaultSharedAlias = false;
            }

            approveConnection(new BigDecimal(connection.getCarrierInttraCompanyId()),
                                           new BigDecimal(connection.getCustomerInttraCompanyId()),
                                           userId, ipAddress, loginUserName, ""); // empty serviceId for bulk request
        }
    }

    public void approveCustomerConnectionRequest(ConnectionRequest connectionRequest) {

        // CompanyAlias
        CustomerConnection connection = CustomerConnection.builder()
                .carrierInttraCompanyId(connectionRequest.getCarrierId())
                .customerInttraCompanyId(connectionRequest.getPartnerCompanyId())
                .companyAlias(connectionRequest.getNewCompanyAlias())
                .build();
        updateCompanyAlias(connection, true, connectionRequest.getUserName());

        updateSharedAlias(connectionRequest);


    }

    private void updateSharedAlias(ConnectionRequest connectionRequest) {
        switch (connectionRequest.getDefaultSharedAlias()) {
            case DEFAULT:
                defaultSharedAliasOption(connectionRequest);
                break;

            case NON_DEFAULT:
                nonDefaultSharedOption(connectionRequest);
                break;

            default:
                break;
        }
    }


    private void removePartnerMapping(ConnectionRequest connectionRequest) {

    }


    private void nonDefaultSharedOption(ConnectionRequest connReq) {
        if(!NON_DEFAULT.equalsIgnoreCase(connReq.getSharedAliasOperation())) {
            throw new IllegalStateException("Invalid invocation -  Cannot accept values other than 'Non-Default' SharedOption");
        }
        BigDecimal userId = NumberUtils.isNumber(connReq.getUserId()) ? new BigDecimal(connReq.getUserId()) : BigDecimal.ZERO;
        if(Strings.isNullOrEmpty(connReq.getNonDefaultSharedAlias()) && !Strings.isNullOrEmpty(connReq.getExistingSharedAlias())) {
            //Empty NonDefaultSharedAlias Non-Empty ExistingSharedAlias
            saveSharedAlias(connReq.getExistingSharedAlias(),false, connReq.getCarrierId(),
                    connReq.getPartnerCompanyId(), userId, connReq.getUserName(), true);
        }
        else if(!Strings.isNullOrEmpty(connReq.getNonDefaultSharedAlias()) && Strings.isNullOrEmpty(connReq.getExistingSharedAlias())) {
            // Non-Empty non-defaultSharedAlias && empty existingSharedAlias
            deactivateSharedAlias(connReq.getCarrierId(), connReq.getPartnerCompanyId(), userId, connReq.getUserName(), true);
        }
        else if(!connReq.getNonDefaultSharedAlias().equalsIgnoreCase(connReq.getExistingSharedAlias())) {
            saveSharedAlias(connReq.getExistingSharedAlias(),false, connReq.getCarrierId(),
                    connReq.getPartnerCompanyId(), userId, connReq.getUserName(), true);
        }
    }

    private void defaultSharedAliasOption(ConnectionRequest connectionRequest) {
        if(!DEFAULT.equalsIgnoreCase(connectionRequest.getSharedAliasOperation())) {
            throw new IllegalStateException("Invalid invocation -  Cannot accept values other than 'Default' SharedOption");
        }
        BigDecimal userId = NumberUtils.isNumber(connectionRequest.getUserId()) ? new BigDecimal(connectionRequest.getUserId()) : BigDecimal.ZERO;

        if(Strings.isNullOrEmpty(connectionRequest.getDefaultSharedAlias()) && !Strings.isNullOrEmpty(connectionRequest.getNewSharedAlias())) {
            // Default Shared Alias is null and new Shared Alias has value.
            saveSharedAlias(connectionRequest.getNewSharedAlias(),true, connectionRequest.getCarrierId()
                    , connectionRequest.getPartnerCompanyId(), userId, connectionRequest.getUserName(),true);
        }
        else if(!Strings.isNullOrEmpty(connectionRequest.getDefaultSharedAlias())
                && Strings.isNullOrEmpty(connectionRequest.getNewSharedAlias())
                && companyHasSharedAlias(connectionRequest.getCarrierId(), connectionRequest.getDefaultSharedAlias())) {
            // Default shared alias is present, New Shared Alias is empty and Carrier does not have any shared mapping for default alias
            deactivateSharedAlias(connectionRequest.getCarrierId(), connectionRequest.getPartnerCompanyId(), userId, connectionRequest.getUserName(), true);
        }
        else if(!connectionRequest.getDefaultSharedAlias().equalsIgnoreCase(connectionRequest.getNewSharedAlias())) {
            saveSharedAlias(connectionRequest.getNewSharedAlias(),true, connectionRequest.getCarrierId()
                    , connectionRequest.getPartnerCompanyId(), userId, connectionRequest.getUserName(),true);
        }

    }


    private String getHostAddress() {
        try {
            return java.net.InetAddress.getLocalHost().getHostAddress();
        }
        catch (Exception ex) {
            return "0.0.0.0";
        }
    }

    private void approveConnection(BigDecimal carrierId, BigDecimal customerId, BigDecimal userId,
                                                String ipAddress, String loginUserName, String serviceId) {
        connectionInttraRepository.approveConnectionProcedureCall(carrierId, customerId, userId, ipAddress, loginUserName, serviceId);
    }

    private void saveSharedAlias(String sharedAlias, boolean isDefaultSharedAlias, String companyId, String aliasForCompanyId,
                                 BigDecimal userId, String loggedInUserName, boolean addAuditTrail) {
        if(Strings.isNullOrEmpty(sharedAlias)) {
            throw new IllegalArgumentException("Shared Alias value cannot be empty while saving");
        }
        sharedAliasInttraService.saveSharedAlias(sharedAlias,
                isDefaultSharedAlias,
                companyId,
                aliasForCompanyId, userId);
        if(addAuditTrail) {
            processAuditTrailForSharedAlias(companyId, aliasForCompanyId, loggedInUserName, sharedAlias);
        }
    }
    private void saveSharedAlias(String sharedAlias, boolean isDefaultSharedAlias, CustomerConnection connection,
                                 BigDecimal userId, String loggedInUserName, boolean addAuditTrail) {
        saveSharedAlias(sharedAlias, isDefaultSharedAlias, connection.getCarrierInttraCompanyId(),
                connection.getCustomerInttraCompanyId(), userId, loggedInUserName, addAuditTrail);
    }

    private void deactivateSharedAlias(String companyId, String aliasForCompanyId, BigDecimal loggedInUserId, String loggedInUserName, boolean addAuditTrail) {
        sharedAliasInttraService.deactivateSharedAlias(companyId, aliasForCompanyId, loggedInUserId);
        if(addAuditTrail) {
            processAuditTrailForSharedAlias(companyId, aliasForCompanyId, loggedInUserName, "");
        }
    }




    private void updateCompanyAlias(CustomerConnection connection, boolean addAuditTrail, String loggedInUserName) {
        String tempAliasValue = !Strings.isNullOrEmpty(connection.getCompanyAlias()) ?
                participantAliasInttraService.getESAliasPrefix() + connection.getCompanyAlias().trim() : "";
        List<ESAlias> existingESAliasListForCompanyPair = participantAliasInttraService.getESAliases(connection.getCarrierInttraCompanyId(), connection.getCustomerInttraCompanyId());
        ESAlias matchedAlias = null;
        if(!Strings.isNullOrEmpty(tempAliasValue)) {
            matchedAlias = existingESAliasListForCompanyPair.stream().filter(Objects::nonNull)
                    .filter(esAlias -> tempAliasValue.equalsIgnoreCase(esAlias.getAlias()))
                    .findFirst().orElse(null);

            if(matchedAlias == null) {
                ESAlias newESAlias = ESAlias.builder()
                        .companyId(connection.getCarrierInttraCompanyId())
                        .aliasFor(connection.getCustomerInttraCompanyId())
                        .alias(connection.getCompanyAlias())
                        .nameFlag("N") // default
                        .preferredFlag("Y") //default
                        .build();
                participantAliasInttraService.updateEDIFlagForAllESAlias(newESAlias);
                participantAliasInttraService.addESAlias(newESAlias);

                if(addAuditTrail) {
                    processAuditTrailForCompanyAlias(connection, loggedInUserName, tempAliasValue);
                }
            }
        }else {
            for (ESAlias existingESAlias : existingESAliasListForCompanyPair) {
                participantAliasInttraService.deactivateESAlias(existingESAlias);
                processAuditTrailForCompanyAlias(connection, loggedInUserName, "");
            }
        }
    }

    private void processAuditTrailForCompanyAlias(CustomerConnection conn, String loggedInUserName, String fieldValue) {
        processAuditTrail(conn.getCarrierInttraCompanyId(), conn.getCustomerInttraCompanyId(), loggedInUserName,
                TABLE_ES_ALIAS, COL_ALIAS, FIELD_ALIAS, fieldValue);
        processAuditTrail(conn.getCustomerInttraCompanyId(), conn.getCarrierInttraCompanyId(), loggedInUserName,
                TABLE_ES_ALIAS, COL_ALIAS, FIELD_ALIAS, fieldValue);
    }

    private void processAuditTrailForSharedAlias(String companyId, String partnerCompanyId, String loggedInUserName, String fieldValue) {
        processAuditTrail(companyId, partnerCompanyId, loggedInUserName,
                TABLE_SHARED_ALIAS, COL_ALIAS, FIELD_SHARED_ALIAS, fieldValue);
        processAuditTrail(partnerCompanyId, companyId, loggedInUserName,
                TABLE_SHARED_ALIAS, COL_ALIAS, FIELD_SHARED_ALIAS, fieldValue);
    }

    private void processAuditTrail(String companyIdStr, String partnerCompanyIdStr, String loggedInUserName, String tableName, String colName, String fieldName, String fieldValue) {
        BigDecimal companyId = new BigDecimal(companyIdStr);
        BigDecimal partnerCompanyId = new BigDecimal(partnerCompanyIdStr);
        BigDecimal businessPartnerId = connectionInttraRepository.getBusinessPartnerId(companyId, partnerCompanyId);
        if(businessPartnerId != null && businessPartnerId.compareTo(BigDecimal.ZERO) > 0) {

            BigDecimal auditTrailId = connectionInttraRepository.getAuditTrailNextSequenceNumber();
            // Add audit trail
            AuditTrail auditTrail = AuditTrail.builder()
                    .auditTrailId(auditTrailId)
                    .entityId(businessPartnerId)
                    .entityTypeId(BigDecimal.valueOf(BUSINESS_PARTNER_ENTITY_TYPE))
                    .loginName(loggedInUserName)
                    .sessionContextTypeId(BigDecimal.valueOf(SESSION_CONTEXT_TYPE_REG_2_CARRIER))
                    .hostName(getHostAddress())
                    .build();
            connectionInttraRepository.addAuditTrail(auditTrail);

            // Add audit trail values
            AuditTrailValues auditTrailValues = AuditTrailValues.builder()
                    .auditTrailId(auditTrailId)
                    .action(AUDIT_TRAIL_ACTION_UPDATE)
                    .tableName(tableName)
                    .tableColumnName(colName)
                    .fieldName(fieldName)
                    .fieldValue(fieldValue)
                    .build();
            connectionInttraRepository.addAuditTrailValues(auditTrailValues);

        }
    }

    public List<ModuleType> getModuleTypesForLegacyModules(CustomerConnection customerConnection) {
        List<String> moduleTypeStrList = connectionInttraRepository.getConnectionServices(customerConnection.getCustomerInttraCompanyId(),
                customerConnection.getCarrierInttraCompanyId());
        if(moduleTypeStrList != null && !moduleTypeStrList.isEmpty()) {
            return moduleTypeStrList.stream().filter(str -> !Strings.isNullOrEmpty(str)).
                    map(str -> ModuleType.fromLegacyCode(str)).
                    filter(moduleType -> !ModuleType.Network.equals(moduleType)).
                    collect(Collectors.toList());
        }
        else{
            throw new IllegalArgumentException(String.format("No module found for carrier company connections: CompanyId: %s, CarrierId: %s",
                    customerConnection.getCustomerInttraCompanyId(), customerConnection.getCarrierInttraCompanyId()));
        }
    }

    public boolean aliasMappingExists(CustomerConnection connection) {
        ESAlias esAlias = ESAlias.builder().companyId(connection.getCarrierInttraCompanyId())
                .aliasFor(connection.getCustomerInttraCompanyId())
                .aliasType("COMPANY")
                .alias(connection.getCompanyAlias())
                .build();
        return participantAliasInttraService.esAliasPresentInDB(esAlias);
    }

    public boolean companyHasSharedAlias(String companyId, String sharedAlias) {
        return sharedAliasInttraService.companyHasSharedAlias(companyId, sharedAlias);
    }
}
