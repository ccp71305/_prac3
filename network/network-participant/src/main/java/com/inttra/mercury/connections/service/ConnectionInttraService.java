package com.inttra.mercury.connections.service;

import com.google.inject.Inject;
import com.inttra.mercury.alias.model.Alias;
import com.inttra.mercury.alias.service.ParticipantAliasInttraService;
import com.inttra.mercury.connections.model.ConnectionApproval;
import com.inttra.mercury.connections.model.CustomerConnection;
import com.inttra.mercury.connections.persistence.ConnectionInttraRepository;
import com.inttra.mercury.sharedAlias.service.SharedAliasInttraService;

import java.math.BigDecimal;
import java.net.UnknownHostException;
import java.util.*;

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
            String sharedAlias = "";
            Boolean isDefaultSharedAlias = false;
            String userId = connectionApproval.getLoggedInUserId().toString();
            String loginUserName = connectionApproval.getLoggedInUserName();
            String ipAddress = "";

            try {
                //while legacy db procedure call, need ip address of host as input.
                ipAddress = java.net.InetAddress.getLocalHost().getHostAddress();
            } catch (UnknownHostException e) {
                e.printStackTrace();
            }

            if (connectionApproval.getExistingAlias() != null && !connectionApproval.getExistingAlias().isEmpty()) {
                sharedAlias = connectionApproval.getExistingAlias();
            } else if (connectionApproval.getNewAlias() != null && !connectionApproval.getNewAlias().isEmpty()) {
                sharedAlias = connectionApproval.getNewAlias();
                isDefaultSharedAlias = true;
            }
            for (CustomerConnection connection : connectionApproval.getConnections()) {

                if (!sharedAlias.isEmpty())
                    saveSharedAlias(sharedAlias, isDefaultSharedAlias, connection, userId);

                if (!connection.getCompanyAlias().isEmpty())
                    saveCompanyAlias(connection, userId);

                // SharedAlias is default only for first one connection.
                if (isDefaultSharedAlias)
                    isDefaultSharedAlias = false;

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


    private boolean isValidRequest(ConnectionApproval connectionApproval) {
        if (connectionApproval.getConnections().size() == 0) {
            return false;
        } else if (connectionApproval.getConnections().size() == 1) {
            return true;
        } else if (!checkDuplicateCompanyAlias(connectionApproval.getConnections())
                && !checkDuplicateExistingCompanyAlias(connectionApproval.getConnections())) {
            return true;
        }
        return false;
    }


    private boolean checkDuplicateCompanyAlias(List<CustomerConnection> connections) {
        Set<String> distinctCompanyAlias = new HashSet<>();
        for (CustomerConnection connection : connections) {
            distinctCompanyAlias.add(connection.getCompanyAlias());
        }
        if (distinctCompanyAlias.size() != connections.size()) {
            return true;
        }
        return false;
    }


    private boolean checkDuplicateExistingCompanyAlias(List<CustomerConnection> connections) {
        for (CustomerConnection connection : connections) {
            if (isCompanyAliasExist(connection)) {
                return true;
            }
        }
        return false;
    }


    private boolean isCompanyAliasExist(CustomerConnection connection) {
        List<String> exisingConnection = connectionInttraRepository.getExistingConnectionForCompanyAlias(connection);
        if (exisingConnection != null && exisingConnection.size() > 0) {
            return true;
        }
        return false;
    }


    private void saveSharedAlias(String sharedAlias, Boolean isDefaultSharedAlias, CustomerConnection connection, String userId) {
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
                                                       new BigDecimal(userId));
    }

    public List<String> getModuleTypes(CustomerConnection customerConnection) {

        return this.connectionInttraRepository.getConnectionServices(customerConnection.getCustomerInttraCompanyId(),
                                                       customerConnection.getCarrierInttraCompanyId());
    }
}
