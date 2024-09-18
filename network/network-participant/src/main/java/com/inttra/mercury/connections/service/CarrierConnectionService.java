package com.inttra.mercury.connections.service;

import com.google.common.base.Strings;
import com.google.common.base.Supplier;
import com.google.inject.Inject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.connections.model.LOAFile;
import com.inttra.mercury.connections.model.PaymentRegistrationRequest;
import com.inttra.mercury.connections.model.carrierconnections.CarrierConnectionRequest;
import com.inttra.mercury.connections.model.carrierconnections.CarrierConnectionRequests;
import com.inttra.mercury.connections.model.carrierconnections.ConnectionRequestStatus;
import com.inttra.mercury.connections.model.carrierconnections.ConnectionRequestStatusType;
import com.inttra.mercury.connections.model.carrierconnections.ServiceModule;
import com.inttra.mercury.connections.model.carrierconnections.StatusReason;
import com.inttra.mercury.connections.model.connectionrules.ConnectionRule;
import com.inttra.mercury.connections.model.connectionrules.DataField;
import com.inttra.mercury.connections.model.connectionrules.DataFieldRequiredType;
import com.inttra.mercury.connections.model.connectionrules.ParticipantConnectionRulesStatus;
import com.inttra.mercury.connections.model.connectionrules.ParticipantLOA;
import com.inttra.mercury.connections.paymentproviders.PaymentProvider;
import com.inttra.mercury.connections.paymentproviders.PaymentProviderFactoryService;
import com.inttra.mercury.connections.persistence.CarrierConnectionDao;
import com.inttra.mercury.connections.persistence.ConnectionInttraRepository;
import com.inttra.mercury.connections.persistence.model.mercury.ConnectionsAuditTrail;
import com.inttra.mercury.connections.persistence.model.mercury.Feature;
import com.inttra.mercury.connections.persistence.model.mercury.Field;
import com.inttra.mercury.geography.model.Country;
import com.inttra.mercury.geography.services.GeographyService;
import com.inttra.mercury.model.ParticipantIdentifier;
import com.inttra.mercury.model.ParticipantIdentifierType;
import com.inttra.mercury.networkparticipant.model.Address;
import com.inttra.mercury.networkparticipant.model.ModuleType;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.service.NetworkParticipantService;
import com.inttra.mercury.util.CollectionSupport;
import com.inttra.mercury.util.CommonConstants;
import com.inttra.mercury.util.JsonSupport;
import com.inttra.mercury.validator.BeanValidator;
import lombok.extern.slf4j.Slf4j;
import org.mybatis.guice.transactional.Transactional;

import jakarta.ws.rs.ForbiddenException;
import jakarta.ws.rs.NotFoundException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

import static com.inttra.mercury.connections.service.Utils.validateAndGetNetworkParticipantAsCarrier;
import static com.inttra.mercury.connections.service.Utils.validateAndGetNetworkParticipantAsCustomer;
import static com.inttra.mercury.connections.service.Utils.validateLoggedInUserAsAdmin;
import static com.inttra.mercury.connections.service.Utils.validateLoggedInUserAsInttraAdminOrCustomerAdmin;
import static com.inttra.mercury.connections.service.Utils.validateUserHasCarrierApprovalRolesForCompany;

@Slf4j
public class CarrierConnectionService implements CarrierConnectionReadService{

    private NetworkParticipantService networkParticipantService;
    private ConnectionRulesReadService connRulesService;
    private ConnectionInttraRepository connInttraDao;
    private CarrierConnectionDao carrierConnectionDao;
    private GeographyService geographyService;
    private ConnectionsAuditTrailService connAuditTrailService;
    private EmailSender emailSender;
    private PaymentProviderFactoryService paymentProviderFactoryService;


    @Inject
    public CarrierConnectionService(NetworkParticipantService networkParticipantService,
                                    ConnectionInttraRepository connInttraDao,
                                    ConnectionRulesReadService connRulesService,
                                    CarrierConnectionDao carrierConnectionDao,
                                    GeographyService geographyService,
                                    ConnectionsAuditTrailService connAuditTrailService,
                                    EmailSender emailSender,
                                    PaymentProviderFactoryService paymentProviderFactoryService) {

        this.networkParticipantService = networkParticipantService;
        this.connRulesService = connRulesService;
        this.connInttraDao = connInttraDao;
        this.carrierConnectionDao = carrierConnectionDao;
        this.geographyService = geographyService;
        this.connAuditTrailService = connAuditTrailService;
        this.emailSender = emailSender;
        this.paymentProviderFactoryService = paymentProviderFactoryService;

    }

    /**
     * This method to get Available Carriers will be used only by INTTRA/Customer Admin
     * (Supports Parent-Child RelationShip)
     * Logged In User should be either INTTRA Admin Or related to $customerNetworkParticipantId (Self Or Parent);
     * @param inttraPrincipal
     * @param customerNetworkParticipantId
     * @return
     */
    public List<NetworkParticipant> getAvailableCarriers(InttraPrincipal inttraPrincipal, int customerNetworkParticipantId) {
        validateLoggedInUserAsInttraAdminOrCustomerAdmin(inttraPrincipal, getLoggedInUserNetworkParticipantSupplier(inttraPrincipal));
        NetworkParticipant customerNetworkParticipant = validateAndGetNetworkParticipantAsCustomer(() -> networkParticipantService.getNetworkParticipantById(customerNetworkParticipantId));
        checkIfLoggedUserCanActionNetworkParticipant(inttraPrincipal, customerNetworkParticipant);

        List<Integer> existingAssociatedCarrierNpIdList = carrierConnectionDao.getExistingAssociatedCarrierNpIdList(customerNetworkParticipantId);
        return carrierConnectionDao
                .getAvailableCarrier(getNetworkParticipantAddressCountry(customerNetworkParticipant))
                .stream().filter(Objects::nonNull)
                .filter(np -> !CollectionSupport.collectionHas(existingAssociatedCarrierNpIdList, Integer.valueOf(np.getId())))
                .collect(Collectors.toList());
    }

    public List<ServiceModule> getModules(InttraPrincipal inttraPrincipal, int customerNetworkParticipantId, int carrierNetworkParticipantId) {
        List<ServiceModule> resultList = new ArrayList<>();
        NetworkParticipant custNetworkParticipant = validateAndGetNetworkParticipantAsCustomer(() -> networkParticipantService.getNetworkParticipantById(customerNetworkParticipantId));
        NetworkParticipant carrNetworkParticipant = validateAndGetNetworkParticipantAsCarrier(() -> networkParticipantService.getNetworkParticipantById(carrierNetworkParticipantId));
        List<ModuleType> participantModules = getModules(custNetworkParticipant.getInttraCompanyId(), carrNetworkParticipant.getInttraCompanyId());
        ServiceModule.DEFAULT_SERVICE_MODULES.forEach(serviceModule -> {
            ServiceModule copyOfServiceModule = JsonSupport.deepCopy(serviceModule);
            if (CollectionSupport.collectionHas(participantModules, copyOfServiceModule.getModule())) {
                copyOfServiceModule.setEnabled(true);
            }
            resultList.add(copyOfServiceModule);
        });
        return resultList;
    }

    public List<DataField> getDataFields(InttraPrincipal inttraPrincipal, int customerNetworkParticipantId, int carrierNetworkParticipantId) {
        // Validate Customer, Carrier and loggedInUser has AdminRule
        NetworkParticipant custNetworkParticipant = validateAndGetNetworkParticipantAsCustomer(() -> networkParticipantService.getNetworkParticipantById(customerNetworkParticipantId));
        NetworkParticipant carrNetworkParticipant = validateAndGetNetworkParticipantAsCarrier(() -> networkParticipantService.getNetworkParticipantById(carrierNetworkParticipantId));
        return getDataFields(custNetworkParticipant, carrNetworkParticipant);
    }

    public void deleteLoaFile(InttraPrincipal inttraPrincipal, int fileId) {
        log.info("Deleting LOA File with ID: " + fileId);
        NetworkParticipant loggedInUserNp = validateLoggedInUserAsAdmin(inttraPrincipal, getLoggedInUserNetworkParticipantSupplier(inttraPrincipal));
        // Todo: Validation if LOA belongs to either customer Or Carrier. (Validate from the Carrier Connection Request)
        carrierConnectionDao.deleteLoaFile(fileId);
    }

    public LOAFile updateLOAFile(InttraPrincipal inttraPrincipal, byte[] newFileAsByteArr, String fileName, int fileId) {
        NetworkParticipant loggedInUserNp = validateLoggedInUserAsAdmin(inttraPrincipal, getLoggedInUserNetworkParticipantSupplier(inttraPrincipal));
        LOAFile fileInDB = getLOAFile(fileId);
        return carrierConnectionDao.updateLoaFile(LOAFile.builder()
                .id(fileInDB.getId())
                .file(newFileAsByteArr)
                .fileName(fileName)
                .lastModifiedBy(inttraPrincipal.getId())
                .build());
    }

    public LOAFile addLoaFile(InttraPrincipal inttraPrincipal,  byte[] fileAsByteArr, String fileName) {
        NetworkParticipant loggedInUserNp = validateLoggedInUserAsAdmin(inttraPrincipal, getLoggedInUserNetworkParticipantSupplier(inttraPrincipal));
        return carrierConnectionDao.addLoaFile(LOAFile.builder()
                .file(fileAsByteArr)
                .fileName(fileName)
                .createdBy(inttraPrincipal.getId())
                .lastModifiedBy(inttraPrincipal.getId())
                .build());
    }

    public LOAFile getLOAFile(InttraPrincipal inttraPrincipal, int fileId) {
        NetworkParticipant loggedInUserNp = validateLoggedInUserAsAdmin(inttraPrincipal, getLoggedInUserNetworkParticipantSupplier(inttraPrincipal));
        // Todo: Validation if LOA belongs to either customer Or Carrier. (Validate from the Carrier Connection Request)
        return getLOAFile(fileId);
    }

    public CarrierConnectionRequests getCarrierConnectionRequestsForCustomer(InttraPrincipal inttraPrincipal, int customerNetworkParticipantId,
                                                                             List<Integer> filteredCustomerNetworkParticipantIds,
                                                                             List<Integer> filteredCarrierNetworkParticipantIds,
                                                                             List<String> sortByFieldNames,
                                                                             String carrierName,
                                                                             String status,
                                                                             String loaStatus,
                                                                             String sortOrder,
                                                                             int offset, int batchSize) {
        validateLoggedInUserAsAdmin(inttraPrincipal, getLoggedInUserNetworkParticipantSupplier(inttraPrincipal));

        List<Integer> customerNetworkParticipantIdsWithAccess = networkParticipantService.getChildrenNetworkParticipantIds(customerNetworkParticipantId);
        customerNetworkParticipantIdsWithAccess.add(customerNetworkParticipantId);

        List<Integer> customerNetworkParticipantIds = null;

        if(filteredCustomerNetworkParticipantIds != null && !filteredCustomerNetworkParticipantIds.isEmpty()) {
            filteredCustomerNetworkParticipantIds.forEach(fCustomerId -> {
                if(!CollectionSupport.collectionHas(customerNetworkParticipantIdsWithAccess, fCustomerId)) {
                    throw new ForbiddenException("Invalid Customer Id filter");
                }
            });
            customerNetworkParticipantIds = filteredCustomerNetworkParticipantIds;
        }
        else {
            // add all the child participants
            customerNetworkParticipantIds = customerNetworkParticipantIdsWithAccess;
        }


        int count = carrierConnectionDao.getCarrierConnectionRequestsCountByCustomer(customerNetworkParticipantIds,
                filteredCarrierNetworkParticipantIds,
                carrierName,
                status,
                loaStatus);

        if(count > 0) {
            List<CarrierConnectionRequest> carrierConnectionRequests =
                    carrierConnectionDao.getCarrierConnectionRequestsByCustomer(customerNetworkParticipantIds,
                            filteredCarrierNetworkParticipantIds,
                            sortByFieldNames,
                            carrierName,
                            status,
                            loaStatus,
                            sortOrder,
                            offset, batchSize);

            carrierConnectionRequests.forEach(carrConnRequest -> checkIfLoggedInUserCanAccessConnectionRequest(inttraPrincipal, customerNetworkParticipantIdsWithAccess, carrConnRequest));
            return CarrierConnectionRequests.builder()
                    .requests(carrierConnectionRequests)
                    .batchSize(carrierConnectionRequests.size())
                    .offSet(offset)
                    .total(count)
                    .build();
        }
        else {
            return CarrierConnectionRequests.builder()
                    .requests(Collections.emptyList())
                    .batchSize(count)
                    .offSet(offset)
                    .total(count)
                    .build();
        }
    }

    public CarrierConnectionRequests getCarrierConnectionRequestsForCarrier(InttraPrincipal inttraPrincipal,
                                                                            int carrierNetworkParticipantId,
                                                                            List<Integer> filteredCarrierNetworkParticipantIds,
                                                                            List<Integer> filteredCustomerNetworkParticipantIds,
                                                                            List<String> sortByFieldNames,
                                                                            String status,
                                                                            LocalDate fromDate,
                                                                            LocalDate toDate,
                                                                            String customerCountryName,
                                                                            String sortOrder,
                                                                            int offset,
                                                                            int batchSize) {

        validateUserHasCarrierApprovalRolesForCompany(inttraPrincipal, getNetworkParticipantSupplier(carrierNetworkParticipantId));
        List<Integer> childrenNetworkParticipantIds = networkParticipantService.getChildrenNetworkParticipantIds(carrierNetworkParticipantId);
        childrenNetworkParticipantIds.add(carrierNetworkParticipantId); // add parent

        List<Integer> carrierNetworkParticipantIdsForSearch = new ArrayList<>();
        if(filteredCarrierNetworkParticipantIds != null && !filteredCarrierNetworkParticipantIds.isEmpty()) {

            // Validate if the filter values are allowed.
            filteredCarrierNetworkParticipantIds.forEach(fCarrierId -> {
                if(!CollectionSupport.collectionHas(childrenNetworkParticipantIds, fCarrierId)) {
                    throw new ForbiddenException("Invalid Carrier Id filter");
                }
            });

            carrierNetworkParticipantIdsForSearch = filteredCarrierNetworkParticipantIds;
        }
        else {
            // add all the child participants
            carrierNetworkParticipantIdsForSearch.addAll(childrenNetworkParticipantIds);
        }

        int count = carrierConnectionDao.getCarrierConnectionRequestsCountByCarrier(carrierNetworkParticipantIdsForSearch, filteredCustomerNetworkParticipantIds, status, fromDate, toDate, customerCountryName);

        if (count > 0) {
            List<CarrierConnectionRequest> carrierConnectionRequests =
                    carrierConnectionDao.getCarrierConnectionRequestsByCarrier(carrierNetworkParticipantIdsForSearch, filteredCustomerNetworkParticipantIds, status,
                            fromDate, toDate, customerCountryName, sortByFieldNames, sortOrder, offset, batchSize);

            carrierConnectionRequests.forEach(carrConnRequest -> checkIfLoggedInUserCanAccessConnectionRequest(inttraPrincipal, childrenNetworkParticipantIds, carrConnRequest));
            return CarrierConnectionRequests.builder()
                    .requests(carrierConnectionRequests)
                    .batchSize(carrierConnectionRequests.size())
                    .offSet(offset)
                    .total(count)
                    .build();
        }
        else {
            return CarrierConnectionRequests.builder()
                    .requests(Collections.emptyList())
                    .batchSize(count)
                    .offSet(offset)
                    .total(count)
                    .build();
        }
    }

    public CarrierConnectionRequest getCarrierConnectionRequestById(InttraPrincipal inttraPrincipal, int carrierConnectionRequestId) {
        CarrierConnectionRequest carrierConnectionRequest = getCarrierConnectionRequestById(carrierConnectionRequestId);
        List<Integer> childrenNetworkParticipantIds = networkParticipantService.getChildrenNetworkParticipantIds(inttraPrincipal.getNetworkParticipantId());
        checkIfLoggedInUserCanAccessConnectionRequest(inttraPrincipal, childrenNetworkParticipantIds, carrierConnectionRequest);
        return carrierConnectionRequest;
    }

    @Override
    public CarrierConnectionRequest getCarrierConnectionRequestById(int carrierConnectionRequestId) {
        CarrierConnectionRequest carrierConnectionRequest = carrierConnectionDao.getCarrierConnectionRequestById(carrierConnectionRequestId)
                .orElseThrow(() -> new NotFoundException("No connection request found for this connection requestId : " + carrierConnectionRequestId));
        prepCarrierConnectionRequest(carrierConnectionRequest);
        return carrierConnectionRequest;
    }

    @Transactional
    public CarrierConnectionRequest upsertCarrierConnectionRequest(InttraPrincipal inttraPrincipal, CarrierConnectionRequest carrierConnectionRequest) {
        NetworkParticipant loggedInUserNp = validateLoggedInUserAsAdmin(inttraPrincipal, getLoggedInUserNetworkParticipantSupplier(inttraPrincipal));
        Optional<NetworkParticipant> custNetworkParticipant = networkParticipantService.getNetworkParticipantById(carrierConnectionRequest.getCustomerNetworkParticipantId());
        if(custNetworkParticipant.get().getStatus().equalsIgnoreCase("inactive")){
            log.error("Inactive Customer NetworkParticipant Id: {} attempted to place a connection request", carrierConnectionRequest.getCustomerNetworkParticipantId());
            throw new IllegalArgumentException("Inactive Customer can't place the connection request");
        }
        checkIfLoggedInUserCanUpsertConnectionRequest(loggedInUserNp, carrierConnectionRequest);

        prepCarrierConnectionRequest(carrierConnectionRequest);
        validateCarrierConnectionRequest(inttraPrincipal, carrierConnectionRequest, loggedInUserNp);
        // Set the status to pending approval.
        carrierConnectionRequest.setStatus(ConnectionRequestStatus.statusBuilder(ConnectionRequestStatusType.PENDING_APPROVAL).build());
        CarrierConnectionRequest persistedCarrierConnectionRequest = carrierConnectionRequest.getId() > 0 ? updateCarrierConnectionRequest(inttraPrincipal, carrierConnectionRequest)
                : addCarrierConnectionRequest(inttraPrincipal, carrierConnectionRequest);

        // Send notification to Carrier
        // Set CustomerInfo before making the following call
        // Connection RuleId is set during create. If NULL, No matching rules found.
        List<String> carrierRecipientAddressListFromConnectionRule = getCarrierRecipientAddressListFromConnectionRule(carrierConnectionRequest);
        if(carrierRecipientAddressListFromConnectionRule != null && !carrierRecipientAddressListFromConnectionRule.isEmpty()) {
            emailSender.sendConnectionRequestCarrierEmail(persistedCarrierConnectionRequest, carrierRecipientAddressListFromConnectionRule);
        }
        return persistedCarrierConnectionRequest;
    }

    // CarrierConnectionRequest is already prepped with ConnectionRuleId (check)
    private List<String> getCarrierRecipientAddressListFromConnectionRule(CarrierConnectionRequest carrierConnectionRequest) {
        if(!Strings.isNullOrEmpty(carrierConnectionRequest.getConnectionRuleId())) {
            Optional<ConnectionRule> partnerConnectionRule = connRulesService.getConnectionRuleById(carrierConnectionRequest.getConnectionRuleId());
            return partnerConnectionRule.filter(pRule -> pRule.isActive() && pRule.isSendNotificationForNewRequests())
                    .map(pRule -> pRule.getNotificationEmailAddresses()).orElse(Collections.emptyList());
        }
        return Collections.emptyList();
    }

    private CarrierConnectionRequest addCarrierConnectionRequest(InttraPrincipal inttraPrincipal, CarrierConnectionRequest carrierConnectionRequest) {
        Optional<CarrierConnectionRequest> carrierConnectionRequestFromDB =
                carrierConnectionDao.getCarrierConnectionRequestByPartnership(carrierConnectionRequest.getCustomerNetworkParticipantId(), carrierConnectionRequest.getCarrierNetworkParticipantId());
        if (carrierConnectionRequestFromDB.isPresent()) {
            throw new IllegalArgumentException("Carrier Connection already exists between these partners.");
        }
        carrierConnectionRequest.setActive(true);
        List<Field> fieldList = Collections.singletonList(Field.builder().name("carrierConnectionRequest").displayName("New Request").build());
        CarrierConnectionRequest persistedCarrierConnectionRequest = persistCarrierConnectionRequest(inttraPrincipal, carrierConnectionRequest, fieldList);
        registerForPayments(inttraPrincipal, persistedCarrierConnectionRequest); // register for payment.
        return persistedCarrierConnectionRequest;
    }

    /**
     * Validate
     *      if LOA is required but not uploaded.
     *      if LOA is not required but uploaded.
     *
     * @param carrierConnectionRequest
     */
    private void validateLOA(CarrierConnectionRequest carrierConnectionRequest) {
        ParticipantLOA loaSettings =  connRulesService.getParticipantLOA(carrierConnectionRequest.getCarrierNetworkParticipantId());
        if (loaSettings.isLoaRequired() && !carrierConnectionRequest.isLoaUploaded()) {
            throw new IllegalArgumentException("LOA is required for this carrier. Please configure.");
        }
        if(!loaSettings.isLoaRequired() && carrierConnectionRequest.isLoaUploaded()) {
            throw new IllegalArgumentException("LOA is not required for the given carrier");
        }
    }

    private CarrierConnectionRequest updateCarrierConnectionRequest(InttraPrincipal inttraPrincipal, CarrierConnectionRequest carrierConnectionRequest) {
        CarrierConnectionRequest carrierConnectionRequestFromDB = carrierConnectionDao.getCarrierConnectionRequestById(carrierConnectionRequest.getId())
                .orElseThrow(() -> new NotFoundException("No Carrier Connection Request found for id: " + carrierConnectionRequest.getId()));
        carrierConnectionRequest.setAuditTrailId(carrierConnectionRequestFromDB.getAuditTrailId()); // set the auditrailid
        return persistCarrierConnectionRequest(inttraPrincipal, carrierConnectionRequest,
                carrierConnectionRequestFromDB.getDifference(carrierConnectionRequest));
    }

    /**
     * Carrier Connection Status update
     * 1. Update the status
     * 2. Upate service list if changed
     * 3. Update Audit trail
     * 4. Send Emails (if applicable)
     * @param carrierConnectionRequestUpdated
     */
    public void updateCarrierConnectionStatus(InttraPrincipal inttraPrincipal, CarrierConnectionRequest carrierConnectionRequestUpdated) {
        CarrierConnectionRequest carrierConnectionRequestFromDB = getCarrierConnectionRequestById(carrierConnectionRequestUpdated.getId());
        carrierConnectionDao.updateCarrierConnectionStatus(carrierConnectionRequestUpdated);
        if (hasServiceListChanged(carrierConnectionRequestFromDB.getModules(), carrierConnectionRequestUpdated.getModules())) {
            carrierConnectionDao.refreshServiceModules(carrierConnectionRequestUpdated);
        }

        if(carrierConnectionRequestFromDB.hasDataFieldsChanged(carrierConnectionRequestUpdated)) {
            carrierConnectionDao.refreshDataFields(carrierConnectionRequestUpdated);
        }

        connAuditTrailService.save(carrierConnectionRequestUpdated.getAuditTrailId(), inttraPrincipal,Feature.CARRIER_CONNECTIONS_UPDATES,
                carrierConnectionRequestFromDB.getDifference(carrierConnectionRequestUpdated));


        List<String> recipientList = null;
        if (ConnectionRequestStatusType.DE_MAPPED.equals(carrierConnectionRequestUpdated.getStatus().getType())) {
            recipientList = getCarrierRecipientAddressListFromConnectionRule(carrierConnectionRequestFromDB);
            if(recipientList != null && !recipientList.isEmpty()) {
                log.info("Notification recipients for De-map Request, with ruleId: {} is {} ",
                        carrierConnectionRequestFromDB.getConnectionRuleId(),  String.join(", " , recipientList));
                emailSender.sendConnectionRequestCarrierEmail(carrierConnectionRequestUpdated, recipientList);
            }
        }
        else {
            recipientList = carrierConnectionRequestFromDB.isSendNotification() ? carrierConnectionRequestFromDB.getNotificationEmailAddresses() : Collections.emptyList();
            if(recipientList != null && !recipientList.isEmpty()) {
                emailSender.sendConnectionRequestCustomerEmail(carrierConnectionRequestUpdated, recipientList);
            }
        }
    }

    private boolean hasServiceListChanged(List<ModuleType> serviceListFromDB, List<ModuleType> serviceListFromRequest) {
        List<String> serviceListFromDBSorted = serviceListFromDB.stream().map(ModuleType::getCode).sorted().collect(Collectors.toList());
        List<String> serviceListFromRequestSorted = serviceListFromRequest.stream().map(ModuleType::getCode).sorted().collect(Collectors.toList());
        return !serviceListFromDBSorted.equals(serviceListFromRequestSorted);
    }

    public List<StatusReason> getStatusReasonList(ConnectionRequestStatusType mappingStatus) {
        return carrierConnectionDao.getStatusReasonList(mappingStatus);
    }

    private CarrierConnectionRequest persistCarrierConnectionRequest(InttraPrincipal inttraPrincipal, CarrierConnectionRequest carrierConnectionRequest, List<Field> fieldUpdates) {
        boolean newConnectionRequest = carrierConnectionRequest.getId() <= 0;
        ConnectionsAuditTrail auditTrail = null;
        carrierConnectionRequest.setActive(true);
        try {

            if(newConnectionRequest) {
                auditTrail = connAuditTrailService.save(inttraPrincipal, Feature.CARRIER_CONNECTIONS_UPDATES, fieldUpdates);
                carrierConnectionRequest.setAuditTrailId(auditTrail.getAuditTrailId());
                return carrierConnectionDao.addCarrierConnectionRequest(carrierConnectionRequest);
            }
            else {
                auditTrail = connAuditTrailService.save(carrierConnectionRequest.getAuditTrailId(), inttraPrincipal,Feature.CARRIER_CONNECTIONS_UPDATES, fieldUpdates);
                return carrierConnectionDao.updateCarrierConnectionRequest(carrierConnectionRequest);
            }
        }
        catch (Exception ex) {
            log.error("Error while adding/updating the carrier connection request", ex);
            if(auditTrail != null) {
                // Delete audittrail created as part of updates
                connAuditTrailService.delete(auditTrail);
            }
            throw new RuntimeException(ex);
        }
    }

    private LOAFile getLOAFile(int fileId) {
        return carrierConnectionDao.getLoaFile(fileId).orElseThrow(() -> new NotFoundException("No LOA File Found with fileID: " + fileId));
    }

    private List<ModuleType> getModules(Integer customerInttraCompanyId, Integer carrierInttraCompanyId) {
        return connInttraDao.getServiceCode(customerInttraCompanyId, carrierInttraCompanyId)
                .stream().filter(code -> !Strings.isNullOrEmpty(code))
                .map(legacyCode -> ModuleType.fromLegacyCode(legacyCode))
                .collect(Collectors.toList());
    }

    private List<DataField> getDataFields(NetworkParticipant customerNetworkParticipant, NetworkParticipant carrierNetworkParticipant) {
        // Get connection rule status
        ParticipantConnectionRulesStatus connectionRulesStatus = connRulesService.getParticipantConnectionRulesStatus(carrierNetworkParticipant.getId());

        // connection rules on considered only when its ConnectionRuleStatus is enabled.
        List<ConnectionRule> carrierConnectionRules = connectionRulesStatus.isStatus() ?
                connRulesService.findConnectionRulesByNetworkParticipantId(carrierNetworkParticipant.getId()) : Collections.emptyList();

        Country customerRegAddressCountry = Country.builder().standardName(getNetworkParticipantAddressCountry(customerNetworkParticipant)).build();
        Supplier<Optional<Country>> customerRegAddressCountrySupplier = () -> Optional.ofNullable(geographyService.getCountry(customerRegAddressCountry));

        Map<String, DataField> dataFieldMap = carrierConnectionRules.stream().filter(connectionRule -> connectionRule.matchesCustomerRegisteredAddress(customerRegAddressCountrySupplier))
                .map(ConnectionRule::getFields).findFirst().orElse(DataField.getDefaultDataFieldsForSelection())
                .stream().collect(Collectors.toMap(dField -> dField.getFieldName(), dataField -> dataField));


        // Add Gov Tax Id field Id not present
        dataFieldMap.put(DataField.GOVT_TAX_ID.getFieldName(), DataField.getGovtTaxId(customerRegAddressCountrySupplier));
        dataFieldMap.put(DataField.REQUESTOR_FIRST_NAME.getFieldName(), DataField.REQUESTOR_FIRST_NAME);
        dataFieldMap.put(DataField.REQUESTOR_LAST_NAME.getFieldName(), DataField.REQUESTOR_LAST_NAME);
        dataFieldMap.put(DataField.REQUESTOR_CONTACT_NUMBER.getFieldName(), DataField.REQUESTOR_CONTACT_NUMBER);
        dataFieldMap.put(DataField.CUSTOMER_CONTACT_EMAIL.getFieldName(), DataField.CUSTOMER_CONTACT_EMAIL);
        dataFieldMap.put(DataField.CUSTOMER_COMMENTS.getFieldName(), DataField.CUSTOMER_COMMENTS);



        return dataFieldMap.values().stream().map(dataField -> {
            // Clone all the static objects before modifying
            DataField clonedDataField = (DataField) dataField.clone();
            if(clonedDataField.getIsRequired() == null) {
                clonedDataField.setIsRequired(DataFieldRequiredType.O);
            }
            return clonedDataField;
        }).sorted(Comparator.comparingInt(DataField::getOrder)).collect(Collectors.toList());
    }

    private String getNetworkParticipantAddressCountry(NetworkParticipant networkParticipant) {
        return Optional.ofNullable(networkParticipant.getAddress())
                .stream().flatMap(List::stream)
                .map(Address::getCountry)
                .findFirst().orElseThrow(() -> new IllegalStateException("Country is not found for NetworkParticipantId: " + networkParticipant.getId()));
    }

    private NetworkParticipant getNetworkParticipantForLoggedInUser(InttraPrincipal inttraPrincipal) {
        return getLoggedInUserNetworkParticipantSupplier(inttraPrincipal).get().orElseThrow(() -> new NotFoundException("Network Participant not found for Logged-In user with Np Id -> "  + inttraPrincipal.getNetworkParticipantId().toString()));
    }

    private Supplier<Optional<NetworkParticipant>> getLoggedInUserNetworkParticipantSupplier(InttraPrincipal inttraPrincipal) {
        if (inttraPrincipal.getNetworkParticipantId() != null && inttraPrincipal.getNetworkParticipantId() > 0) {
            return () -> networkParticipantService.getNetworkParticipantById(inttraPrincipal.getNetworkParticipantId());
        }
        return () -> Optional.ofNullable(networkParticipantService.getNetworkParticipant(inttraPrincipal.getCompanyId().toString()));
    }

    private Supplier<Optional<NetworkParticipant>> getNetworkParticipantSupplier(int networkParticipantId) {
        return () -> networkParticipantService.getNetworkParticipantById(networkParticipantId);
    }

    private void checkIfLoggedInUserCanAccessConnectionRequest(InttraPrincipal inttraPrincipal,
                                                               List<Integer> childrenNetworkParticipantIds,
                                                               CarrierConnectionRequest carrierConnectionRequest) {
        if (inttraPrincipal.getCompanyId().equals(CommonConstants.INTTRA_COMPANY_ID_INTEGER)) {
            return;
        }

        if (inttraPrincipal.getNetworkParticipantId().equals(carrierConnectionRequest.getCustomerNetworkParticipantId()) ||
                inttraPrincipal.getNetworkParticipantId().equals(carrierConnectionRequest.getCarrierNetworkParticipantId())) {
           return;
        }

        /**
         * Check for Parent-Child relation ship
         * Check for Customer or Carrier relationship
         * Either Carrier Or Customer NetworkParticipantID should be part of ChildrenNetworkParticipantId
         */
        if(CollectionSupport.collectionHas(childrenNetworkParticipantIds, carrierConnectionRequest.getCustomerNetworkParticipantId()) ||
                CollectionSupport.collectionHas(childrenNetworkParticipantIds, carrierConnectionRequest.getCarrierNetworkParticipantId())) {
            return;
        }

        throw new ForbiddenException(String.format("LoggedIn-user is forbidden from accessing this carrierConnectionRequest (id:%s) ", carrierConnectionRequest.getId()));
    }

    private boolean checkIfNetworkParticipantIsRelated(int parentNetworkParticipantId, int relativeNetworkParticipantId) {
        List<Integer> childrenNetworkParticipantIds = networkParticipantService.getChildrenNetworkParticipantIds(parentNetworkParticipantId);
        return CollectionSupport.collectionHas(childrenNetworkParticipantIds, relativeNetworkParticipantId);
    }

    private void checkIfLoggedInUserCanUpsertConnectionRequest(NetworkParticipant loggedInUserNp, CarrierConnectionRequest carrierConnectionRequest) {
        if (loggedInUserNp.getInttraCompanyId().equals(CommonConstants.INTTRA_COMPANY_ID_INTEGER)) {
            return;
        }

        if (loggedInUserNp.getId() == carrierConnectionRequest.getCustomerNetworkParticipantId() ||
                loggedInUserNp.getId() == carrierConnectionRequest.getCarrierNetworkParticipantId()) {
            return;
        }

        /**
         * Check for Parent-Child relation ship
         * Check for Customer or Carrier relationship
         */

        if(checkIfNetworkParticipantIsRelated(loggedInUserNp.getId(), carrierConnectionRequest.getCustomerNetworkParticipantId()) ||
                checkIfNetworkParticipantIsRelated(loggedInUserNp.getId(), carrierConnectionRequest.getCarrierNetworkParticipantId())) {
            return;
        }

        throw new ForbiddenException(String.format("LoggedIn-user is forbidden from creating/modifying the carrierConnectionRequest for the given customer(%s) - carrier(%s) ", carrierConnectionRequest.getCustomerNetworkParticipantId(), carrierConnectionRequest.getCarrierNetworkParticipantId()));
    }

    private void checkIfLoggedUserCanActionNetworkParticipant(InttraPrincipal inttraPrincipal, NetworkParticipant networkParticipant) {
        if(networkParticipant == null) {
            throw new NotFoundException("Network participant not found");
        }

        if ((inttraPrincipal.getCompanyId().equals(CommonConstants.INTTRA_COMPANY_ID_INTEGER)) ||
                (inttraPrincipal.getNetworkParticipantId().intValue() == networkParticipant.getId()) ||
                (checkIfNetworkParticipantIsRelated(inttraPrincipal.getNetworkParticipantId(), networkParticipant.getId()))) {
            return;
        }
        throw new ForbiddenException("LoggedIn-user is forbidden from performing this action");
    }

    private void validateCarrierConnectionRequest(InttraPrincipal loggedInUser, CarrierConnectionRequest carrierConnectionRequest, NetworkParticipant loggedInUserNp) {
        BeanValidator.validateAndThrow(carrierConnectionRequest, "Carrier Connection Request cannot be null");
        if(carrierConnectionRequest.getId() > 0) {
            // request for update
            CarrierConnectionRequest carrierConnectionRequestFromDB = carrierConnectionDao.getCarrierConnectionRequestById(carrierConnectionRequest.getId())
                    .orElseThrow(() -> new NotFoundException("No Carrier Connection Request found for id: " + carrierConnectionRequest.getId()));

            if(loggedInUserNp.isINTTRA()) {
                // do nothing
            }
            else if(loggedInUserNp.hasCustomerFunctions() && !carrierConnectionRequestFromDB.getStatus().getType().isAllowCustomerEdit()) {
                throw new ForbiddenException("Carrier Connections cannot be updated in this state by customer");
            }
            else if(loggedInUserNp.hasCarrierFunctions() && !carrierConnectionRequestFromDB.getStatus().getType().isAllowCarrierEdit()) {
                throw new ForbiddenException("Carrier Connections cannot be updated in this state by carrier");
            }
        }


        // check if loa is required and provided.
        validateLOA(carrierConnectionRequest);

        // Validate DataFields
        List<DataField> dataFieldListFromDB = getDataFields(loggedInUser, carrierConnectionRequest.getCustomerNetworkParticipantId(), carrierConnectionRequest.getCarrierNetworkParticipantId());
        if (dataFieldListFromDB != null) {
            dataFieldListFromDB.forEach(dataFieldFromDB -> {
                dataFieldFromDB.setFieldValue(carrierConnectionRequest.getNamedDataFieldValue(dataFieldFromDB.getFieldName()));
                DataField.getNamedField(dataFieldFromDB.getFieldName()).ifPresent(dfieldFromConfiguration -> {
                    dataFieldFromDB.setMaxSize(dfieldFromConfiguration.getMaxSize());
                    dataFieldFromDB.setErrorText(Strings.isNullOrEmpty(dataFieldFromDB.getErrorText()) ? dfieldFromConfiguration.getErrorText() : dataFieldFromDB.getErrorText());
                });
            });

            if (dataFieldListFromDB.stream().anyMatch(dataField -> !dataField.isValid())) {
                throw new IllegalArgumentException("Invalid data field value found: " + dataFieldListFromDB.stream()
                        .filter(df -> !df.isValid()).map(DataField::getErrorText).collect(Collectors.joining(", ")));
            }
        }
    }

    private Optional<ConnectionRule> getConnectionRuleForPartnerShip(CarrierConnectionRequest connectionRequest) {
        if (connectionRequest.getCustomerInfo() == null) {
            connectionRequest.setCustomerInfo(carrierConnectionDao.getCompanyInfo(connectionRequest.getCustomerNetworkParticipantId())
                    .orElseThrow(() -> new NotFoundException("No Customer found with the NetworkParticipantId : "
                            + connectionRequest.getCustomerNetworkParticipantId())));
        }
        return connRulesService.getConnectionRuleForPartnerShip(connectionRequest.getCustomerInfo(), connectionRequest.getCarrierNetworkParticipantId());
    }

    private void prepCarrierConnectionRequest(CarrierConnectionRequest carrierConnectionRequest) {
        if (carrierConnectionRequest.getCustomerInfo() == null) {
            carrierConnectionRequest.setCustomerInfo(carrierConnectionDao.getCompanyInfo(carrierConnectionRequest.getCustomerNetworkParticipantId())
                    .orElseThrow(() -> new NotFoundException("No Customer found for networkParticipantId : "
                            + carrierConnectionRequest.getCustomerNetworkParticipantId())));
        }

        if (carrierConnectionRequest.getCarrierInfo() == null) {
            carrierConnectionRequest.setCarrierInfo(carrierConnectionDao.getCompanyInfo(carrierConnectionRequest.getCarrierNetworkParticipantId())
                    .orElseThrow(() -> new NotFoundException("No Carrier found for networkParticipantId : "
                            + carrierConnectionRequest.getCarrierNetworkParticipantId())));
        }

        if(Strings.isNullOrEmpty(carrierConnectionRequest.getConnectionRuleId())) {
            carrierConnectionRequest.setConnectionRuleId(connRulesService.getConnectionRuleForPartnerShip(carrierConnectionRequest.getCustomerInfo(),
                    carrierConnectionRequest.getCarrierNetworkParticipantId()).map(ConnectionRule::getRuleId).orElse(null));
        }

        // prep data fields
        if(carrierConnectionRequest.getFields() != null) {
            carrierConnectionRequest.getFields().stream().forEach(DataField::setDefaultValues);
            carrierConnectionRequest.setFields(carrierConnectionRequest.getFields().stream()
                    .sorted(Comparator.comparingInt(DataField::getOrder)).collect(Collectors.toList()));
        }
    }

    /**
     * Register with Payment providers
     * Only if the registered user is not INTTRA Admin. (Customer login only)
     * @param loggedInUser
     * @param carrierConnectionRequest
     */
    private void registerForPayments(InttraPrincipal loggedInUser, CarrierConnectionRequest carrierConnectionRequest) {
        if(!CommonConstants.INTTRA_COMPANY_ID_INTEGER.equals(loggedInUser.getCompanyId())) {
            PaymentRegistrationRequest request = PaymentRegistrationRequest.builder()
                    .participantIdentifier(ParticipantIdentifier.builder()
                            .type(ParticipantIdentifierType.NetworkParticipantId)
                            .networkParticipantId(carrierConnectionRequest.getCustomerNetworkParticipantId())
                            .build())
                    .userId(Integer.valueOf(loggedInUser.getId()))
                    .build();
            Collection<PaymentProvider> paymentProviders = paymentProviderFactoryService.getAllPaymentProviders();
            if (paymentProviders != null && !paymentProviders.isEmpty()) {
                for (PaymentProvider paymentProvider: paymentProviders) {
                    log.info(String.format("Payment Registration for request: %s with ProviderName: %s - Started", JsonSupport.toJson(request), paymentProvider.getProviderName()));
                    paymentProvider.registerForPayment(request); // Todo: Make the registration calls Async
                    log.info(String.format("Payment Registration for request: %s with ProviderName: %s - Ended", JsonSupport.toJson(request), paymentProvider.getProviderName()));
                }
            }
            else {
                throw new IllegalStateException("No Payment providers found.");
            }
        }
    }
}
