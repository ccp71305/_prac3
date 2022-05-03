package com.inttra.mercury.connections.service;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.alias.model.Alias;
import com.inttra.mercury.alias.service.ParticipantAliasInttraService;
import com.inttra.mercury.connections.model.ConnectionApproval;
import com.inttra.mercury.connections.model.CustomerConnection;
import com.inttra.mercury.connections.persistence.ConnectionInttraRepository;
import com.inttra.mercury.networkparticipant.model.ModuleType;
import com.inttra.mercury.sharedAlias.service.SharedAliasInttraService;

import java.math.BigDecimal;
import java.net.UnknownHostException;
import java.util.*;
import java.util.stream.Collectors;

public class ConnectionInttraService {

    private final ConnectionInttraRepository connectionInttraRepository;
    private final SharedAliasInttraService sharedAliasInttraService;
    private final ParticipantAliasInttraService participantAliasInttraService;

    @Inject
    public ConnectionInttraService(
            ConnectionInttraRepository connectionInttraRepository,
            SharedAliasInttraService sharedAliasInttraService,
            ParticipantAliasInttraService participantAliasInttraService) {
        this.connectionInttraRepository = connectionInttraRepository;
        this.sharedAliasInttraService = sharedAliasInttraService;
        this.participantAliasInttraService = participantAliasInttraService;
    }


    public void approveCustomerConnection(ConnectionApproval connectionApproval) {
        if (isValidRequest(connectionApproval)) {

            Boolean isDefaultSharedAlias = !Strings.isNullOrEmpty(connectionApproval.getNewAlias());
            String sharedAlias = isDefaultSharedAlias ? connectionApproval.getNewAlias(): connectionApproval.getExistingAlias();
            String userId = connectionApproval.getLoggedInUserId().toString();
            String loginUserName = connectionApproval.getLoggedInUserName();
            String ipAddress = "";

            try {
                //while legacy db procedure call, need ip address of host as input.
                // Todo: pass dummy value as 0.0.0.0
                ipAddress = java.net.InetAddress.getLocalHost().getHostAddress();
            } catch (UnknownHostException e) {
                e.printStackTrace();
            }

            for (CustomerConnection connection : connectionApproval.getConnections()) {

                if (!Strings.isNullOrEmpty(sharedAlias)) {
                    saveSharedAlias(sharedAlias, isDefaultSharedAlias, connection, userId);
                }

                if (!Strings.isNullOrEmpty(connection.getCompanyAlias())) {
                    saveCompanyAlias(connection, userId);
                }

                // SharedAlias is default only for first one connection.
                if (isDefaultSharedAlias) {
                    isDefaultSharedAlias = false;
                }

                // Todo: UserId is not a valid decimal. Substitute it to 0
                approveConnectionProcedureCall(new BigDecimal(connection.getCarrierInttraCompanyId()),
                                               new BigDecimal(connection.getCustomerInttraCompanyId()),
                                               new BigDecimal(userId), ipAddress, loginUserName);
            }

        }
    }

    private void approveConnectionProcedureCall(BigDecimal carrierId, BigDecimal customerId, BigDecimal userId,
                                                String ipAddress, String loginUserName) {
        connectionInttraRepository.approveConnectionProcedureCall(carrierId, customerId, userId, ipAddress, loginUserName);
    }


    // TOdo:: Move this to connectionservice class
    private boolean isValidRequest(ConnectionApproval connectionApproval) {
        if (connectionApproval.getConnections().size() == 0) {
            return false;
        } else if (connectionApproval.getConnections().size() == 1) {
            return true;
        } else if (!hasDuplicateCompanyAlias(connectionApproval.getConnections())
                && !requestAliasFoundInDB(connectionApproval.getConnections())) {
            return true;
        }
        return false;
    }


    // Todo : Explain why this is required.
    private boolean hasDuplicateCompanyAlias(List<CustomerConnection> connections) {
       return connections.stream().map(CustomerConnection::getCompanyAlias).distinct().count() == connections.size();
    }


    private boolean requestAliasFoundInDB(List<CustomerConnection> connections) {
        return connections.stream().filter(Objects::nonNull).anyMatch(connection -> connectionInttraRepository.aliasMappingExists(connection));
    }


    private void saveSharedAlias(String sharedAlias, boolean isDefaultSharedAlias, CustomerConnection connection, String userId) {
        if(Strings.isNullOrEmpty(sharedAlias)) {
            throw new IllegalArgumentException("Shared Alias value cannot be empty while saving");
        }
        sharedAliasInttraService.saveSharedAlias(sharedAlias,
                                                 isDefaultSharedAlias,
                                                 connection.getCarrierInttraCompanyId(),
                                                 connection.getCustomerInttraCompanyId(), userId);
    }


    private void saveCompanyAlias(CustomerConnection connections, String userId) {

        Alias newAlias = Alias.builder()
                            .alias(connections.getCompanyAlias())
                            .prime(true)
                            .active(true)
                            .defaultCompany(false)
                            .build();

        this.participantAliasInttraService.createAlias(Integer.parseInt(connections.getCarrierInttraCompanyId()),
                                                       Integer.parseInt(connections.getCustomerInttraCompanyId()),
                                                       newAlias,
                                                       new BigDecimal(userId)); // Todo: Check for Decimal, if no default it to 0
    }

    public List<ModuleType> getModuleTypes(CustomerConnection customerConnection) {
        List<String> moduleTypeStrList = connectionInttraRepository.getConnectionServices(customerConnection.getCustomerInttraCompanyId(),
                customerConnection.getCarrierInttraCompanyId());
        if(moduleTypeStrList != null && !moduleTypeStrList.isEmpty()) {
            return moduleTypeStrList.stream().filter(str -> !Strings.isNullOrEmpty(str)).
                    map(str -> ModuleType.fromLegacyCode(str)).collect(Collectors.toList());
        }
        else{
            throw new IllegalArgumentException(String.format("No module found for carrier company connections: CompanyId: %s, CarrierId: %s",
                    customerConnection.getCustomerInttraCompanyId(), customerConnection.getCarrierInttraCompanyId()));
        }
    }
}
