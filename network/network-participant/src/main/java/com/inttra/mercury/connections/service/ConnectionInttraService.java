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
        Boolean isDefaultSharedAlias = !Strings.isNullOrEmpty(connectionApproval.getNewAlias());
        String sharedAlias = isDefaultSharedAlias ? connectionApproval.getNewAlias(): connectionApproval.getExistingAlias();
        BigDecimal userId = connectionApproval.getLoggedInUserId() != null ?
                BigDecimal.valueOf(connectionApproval.getLoggedInUserId()) : BigDecimal.valueOf(0);
        String loginUserName = connectionApproval.getLoggedInUserName();
        //while legacy db procedure call, need ip address of host as input. pass dummy value as 0.0.0.0
        String ipAddress = "0.0.0.0";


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

            approveConnectionProcedureCall(new BigDecimal(connection.getCarrierInttraCompanyId()),
                                           new BigDecimal(connection.getCustomerInttraCompanyId()),
                                           userId, ipAddress, loginUserName);
        }
    }

    private void approveConnectionProcedureCall(BigDecimal carrierId, BigDecimal customerId, BigDecimal userId,
                                                String ipAddress, String loginUserName) {
        connectionInttraRepository.approveConnectionProcedureCall(carrierId, customerId, userId, ipAddress, loginUserName);
    }


    private void saveSharedAlias(String sharedAlias, boolean isDefaultSharedAlias, CustomerConnection connection, BigDecimal userId) {
        if(Strings.isNullOrEmpty(sharedAlias)) {
            throw new IllegalArgumentException("Shared Alias value cannot be empty while saving");
        }
        sharedAliasInttraService.saveSharedAlias(sharedAlias,
                                                 isDefaultSharedAlias,
                                                 connection.getCarrierInttraCompanyId(),
                                                 connection.getCustomerInttraCompanyId(), userId);
    }


    private void saveCompanyAlias(CustomerConnection connections, BigDecimal userId) {

        Alias newAlias = Alias.builder()
                            .alias(connections.getCompanyAlias())
                            .prime(true)
                            .active(true)
                            .defaultCompany(false)
                            .build();

        this.participantAliasInttraService.createAlias(Integer.parseInt(connections.getCarrierInttraCompanyId()),
                                                       Integer.parseInt(connections.getCustomerInttraCompanyId()),
                                                       newAlias,
                                                       userId);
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
        return connectionInttraRepository.aliasMappingExists(connection);
    }
}
