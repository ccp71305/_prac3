package com.inttra.mercury.connections.resource;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.connections.model.LOAFile;
import com.inttra.mercury.connections.model.carrierconnections.*;
import com.inttra.mercury.connections.model.connectionrules.DataField;
import com.inttra.mercury.connections.service.CarrierConnectionRequestsMigrationService;
import com.inttra.mercury.connections.service.CarrierConnectionService;
import com.inttra.mercury.connections.service.ConnectionRulesReadService;
import com.inttra.mercury.connections.service.ConnectionService;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;
import org.glassfish.jersey.media.multipart.FormDataContentDisposition;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDate;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class CarrierConnectionsResourceUnitTest {

    @Mock
    private CarrierConnectionService connectionService;

    @Mock
    private ConnectionService connManagementService;

    @Mock
    private CarrierConnectionRequestsMigrationService migrationService;

    @Mock
    private ConnectionRulesReadService connectionRulesService;

    @Mock
    private SecurityContext securityContext;

    @Mock
    private InttraPrincipal principal;

    @Mock
    private FormDataContentDisposition fileDetail;

    private CarrierConnectionsResource resource;

    @BeforeEach
    void setUp() {
        resource = new CarrierConnectionsResource(
                connectionService,
                connManagementService,
                migrationService,
                connectionRulesService
        );
        when(securityContext.getUserPrincipal()).thenReturn(principal);
    }

    @Test
    void testGetParticipantModules_success() {
        List<ServiceModule> expectedModules = Arrays.asList(
                ServiceModule.builder().build(),
                ServiceModule.builder().build()
        );
        when(connectionService.getModules(any(), anyInt(), anyInt())).thenReturn(expectedModules);

        List<ServiceModule> result = assertDoesNotThrow(() ->
                resource.getParticipantModules(securityContext, 100, 200)
        );

        assertNotNull(result);
        assertEquals(2, result.size());
        verify(connectionService).getModules(eq(principal), eq(100), eq(200));
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 100, 999})
    void testGetParticipantModules_withDifferentCustomerIds(int customerId) {
        when(connectionService.getModules(any(), anyInt(), anyInt()))
                .thenReturn(Collections.emptyList());

        assertDoesNotThrow(() ->
                resource.getParticipantModules(securityContext, customerId, 200)
        );

        verify(connectionService).getModules(eq(principal), eq(customerId), anyInt());
    }

    @Test
    void testGetAvailableCarriers_success() {
        List<NetworkParticipant> expectedCarriers = Arrays.asList(
                NetworkParticipant.builder().build(),
                NetworkParticipant.builder().build()
        );
        when(connectionService.getAvailableCarriers(any(), anyInt())).thenReturn(expectedCarriers);

        List<NetworkParticipant> result = assertDoesNotThrow(() ->
                resource.getAvailableCarriers(securityContext, 123)
        );

        assertNotNull(result);
        assertEquals(2, result.size());
        verify(connectionService).getAvailableCarriers(eq(principal), eq(123));
    }

    @Test
    void testGetParticipantDataFields_success() {
        List<DataField> expectedFields = Arrays.asList(
                DataField.builder().build(),
                DataField.builder().build()
        );
        when(connectionService.getDataFields(any(), anyInt(), anyInt())).thenReturn(expectedFields);

        List<DataField> result = assertDoesNotThrow(() ->
                resource.getParticipantDataFields(securityContext, 100, 200)
        );

        assertNotNull(result);
        assertEquals(2, result.size());
        verify(connectionService).getDataFields(eq(principal), eq(100), eq(200));
    }

    @Test
    void testUploadLOA_newFile_success() throws IOException {
        byte[] fileContent = "test file content".getBytes();
        InputStream inputStream = new ByteArrayInputStream(fileContent);
        when(fileDetail.getFileName()).thenReturn("test.pdf");
        
        LOAFile expectedLOA = LOAFile.builder()
                .id(1)
                .fileName("test.pdf")
                .file(fileContent)
                .build();
        
        when(connectionService.addLoaFile(any(), any(), anyString())).thenReturn(expectedLOA);

        LOAFile result = assertDoesNotThrow(() ->
                resource.uploadLOA(securityContext, inputStream, fileDetail, null)
        );

        assertNotNull(result);
        assertEquals(1, result.getId());
        assertEquals("test.pdf", result.getFileName());
        verify(connectionService).addLoaFile(eq(principal), any(byte[].class), eq("test.pdf"));
    }

    @Test
    void testUploadLOA_updateExistingFile_success() throws IOException {
        byte[] fileContent = "updated content".getBytes();
        InputStream inputStream = new ByteArrayInputStream(fileContent);
        when(fileDetail.getFileName()).thenReturn("updated.pdf");
        
        LOAFile expectedLOA = LOAFile.builder()
                .id(5)
                .fileName("updated.pdf")
                .file(fileContent)
                .build();
        
        when(connectionService.updateLOAFile(any(), any(), anyString(), anyInt())).thenReturn(expectedLOA);

        LOAFile result = assertDoesNotThrow(() ->
                resource.uploadLOA(securityContext, inputStream, fileDetail, 5)
        );

        assertNotNull(result);
        assertEquals(5, result.getId());
        verify(connectionService).updateLOAFile(eq(principal), any(byte[].class), eq("updated.pdf"), eq(5));
    }

    @Test
    void testUploadLOA_ioException_throwsIllegalArgumentException() {
        InputStream inputStream = mock(InputStream.class);
        when(fileDetail.getFileName()).thenReturn("test.pdf");
        
        assertThrows(IllegalArgumentException.class, () -> {
            try {
                when(inputStream.readAllBytes()).thenThrow(new IOException("Read error"));
                resource.uploadLOA(securityContext, inputStream, fileDetail, null);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        });
    }

    @Test
    void testDownloadLOA_success() {
        byte[] fileContent = "download content".getBytes();
        LOAFile loaFile = LOAFile.builder()
                .id(10)
                .fileName("download.pdf")
                .file(fileContent)
                .build();
        
        when(connectionService.getLOAFile(any(), anyInt())).thenReturn(loaFile);

        Response response = assertDoesNotThrow(() ->
                resource.downloadLOA(securityContext, 10)
        );

        assertNotNull(response);
        assertEquals(200, response.getStatus());
        assertArrayEquals(fileContent, (byte[]) response.getEntity());
        verify(connectionService).getLOAFile(eq(principal), eq(10));
    }

    @Test
    void testDeleteLOA_success() {
        assertDoesNotThrow(() -> resource.deleteLOA(securityContext, 15));

        verify(connectionService).deleteLoaFile(eq(principal), eq(15));
    }

    @Test
    void testGetCarrierConnectionRequestsByCustomer_success() {
        CarrierConnectionRequests expectedRequests = CarrierConnectionRequests.builder()
                .requests(Collections.emptyList())
                .total(0)
                .build();
        
        when(connectionService.getCarrierConnectionRequestsForCustomer(
                any(), anyInt(), anyList(), anyList(), anyList(), 
                anyString(), anyString(), anyString(), anyString(), anyInt(), anyInt()))
                .thenReturn(expectedRequests);

        CarrierConnectionRequests result = assertDoesNotThrow(() ->
                resource.getCarrierConnectionRequestsByCustomer(
                        securityContext, 100, Collections.emptyList(), 
                        Collections.emptyList(), Collections.emptyList(),
                        "TestCarrier", "PENDING", "Required", "ASC", 0, 50)
        );

        assertNotNull(result);
        assertEquals(0, result.getTotal());
        verify(connectionService).getCarrierConnectionRequestsForCustomer(
                eq(principal), eq(100), anyList(), anyList(), anyList(),
                eq("TestCarrier"), eq("PENDING"), eq("Required"), eq("ASC"), eq(0), eq(50));
    }

    @Test
    void testGetCarrierConnectionRequestsByCustomer_negativeOffset_defaultsToZero() {
        when(connectionService.getCarrierConnectionRequestsForCustomer(
                any(), anyInt(), anyList(), anyList(), anyList(), 
                anyString(), anyString(), anyString(), anyString(), anyInt(), anyInt()))
                .thenReturn(CarrierConnectionRequests.builder().build());

        assertDoesNotThrow(() ->
                resource.getCarrierConnectionRequestsByCustomer(
                        securityContext, 100, null, null, null,
                        null, null, null, null, -10, 50)
        );

        verify(connectionService).getCarrierConnectionRequestsForCustomer(
                any(), anyInt(), isNull(), isNull(), isNull(),
                isNull(), isNull(), isNull(), isNull(), eq(0), eq(50));
    }

    @Test
    void testGetCarrierConnectionRequestsByCarrier_success() {
        CarrierConnectionRequests expectedRequests = CarrierConnectionRequests.builder()
                .requests(Collections.emptyList())
                .total(0)
                .build();
        
        when(connectionService.getCarrierConnectionRequestsForCarrier(
                any(), anyInt(), anyList(), anyList(), anyList(), 
                anyString(), any(), any(), anyString(), anyString(), anyInt(), anyInt()))
                .thenReturn(expectedRequests);

        CarrierConnectionRequests result = assertDoesNotThrow(() ->
                resource.getCarrierConnectionRequestsByCarrier(
                        securityContext, 200, Collections.emptyList(), 
                        Collections.emptyList(), Collections.emptyList(),
                        "APPROVED", "20240101", "20241231", "USA", "DESC", 0, 100)
        );

        assertNotNull(result);
        verify(connectionService).getCarrierConnectionRequestsForCarrier(
                eq(principal), eq(200), anyList(), anyList(), anyList(),
                eq("APPROVED"), any(LocalDate.class), any(LocalDate.class), eq("USA"), eq("DESC"), eq(0), eq(100));
    }

    @Test
    void testGetCarrierConnectionRequestById_success() {
        CarrierConnectionRequest expectedRequest = CarrierConnectionRequest.builder()
                .id(123)
                .build();
        
        when(connectionService.getCarrierConnectionRequestById(any(), anyInt()))
                .thenReturn(expectedRequest);

        CarrierConnectionRequest result = assertDoesNotThrow(() ->
                resource.getCarrierConnectionRequestById(securityContext, 123)
        );

        assertNotNull(result);
        assertEquals(123, result.getId());
        verify(connectionService).getCarrierConnectionRequestById(eq(principal), eq(123));
    }

    @Test
    void testUpsertCarrierConnectionRequest_success() {
        CarrierConnectionRequest request = CarrierConnectionRequest.builder()
                .id(456)
                .build();
        
        when(connectionService.upsertCarrierConnectionRequest(any(), any()))
                .thenReturn(request);

        CarrierConnectionRequest result = assertDoesNotThrow(() ->
                resource.upsertCarrierConnectionRequest(securityContext, request)
        );

        assertNotNull(result);
        assertEquals(456, result.getId());
        verify(connectionService).upsertCarrierConnectionRequest(eq(principal), eq(request));
    }

    @Test
    void testApproveBulkConnections_success() {
        BulkApprovalRequest bulkRequest = BulkApprovalRequest.builder()
                .connectionDetails(Collections.emptyList())
                .build();

        assertDoesNotThrow(() ->
                resource.approveBulkConnections(securityContext, bulkRequest)
        );

        verify(connManagementService).approveConnectionsInBulk(eq(principal), eq(bulkRequest));
    }

    @Test
    void testDeclineBulkConnections_success() {
        BulkDeclineRequest bulkRequest = BulkDeclineRequest.builder()
                .connectionDetails(Collections.emptyList())
                .build();

        assertDoesNotThrow(() ->
                resource.declineBulkConnections(securityContext, bulkRequest)
        );

        verify(connManagementService).declineConnectionsInBulk(eq(principal), eq(bulkRequest));
    }

    @Test
    void testDemapBulkConnections_success() {
        BulkDeMapRequest bulkRequest = BulkDeMapRequest.builder()
                .connectionDetails(Collections.emptyList())
                .build();

        assertDoesNotThrow(() ->
                resource.demapBulkConnections(securityContext, bulkRequest)
        );

        verify(connManagementService).deMapConnectionsInBulk(eq(principal), eq(bulkRequest));
    }

    @Test
    void testManageConnections_success() {
        CarrierConnectionDetail connectionDetail = CarrierConnectionDetail.builder()
                .build();

        assertDoesNotThrow(() ->
                resource.manageConnections(securityContext, connectionDetail)
        );

        verify(connManagementService).manageConnections(eq(principal), eq(connectionDetail));
    }

    @Test
    void testGetStatusReason_success() {
        List<StatusReason> expectedReasons = Arrays.asList(
                StatusReason.builder().build(),
                StatusReason.builder().build()
        );
        
        when(connectionService.getStatusReasonList(any())).thenReturn(expectedReasons);

        List<StatusReason> result = assertDoesNotThrow(() ->
                resource.getStatusReason(securityContext, ConnectionRequestStatusType.PENDING_APPROVAL)
        );

        assertNotNull(result);
        assertEquals(2, result.size());
        verify(connectionService).getStatusReasonList(eq(ConnectionRequestStatusType.PENDING_APPROVAL));
    }

    @ParameterizedTest
    @ValueSource(strings = {"PENDING_APPROVAL", "APPROVED", "DECLINED"})
    void testGetStatusReason_withDifferentStatuses(String statusStr) {
        ConnectionRequestStatusType status = ConnectionRequestStatusType.valueOf(statusStr);
        when(connectionService.getStatusReasonList(any())).thenReturn(Collections.emptyList());

        assertDoesNotThrow(() ->
                resource.getStatusReason(securityContext, status)
        );

        verify(connectionService).getStatusReasonList(eq(status));
    }

    @Test
    void testMigrateConnectionRequests_success() {
        Map<String, String> expectedResult = new HashMap<>();
        expectedResult.put("status", "success");
        
        when(migrationService.migrateCustomerConnectionRequests(any(), anyInt(), anyBoolean(), any(), any()))
                .thenReturn(expectedResult);

        Map<String, String> result = assertDoesNotThrow(() ->
                resource.migrateConnectionRequests(securityContext, 100, true, 5, 200)
        );

        assertNotNull(result);
        assertEquals("success", result.get("status"));
        verify(migrationService).migrateCustomerConnectionRequests(
                eq(principal), eq(100), eq(true), eq(200), eq(5));
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    void testMigrateConnectionRequests_withOverrideFlag(boolean override) {
        when(migrationService.migrateCustomerConnectionRequests(any(), anyInt(), anyBoolean(), any(), any()))
                .thenReturn(Collections.emptyMap());

        assertDoesNotThrow(() ->
                resource.migrateConnectionRequests(securityContext, 100, override, null, null)
        );

        verify(migrationService).migrateCustomerConnectionRequests(
                eq(principal), eq(100), eq(override), isNull(), isNull());
    }

    @Test
    void testMigrateConnectionRequests_withNullOptionalParams() {
        when(migrationService.migrateCustomerConnectionRequests(any(), anyInt(), anyBoolean(), any(), any()))
                .thenReturn(Collections.emptyMap());

        assertDoesNotThrow(() ->
                resource.migrateConnectionRequests(securityContext, 100, false, null, null)
        );

        verify(migrationService).migrateCustomerConnectionRequests(
                eq(principal), eq(100), eq(false), isNull(), isNull());
    }
}
