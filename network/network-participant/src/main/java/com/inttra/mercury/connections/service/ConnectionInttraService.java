package com.inttra.mercury.connections.service;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.alias.model.ESAlias;
import com.inttra.mercury.alias.service.ParticipantAliasInttraService;
import com.inttra.mercury.alias.service.SharedAliasInttraService;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.connections.model.BulkConnectionRequest;
import com.inttra.mercury.connections.model.ConnectionRequest;
import com.inttra.mercury.connections.model.CustomerConnection;
import com.inttra.mercury.connections.model.carrierconnections.BulkApprovalRequest;
import com.inttra.mercury.connections.model.carrierconnections.CarrierConnectionDetail;
import com.inttra.mercury.connections.model.carrierconnections.CarrierConnectionRequest;
import com.inttra.mercury.connections.model.carrierconnections.CompanyInfo;
import com.inttra.mercury.connections.model.connectionrules.DataField;
import com.inttra.mercury.connections.persistence.ConnectionInttraRepository;
import com.inttra.mercury.connections.persistence.model.inttra.BusinessPartner;
import com.inttra.mercury.connections.persistence.model.inttra.BusinessPartnerDetail;
import com.inttra.mercury.connections.persistence.model.inttra.BusinessPartnerService;
import com.inttra.mercury.connections.persistence.model.inttra.BusinessPartnerType;
import com.inttra.mercury.connections.persistence.model.inttra.MappingStatusType;
import com.inttra.mercury.connections.persistence.model.inttra.PartnerMapping;
import com.inttra.mercury.connections.persistence.model.inttra.PartnershipRequestAttributeType;
import com.inttra.mercury.connections.persistence.model.inttra.PartnershipRequestConnectionDetail;
import com.inttra.mercury.connections.persistence.model.inttra.Service;
import com.inttra.mercury.networkparticipant.model.ModuleType;
import com.inttra.mercury.util.JsonSupport;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.math.NumberUtils;
import org.mybatis.guice.transactional.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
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

    private static final List<PartnershipRequestAttributeType> CARRIER_CONNECTION_PARTICIPANT_ATTRIBUTES = Arrays.asList(PartnershipRequestAttributeType.BLNumber,
            PartnershipRequestAttributeType.BookingNumber,
            PartnershipRequestAttributeType.CustomerNumber,
            PartnershipRequestAttributeType.ContractNumber,
            PartnershipRequestAttributeType.AnnualTEUVolume);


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


    public void bulkApproveConnections(InttraPrincipal loggedInUser,  BulkApprovalRequest bulkApprovalRequest) {
        bulkApproveConnections(mapBulkConnectionRequestForApproval(loggedInUser, bulkApprovalRequest));
    }

    /**
     * Request validation For Bulk Approval.
     * 1. Validate Connections For Duplicate Company Alias (Legacy does not support Duplicate Company Alias)
     * 2. Validate if Company Alias is already present.
     * @param bulkApprovalRequest
     */
    public void validateBulkApprovalConnections(BulkApprovalRequest bulkApprovalRequest) {
        // validate is CarrierConnectionRequest is loaded.
        boolean carrierConnectionRequestNotLoaded = bulkApprovalRequest.getConnectionDetails()
                .stream().filter(Objects::nonNull)
                .map(CarrierConnectionDetail::getCarrierConnectionRequest)
                .anyMatch(Objects::isNull);

        if (carrierConnectionRequestNotLoaded) {
           throw new IllegalArgumentException("Carrier Connection Request not set.");
        }

        validateConnectionsForDuplicateCompanyAlias(bulkApprovalRequest);
        validateIfCompanyAliasAlreadyExists(bulkApprovalRequest);
    }

    public void validateApproveConnection(CarrierConnectionDetail connectionDetail) {
        validateIfCompanyAliasAlreadyExists(connectionDetail);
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
    public void approveConnection(InttraPrincipal inttraPrincipal, CarrierConnectionDetail carrierConnectionDetail) {
        manageCustomerConnectionRequest(mapConnectionRequestForApproval(inttraPrincipal, carrierConnectionDetail));
    }

    @Transactional
    public void deMapConnection(InttraPrincipal inttraPrincipal, CarrierConnectionDetail carrierConnectionDetail) {
        managePartnerMapping(mapConnectionRequestForDemap(inttraPrincipal, carrierConnectionDetail));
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


    /**
     * Creates business partnership (2) between Customer & Carrier.
     * 1. Partnership 1 -> Customer as Company and Carrier as Partner.
     * 2. Partnership 2 -> Carrier as Company and Customer as Partner.
     * 3. Refresh all the participant connection details
     * 4. Update Govt taxId if present
     * @param inttraPrincipal
     * @param carrierConnectionRequest
     */
    @Transactional
    public void createOrUpdateBusinessPartnership(InttraPrincipal inttraPrincipal, CarrierConnectionRequest carrierConnectionRequest) {

        CompanyInfo customerCompanyInfo = Optional.ofNullable(carrierConnectionRequest.getCustomerInfo()).orElseThrow(() -> new IllegalStateException("Customer Info not set"));
        CompanyInfo carrierCompanyInfo = Optional.ofNullable(carrierConnectionRequest.getCarrierInfo()).orElseThrow(() -> new IllegalStateException("Carrier Info not set"));
        String customerComments = carrierConnectionRequest.getNamedDataFieldValue(DataField.CUSTOMER_COMMENTS.getFieldName());
        boolean sendCarrierResponseAsNotification = carrierConnectionRequest.isSendNotification();

        // Set Partnership with Customer as primary company and carrier as partner company
        upsertBusinessPartnership(inttraPrincipal, customerCompanyInfo.getInttraCompanyId(), carrierCompanyInfo.getInttraCompanyId(),
                carrierConnectionRequest.getModules(), customerComments, sendCarrierResponseAsNotification);


        // Set Partnership with Carrier as primary company and Customer as PartnerCompany
        upsertBusinessPartnership(inttraPrincipal, carrierCompanyInfo.getInttraCompanyId(), customerCompanyInfo.getInttraCompanyId(),
                carrierConnectionRequest.getModules(), customerComments, sendCarrierResponseAsNotification);

        // Refresh DataFields Connection Details
        refreshPartnershipRequestConnectionDetail(inttraPrincipal, carrierConnectionRequest);

        // Update Government Tax ID
        String governmentTaxId = carrierConnectionRequest.getNamedDataFieldValue(DataField.GOVT_TAX_ID.getFieldName());
        if (!Strings.isNullOrEmpty(governmentTaxId)) {
            connectionInttraRepository.updateCompanyGovernmentTaxId(carrierConnectionRequest.getCustomerINTTRACompanyId(), governmentTaxId);
        }
    }

    /**
     * Refresh all teh participant connection details.
     * @param inttraPrincipal
     * @param carrierConnectionRequest
     */
    private void refreshPartnershipRequestConnectionDetail(InttraPrincipal inttraPrincipal, CarrierConnectionRequest carrierConnectionRequest) {
        // Delete the existing details.
        connectionInttraRepository.deletePartnerRequestConnectionDetail(carrierConnectionRequest.getCustomerINTTRACompanyId(), carrierConnectionRequest.getCarrierINTTRACompanyId());

        // Add all the details
        CARRIER_CONNECTION_PARTICIPANT_ATTRIBUTES.stream().map(participantAttributeType -> PartnershipRequestConnectionDetail
                .builderFromConnRequest(inttraPrincipal, carrierConnectionRequest, participantAttributeType))
                .filter(partnershipRequestConnectionDetail -> !Strings.isNullOrEmpty(partnershipRequestConnectionDetail.getPartnerRequestAttributeValue()))
                .forEach(partnershipRequestConnectionDetail -> {
                    connectionInttraRepository.insertPartnerRequestConnectionDetail(partnershipRequestConnectionDetail);
                });
    }

    private void upsertBusinessPartnership(InttraPrincipal inttraPrincipal,
                                           Integer companyINTTRACompanyId,
                                           Integer partnerINTTRACompanyId,
                                           List<ModuleType> serviceModules,
                                           String customerComments,
                                           boolean sendCarrierResponseAsNotification) {
        log.info(String.format("Create Business partnership for Primary Company %s & Partner Company %s ", companyINTTRACompanyId, partnerINTTRACompanyId));
        BusinessPartner businessPartner = upsertBusinessPartner(inttraPrincipal, companyINTTRACompanyId, partnerINTTRACompanyId);
        upsertBusinessPartnerServices(inttraPrincipal, serviceModules, businessPartner);
        upsertBusinessPartnerDetail(inttraPrincipal, customerComments, sendCarrierResponseAsNotification, businessPartner.getBusinessPartnerId());
    }

    private BusinessPartnerDetail upsertBusinessPartnerDetail(InttraPrincipal inttraPrincipal, String customerComments, boolean sendCarrierResponseAsNotification, Long businessPartnerId) {
        BusinessPartnerDetail businessPartnerDetail = connectionInttraRepository.getBusinessPartnerDetail(businessPartnerId);
        if (businessPartnerDetail != null) {
            businessPartnerDetail.setModifiedById(inttraPrincipal.getLegacyId());
            businessPartnerDetail.setCustomerComments(customerComments);
            businessPartnerDetail.setNotifyCarrierResponse(sendCarrierResponseAsNotification ? 1 : 0);
            businessPartnerDetail.setActive(0); // Default to false
        } else {
           businessPartnerDetail = BusinessPartnerDetail.builder()
                   .businessPartnerId(businessPartnerId)
                   .notifyCarrierResponse(sendCarrierResponseAsNotification ? 1 : 0)
                   .customerComments(customerComments)
                   .createdById(inttraPrincipal.getLegacyId())
                   .modifiedById(inttraPrincipal.getLegacyId())
                   .active(0) // default to false.
                   .build();
        }
        connectionInttraRepository.upsertBusinessPartnerDetail(businessPartnerDetail);
        return businessPartnerDetail;
    }

    private List<BusinessPartnerService> upsertBusinessPartnerServices(InttraPrincipal inttraPrincipal, List<ModuleType> services, BusinessPartner businessPartner) {
        List<BusinessPartnerService> businessPartnerServiceList = new ArrayList<>();
        if(services != null && !services.isEmpty()) {
            for (ModuleType serviceModule : services.stream().filter(Objects::nonNull).collect(Collectors.toList())) {
                if (serviceModule.getLegacyServiceId() == null || serviceModule.getLegacyServiceId() <= 0) {
                    throw new IllegalArgumentException("Invalid Service for Carrier Connection (legacy) - " + serviceModule.getDisplayName());
                }

                BusinessPartnerService businessPartnerService = connectionInttraRepository.getBusinessPartnerService(businessPartner.getCompanyId(),
                                                                                                                     businessPartner.getPartnerCompanyId(),
                                                                                                                     serviceModule.getLegacyServiceId());
                if(businessPartnerService != null) {
                    businessPartnerService.setActive(1); // selected service
                    businessPartnerService.setModifiedById(inttraPrincipal.getLegacyId());
                }
                else {
                    businessPartnerService = BusinessPartnerService.builder()
                            .serviceSubscriptionId(connectionInttraRepository.getServiceSubscriptionOfCompanyByServiceId(businessPartner.getCompanyId(), serviceModule.getLegacyServiceId()))
                            .businessPartnerId(businessPartner.getBusinessPartnerId())
                            .serviceId(serviceModule.getLegacyServiceId())
                            .active(1)
                            .modifiedById(inttraPrincipal.getLegacyId())
                            .build();
                }
                connectionInttraRepository.upsertBusinessPartnerService(businessPartnerService);
                businessPartnerServiceList.add(businessPartnerService);
            }
        }
        return businessPartnerServiceList;
    }

    private BusinessPartner upsertBusinessPartner(InttraPrincipal inttraPrincipal,Integer companyINTTRACompanyId, Integer partnerINTTRACompanyId) {
        BusinessPartner businessPartner = connectionInttraRepository.getBusinessPartner(companyINTTRACompanyId, partnerINTTRACompanyId);
        if(businessPartner != null) {
            // update partnership
            businessPartner.setModifiedById(Long.valueOf(inttraPrincipal.getLegacyId()));
            businessPartner.setMappingStatusId(MappingStatusType.PendingApproval.getCode());
            businessPartner.setActive(0);// inactive by default
        }
        else {
            businessPartner = BusinessPartner.builder()
                    .companyId(companyINTTRACompanyId)
                    .partnerCompanyId(partnerINTTRACompanyId)
                    .active(0) // inactive by default. Activated only during approval
                    .createdById(Long.valueOf(inttraPrincipal.getLegacyId()))
                    .modifiedById(Long.valueOf(inttraPrincipal.getLegacyId()))
                    .mappingStatusId(MappingStatusType.PendingApproval.getCode())
                    .businessPartnerTypeId(BusinessPartnerType.Default.getCode())
                    .build();
        }

        // Upsert businessPartner
        connectionInttraRepository.upsertBusinessPartner(businessPartner);
        return businessPartner;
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
        // Decline(Demap) is allowed on Approved Connections
        else if (USER_ACTION_DECLINED.equalsIgnoreCase(connectionRequest.getApprovalAction())){
            rejectedPartnerMapping(connectionRequest);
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

    /**
     * Legacy Application does not support duplicate company level alias.
     * @param bulkApprovalRequest
     */
    private void validateConnectionsForDuplicateCompanyAlias(BulkApprovalRequest bulkApprovalRequest) {
        boolean foundDuplicateAliasRequestForSameCompany = bulkApprovalRequest.getConnectionDetails().stream()
                .filter(Objects::nonNull)
                .filter(carrierConnectionDetail -> !Strings.isNullOrEmpty(carrierConnectionDetail.getCompanyAlias()))
                .map(carrierConnectionDetail -> String.format("%s|%s", carrierConnectionDetail.getCompanyAlias(), carrierConnectionDetail.getCarrierConnectionRequest().getCarrierINTTRACompanyId()))
                .collect(Collectors.groupingBy(str -> str, Collectors.counting()))
                .entrySet()
                .stream().anyMatch(entry -> entry.getValue() > 1);

        if(foundDuplicateAliasRequestForSameCompany) {
            throw new IllegalArgumentException("Duplicate alias request is not allowed.");
        }
    }

    private void validateIfCompanyAliasAlreadyExists(BulkApprovalRequest bulkApprovalRequest) {
        CarrierConnectionDetail carrierConnectionDetailWithExistingAlias = bulkApprovalRequest.getConnectionDetails()
                .stream().filter(Objects::nonNull)
                .filter(carrierConnectionDetail -> !Strings.isNullOrEmpty(carrierConnectionDetail.getCompanyAlias()))
                .filter(carrierConnectionDetail -> {
                    return participantAliasInttraService.esAliasPresentInDB(ESAlias.builder().companyId(String.valueOf(carrierConnectionDetail.getCarrierConnectionRequest().getCarrierINTTRACompanyId()))
                            .aliasFor(String.valueOf(carrierConnectionDetail.getCarrierConnectionRequest().getCustomerINTTRACompanyId()))
                            .aliasType("COMPANY")
                            .alias(carrierConnectionDetail.getCompanyAlias())
                            .build());
                })
                .findFirst().orElse(null);

        if(carrierConnectionDetailWithExistingAlias != null) {
            throw new IllegalArgumentException(String.format("Company Alias %s already present for carrier:", carrierConnectionDetailWithExistingAlias.getCompanyAlias(), carrierConnectionDetailWithExistingAlias.getCarrierConnectionRequest().getCarrierINTTRACompanyId()));
        }
    }

    private void validateIfCompanyAliasAlreadyExists(CarrierConnectionDetail carrierConnectionDetail) {
        if (!Strings.isNullOrEmpty(carrierConnectionDetail.getCompanyAlias())) {
            boolean aliasAlreadyExists = participantAliasInttraService.esAliasPresentInDB(ESAlias.builder().companyId(String.valueOf(carrierConnectionDetail.getCarrierConnectionRequest().getCarrierINTTRACompanyId()))
                    .aliasFor(String.valueOf(carrierConnectionDetail.getCarrierConnectionRequest().getCustomerINTTRACompanyId()))
                    .aliasType("COMPANY")
                    .alias(carrierConnectionDetail.getCompanyAlias())
                    .build());

            if (aliasAlreadyExists) {
                throw new IllegalArgumentException(String.format("Company Alias %s already present for carrier:", carrierConnectionDetail.getCompanyAlias(), carrierConnectionDetail.getCarrierConnectionRequest().getCarrierINTTRACompanyId()));
            }
        }
    }

    private BulkConnectionRequest mapBulkConnectionRequestForApproval(InttraPrincipal loggedInUser, BulkApprovalRequest bulkApprovalRequest) {
        BulkConnectionRequest bulkConnectionRequest = BulkConnectionRequest.builder()
                .existingAlias(bulkApprovalRequest.getExistingSharedAlias())
                .newAlias(bulkApprovalRequest.getNewSharedAlias())
                .loggedInUserId(Long.valueOf(loggedInUser.getLegacyId()))
                .loggedInUserName(loggedInUser.getName())
                .build();

        if (bulkApprovalRequest.getConnectionDetails() != null) {
            List<CustomerConnection> customerConnections = bulkApprovalRequest.getConnectionDetails().stream()
                    .filter(Objects::nonNull)
                    .map(connectionDetail -> {
                        CarrierConnectionRequest carrierConnectionRequest = connectionDetail.getCarrierConnectionRequest();
                        if (carrierConnectionRequest == null) {
                            throw new IllegalStateException("Missing carrier connection request details");
                        }
                        return CustomerConnection.builder()
                                .customerInttraCompanyId(String.valueOf(carrierConnectionRequest.getCustomerINTTRACompanyId()))
                                .carrierInttraCompanyId(String.valueOf(carrierConnectionRequest.getCarrierINTTRACompanyId()))
                                .companyAlias(connectionDetail.getCompanyAlias())
                                .build();
                    }).collect(Collectors.toList());
            bulkConnectionRequest.setConnections(customerConnections);
        }
        return bulkConnectionRequest;
    }

    private ConnectionRequest mapConnectionRequestForApproval(InttraPrincipal loggedInUser, CarrierConnectionDetail carrierConnectionDetail) {
        CarrierConnectionRequest carrierConnectionRequest =  carrierConnectionDetail.getCarrierConnectionRequest();
        if (carrierConnectionRequest == null) {
            throw new IllegalStateException("Missing carrier connection request details");
        }
        BusinessPartner businessPartner = connectionInttraRepository.getBusinessPartner(carrierConnectionRequest.getCarrierINTTRACompanyId(),
                carrierConnectionRequest.getCustomerINTTRACompanyId());
        String serviceIdStr = carrierConnectionDetail.getServiceModules().stream()
                .map(ModuleType::getLegacyServiceId)
                .filter(Objects::nonNull)
                .map(x -> x.toString())
                .collect(Collectors.joining(","));

        return ConnectionRequest.builder()
                .carrierId(carrierConnectionRequest.getCarrierINTTRACompanyId().toString())
                .userId(loggedInUser.getLegacyId().toString())
                .userLoginName(loggedInUser.getName())
                .partnerCompanyId(carrierConnectionRequest.getCustomerINTTRACompanyId().toString())
                .existingSharedAlias(carrierConnectionDetail.getExistingSharedAlias())
                .newSharedAlias(carrierConnectionDetail.getNewSharedAlias())
                .newCompanyAlias(carrierConnectionDetail.getCompanyAlias())
                .currentMappingStatus(carrierConnectionRequest.getStatus().getType().name())
                .sharedAliasOperation(DEFAULT)
                .approvalAction(USER_ACTION_APPROVED)
                .businessPartnerId(businessPartner != null ? businessPartner.getBusinessPartnerId().toString(): "")
                .busServiceCheckBox(serviceIdStr)
                .build();
    }

    private ConnectionRequest mapConnectionRequestForDemap(InttraPrincipal loggedInUser, CarrierConnectionDetail carrierConnectionDetail) {
        CarrierConnectionRequest carrierConnectionRequest =  carrierConnectionDetail.getCarrierConnectionRequest();
        if (carrierConnectionRequest == null) {
            throw new IllegalStateException("Missing carrier connection request details");
        }
        BusinessPartner businessPartner = connectionInttraRepository.getBusinessPartner(carrierConnectionRequest.getCarrierINTTRACompanyId(),
                carrierConnectionRequest.getCustomerINTTRACompanyId());
        String serviceIdStr = carrierConnectionDetail.getServiceModules().stream()
                .map(ModuleType::getLegacyServiceId)
                .filter(Objects::nonNull)
                .map(x -> x.toString())
                .collect(Collectors.joining(","));

        return ConnectionRequest.builder()
                .carrierId(carrierConnectionRequest.getCarrierINTTRACompanyId().toString())
                .userId(loggedInUser.getLegacyId().toString())
                .userLoginName(loggedInUser.getName())
                .partnerCompanyId(carrierConnectionRequest.getCustomerINTTRACompanyId().toString())
                .currentMappingStatus(carrierConnectionRequest.getStatus().getType().name())
                .approvalAction(USER_ACTION_DECLINED)
                .businessPartnerId(businessPartner != null ? businessPartner.getBusinessPartnerId().toString(): "")
                .busServiceCheckBox(serviceIdStr)
                .reasonStatusDeclinedVal(carrierConnectionDetail.getStatusReasonIds().stream().findFirst().orElse(0).toString())
                .build();
    }
}
