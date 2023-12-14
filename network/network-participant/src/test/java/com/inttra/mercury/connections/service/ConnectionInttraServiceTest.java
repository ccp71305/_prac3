package com.inttra.mercury.connections.service;

import com.inttra.mercury.alias.model.ESAlias;
import com.inttra.mercury.alias.service.ParticipantAliasInttraService;
import com.inttra.mercury.alias.service.SharedAliasInttraService;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.connections.model.BulkConnectionRequest;
import com.inttra.mercury.connections.model.CustomerConnection;
import com.inttra.mercury.connections.model.carrierconnections.BulkApprovalRequest;
import com.inttra.mercury.connections.model.carrierconnections.CarrierConnectionDetail;
import com.inttra.mercury.connections.model.carrierconnections.CarrierConnectionRequest;
import com.inttra.mercury.connections.model.carrierconnections.ConnectionRequestStatus;
import com.inttra.mercury.connections.model.carrierconnections.ConnectionRequestStatusType;
import com.inttra.mercury.connections.persistence.ConnectionInttraRepository;
import com.inttra.mercury.connections.persistence.model.inttra.BusinessPartner;
import com.inttra.mercury.connections.persistence.model.inttra.BusinessPartnerDetail;
import com.inttra.mercury.connections.persistence.model.inttra.BusinessPartnerService;
import com.inttra.mercury.connections.persistence.model.inttra.PartnerMapping;
import com.inttra.mercury.connections.persistence.model.inttra.PartnershipRequestConnectionDetail;
import com.inttra.mercury.connections.persistence.model.inttra.Service;
import com.inttra.mercury.util.ResourceHelper;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.junit.MockitoJUnitRunner;
import org.mockito.stubbing.Answer;

import jakarta.ws.rs.core.SecurityContext;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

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

    @Mock
    private AuditTrailService auditTrailService;

    @Mock
    private SecurityContext securityContext;

    private ConnectionInttraService connectionInttraService;

    private BulkConnectionRequest connectionApproval;
    private CustomerConnection customerConnection;

    @Before
    public void setUp() throws Exception {

        connectionInttraService = new ConnectionInttraService(connectionInttraRepository, sharedAliasInttraService, participantAliasInttraService, auditTrailService);

        initializeCustomerConnection();
        initializeConnectionApproval();

        when(securityContext.getUserPrincipal()).thenReturn(User.builder().roles(Collections.singleton("NETWORK_ADMIN")).companyId(1000).firstName("admin").networkParticipantId(119).legacyUserId(1234).build());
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

    @Test(expected = IllegalArgumentException.class)
    public void validateBulkApprovalConnectionsDuplicateCompanyAliasFound() {
        CarrierConnectionRequest carrierConnectionRequest = ResourceHelper.getJsonResource("connections/carrierconnections/carrierconnectionrequest.json", CarrierConnectionRequest.class);
        BulkApprovalRequest bulkApprovalRequest = BulkApprovalRequest.builder()
                .connectionDetails(Arrays.asList(CarrierConnectionDetail.builder()
                        .carrierConnectionRequestId(123)
                        .carrierConnectionRequest(carrierConnectionRequest)
                        .companyAlias("TESTALIAS")
                        .build(),
                        CarrierConnectionDetail.builder()
                                .carrierConnectionRequestId(234)
                                .carrierConnectionRequest(carrierConnectionRequest)
                                .companyAlias("TESTALIAS")
                                .build()))
                .build();
        connectionInttraService.validateBulkApprovalConnections(bulkApprovalRequest);
        verifyNoMoreInteractions(sharedAliasInttraService, participantAliasInttraService, connectionInttraRepository);
    }

    @Test(expected = IllegalArgumentException.class)
    public void validateBulkApprovalConnectionsAliasAlreadyFound() {
        CarrierConnectionRequest carrierConnectionRequest = ResourceHelper.getJsonResource("connections/carrierconnections/carrierconnectionrequest.json", CarrierConnectionRequest.class);
        BulkApprovalRequest bulkApprovalRequest = BulkApprovalRequest.builder()
                .connectionDetails(Arrays.asList(CarrierConnectionDetail.builder()
                                .carrierConnectionRequestId(123)
                                .carrierConnectionRequest(carrierConnectionRequest)
                                .companyAlias("TESTALIAS")
                                .build()))
                .build();
        when(participantAliasInttraService.esAliasPresentInDB(any(ESAlias.class))).thenReturn(true);
        connectionInttraService.validateBulkApprovalConnections(bulkApprovalRequest);
        verifyNoMoreInteractions(sharedAliasInttraService, participantAliasInttraService, connectionInttraRepository);
    }

    @Test
    public void testDemapConnection() {
        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
        CarrierConnectionRequest carrierConnectionRequest = ResourceHelper.getJsonResource("connections/carrierconnections/carrierconnectionrequest.json", CarrierConnectionRequest.class);
        carrierConnectionRequest.setStatus(ConnectionRequestStatus.statusBuilder(ConnectionRequestStatusType.APPROVED).build());
        CarrierConnectionDetail connectionDetail = CarrierConnectionDetail.builder()
                .carrierConnectionRequestId(123)
                .carrierConnectionRequest(carrierConnectionRequest)
                .status(ConnectionRequestStatusType.DE_MAPPED)
                .statusReasonIds(Arrays.asList(20, 21))
                .build();
        connectionInttraService.deMapConnection(inttraPrincipal, connectionDetail);
        verify(connectionInttraRepository, times(1)).getBusinessPartner(eq(800000), eq(802441));
        verify(connectionInttraRepository, times(1)).updatePartnerMapping(any(PartnerMapping.class));
        verify(auditTrailService, times(1)).updateBusinessPartnerAudit(eq("800000"), eq("802441"), any(BigDecimal.class));
        verifyNoMoreInteractions(connectionInttraRepository, sharedAliasInttraService, participantAliasInttraService, auditTrailService);
    }

    @Test
    public void createOrUpdateBusinessPartnership() {
        CarrierConnectionRequest carrierConnectionRequest = ResourceHelper.getJsonResource("connections/carrierconnections/carrierconnectionrequest.json", CarrierConnectionRequest.class);
        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();

        doAnswer(new Answer() {
            @Override
            public BusinessPartner answer(InvocationOnMock invocation) throws Throwable {
                BusinessPartner businessPartner = invocation.getArgument(0);
                businessPartner.setBusinessPartnerId(101L);
                return businessPartner;
            }
        }).when(connectionInttraRepository).upsertBusinessPartner(any(BusinessPartner.class));

        connectionInttraService.createOrUpdateBusinessPartnership(inttraPrincipal, carrierConnectionRequest);
        verify(connectionInttraRepository, times(1)).getBusinessPartner(eq(802441), eq(800000));
        verify(connectionInttraRepository, times(1)).getBusinessPartner(eq(800000), eq(802441));
        verify(connectionInttraRepository, times(2)).upsertBusinessPartner(any(BusinessPartner.class));

        verify(connectionInttraRepository, times(1)).getBusinessPartnerService(802441, 800000, 20);
        verify(connectionInttraRepository, times(1)).getBusinessPartnerService(800000, 802441, 20);
        verify(connectionInttraRepository, times(4)).upsertBusinessPartnerService(any(BusinessPartnerService.class));

        verify(connectionInttraRepository, times(2)).getBusinessPartnerDetail(101L);
        verify(connectionInttraRepository, times(2)).upsertBusinessPartnerDetail(any(BusinessPartnerDetail.class));

        verify(connectionInttraRepository, times(1)).deletePartnerRequestConnectionDetail(802441, 800000);
        verify(connectionInttraRepository, times(4)).insertPartnerRequestConnectionDetail(any(PartnershipRequestConnectionDetail.class));
    }
}