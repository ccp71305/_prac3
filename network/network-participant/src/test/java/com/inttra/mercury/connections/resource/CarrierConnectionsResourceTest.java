package com.inttra.mercury.connections.resource;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.connections.model.carrierconnections.CarrierConnectionRequest;
import com.inttra.mercury.connections.model.carrierconnections.CarrierConnectionRequests;
import com.inttra.mercury.connections.model.carrierconnections.ConnectionRequestStatusType;
import com.inttra.mercury.connections.service.CarrierConnectionRequestsMigrationService;
import com.inttra.mercury.connections.service.CarrierConnectionService;
import com.inttra.mercury.connections.service.ConnectionRulesReadService;
import com.inttra.mercury.connections.service.ConnectionService;
import com.inttra.mercury.util.JsonSupport;
import com.inttra.mercury.util.ResourceHelper;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class CarrierConnectionsResourceTest {

    @Mock
    private CarrierConnectionService connectionService;

    @Mock
    private ConnectionService connManagementService;

    @Mock
    private CarrierConnectionRequestsMigrationService migrationService;

    @Mock
    private SecurityContext securityContext;

    private CarrierConnectionsResource carrierConnectionsResource;

    @Mock
    private ConnectionRulesReadService connectionRulesService;


    @Before
    public void setUp() throws Exception {
        when(securityContext.getUserPrincipal()).thenReturn(User.builder().roles(Collections.singleton("NETWORK_ADMIN")).companyId(1000).firstName("admin")
                .legacyUserId(1234)
                .networkParticipantId(119).build());
        carrierConnectionsResource = new CarrierConnectionsResource(connectionService, connManagementService, migrationService, connectionRulesService);
    }

    @Test
    public void getCarrierConnectionRequestsByCarrierExport() {
        CarrierConnectionRequest carrierConnectionRequest = ResourceHelper.getJsonResource("connections/carrierconnections/carrierconnectionrequest.json", CarrierConnectionRequest.class);
        List<CarrierConnectionRequest> requestList = Arrays.asList(JsonSupport.deepCopy(carrierConnectionRequest),JsonSupport.deepCopy(carrierConnectionRequest), JsonSupport.deepCopy(carrierConnectionRequest));
        CarrierConnectionRequests carrierConnectionRequests1 = CarrierConnectionRequests.builder()
                .batchSize(requestList.size())
                .offSet(0)
                .requests(requestList)
                .build();
        CarrierConnectionRequests carrierConnectionRequests2 = CarrierConnectionRequests.builder()
                .batchSize(0)
                .offSet(0)
                .requests(Collections.emptyList())
                .build();

//        when(connectionService.getCarrierConnectionRequestsForCarrier(any(InttraPrincipal.class), anyInt(),anyList(), anyList(), anyList(), anyString()
//                , any(LocalDate.class), any(LocalDate.class), anyString(), anyString(), eq(0), anyInt())).thenReturn(carrierConnectionRequests1);
//        when(connectionService.getCarrierConnectionRequestsForCarrier(any(InttraPrincipal.class), anyInt(),anyList(),anyList(), anyList(), anyString()
//                , any(LocalDate.class), any(LocalDate.class), anyString(), anyString(), eq(3), anyInt())).thenReturn(carrierConnectionRequests2);

        Response response = carrierConnectionsResource.getCarrierConnectionRequestsByCarrierExport(securityContext, 120, null, Collections.singletonList(200),
                ConnectionRequestStatusType.APPROVED.name(), Date.from(Instant.now()).toString(), Date.from(Instant.now()).toString(), "India");
        Assert.assertNotNull(response);
        Assert.assertEquals(200, response.getStatusInfo().getStatusCode());
        verifyNoMoreInteractions(connectionService, connManagementService);
    }
}