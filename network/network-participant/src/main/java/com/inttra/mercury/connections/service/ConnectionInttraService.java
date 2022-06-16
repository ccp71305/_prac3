package com.inttra.mercury.connections.service;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.alias.model.ESAlias;
import com.inttra.mercury.alias.service.ParticipantAliasInttraService;
import com.inttra.mercury.alias.service.SharedAliasInttraService;
import com.inttra.mercury.connections.model.BulkConnectionRequest;
import com.inttra.mercury.connections.model.ConnectionRequest;
import com.inttra.mercury.connections.model.CustomerConnection;
import com.inttra.mercury.connections.persistence.ConnectionInttraRepository;
import com.inttra.mercury.connections.persistence.model.inttra.PartnerMapping;
import com.inttra.mercury.connections.persistence.model.inttra.Service;
import com.inttra.mercury.networkparticipant.model.ModuleType;
import com.inttra.mercury.util.JsonSupport;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.math.NumberUtils;
import org.mybatis.guice.transactional.Transactional;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Slf4j
public class ConnectionInttraService {

    private final ConnectionInttraRepository connectionInttraRepository;
    private final SharedAliasInttraService sharedAliasInttraService;
    private final ParticipantAliasInttraService participantAliasInttraService;
    private final AuditTrailService auditTrailService;


    public static final String	DEFAULT = "Default";
    public static final String	NON_DEFAULT = "NonDefault";
    public static final String USER_ACTION_APPROVED = "approved";
    public static final String USER_ACTION_PENDING_ADD_INFO = "pendingAddInfo";
    public static final String USER_ACTION_DECLINED = "declined";

    private static final int MAPPING_STATUS_REQ_ACCESS_DEMAPPED = 2;
    private static final int MAPPING_STATUS_REQ_ACCESS_MAPPED = 1;
    private static final int MAPPING_STATUS_REQ_ACCESS_PENDING_INTERNAL_VERIFICATION = 5;


    @Inject
    public ConnectionInttraService(
            ConnectionInttraRepository connectionInttraRepository,
            SharedAliasInttraService sharedAliasInttraService,
            ParticipantAliasInttraService participantAliasInttraService,
            AuditTrailService auditTrailService) {
        this.connectionInttraRepository = connectionInttraRepository;
        this.sharedAliasInttraService = sharedAliasInttraService;
        this.participantAliasInttraService = participantAliasInttraService;
        this.auditTrailService = auditTrailService;
    }


    @Transactional
    public void bulkApproveConnections(BulkConnectionRequest bulkConnectionRequest) {
        Boolean isDefaultSharedAlias = !Strings.isNullOrEmpty(bulkConnectionRequest.getNewAlias());
        String sharedAlias = isDefaultSharedAlias ? bulkConnectionRequest.getNewAlias(): bulkConnectionRequest.getExistingAlias();
        if(!Strings.isNullOrEmpty(sharedAlias)) {
            sharedAlias = Arrays.stream(sharedAlias.split(",")).filter(Objects::nonNull).map(str -> str.trim()).findFirst().orElse("");
        }
        BigDecimal userId = bulkConnectionRequest.getLoggedInUserId() != null ?
                BigDecimal.valueOf(bulkConnectionRequest.getLoggedInUserId()) : BigDecimal.valueOf(0);
        String loginUserName = bulkConnectionRequest.getLoggedInUserName();

        for (CustomerConnection connection : bulkConnectionRequest.getConnections()) {

            if (!Strings.isNullOrEmpty(sharedAlias)) {
                saveSharedAlias(sharedAlias, isDefaultSharedAlias, connection, userId, loginUserName, false);
            }

           updateCompanyAlias(connection, false, bulkConnectionRequest.getLoggedInUserName());

            // SharedAlias is default only for first one connection.
            if (isDefaultSharedAlias) {
                isDefaultSharedAlias = false;
            }

            PartnerMapping partnerMappingApproved = PartnerMapping.builder()
                    .companyId(connection.getCarrierInttraCompanyId())
                    .partnerCompanyId(connection.getCustomerInttraCompanyId())
                    .mappingStatus(MAPPING_STATUS_REQ_ACCESS_MAPPED)
                    .serviceIdStr("")
                    .userId(userId)
                    .hostName(getHostAddress())
                    .loginName(bulkConnectionRequest.getLoggedInUserName())
                    .rejectReason("")
                    .accountQualification(null)
                    .statusReasonId(bulkConnectionRequest.getDeclineReasonId())
                    .build();
            log.info(String.format("Approved Partner Mapping request: " + JsonSupport.toJson(partnerMappingApproved)));
            connectionInttraRepository.updatePartnerMapping(partnerMappingApproved);
        }
    }

    @Transactional
    public void bulkDeclineConnections(BulkConnectionRequest bulkConnectionRequest) {
        if(bulkConnectionRequest.getConnections() != null && !bulkConnectionRequest.getConnections().isEmpty()) {
            declinedPartnerMapping(bulkConnectionRequest);
        }
    }

    @Transactional
    public void manageCustomerConnectionRequest(ConnectionRequest connectionRequest) {

        prepConnectionRequest(connectionRequest);
        // CompanyAlias
        CustomerConnection connection = CustomerConnection.builder()
                .carrierInttraCompanyId(connectionRequest.getCarrierId())
                .customerInttraCompanyId(connectionRequest.getPartnerCompanyId())
                .companyAlias(connectionRequest.getNewCompanyAlias())
                .build();
        updateCompanyAlias(connection, true, connectionRequest.getUserLoginName());

        updateSharedAlias(connectionRequest);

        managePartnerMapping(connectionRequest);

    }

    private void managePartnerMapping(ConnectionRequest connectionRequest) {
        if(!USER_ACTION_APPROVED.equalsIgnoreCase(connectionRequest.getCurrentMappingStatus())) {
            switch (connectionRequest.getApprovalAction()) {
                case USER_ACTION_DECLINED:
                    rejectedPartnerMapping(connectionRequest);
                    break;

                case USER_ACTION_APPROVED:
                case USER_ACTION_PENDING_ADD_INFO:
                    approvedPartnerMapping(connectionRequest);
                    break;

                default:
                    throw new IllegalArgumentException("Invalid user action");

            }
        }
    }

    private void updateSharedAlias(ConnectionRequest connectionRequest) {
        switch (connectionRequest.getSharedAliasOperation()) {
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

    private void declinedPartnerMapping(BulkConnectionRequest bulkConnectionRequest) {
        BigDecimal userId = bulkConnectionRequest.getLoggedInUserId() != null ?
                BigDecimal.valueOf(bulkConnectionRequest.getLoggedInUserId()) : BigDecimal.valueOf(0);

        for (CustomerConnection custConn : bulkConnectionRequest.getConnections()) {
            PartnerMapping partnerMappingDecline = PartnerMapping.builder()
                    .companyId(custConn.getCarrierInttraCompanyId())
                    .partnerCompanyId(custConn.getCustomerInttraCompanyId())
                    .mappingStatus(MAPPING_STATUS_REQ_ACCESS_DEMAPPED)
                    .serviceIdStr("") // ServiceId Empty For BulkRequest
                    .userId(userId)
                    .hostName(getHostAddress())
                    .loginName(bulkConnectionRequest.getLoggedInUserName())
                    .rejectReason("")
                    .accountQualification(null)
                    .statusReasonId(bulkConnectionRequest.getDeclineReasonId())
                    .build();
            log.info(String.format("Decline Partner Mapping request: " + JsonSupport.toJson(partnerMappingDecline)));
            connectionInttraRepository.updatePartnerMapping(partnerMappingDecline);
        }
    }

    private void rejectedPartnerMapping(ConnectionRequest connectionRequest) {
        BigDecimal userId = NumberUtils.isNumber(connectionRequest.getUserId()) ? new BigDecimal(connectionRequest.getUserId()) : BigDecimal.ZERO;
        PartnerMapping partnerMappingUpd = PartnerMapping.builder()
                .companyId(connectionRequest.getCarrierId())
                .partnerCompanyId(connectionRequest.getPartnerCompanyId())
                .mappingStatus(MAPPING_STATUS_REQ_ACCESS_DEMAPPED)
                .serviceIdStr(prepBusinessServiceIdStr(connectionRequest))
                .userId(userId)
                .hostName(getHostAddress())
                .loginName(connectionRequest.getUserLoginName())
                .rejectReason(connectionRequest.getRejectReason())
                .accountQualification(null)
                .statusReasonId(NumberUtils.isNumber(connectionRequest.getReasonStatusDeclinedVal()) ? Integer.valueOf(connectionRequest.getReasonStatusDeclinedVal()) : 0)
                .businessPartnerId(connectionRequest.getBusinessPartnerId())
                .build();
        log.info(String.format("Remove Partner Mapping request: " + JsonSupport.toJson(partnerMappingUpd)));
        connectionInttraRepository.updatePartnerMapping(partnerMappingUpd);

        if(!Strings.isNullOrEmpty(connectionRequest.getRejectReason())) {
            auditTrailService.processAuditTrailForBusinessPartner(connectionRequest.getCarrierId(),
                    connectionRequest.getPartnerCompanyId(), connectionRequest.getUserLoginName(), connectionRequest.getRejectReason());
        }

        if(!Strings.isNullOrEmpty(connectionRequest.getReasonStatusDeclinedValStr())) {
            auditTrailService.processAuditTrailForBusinessPartnerDetail(connectionRequest.getCarrierId(),
                    connectionRequest.getPartnerCompanyId(), connectionRequest.getUserLoginName(), connectionRequest.getReasonStatusDeclinedValStr());
        }

        updateBusinessPartnerAudit(connectionRequest);
    }

    private void approvedPartnerMapping(ConnectionRequest connectionRequest) {
        BigDecimal userId = NumberUtils.isNumber(connectionRequest.getUserId()) ? new BigDecimal(connectionRequest.getUserId()) : BigDecimal.ZERO;
        int mappingStatus = connectionRequest.getApprovalAction().equalsIgnoreCase(USER_ACTION_PENDING_ADD_INFO) ?
                MAPPING_STATUS_REQ_ACCESS_PENDING_INTERNAL_VERIFICATION : MAPPING_STATUS_REQ_ACCESS_MAPPED;
        PartnerMapping partnerMappingUpd = PartnerMapping.builder()
                .companyId(connectionRequest.getCarrierId())
                .partnerCompanyId(connectionRequest.getPartnerCompanyId())
                .mappingStatus(mappingStatus)
                .serviceIdStr(prepBusinessServiceIdStr(connectionRequest))
                .userId(userId)
                .hostName(getHostAddress())
                .loginName(connectionRequest.getUserLoginName())
                .rejectReason(connectionRequest.getRejectReason())
                .accountQualification(null)
                .statusReasonId(NumberUtils.isNumber(connectionRequest.getReasonStatusInfoVal()) ? Integer.valueOf(connectionRequest.getReasonStatusInfoVal()) : 0)
                .businessPartnerId(connectionRequest.getBusinessPartnerId())
                .build();
        log.info(String.format("Approved Partner Mapping request: " + JsonSupport.toJson(partnerMappingUpd)));
        connectionInttraRepository.updatePartnerMapping(partnerMappingUpd);

        if(!Strings.isNullOrEmpty(connectionRequest.getRejectReason())) {
            auditTrailService.processAuditTrailForBusinessPartner(connectionRequest.getCarrierId(), connectionRequest.getPartnerCompanyId(), connectionRequest.getUserLoginName(), connectionRequest.getRejectReason());
        }

        if(!Strings.isNullOrEmpty(connectionRequest.getReasonStatusInfoValStr())) {
            auditTrailService.processAuditTrailForBusinessPartnerDetail(connectionRequest.getCarrierId(), connectionRequest.getPartnerCompanyId(), connectionRequest.getUserLoginName(), connectionRequest.getReasonStatusInfoValStr());
        }

        updateBusinessPartnerAudit(connectionRequest);
    }



    private void updateBusinessPartnerAudit(ConnectionRequest connectionRequest) {
        BigDecimal userId = NumberUtils.isNumber(connectionRequest.getUserId()) ? new BigDecimal(connectionRequest.getUserId()) : BigDecimal.ZERO;
        auditTrailService.updateBusinessPartnerAudit(connectionRequest.getCarrierId(), connectionRequest.getPartnerCompanyId(), userId);
    }

    private String prepBusinessServiceIdStr(ConnectionRequest connectionRequest) {
        if(!Strings.isNullOrEmpty(connectionRequest.getBusServiceCheckBox())) {
            return Arrays.stream(connectionRequest.getBusServiceCheckBox().split(","))
                    .filter(Objects::nonNull)
                    .filter(str -> !Strings.isNullOrEmpty(str))
                    .map(serviceId -> serviceId.trim())
                    .collect(Collectors.joining(","));
        }
        return "";
    }


    private void nonDefaultSharedOption(ConnectionRequest connReq) {
        if(!NON_DEFAULT.equalsIgnoreCase(connReq.getSharedAliasOperation())) {
            throw new IllegalStateException("Invalid invocation -  Cannot accept values other than 'Non-Default' SharedOption");
        }
        BigDecimal userId = NumberUtils.isNumber(connReq.getUserId()) ? new BigDecimal(connReq.getUserId()) : BigDecimal.ZERO;
        if(Strings.isNullOrEmpty(connReq.getNonDefaultSharedAlias()) && !Strings.isNullOrEmpty(connReq.getExistingSharedAlias())) {
            //Empty NonDefaultSharedAlias Non-Empty ExistingSharedAlias
            saveSharedAlias(connReq.getExistingSharedAlias(),false, connReq.getCarrierId(),
                    connReq.getPartnerCompanyId(), userId, connReq.getUserLoginName(), true);
        }
        else if(!Strings.isNullOrEmpty(connReq.getNonDefaultSharedAlias()) && Strings.isNullOrEmpty(connReq.getExistingSharedAlias())) {
            // Non-Empty non-defaultSharedAlias && empty existingSharedAlias
            deactivateSharedAlias(connReq.getCarrierId(), connReq.getPartnerCompanyId(), userId, connReq.getUserLoginName(), true);
        }
        else if(!connReq.getNonDefaultSharedAlias().equalsIgnoreCase(connReq.getExistingSharedAlias())) {
            saveSharedAlias(connReq.getExistingSharedAlias(),false, connReq.getCarrierId(),
                    connReq.getPartnerCompanyId(), userId, connReq.getUserLoginName(), true);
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
                    , connectionRequest.getPartnerCompanyId(), userId, connectionRequest.getUserLoginName(),true);
        }
        else if(!Strings.isNullOrEmpty(connectionRequest.getDefaultSharedAlias())
                && Strings.isNullOrEmpty(connectionRequest.getNewSharedAlias())
                && !companyHasSharedAlias(connectionRequest.getCarrierId(), connectionRequest.getDefaultSharedAlias())) {
            // Default shared alias is present, New Shared Alias is empty and Carrier does not have any shared mapping for default alias
            deactivateSharedAlias(connectionRequest.getCarrierId(), connectionRequest.getPartnerCompanyId(), userId, connectionRequest.getUserLoginName(), true);
        }
        else if(!connectionRequest.getDefaultSharedAlias().equalsIgnoreCase(connectionRequest.getNewSharedAlias())) {
            saveSharedAlias(connectionRequest.getNewSharedAlias(),true, connectionRequest.getCarrierId()
                    , connectionRequest.getPartnerCompanyId(), userId, connectionRequest.getUserLoginName(),true);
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
            auditTrailService.processAuditTrailForSharedAlias(companyId, aliasForCompanyId, loggedInUserName, sharedAlias);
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
            auditTrailService.processAuditTrailForSharedAlias(companyId, aliasForCompanyId, loggedInUserName, "");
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
                    auditTrailService.processAuditTrailForCompanyAlias(connection.getCarrierInttraCompanyId(), connection.getCustomerInttraCompanyId(), loggedInUserName, tempAliasValue);
                }
            }
        }else {
            for (ESAlias existingESAlias : existingESAliasListForCompanyPair) {
                participantAliasInttraService.deactivateESAlias(existingESAlias);
                auditTrailService.processAuditTrailForCompanyAlias(connection.getCarrierInttraCompanyId(), connection.getCustomerInttraCompanyId(), loggedInUserName, "");
            }
        }
    }

    public List<ModuleType> getModuleTypesForLegacyModules(CustomerConnection customerConnection) {
        List<Service> serviceList = connectionInttraRepository.getConnectionServices(customerConnection.getCustomerInttraCompanyId(),
                customerConnection.getCarrierInttraCompanyId());
        return getModulesFromServices(serviceList);
    }

    public List<ModuleType> getModuleTypesForLegacyServices(ConnectionRequest connectionRequest) {
        List<Integer> serviceIdList = Arrays.stream(connectionRequest.getBusServiceCheckBox().split(","))
                .filter(Objects::nonNull)
                .filter(str -> !Strings.isNullOrEmpty(str))
                .map(serviceId -> Integer.valueOf(serviceId.trim()))
                .collect(Collectors.toList());
        if(serviceIdList == null || serviceIdList.isEmpty()) {
            throw new IllegalArgumentException("Invalid ServiceId Numbers");
        }

        List<Service> serviceList = connectionInttraRepository.getConnectionServices(serviceIdList);
        return getModulesFromServices(serviceList);
    }

    private List<ModuleType> getModulesFromServices(List<Service> serviceList) {
        if(serviceList != null && !serviceList.isEmpty()) {
            return serviceList.stream().filter(service -> !Strings.isNullOrEmpty(service.getServiceCode())).
                    map(service -> ModuleType.fromLegacyCode(service.getServiceCode())).
                    filter(moduleType -> !ModuleType.Network.equals(moduleType)).
                    collect(Collectors.toList());
        }
        else{
            throw new IllegalArgumentException("Atleast one module is required");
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

    public void prepConnectionRequest(ConnectionRequest connectionRequest) {
        if(connectionRequest != null) {
            connectionRequest.setCarrierId(prepField(connectionRequest.getCarrierId()));
            connectionRequest.setUserId(prepField(connectionRequest.getUserId()));
            connectionRequest.setUserLoginName(prepField(connectionRequest.getUserLoginName()));
            connectionRequest.setPartnerCompanyId(prepField(connectionRequest.getPartnerCompanyId()));
            connectionRequest.setExistingSharedAlias(prepField(connectionRequest.getExistingSharedAlias()));
            connectionRequest.setNewSharedAlias(prepField(connectionRequest.getNewSharedAlias()));
            connectionRequest.setNewCompanyAlias(prepField(connectionRequest.getNewCompanyAlias()));
            connectionRequest.setCurrentCompanyAlias(prepField(connectionRequest.getCurrentCompanyAlias()));

            connectionRequest.setDefaultSharedAlias(prepField(connectionRequest.getDefaultSharedAlias()));
            connectionRequest.setNonDefaultSharedAlias(prepField(connectionRequest.getNonDefaultSharedAlias()));
            connectionRequest.setCurrentMappingStatus(prepField(connectionRequest.getCurrentMappingStatus()));
            connectionRequest.setSharedAliasOperation(prepField(connectionRequest.getSharedAliasOperation()));
            connectionRequest.setApprovalAction(prepField(connectionRequest.getApprovalAction()));
            connectionRequest.setBusinessPartnerId(prepField(connectionRequest.getBusinessPartnerId()));
            connectionRequest.setRejectReason(prepField(connectionRequest.getRejectReason()));

            connectionRequest.setReasonStatusInfoVal(prepField(connectionRequest.getReasonStatusInfoVal()));
            connectionRequest.setReasonStatusInfoValStr(prepField(connectionRequest.getReasonStatusInfoValStr()));
            connectionRequest.setBusServiceCheckBox(prepField(connectionRequest.getBusServiceCheckBox()));
            connectionRequest.setReasonStatusDeclinedVal(prepField(connectionRequest.getReasonStatusDeclinedVal()));
            connectionRequest.setReasonStatusDeclinedValStr(prepField(connectionRequest.getReasonStatusDeclinedValStr()));
        }
    }

    private String prepField(String strValue) {
        return Strings.nullToEmpty(strValue).trim();
    }
}
