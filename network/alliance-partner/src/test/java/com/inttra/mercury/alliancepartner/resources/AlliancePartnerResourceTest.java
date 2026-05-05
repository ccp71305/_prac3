package com.inttra.mercury.alliancepartner.resources;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.mockingDetails;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.inttra.mercury.alliancepartner.model.AlliancePartner;
import com.inttra.mercury.alliancepartner.model.AlliancePartnerExportRequest;
import com.inttra.mercury.alliancepartner.model.AlliancePartnerType;
import com.inttra.mercury.alliancepartner.model.Partnership;
import com.inttra.mercury.alliancepartner.services.AlliancePartnerService;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.service.provider.mercury.MercuryCompanyService;

import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;
import jakarta.ws.rs.core.StreamingOutput;
import org.mockito.invocation.Invocation;

import static com.inttra.mercury.user.utils.Constants.INTTRA_COMPANY_ID;

@ExtendWith(MockitoExtension.class)
class AlliancePartnerResourceTest {

    @Mock
    private AlliancePartnerService alliancePartnerService;

    @Mock
    private SecurityContext securityContext;

    @Mock
    private InttraPrincipal inttraPrincipal;

    @Mock
    private MercuryCompanyService mercuryCompanyService;

    private AlliancePartnerResource resource;

    @BeforeEach
    void setUp() {
        resource = new AlliancePartnerResource(alliancePartnerService, mercuryCompanyService);
    }

    @Test
    void getAlliancePartnerService_returnsInjectedService() {
        assertSame(alliancePartnerService, resource.getAlliancePartnerService());
    }

    @Test
    void getAlliancePartner_returnsServiceResult() {
        AlliancePartner expected = new AlliancePartner();
        expected.setId(10);
        when(alliancePartnerService.getAlliancePartner(10)).thenReturn(expected);

        AlliancePartner actual = resource.getAlliancePartner(securityContext, 10);

        assertSame(expected, actual);
        verify(alliancePartnerService).getAlliancePartner(10);
    }

    @Test
    void exportAlliancePartnerData_returnsExcelAttachmentResponse() {
        AlliancePartnerExportRequest request = new AlliancePartnerExportRequest(Arrays.asList(11, 22));
        StreamingOutput streamingOutput = outputStream -> {
        };
        when(securityContext.getUserPrincipal()).thenReturn(inttraPrincipal);
        when(inttraPrincipal.getCompanyId()).thenReturn(Integer.valueOf(INTTRA_COMPANY_ID));
        when(alliancePartnerService.getAlliancePartnerDataToExport(Arrays.asList(11, 22))).thenReturn(streamingOutput);

        Response response = resource.exportAlliancePartnerData(securityContext, request);

        assertSame(streamingOutput, response.getEntity());
        assertEquals("application/vnd.ms-excel", response.getHeaderString("Content-Type"));
        assertNotNull(response.getHeaderString("Content-Disposition"));
        verify(alliancePartnerService).getAlliancePartnerDataToExport(Arrays.asList(11, 22));
    }

    @Test
    void exportAlliancePartnerData_throwsForbiddenForNonInttraCompany() {
        AlliancePartnerExportRequest request = new AlliancePartnerExportRequest(Arrays.asList(11, 22));
        when(securityContext.getUserPrincipal()).thenReturn(inttraPrincipal);
        when(inttraPrincipal.getCompanyId()).thenReturn(999999);

        assertThrows(jakarta.ws.rs.WebApplicationException.class,
                () -> resource.exportAlliancePartnerData(securityContext, request));
        verify(alliancePartnerService, never()).getAlliancePartnerDataToExport(Arrays.asList(11, 22));
    }

    @Test
    void getPartnerships_delegatesToService() {
        Partnership partnership = new Partnership();
        partnership.setPartnerName("Partner A");
        List<Partnership> expected = Arrays.asList(partnership);
        when(alliancePartnerService.getPartnerships(7001, null)).thenReturn(expected);

        List<Partnership> actual = resource.getPartnerships(securityContext, 7001, null);

        assertSame(expected, actual);
        verify(alliancePartnerService).getPartnerships(7001, null);
    }

    @Test
    void getPartnerships_withNetworkParticipantIdOnly_delegatesToService() {
        Partnership partnership = new Partnership();
        partnership.setPartnerName("Partner B");
        List<Partnership> expected = Arrays.asList(partnership);
        when(alliancePartnerService.getPartnerships(null, 202)).thenReturn(expected);

        List<Partnership> actual = resource.getPartnerships(securityContext, null, 202);

        assertSame(expected, actual);
        verify(alliancePartnerService).getPartnerships(null, 202);
    }

    @Test
    void getPartnerships_withBothParams_delegatesToService() {
        Partnership partnership = new Partnership();
        partnership.setPartnerName("Partner C");
        List<Partnership> expected = Arrays.asList(partnership);
        when(alliancePartnerService.getPartnerships(7001, 202)).thenReturn(expected);

        List<Partnership> actual = resource.getPartnerships(securityContext, 7001, 202);

        assertSame(expected, actual);
        verify(alliancePartnerService).getPartnerships(7001, 202);
    }

    @Test
    void getPartnerships_throwsWhenBothParamsMissing() {
        assertThrows(IllegalArgumentException.class,
                () -> resource.getPartnerships(securityContext, null, null));
        verify(alliancePartnerService, never()).getPartnerships(null, null);
    }

    @Test
    void searchAlliancePartner_trimsQueryParamsAndDelegatesToService() {
        AlliancePartner first = new AlliancePartner();
        first.setId(1);
        AlliancePartner second = new AlliancePartner();
        second.setId(2);
        List<AlliancePartner> expected = Arrays.asList(first, second);
        when(alliancePartnerService.searchAlliancePartner(123, "Ocean Link", "US", "New York", null, null))
                .thenReturn(expected);

        List<AlliancePartner> actual = resource.searchAlliancePartner(
                securityContext,
                123,
                "  Ocean Link  ",
                "  US  ",
            "  New York  ",
            null,
            null);

        assertSame(expected, actual);
        verify(alliancePartnerService).searchAlliancePartner(123, "Ocean Link", "US", "New York", null, null);
        verifyNoInteractions(inttraPrincipal);
    }

    @Test
    void searchAlliancePartner_convertsBlankFiltersToNull() {
        when(alliancePartnerService.searchAlliancePartner(123, null, null, null, null, null)).thenReturn(Arrays.asList());

        List<AlliancePartner> actual = resource.searchAlliancePartner(
                securityContext,
                123,
                "   ",
                "\t",
            "",
            null,
            null);

        assertSame(0, actual.size());
        verify(alliancePartnerService).searchAlliancePartner(123, null, null, null, null, null);
    }

    @Test
    void searchAlliancePartner_allowsNullInttraCompanyId() {
        List<AlliancePartner> expected = Arrays.asList();
        when(alliancePartnerService.searchAlliancePartner(null, "Carrier", null, "Long Beach", null, null)).thenReturn(expected);

        List<AlliancePartner> actual = resource.searchAlliancePartner(
                securityContext,
                null,
                "Carrier",
                null,
            "Long Beach",
            null,
            null);

        assertSame(expected, actual);
        verify(alliancePartnerService).searchAlliancePartner(null, "Carrier", null, "Long Beach", null, null);
    }

    @Test
    void mapPartners_delegatesAlliancePartnerIdAndPayloadToService() {
        when(securityContext.getUserPrincipal()).thenReturn(inttraPrincipal);
        AlliancePartner alliancePartner = mapPartnersPayload();
        alliancePartner.setId(1);

        invokeMapPartners(1, alliancePartner);

        Invocation invocation = findInvocationByMethodName(alliancePartnerService, "mapPartners");
        assertNotNull(invocation, "Expected AlliancePartnerService.mapPartners(Integer, AlliancePartner, InttraPrincipal) to be invoked");
        assertEquals(Integer.valueOf(1), invocation.getArgument(0));
        assertSame(alliancePartner, invocation.getArgument(1));
        assertSame(inttraPrincipal, invocation.getArgument(2));
    }

    @Test
    void demapPartners_delegatesIdsAndPrincipalToService() {
        when(securityContext.getUserPrincipal()).thenReturn(inttraPrincipal);
        AlliancePartner expected = new AlliancePartner();
        expected.setId(1);
        when(alliancePartnerService.demapPartners(1, 202, inttraPrincipal)).thenReturn(expected);

        AlliancePartner actual = resource.demapPartners(securityContext, 1, 202);

        assertSame(expected, actual);
        verify(alliancePartnerService).demapPartners(1, 202, inttraPrincipal);
    }

    @Test
    void createAlliancePartner_delegatesPayloadAndPrincipalToService() {
        AlliancePartner payload = validPayload();
        NetworkParticipant activeParticipant = activeNetworkParticipant(77);
        AlliancePartner expected = new AlliancePartner();
        expected.setId(101);
        when(securityContext.getUserPrincipal()).thenReturn(inttraPrincipal);
        when(mercuryCompanyService.getNetworkParticipantById(77)).thenReturn(activeParticipant);
        when(alliancePartnerService.createAlliancePartner(payload, inttraPrincipal)).thenReturn(expected);

        AlliancePartner actual = resource.createAlliancePartner(securityContext, payload);

        assertSame(expected, actual);
        verify(alliancePartnerService).createAlliancePartner(payload, inttraPrincipal);
    }

    @Test
    void createAlliancePartner_normalizesTypeAndReplacesPayloadNetworkParticipant() {
        AlliancePartner payload = validPayload();
        NetworkParticipant activeParticipant = activeNetworkParticipant(77);
        activeParticipant.setName("Primary NP");
        when(securityContext.getUserPrincipal()).thenReturn(inttraPrincipal);
        when(mercuryCompanyService.getNetworkParticipantById(77)).thenReturn(activeParticipant);

        resource.createAlliancePartner(securityContext, payload);

        assertSame(activeParticipant, payload.getNetworkParticipant());
        assertEquals(AlliancePartnerType.RESELLER.getValue(), payload.getAlliancePartnerType());
        verify(alliancePartnerService).createAlliancePartner(payload, inttraPrincipal);
    }

    @Test
    void editAlliancePartner_delegatesIdPayloadAndPrincipalToService() {
        when(securityContext.getUserPrincipal()).thenReturn(inttraPrincipal);
        AlliancePartner payload = new AlliancePartner();
        payload.setId(99);
        payload.setAlliancePartnerType("intermediary");

        AlliancePartner actual = invokeEditAlliancePartner(99, payload);

        assertSame(null, actual);
        Invocation invocation = findInvocationByMethodName(alliancePartnerService, "editAlliancePartner");
        assertNotNull(invocation,
                "Expected AlliancePartnerService.editAlliancePartner(Integer, AlliancePartner, InttraPrincipal) to be invoked");
        assertEquals(Integer.valueOf(99), invocation.getArgument(0));
        assertSame(payload, invocation.getArgument(1));
        assertSame(inttraPrincipal, invocation.getArgument(2));
    }

    @Test
    void editAlliancePartner_throwsWhenTypeMissingNull() {
        when(securityContext.getUserPrincipal()).thenReturn(inttraPrincipal);
        AlliancePartner payload = new AlliancePartner();
        payload.setId(99);
        payload.setAlliancePartnerType(null);

        assertThrows(IllegalArgumentException.class, () -> invokeEditAlliancePartner(99, payload));
        assertSame(null, findInvocationByMethodName(alliancePartnerService, "editAlliancePartner"));
    }

    @Test
    void editAlliancePartner_throwsWhenTypeBlank() {
        when(securityContext.getUserPrincipal()).thenReturn(inttraPrincipal);
        AlliancePartner payload = new AlliancePartner();
        payload.setId(99);
        payload.setAlliancePartnerType("   ");

        assertThrows(IllegalArgumentException.class, () -> invokeEditAlliancePartner(99, payload));
        assertSame(null, findInvocationByMethodName(alliancePartnerService, "editAlliancePartner"));
    }

    @Test
    void editAlliancePartner_throwsWhenTypeInvalid() {
        when(securityContext.getUserPrincipal()).thenReturn(inttraPrincipal);
        AlliancePartner payload = new AlliancePartner();
        payload.setId(99);
        payload.setAlliancePartnerType("not-a-valid-type");

        assertThrows(IllegalArgumentException.class, () -> invokeEditAlliancePartner(99, payload));
        assertSame(null, findInvocationByMethodName(alliancePartnerService, "editAlliancePartner"));
    }

    @Test
    void editAlliancePartner_throwsWhenPayloadNull() {
        when(securityContext.getUserPrincipal()).thenReturn(inttraPrincipal);

        assertThrows(IllegalArgumentException.class, () -> invokeEditAlliancePartner(99, null));
        assertSame(null, findInvocationByMethodName(alliancePartnerService, "editAlliancePartner"));
    }

    @Test
    void getAlliancePartner_returnsNull_whenServiceReturnsNull() {
        when(alliancePartnerService.getAlliancePartner(77)).thenReturn(null);

        AlliancePartner actual = resource.getAlliancePartner(securityContext, 77);

        assertSame(null, actual);
        verify(alliancePartnerService).getAlliancePartner(77);
        verifyNoInteractions(inttraPrincipal);
    }

    @Test
    void createAlliancePartner_withNullPayload_stillDelegatesToService() {
        when(securityContext.getUserPrincipal()).thenReturn(inttraPrincipal);
        assertThrows(NullPointerException.class, () -> resource.createAlliancePartner(securityContext, null));
        verify(alliancePartnerService, never()).createAlliancePartner(null, inttraPrincipal);
        verify(alliancePartnerService, never()).getAlliancePartner(10);
    }

    @Test
    void createAlliancePartner_throwsWhenNetworkParticipantMissing() {
        AlliancePartner payload = new AlliancePartner();
        payload.setAlliancePartnerType("Reseller");
        when(securityContext.getUserPrincipal()).thenReturn(inttraPrincipal);

        assertThrows(IllegalArgumentException.class, () -> resource.createAlliancePartner(securityContext, payload));
        verifyNoInteractions(mercuryCompanyService);
    }

    @Test
    void createAlliancePartner_throwsWhenNetworkParticipantIdInvalid() {
        AlliancePartner payload = validPayload();
        payload.getNetworkParticipant().setId(0);
        when(securityContext.getUserPrincipal()).thenReturn(inttraPrincipal);

        assertThrows(IllegalArgumentException.class, () -> resource.createAlliancePartner(securityContext, payload));
        verifyNoInteractions(mercuryCompanyService);
    }

    @Test
    void createAlliancePartner_throwsWhenTypeMissingNull() {
        AlliancePartner payload = validPayload();
        payload.setAlliancePartnerType(null);
        when(securityContext.getUserPrincipal()).thenReturn(inttraPrincipal);

        assertThrows(IllegalArgumentException.class, () -> resource.createAlliancePartner(securityContext, payload));
        verifyNoInteractions(mercuryCompanyService);
    }

    @Test
    void createAlliancePartner_throwsWhenTypeBlank() {
        AlliancePartner payload = validPayload();
        payload.setAlliancePartnerType("   ");
        when(securityContext.getUserPrincipal()).thenReturn(inttraPrincipal);

        assertThrows(IllegalArgumentException.class, () -> resource.createAlliancePartner(securityContext, payload));
        verifyNoInteractions(mercuryCompanyService);
    }

    @Test
    void createAlliancePartner_throwsWhenNetworkParticipantDoesNotExist() {
        AlliancePartner payload = validPayload();
        when(securityContext.getUserPrincipal()).thenReturn(inttraPrincipal);
        when(mercuryCompanyService.getNetworkParticipantById(77)).thenReturn(null);

        assertThrows(IllegalArgumentException.class, () -> resource.createAlliancePartner(securityContext, payload));
        verify(alliancePartnerService, never()).createAlliancePartner(payload, inttraPrincipal);
    }

    @Test
    void createAlliancePartner_throwsWhenNetworkParticipantNotActive() {
        AlliancePartner payload = validPayload();
        NetworkParticipant inactiveParticipant = activeNetworkParticipant(77);
        inactiveParticipant.setStatus("Inactive");
        when(securityContext.getUserPrincipal()).thenReturn(inttraPrincipal);
        when(mercuryCompanyService.getNetworkParticipantById(77)).thenReturn(inactiveParticipant);

        assertThrows(IllegalArgumentException.class, () -> resource.createAlliancePartner(securityContext, payload));
        verify(alliancePartnerService, never()).createAlliancePartner(payload, inttraPrincipal);
    }

    @Test
    void createAlliancePartner_throwsWhenTypeInvalid() {
        AlliancePartner payload = validPayload();
        payload.setAlliancePartnerType("UnknownType");
        NetworkParticipant activeParticipant = activeNetworkParticipant(77);
        when(securityContext.getUserPrincipal()).thenReturn(inttraPrincipal);
        when(mercuryCompanyService.getNetworkParticipantById(77)).thenReturn(activeParticipant);

        assertThrows(IllegalArgumentException.class, () -> resource.createAlliancePartner(securityContext, payload));
        verify(alliancePartnerService, never()).createAlliancePartner(payload, inttraPrincipal);
    }

    @Test
    void createAlliancePartner_throwsWhenDuplicateAlliancePartnerExists() {
        AlliancePartner payload = validPayload();
        payload.setAlliancePartnerType("Reseller");
        NetworkParticipant activeParticipant = activeNetworkParticipant(77);
        AlliancePartner existingAlliancePartner = new AlliancePartner();
        existingAlliancePartner.setId(999);
        when(securityContext.getUserPrincipal()).thenReturn(inttraPrincipal);
        when(mercuryCompanyService.getNetworkParticipantById(77)).thenReturn(activeParticipant);
        when(alliancePartnerService.findAlliancePartnerByNetworkParticipantIdAndType(77, AlliancePartnerType.RESELLER.getValue()))
                .thenReturn(existingAlliancePartner);

        assertThrows(IllegalArgumentException.class, () -> resource.createAlliancePartner(securityContext, payload));
        verify(alliancePartnerService, never()).createAlliancePartner(payload, inttraPrincipal);
    }

    @Test
    void createAlliancePartner_callsDuplicateCheckWithNormalizedType() {
        AlliancePartner payload = validPayload();
        payload.setAlliancePartnerType("  intermediary ");
        NetworkParticipant activeParticipant = activeNetworkParticipant(77);
        AlliancePartner created = new AlliancePartner();
        created.setId(123);
        when(securityContext.getUserPrincipal()).thenReturn(inttraPrincipal);
        when(mercuryCompanyService.getNetworkParticipantById(77)).thenReturn(activeParticipant);
        when(alliancePartnerService.findAlliancePartnerByNetworkParticipantIdAndType(77, AlliancePartnerType.INTERMEDIARY.getValue()))
                .thenReturn(null);
        when(alliancePartnerService.createAlliancePartner(payload, inttraPrincipal)).thenReturn(created);

        AlliancePartner actual = resource.createAlliancePartner(securityContext, payload);

        assertSame(created, actual);
        verify(alliancePartnerService).findAlliancePartnerByNetworkParticipantIdAndType(77,
                AlliancePartnerType.INTERMEDIARY.getValue());
    }

    private AlliancePartner validPayload() {
        AlliancePartner payload = new AlliancePartner();
        payload.setAlliancePartnerType("reseller");
        NetworkParticipant networkParticipant = new NetworkParticipant();
        networkParticipant.setId(77);
        payload.setNetworkParticipant(networkParticipant);
        return payload;
    }

    private NetworkParticipant activeNetworkParticipant(int id) {
        NetworkParticipant participant = new NetworkParticipant();
        participant.setId(id);
        participant.setStatus("Active");
        return participant;
    }

    @Test
    void exportAlliancePartnerData_withNullRequest_delegatesToService() {
        StreamingOutput streamingOutput = out -> out.write("test".getBytes());
        when(securityContext.getUserPrincipal()).thenReturn(inttraPrincipal);
        when(inttraPrincipal.getCompanyId()).thenReturn(Integer.valueOf(INTTRA_COMPANY_ID));
        when(alliancePartnerService.getAlliancePartnerDataToExport(null)).thenReturn(streamingOutput);

        Response response = resource.exportAlliancePartnerData(securityContext, null);

        assertSame(streamingOutput, response.getEntity());
        assertEquals("application/vnd.ms-excel", response.getHeaderString("Content-Type"));
        verify(alliancePartnerService).getAlliancePartnerDataToExport(null);
    }

    @Test
    void exportAlliancePartnerData_withEmptyIdList_delegatesToService() {
        AlliancePartnerExportRequest request = new AlliancePartnerExportRequest(Arrays.asList());
        StreamingOutput streamingOutput = out -> out.write("test".getBytes());
        when(securityContext.getUserPrincipal()).thenReturn(inttraPrincipal);
        when(inttraPrincipal.getCompanyId()).thenReturn(Integer.valueOf(INTTRA_COMPANY_ID));
        when(alliancePartnerService.getAlliancePartnerDataToExport(Arrays.asList())).thenReturn(streamingOutput);

        Response response = resource.exportAlliancePartnerData(securityContext, request);

        assertSame(streamingOutput, response.getEntity());
        verify(alliancePartnerService).getAlliancePartnerDataToExport(Arrays.asList());
    }

    @Test
    void exportAlliancePartnerData_returnsCdHeaderWithTimestamp() {
        AlliancePartnerExportRequest request = new AlliancePartnerExportRequest(Arrays.asList(11));
        StreamingOutput streamingOutput = out -> out.write("test".getBytes());
        when(securityContext.getUserPrincipal()).thenReturn(inttraPrincipal);
        when(inttraPrincipal.getCompanyId()).thenReturn(Integer.valueOf(INTTRA_COMPANY_ID));
        when(alliancePartnerService.getAlliancePartnerDataToExport(Arrays.asList(11))).thenReturn(streamingOutput);

        Response response = resource.exportAlliancePartnerData(securityContext, request);

        String contentDisposition = response.getHeaderString("Content-Disposition");
        assertNotNull(contentDisposition);
        assertTrue(contentDisposition.contains("attachment"));
        assertTrue(contentDisposition.contains("AlliancePartnerExport"));
        assertTrue(contentDisposition.contains(".xlsx"));
    }

    private AlliancePartner mapPartnersPayload() {
        AlliancePartner alliancePartner = new AlliancePartner();
        NetworkParticipant networkParticipant = new NetworkParticipant();
        networkParticipant.setId(101);
        alliancePartner.setNetworkParticipant(networkParticipant);

        alliancePartner.setAssociatedNetworkParticipants(Arrays.asList(
                participantWithId(202),
                participantWithId(303),
                participantWithId(404)));
        return alliancePartner;
    }

    private NetworkParticipant participantWithId(int id) {
        NetworkParticipant participant = new NetworkParticipant();
        participant.setId(id);
        return participant;
    }

    private AlliancePartner invokeMapPartners(Integer alliancePartnerId, AlliancePartner alliancePartner) {
        try {
            Method method = AlliancePartnerResource.class.getMethod("mapPartners", SecurityContext.class, Integer.class,
                    AlliancePartner.class);
            return (AlliancePartner) method.invoke(resource, securityContext, alliancePartnerId, alliancePartner);
        } catch (NoSuchMethodException e) {
            throw new AssertionError(
                    "Expected AlliancePartnerResource.mapPartners(SecurityContext, Integer, AlliancePartner) to exist",
                    e);
        } catch (IllegalAccessException e) {
            throw new AssertionError("Unable to access AlliancePartnerResource.mapPartners", e);
        } catch (InvocationTargetException e) {
            Throwable cause = e.getCause();
            if (cause instanceof RuntimeException runtimeException) {
                throw runtimeException;
            }
            throw new AssertionError("AlliancePartnerResource.mapPartners threw checked exception", cause);
        }
    }

    private AlliancePartner invokeEditAlliancePartner(Integer alliancePartnerId, AlliancePartner alliancePartner) {
        try {
            Method method = AlliancePartnerResource.class.getMethod("editAlliancePartner", SecurityContext.class,
                    Integer.class, AlliancePartner.class);
            return (AlliancePartner) method.invoke(resource, securityContext, alliancePartnerId, alliancePartner);
        } catch (NoSuchMethodException e) {
            throw new AssertionError(
                    "Expected AlliancePartnerResource.editAlliancePartner(SecurityContext, Integer, AlliancePartner) to exist",
                    e);
        } catch (IllegalAccessException e) {
            throw new AssertionError("Unable to access AlliancePartnerResource.editAlliancePartner", e);
        } catch (InvocationTargetException e) {
            Throwable cause = e.getCause();
            if (cause instanceof RuntimeException runtimeException) {
                throw runtimeException;
            }
            throw new AssertionError("AlliancePartnerResource.editAlliancePartner threw checked exception", cause);
        }
    }

    private Invocation findInvocationByMethodName(Object mock, String methodName) {
        return mockingDetails(mock).getInvocations().stream()
                .filter(invocation -> invocation.getMethod().getName().equals(methodName))
                .findFirst()
                .orElse(null);
    }
}