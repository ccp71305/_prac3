package com.inttra.mercury.connections.service;

import com.inttra.mercury.alias.model.ESAlias;
import com.inttra.mercury.alias.service.ParticipantAliasInttraService;
import com.inttra.mercury.connections.model.CustomerConnection;
import com.inttra.mercury.connections.model.BulkConnectionRequest;
import com.inttra.mercury.connections.persistence.ConnectionInttraRepository;
import com.inttra.mercury.alias.service.SharedAliasInttraService;
import com.inttra.mercury.connections.persistence.model.inttra.PartnerMapping;
import com.inttra.mercury.connections.persistence.model.inttra.Service;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;

@RunWith(MockitoJUnitRunner.class)
public class ConnectionInttraServiceTest {

    private final static String EXISTING_ALIAS = "existingAlias";
    private final static String COMPANY_ALIAS = "companyAlias";
    private final static String CARRIER_ID = "1000";
    private final static String CUSTOMER_ID = "1001";
    private final static String LOGGED_IN_USER = "some user";
    private final static Long LOGGED_IN_USERID = 7890L;
    private final static int DECLINE_REASON_ID = 0;

    @Mock
    private ConnectionInttraRepository connectionInttraRepository;

    @Mock
    private SharedAliasInttraService sharedAliasInttraService;

    @Mock
    private ParticipantAliasInttraService participantAliasInttraService;

    @InjectMocks
    private ConnectionInttraService connectionInttraService;

    private BulkConnectionRequest connectionApproval;
    private CustomerConnection customerConnection;

    @Before
    public void setUp() throws Exception {
        initializeCustomerConnection();
        initializeConnectionApproval();
    }

    @Test
    public void shouldApproveConnection() {
        connectionInttraService.bulkApproveConnections(connectionApproval);

        verify(sharedAliasInttraService, times(1))
                .saveSharedAlias(connectionApproval.getExistingAlias(), false,
                                 CARRIER_ID, CUSTOMER_ID, new BigDecimal(LOGGED_IN_USERID));

        verify(participantAliasInttraService, times(1)).getESAliases(eq(CARRIER_ID), eq(CUSTOMER_ID));
        verify(participantAliasInttraService, times(1)).updateEDIFlagForAllESAlias(any(ESAlias.class));
        verify(participantAliasInttraService, times(1)).addESAlias(any(ESAlias.class));
        verify(participantAliasInttraService, times(1)).getESAliasPrefix();
        verify(connectionInttraRepository, times(1)).updatePartnerMapping(any(PartnerMapping.class));

        verifyNoMoreInteractions(sharedAliasInttraService, participantAliasInttraService, connectionInttraRepository);
    }

    @Test
    public void shouldPropagateIllegalArgumentException() {

        given(connectionInttraRepository.getConnectionServices(any(), any())).willReturn(null);

        assertThatThrownBy(() -> connectionInttraService.getModuleTypesForLegacyModules(customerConnection))
                .isExactlyInstanceOf(IllegalArgumentException.class)
                .hasMessageStartingWith("Atleast one module is required");
    }

    @Test
    public void shouldReturnModuleTypeList() {

        List<Service> moduleTypeList = new ArrayList<>();
        moduleTypeList.add(Service.builder().serviceCode("BOOKING").serviceId(20).build());
        moduleTypeList.add(Service.builder().serviceCode("SI").serviceId(2).build());
        given(connectionInttraRepository.getConnectionServices(any(), any()))
                .willReturn(moduleTypeList);

        connectionInttraService.getModuleTypesForLegacyModules(customerConnection);
        verify(connectionInttraRepository, times(1)).getConnectionServices(any(),any());
        verifyNoMoreInteractions(connectionInttraRepository);
    }

    private void initializeCustomerConnection() {
        customerConnection = CustomerConnection.builder()
                .customerInttraCompanyId(CUSTOMER_ID)
                .carrierInttraCompanyId(CARRIER_ID)
                .companyAlias(COMPANY_ALIAS)
                .build();
    }

    private void initializeConnectionApproval() {
        List<CustomerConnection> connections = new ArrayList<>();
        connections.add(customerConnection);
        connectionApproval = BulkConnectionRequest.builder()
                            .existingAlias(EXISTING_ALIAS)
                            .connections(connections)
                            .declineReasonId(DECLINE_REASON_ID)
                            .loggedInUserId(LOGGED_IN_USERID)
                            .loggedInUserName(LOGGED_IN_USER)
                            .build();
    }
}