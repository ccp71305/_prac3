package com.inttra.mercury.alliancepartner.services;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.mockingDetails;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.io.ByteArrayOutputStream;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.inttra.mercury.alliancepartner.model.AlliancePartner;
import com.inttra.mercury.alliancepartner.model.AlliancePartnerType;
import com.inttra.mercury.alliancepartner.model.Partnership;
import com.inttra.mercury.alliancepartner.persistance.AlliancePartnerDao;
import com.inttra.mercury.audittrail.service.AuditTrailService;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.service.provider.mercury.MercuryCompanyService;

import jakarta.ws.rs.WebApplicationException;
import org.mockito.invocation.Invocation;

@ExtendWith(MockitoExtension.class)
class AlliancePartnerServiceTest {

    @Mock
    private AlliancePartnerDao alliancePartnerDao;

    @Mock
    private InttraPrincipal inttraPrincipal;

    @Mock
    private MercuryCompanyService mercuryCompanyService;

    @Mock
    private AuditTrailService auditTrailService;

    private AlliancePartnerService service;

    @BeforeEach
    void setUp() {
        service = new AlliancePartnerService(alliancePartnerDao, mercuryCompanyService, auditTrailService);
    }

    @Test
    void getAlliancePartnerDao_returnsInjectedDao() {
        assertSame(alliancePartnerDao, service.getAlliancePartnerDao());
    }

    @Test
    void getAlliancePartner_returnsDaoResult() {
        AlliancePartner expected = new AlliancePartner();
        expected.setId(200);
        when(alliancePartnerDao.getAlliancePartner(200)).thenReturn(expected);

        AlliancePartner actual = service.getAlliancePartner(200);

        assertSame(expected, actual);
        verify(alliancePartnerDao).getAlliancePartner(200);
    }

    @Test
    void getAlliancePartnerDataToExport_returnsWorkbookStream() throws Exception {
        AlliancePartner exportPartner = new AlliancePartner();
        exportPartner.setId(10);
        exportPartner.setAlliancePartnerType(AlliancePartnerType.RESELLER.getValue());
        NetworkParticipant networkParticipant = new NetworkParticipant();
        networkParticipant.setInttraCompanyId(500123);
        networkParticipant.setName("Oceanic Logistics");
        exportPartner.setNetworkParticipant(networkParticipant);
        when(alliancePartnerDao.exportAlliancePartners(Arrays.asList(10))).thenReturn(Arrays.asList(exportPartner));

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        service.getAlliancePartnerDataToExport(Arrays.asList(10)).write(outputStream);

        assertTrue(outputStream.size() > 0);
        verify(alliancePartnerDao).exportAlliancePartners(Arrays.asList(10));
    }

    @Test
    void searchAlliancePartner_returnsDaoResult() {
        AlliancePartner first = new AlliancePartner();
        first.setId(11);
        AlliancePartner second = new AlliancePartner();
        second.setId(12);
        List<AlliancePartner> expected = Arrays.asList(first, second);
        when(alliancePartnerDao.searchAlliancePartner(222, "Blue Water", "US", "Seattle", null, null)).thenReturn(expected);

        List<AlliancePartner> actual = service.searchAlliancePartner(222, "Blue Water", "US", "Seattle", null, null);

        assertSame(expected, actual);
        verify(alliancePartnerDao).searchAlliancePartner(222, "Blue Water", "US", "Seattle", null, null);
    }

    @Test
    void searchAlliancePartner_handlesPartialFilters() {
        List<AlliancePartner> expected = Arrays.asList();
        when(alliancePartnerDao.searchAlliancePartner(null, null, "SG", null, null, null)).thenReturn(expected);

        List<AlliancePartner> actual = service.searchAlliancePartner(null, null, "SG", null, null, null);

        assertSame(expected, actual);
        verify(alliancePartnerDao).searchAlliancePartner(null, null, "SG", null, null, null);
    }

    @Test
    void searchAlliancePartner_handlesNameOnlyFilter() {
        List<AlliancePartner> expected = Arrays.asList();
        when(alliancePartnerDao.searchAlliancePartner(null, "Harbor", null, null, null, null)).thenReturn(expected);

        List<AlliancePartner> actual = service.searchAlliancePartner(null, "Harbor", null, null, null, null);

        assertSame(expected, actual);
        verify(alliancePartnerDao).searchAlliancePartner(null, "Harbor", null, null, null, null);
    }

    @Test
    void searchAlliancePartner_handlesCityOnlyFilter() {
        List<AlliancePartner> expected = Arrays.asList();
        when(alliancePartnerDao.searchAlliancePartner(null, null, null, "Dubai", null, null)).thenReturn(expected);

        List<AlliancePartner> actual = service.searchAlliancePartner(null, null, null, "Dubai", null, null);

        assertSame(expected, actual);
        verify(alliancePartnerDao).searchAlliancePartner(null, null, null, "Dubai", null, null);
    }

    @Test
    void searchAlliancePartner_throwsWhenAllCriteriaMissing() {
        assertThrows(WebApplicationException.class,
                () -> service.searchAlliancePartner(null, null, null, null, null, null));
    }

    @Test
    void mapPartners_delegatesAlliancePartnerIdPayloadAndUserToDao() {
        AlliancePartner alliancePartner = mapPartnersPayload();
        AlliancePartner existingPartner = existingAlliancePartner(1, 101);
        AlliancePartner refreshedPartner = new AlliancePartner();
        refreshedPartner.setId(1);
        when(inttraPrincipal.calcFullName()).thenReturn("Test User");
        stubActiveParticipants(202, 303, 404);
        when(alliancePartnerDao.getAlliancePartner(1)).thenReturn(existingPartner, refreshedPartner);

        AlliancePartner actual = invokeMapPartners(1, alliancePartner, inttraPrincipal);

        Invocation invocation = findInvocationByMethodName(alliancePartnerDao, "mapPartners");
        assertNotNull(invocation,
                "Expected AlliancePartnerDao.mapPartners(Integer, AlliancePartner, String) to be invoked");
        assertSame(refreshedPartner, actual);
        assertEquals(Integer.valueOf(1), invocation.getArgument(0));
        assertSame(alliancePartner, invocation.getArgument(1));
        assertEquals("Test User", invocation.getArgument(2));
        verify(auditTrailService).addAuditTrails(any());
    }

    @Test
    void mapPartners_removesDuplicatesAndKeepsSameParticipantObjects() {
        NetworkParticipant first = participantWithId(202);
        NetworkParticipant duplicate = participantWithId(202);
        NetworkParticipant third = participantWithId(303);

        AlliancePartner alliancePartner = new AlliancePartner();
        alliancePartner.setId(1);
        alliancePartner.setAssociatedNetworkParticipants(Arrays.asList(first, duplicate, third));

        AlliancePartner existingPartner = existingAlliancePartner(1, 101);
        AlliancePartner refreshedPartner = new AlliancePartner();
        refreshedPartner.setId(1);
        when(inttraPrincipal.calcFullName()).thenReturn("Test User");
        stubActiveParticipants(202, 303);
        when(alliancePartnerDao.getAlliancePartner(1)).thenReturn(existingPartner, refreshedPartner);

        AlliancePartner actual = invokeMapPartners(1, alliancePartner, inttraPrincipal);

        assertSame(refreshedPartner, actual);
        assertEquals(2, alliancePartner.getAssociatedNetworkParticipants().size());
        assertSame(first, alliancePartner.getAssociatedNetworkParticipants().get(0));
        assertSame(third, alliancePartner.getAssociatedNetworkParticipants().get(1));
        verify(alliancePartnerDao).mapPartners(1, alliancePartner, "Test User");
    }

    @Test
    void mapPartners_throwsWhenParticipantAlreadyMappedToExistingPartner() {
        AlliancePartner alliancePartner = new AlliancePartner();
        alliancePartner.setId(1);
        alliancePartner.setAssociatedNetworkParticipants(Arrays.asList(participantWithId(202), participantWithId(303)));

        AlliancePartner existingPartner = existingAlliancePartner(1, 101);
        existingPartner.setAssociatedNetworkParticipants(Arrays.asList(participantWithId(202), participantWithId(404)));
        when(alliancePartnerDao.getAlliancePartner(1)).thenReturn(existingPartner);

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> invokeMapPartners(1, alliancePartner, inttraPrincipal));

        assertEquals(400, exception.getResponse().getStatus());
        assertTrue(exception.getMessage().contains("already mapped"));
        verify(alliancePartnerDao, never()).mapPartners(1, alliancePartner, "Test User");
    }

    @Test
    void demapPartners_delegatesToDao_whenParticipantMapped() {
        AlliancePartner existing = new AlliancePartner();
        existing.setId(1);
        AlliancePartner refreshed = new AlliancePartner();
        refreshed.setId(1);
        when(alliancePartnerDao.getAlliancePartner(1)).thenReturn(existing, refreshed);
        when(alliancePartnerDao.getMappedAlliancePartnerIdsByNetworkParticipantId(202)).thenReturn(Arrays.asList(1));

        AlliancePartner actual = service.demapPartners(1, 202, inttraPrincipal);

        assertSame(refreshed, actual);
        verify(alliancePartnerDao).demapPartners(1, 202);
        verify(auditTrailService).addAuditTrails(any());
    }

    @Test
    void demapPartners_throwsWhenParticipantIsNotMapped() {
        AlliancePartner existing = new AlliancePartner();
        existing.setId(1);
        when(alliancePartnerDao.getAlliancePartner(1)).thenReturn(existing);
        when(alliancePartnerDao.getMappedAlliancePartnerIdsByNetworkParticipantId(202)).thenReturn(Arrays.asList(2, 3));

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> service.demapPartners(1, 202, inttraPrincipal));

        assertEquals(400, exception.getResponse().getStatus());
        verify(alliancePartnerDao, never()).demapPartners(1, 202);
    }

    @Test
    void demapPartners_throwsWhenAlliancePartnerIdInvalid() {
        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> service.demapPartners(0, 202, inttraPrincipal));

        assertEquals(400, exception.getResponse().getStatus());
        verify(alliancePartnerDao, never()).demapPartners(0, 202);
    }

    @Test
    void demapPartners_throwsWhenAlliancePartnerIdNull() {
        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> service.demapPartners(null, 202, inttraPrincipal));

        assertEquals(400, exception.getResponse().getStatus());
    }

    @Test
    void demapPartners_throwsWhenNetworkParticipantIdInvalid() {
        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> service.demapPartners(1, 0, inttraPrincipal));

        assertEquals(400, exception.getResponse().getStatus());
        verify(alliancePartnerDao, never()).demapPartners(1, 0);
    }

    @Test
    void demapPartners_throwsWhenNetworkParticipantIdNull() {
        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> service.demapPartners(1, null, inttraPrincipal));

        assertEquals(400, exception.getResponse().getStatus());
    }

    @Test
    void demapPartners_throwsWhenAlliancePartnerNotFound() {
        when(alliancePartnerDao.getAlliancePartner(1)).thenReturn(null);

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> service.demapPartners(1, 202, inttraPrincipal));

        assertEquals(400, exception.getResponse().getStatus());
        verify(alliancePartnerDao, never()).demapPartners(1, 202);
    }

    @Test
    void demapPartners_throwsWhenMappedIdsAreNull() {
        AlliancePartner existing = new AlliancePartner();
        existing.setId(1);
        when(alliancePartnerDao.getAlliancePartner(1)).thenReturn(existing);
        when(alliancePartnerDao.getMappedAlliancePartnerIdsByNetworkParticipantId(202)).thenReturn(null);

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> service.demapPartners(1, 202, inttraPrincipal));

        assertEquals(400, exception.getResponse().getStatus());
        verify(alliancePartnerDao, never()).demapPartners(1, 202);
    }

    @Test
    void demapPartners_throwsWhenMappedIdsAreEmpty() {
        AlliancePartner existing = new AlliancePartner();
        existing.setId(1);
        when(alliancePartnerDao.getAlliancePartner(1)).thenReturn(existing);
        when(alliancePartnerDao.getMappedAlliancePartnerIdsByNetworkParticipantId(202)).thenReturn(Arrays.asList());

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> service.demapPartners(1, 202, inttraPrincipal));

        assertEquals(400, exception.getResponse().getStatus());
        verify(alliancePartnerDao, never()).demapPartners(1, 202);
    }

    @Test
    void mapPartners_throwsWhenPathAndPayloadIdDoNotMatch() {
        AlliancePartner payload = mapPartnersPayload();
        payload.setId(99);

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> invokeMapPartners(1, payload, inttraPrincipal));

        assertEquals(400, exception.getResponse().getStatus());
        verify(alliancePartnerDao, never()).mapPartners(1, payload, "Test User");
    }

    @Test
    void mapPartners_throwsWhenAlliancePartnerIdNull() {
        AlliancePartner payload = mapPartnersPayload();

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> invokeMapPartners(null, payload, inttraPrincipal));

        assertEquals(400, exception.getResponse().getStatus());
    }

    @Test
    void mapPartners_throwsWhenPayloadNull() {
        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> invokeMapPartners(1, null, inttraPrincipal));

        assertEquals(400, exception.getResponse().getStatus());
    }

    @Test
    void mapPartners_throwsWhenPayloadIdNull() {
        AlliancePartner payload = mapPartnersPayload();
        payload.setId(null);

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> invokeMapPartners(1, payload, inttraPrincipal));

        assertEquals(400, exception.getResponse().getStatus());
    }

    @Test
    void mapPartners_throwsWhenAlliancePartnerNotFound() {
        AlliancePartner payload = mapPartnersPayload();
        when(alliancePartnerDao.getAlliancePartner(1)).thenReturn(null);

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> invokeMapPartners(1, payload, inttraPrincipal));

        assertEquals(400, exception.getResponse().getStatus());
        verify(alliancePartnerDao, never()).mapPartners(1, payload, "Test User");
    }

    @Test
    void mapPartners_throwsWhenAssociatedParticipantsMissing() {
        AlliancePartner payload = new AlliancePartner();
        payload.setId(1);
        AlliancePartner existing = existingAlliancePartner(1, 101);
        when(alliancePartnerDao.getAlliancePartner(1)).thenReturn(existing);

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> invokeMapPartners(1, payload, inttraPrincipal));

        assertEquals(400, exception.getResponse().getStatus());
        verify(alliancePartnerDao, never()).mapPartners(1, payload, "Test User");
    }

    @Test
    void mapPartners_throwsWhenAssociatedParticipantsEmpty() {
        AlliancePartner payload = new AlliancePartner();
        payload.setId(1);
        payload.setAssociatedNetworkParticipants(Arrays.asList());
        AlliancePartner existing = existingAlliancePartner(1, 101);
        when(alliancePartnerDao.getAlliancePartner(1)).thenReturn(existing);

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> invokeMapPartners(1, payload, inttraPrincipal));

        assertEquals(400, exception.getResponse().getStatus());
        verify(alliancePartnerDao, never()).mapPartners(1, payload, "Test User");
    }

    @Test
    void mapPartners_throwsWhenAssociatedParticipantIdInvalid() {
        AlliancePartner payload = mapPartnersPayload();
        payload.getAssociatedNetworkParticipants().get(0).setId(0);
        AlliancePartner existing = existingAlliancePartner(1, 101);
        when(alliancePartnerDao.getAlliancePartner(1)).thenReturn(existing);

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> invokeMapPartners(1, payload, inttraPrincipal));

        assertEquals(400, exception.getResponse().getStatus());
        verify(alliancePartnerDao, never()).mapPartners(1, payload, "Test User");
    }

    @Test
    void mapPartners_throwsWhenAssociatedParticipantSameAsPrimary() {
        AlliancePartner payload = mapPartnersPayload();
        payload.getAssociatedNetworkParticipants().get(0).setId(101);
        AlliancePartner existing = existingAlliancePartner(1, 101);
        when(alliancePartnerDao.getAlliancePartner(1)).thenReturn(existing);

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> invokeMapPartners(1, payload, inttraPrincipal));

        assertEquals(400, exception.getResponse().getStatus());
        verify(alliancePartnerDao, never()).mapPartners(1, payload, "Test User");
    }

    @Test
    void mapPartners_throwsWhenIncomingParticipantNotFound() {
        AlliancePartner payload = mapPartnersPayload();
        AlliancePartner existing = existingAlliancePartner(1, 101);
        when(alliancePartnerDao.getAlliancePartner(1)).thenReturn(existing);
        when(mercuryCompanyService.getNetworkParticipantById(202)).thenReturn(null);

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> invokeMapPartners(1, payload, inttraPrincipal));

        assertEquals(400, exception.getResponse().getStatus());
        verify(alliancePartnerDao, never()).mapPartners(1, payload, "Test User");
    }

    @Test
    void mapPartners_throwsWhenIncomingParticipantInactive() {
        AlliancePartner payload = mapPartnersPayload();
        AlliancePartner existing = existingAlliancePartner(1, 101);
        NetworkParticipant inactive = participantWithId(202);
        inactive.setStatus("Inactive");
        inactive.setName("Company202");
        inactive.setInttraCompanyId(1202);
        when(alliancePartnerDao.getAlliancePartner(1)).thenReturn(existing);
        when(mercuryCompanyService.getNetworkParticipantById(202)).thenReturn(inactive);

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> invokeMapPartners(1, payload, inttraPrincipal));

        assertEquals(400, exception.getResponse().getStatus());
        verify(alliancePartnerDao, never()).mapPartners(1, payload, "Test User");
    }

    @Test
    void mapPartners_allowsNonOverlappingExistingAssociatedParticipants() {
        AlliancePartner payload = new AlliancePartner();
        payload.setId(1);
        payload.setAssociatedNetworkParticipants(Arrays.asList(participantWithId(202)));

        AlliancePartner existing = existingAlliancePartner(1, 101);
        existing.setAssociatedNetworkParticipants(Arrays.asList(participantWithId(999)));
        AlliancePartner refreshed = new AlliancePartner();
        refreshed.setId(1);
        when(inttraPrincipal.calcFullName()).thenReturn("Test User");
        stubActiveParticipants(202);
        when(alliancePartnerDao.getAlliancePartner(1)).thenReturn(existing, refreshed);

        AlliancePartner actual = invokeMapPartners(1, payload, inttraPrincipal);

        assertSame(refreshed, actual);
        verify(alliancePartnerDao).mapPartners(1, payload, "Test User");
    }

    @Test
    void mapPartners_allowsEmptyExistingAssociatedParticipants() {
        AlliancePartner payload = new AlliancePartner();
        payload.setId(1);
        payload.setAssociatedNetworkParticipants(Arrays.asList(participantWithId(202)));

        AlliancePartner existing = existingAlliancePartner(1, 101);
        existing.setAssociatedNetworkParticipants(Arrays.asList());
        AlliancePartner refreshed = new AlliancePartner();
        refreshed.setId(1);
        when(inttraPrincipal.calcFullName()).thenReturn("Test User");
        stubActiveParticipants(202);
        when(alliancePartnerDao.getAlliancePartner(1)).thenReturn(existing, refreshed);

        AlliancePartner actual = invokeMapPartners(1, payload, inttraPrincipal);

        assertSame(refreshed, actual);
        verify(alliancePartnerDao).mapPartners(1, payload, "Test User");
        verify(auditTrailService).addAuditTrails(any());
    }

    @Test
    void createAlliancePartner_populatesAuditFieldsAndDelegatesToDao() {
        AlliancePartner payload = new AlliancePartner();
        payload.setId(99);
        when(inttraPrincipal.calcFullName()).thenReturn("Test User");

        AlliancePartner expected = new AlliancePartner();
        expected.setId(501);
        when(alliancePartnerDao.insertAlliancePartner(payload)).thenReturn(expected);
        when(alliancePartnerDao.getAlliancePartner(99)).thenReturn(expected);

        AlliancePartner actual = service.createAlliancePartner(payload, inttraPrincipal);

        assertSame(expected, actual);
        assertEquals(99, payload.getId());
        assertEquals("Test User", payload.getCreatedBy());
        assertEquals("Test User", payload.getUpdatedBy());
        assertNotNull(payload.getCreatedOn());
        assertNotNull(payload.getUpdatedOn());
        assertEquals(payload.getCreatedOn(), payload.getUpdatedOn());
        verify(alliancePartnerDao).insertAlliancePartner(payload);
        verify(auditTrailService).addAuditTrails(any());
    }

    @Test
    void createAlliancePartner_overwritesExistingAuditFields() {
        AlliancePartner payload = new AlliancePartner();
        payload.setId(77);
        payload.setCreatedBy("Old User");
        payload.setUpdatedBy("Old User");
        when(inttraPrincipal.calcFullName()).thenReturn("New User");
        when(alliancePartnerDao.insertAlliancePartner(payload)).thenReturn(payload);
        when(alliancePartnerDao.getAlliancePartner(77)).thenReturn(payload);

        AlliancePartner actual = service.createAlliancePartner(payload, inttraPrincipal);

        assertSame(payload, actual);
        assertEquals("New User", payload.getCreatedBy());
        assertEquals("New User", payload.getUpdatedBy());
        assertNotNull(payload.getCreatedOn());
        assertNotNull(payload.getUpdatedOn());
    }

    @Test
    void editAlliancePartner_normalizesTypeAndDelegatesToDao() {
        AlliancePartner payload = new AlliancePartner();
        payload.setId(12);
        payload.setAlliancePartnerType("  intermediary  ");
        when(inttraPrincipal.calcFullName()).thenReturn("Test User");

        AlliancePartner existing = new AlliancePartner();
        existing.setId(12);
        existing.setAlliancePartnerType(AlliancePartnerType.RESELLER.getValue());
        NetworkParticipant primaryNetworkParticipant = new NetworkParticipant();
        primaryNetworkParticipant.setId(77);
        existing.setNetworkParticipant(primaryNetworkParticipant);

        AlliancePartner refreshed = new AlliancePartner();
        refreshed.setId(12);
        refreshed.setAlliancePartnerType(AlliancePartnerType.INTERMEDIARY.getValue());
        when(alliancePartnerDao.getAlliancePartner(12)).thenReturn(existing);
        when(alliancePartnerDao.findAlliancePartnerByNetworkParticipantIdAndType(77,
            AlliancePartnerType.INTERMEDIARY.getValue())).thenReturn(null);
        when(alliancePartnerDao.editAlliancePartner(12, payload, "Test User")).thenReturn(refreshed);

        AlliancePartner actual = invokeEditAlliancePartner(12, payload, inttraPrincipal);

        assertSame(refreshed, actual);
        Invocation invocation = findInvocationByMethodName(alliancePartnerDao, "editAlliancePartner");
        assertNotNull(invocation,
                "Expected AlliancePartnerDao.editAlliancePartner(Integer, AlliancePartner, String) to be invoked");
        assertEquals(Integer.valueOf(12), invocation.getArgument(0));
        assertSame(payload, invocation.getArgument(1));
        assertEquals("Test User", invocation.getArgument(2));
        assertEquals(AlliancePartnerType.INTERMEDIARY.getValue(), payload.getAlliancePartnerType());
        verify(auditTrailService).addAuditTrails(any());
    }

    @Test
    void editAlliancePartner_throwsWhenPathAndPayloadIdDoNotMatch() {
        AlliancePartner payload = new AlliancePartner();
        payload.setId(99);
        payload.setAlliancePartnerType("Reseller");

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> invokeEditAlliancePartner(1, payload, inttraPrincipal));

        assertEquals(400, exception.getResponse().getStatus());
        verify(alliancePartnerDao, never()).getAlliancePartner(1);
    }

    @Test
    void editAlliancePartner_throwsWhenTypeMissingNull() {
        AlliancePartner payload = new AlliancePartner();
        payload.setId(1);
        payload.setAlliancePartnerType(null);

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> invokeEditAlliancePartner(1, payload, inttraPrincipal));

        assertEquals(400, exception.getResponse().getStatus());
        verify(alliancePartnerDao, never()).getAlliancePartner(1);
    }

    @Test
    void editAlliancePartner_throwsWhenTypeBlank() {
        AlliancePartner payload = new AlliancePartner();
        payload.setId(1);
        payload.setAlliancePartnerType("   ");

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> invokeEditAlliancePartner(1, payload, inttraPrincipal));

        assertEquals(400, exception.getResponse().getStatus());
        verify(alliancePartnerDao, never()).getAlliancePartner(1);
    }

    @Test
    void editAlliancePartner_throwsWhenTypeInvalid() {
        AlliancePartner payload = new AlliancePartner();
        payload.setId(1);
        payload.setAlliancePartnerType("invalid-type");

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> invokeEditAlliancePartner(1, payload, inttraPrincipal));

        assertEquals(400, exception.getResponse().getStatus());
        verify(alliancePartnerDao, never()).getAlliancePartner(1);
    }

    @Test
    void editAlliancePartner_throwsWhenAlliancePartnerNotFound() {
        AlliancePartner payload = new AlliancePartner();
        payload.setId(1);
        payload.setAlliancePartnerType("Reseller");
        when(alliancePartnerDao.getAlliancePartner(1)).thenReturn(null);

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> invokeEditAlliancePartner(1, payload, inttraPrincipal));

        assertEquals(400, exception.getResponse().getStatus());
    }

    @Test
    void editAlliancePartner_throwsWhenAlliancePartnerIdNull() {
        AlliancePartner payload = new AlliancePartner();
        payload.setId(null);
        payload.setAlliancePartnerType("Reseller");

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> invokeEditAlliancePartner(null, payload, inttraPrincipal));

        assertEquals(400, exception.getResponse().getStatus());
        verify(alliancePartnerDao, never()).getAlliancePartner(null);
    }

    @Test
    void editAlliancePartner_throwsWhenAlliancePartnerIdInvalid() {
        AlliancePartner payload = new AlliancePartner();
        payload.setId(0);
        payload.setAlliancePartnerType("Reseller");

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> invokeEditAlliancePartner(0, payload, inttraPrincipal));

        assertEquals(400, exception.getResponse().getStatus());
        verify(alliancePartnerDao, never()).getAlliancePartner(0);
    }

    @Test
    void editAlliancePartner_throwsWhenPayloadNull() {
        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> invokeEditAlliancePartner(1, null, inttraPrincipal));

        assertEquals(400, exception.getResponse().getStatus());
        verify(alliancePartnerDao, never()).getAlliancePartner(1);
    }

    @Test
    void editAlliancePartner_throwsWhenPayloadIdNull() {
        AlliancePartner payload = new AlliancePartner();
        payload.setId(null);
        payload.setAlliancePartnerType("Reseller");

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> invokeEditAlliancePartner(1, payload, inttraPrincipal));

        assertEquals(400, exception.getResponse().getStatus());
        verify(alliancePartnerDao, never()).getAlliancePartner(1);
    }

    @Test
    void editAlliancePartner_throwsWhenTypeUnchanged() {
        AlliancePartner payload = new AlliancePartner();
        payload.setId(1);
        payload.setAlliancePartnerType("Reseller");

        AlliancePartner existing = new AlliancePartner();
        existing.setId(1);
        existing.setAlliancePartnerType(AlliancePartnerType.RESELLER.getValue());
        when(alliancePartnerDao.getAlliancePartner(1)).thenReturn(existing);

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> invokeEditAlliancePartner(1, payload, inttraPrincipal));

        assertEquals(400, exception.getResponse().getStatus());
        assertTrue(exception.getMessage().contains("No changes detected"));
        verify(alliancePartnerDao, never()).editAlliancePartner(1, payload, null);
    }

    @Test
    void editAlliancePartner_throwsWhenDuplicateAlliancePartnerExistsForType() {
        AlliancePartner payload = new AlliancePartner();
        payload.setId(1);
        payload.setAlliancePartnerType("Intermediary");

        AlliancePartner existing = new AlliancePartner();
        existing.setId(1);
        existing.setAlliancePartnerType(AlliancePartnerType.RESELLER.getValue());
        NetworkParticipant primaryNetworkParticipant = new NetworkParticipant();
        primaryNetworkParticipant.setId(77);
        existing.setNetworkParticipant(primaryNetworkParticipant);

        AlliancePartner duplicate = new AlliancePartner();
        duplicate.setId(2);

        when(alliancePartnerDao.getAlliancePartner(1)).thenReturn(existing);
        when(alliancePartnerDao.findAlliancePartnerByNetworkParticipantIdAndType(77,
                AlliancePartnerType.INTERMEDIARY.getValue())).thenReturn(duplicate);

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> invokeEditAlliancePartner(1, payload, inttraPrincipal));

        assertEquals(400, exception.getResponse().getStatus());
        assertTrue(exception.getMessage().contains("already exists"));
        verify(alliancePartnerDao, never()).editAlliancePartner(1, payload, null);
    }

    @Test
    void getAlliancePartner_returnsNull_whenDaoReturnsNull() {
        when(alliancePartnerDao.getAlliancePartner(404)).thenReturn(null);

        AlliancePartner actual = service.getAlliancePartner(404);

        assertSame(null, actual);
        verify(alliancePartnerDao).getAlliancePartner(404);
    }

    @Test
    void getPartnerships_usesNetworkParticipantIdWhenProvided() {
        Partnership partnership = new Partnership();
        partnership.setPartnerName("Partner A");
        List<Partnership> expected = Arrays.asList(partnership);
        when(alliancePartnerDao.getPartnerships(202)).thenReturn(expected);

        List<Partnership> actual = service.getPartnerships(5001, 202);

        assertSame(expected, actual);
        verify(alliancePartnerDao).getPartnerships(202);
        verify(mercuryCompanyService, never()).getNetworkParticipantByInttraCompanyId(any());
    }

    @Test
    void getPartnerships_resolvesNetworkParticipantIdFromInttraCompanyId() {
        NetworkParticipant networkParticipant = new NetworkParticipant();
        networkParticipant.setId(303);
        Partnership partnership = new Partnership();
        partnership.setPartnerName("Partner B");
        List<Partnership> expected = Arrays.asList(partnership);
        when(mercuryCompanyService.getNetworkParticipantByInttraCompanyId("7001")).thenReturn(networkParticipant);
        when(alliancePartnerDao.getPartnerships(303)).thenReturn(expected);

        List<Partnership> actual = service.getPartnerships(7001, null);

        assertSame(expected, actual);
        verify(mercuryCompanyService).getNetworkParticipantByInttraCompanyId("7001");
        verify(alliancePartnerDao).getPartnerships(303);
    }

    @Test
    void getPartnerships_throwsWhenInttraCompanyIdNotFound() {
        when(mercuryCompanyService.getNetworkParticipantByInttraCompanyId("7001")).thenReturn(null);

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> service.getPartnerships(7001, null));

        assertEquals(400, exception.getResponse().getStatus());
        verify(alliancePartnerDao, never()).getPartnerships(any());
    }

    @Test
    void getPartnerships_throwsWhenResolvedNetworkParticipantIdInvalid() {
        NetworkParticipant networkParticipant = new NetworkParticipant();
        networkParticipant.setId(0);
        when(mercuryCompanyService.getNetworkParticipantByInttraCompanyId("7001")).thenReturn(networkParticipant);

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> service.getPartnerships(7001, null));

        assertEquals(400, exception.getResponse().getStatus());
        verify(alliancePartnerDao, never()).getPartnerships(any());
    }

    @Test
    void getPartnerships_withBothParamsNull_delegatesNullToDao() {
        List<Partnership> expected = Arrays.asList();
        when(alliancePartnerDao.getPartnerships(null)).thenReturn(expected);

        List<Partnership> actual = service.getPartnerships(null, null);

        assertSame(expected, actual);
        verify(alliancePartnerDao).getPartnerships(null);
        verify(mercuryCompanyService, never()).getNetworkParticipantByInttraCompanyId(any());
    }

    @Test
    void findAlliancePartnerByNetworkParticipantIdAndType_delegatesToDao() {
        AlliancePartner expected = new AlliancePartner();
        expected.setId(321);
        when(alliancePartnerDao.findAlliancePartnerByNetworkParticipantIdAndType(77, AlliancePartnerType.RESELLER.getValue()))
                .thenReturn(expected);

        AlliancePartner actual = service.findAlliancePartnerByNetworkParticipantIdAndType(77,
                AlliancePartnerType.RESELLER.getValue());

        assertSame(expected, actual);
        verify(alliancePartnerDao).findAlliancePartnerByNetworkParticipantIdAndType(77,
                AlliancePartnerType.RESELLER.getValue());
    }

    private AlliancePartner invokeMapPartners(Integer alliancePartnerId, AlliancePartner alliancePartner,
            InttraPrincipal principal) {
        try {
            Method method = AlliancePartnerService.class.getMethod("mapPartners", Integer.class, AlliancePartner.class,
                    InttraPrincipal.class);
            return (AlliancePartner) method.invoke(service, alliancePartnerId, alliancePartner, principal);
        } catch (NoSuchMethodException e) {
            throw new AssertionError(
                    "Expected AlliancePartnerService.mapPartners(Integer, AlliancePartner, InttraPrincipal) to exist",
                    e);
        } catch (IllegalAccessException e) {
            throw new AssertionError("Unable to access AlliancePartnerService.mapPartners", e);
        } catch (InvocationTargetException e) {
            Throwable cause = e.getCause();
            if (cause instanceof RuntimeException runtimeException) {
                throw runtimeException;
            }
            throw new AssertionError("AlliancePartnerService.mapPartners threw checked exception", cause);
        }
    }

    private AlliancePartner invokeEditAlliancePartner(Integer alliancePartnerId, AlliancePartner alliancePartner,
            InttraPrincipal principal) {
        try {
            Method method = AlliancePartnerService.class.getMethod("editAlliancePartner", Integer.class,
                    AlliancePartner.class, InttraPrincipal.class);
            return (AlliancePartner) method.invoke(service, alliancePartnerId, alliancePartner, principal);
        } catch (NoSuchMethodException e) {
            throw new AssertionError(
                    "Expected AlliancePartnerService.editAlliancePartner(Integer, AlliancePartner, InttraPrincipal) to exist",
                    e);
        } catch (IllegalAccessException e) {
            throw new AssertionError("Unable to access AlliancePartnerService.editAlliancePartner", e);
        } catch (InvocationTargetException e) {
            Throwable cause = e.getCause();
            if (cause instanceof RuntimeException runtimeException) {
                throw runtimeException;
            }
            throw new AssertionError("AlliancePartnerService.editAlliancePartner threw checked exception", cause);
        }
    }

    private Invocation findInvocationByMethodName(Object mock, String methodName) {
        return mockingDetails(mock).getInvocations().stream()
                .filter(invocation -> invocation.getMethod().getName().equals(methodName))
                .findFirst()
                .orElse(null);
    }

    @Test
    void getAlliancePartnerDataToExport_withNullIdList_callsDaoWithNull() throws Exception {
        AlliancePartner exportPartner = new AlliancePartner();
        exportPartner.setId(10);
        when(alliancePartnerDao.exportAlliancePartners(null)).thenReturn(Arrays.asList(exportPartner));

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        service.getAlliancePartnerDataToExport(null).write(outputStream);

        assertTrue(outputStream.size() > 0);
        verify(alliancePartnerDao).exportAlliancePartners(null);
    }

    @Test
    void getAlliancePartnerDataToExport_withEmptyIdList_callsDaoWithEmpty() throws Exception {
        AlliancePartner exportPartner = new AlliancePartner();
        exportPartner.setId(10);
        when(alliancePartnerDao.exportAlliancePartners(Arrays.asList())).thenReturn(Arrays.asList(exportPartner));

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        service.getAlliancePartnerDataToExport(Arrays.asList()).write(outputStream);

        assertTrue(outputStream.size() > 0);
        verify(alliancePartnerDao).exportAlliancePartners(Arrays.asList());
    }

    @Test
    void getAlliancePartnerDataToExport_withMultipleIds_callsDaoWithIds() throws Exception {
        AlliancePartner exportPartner1 = new AlliancePartner();
        exportPartner1.setId(10);
        AlliancePartner exportPartner2 = new AlliancePartner();
        exportPartner2.setId(11);
        when(alliancePartnerDao.exportAlliancePartners(Arrays.asList(10, 11))).thenReturn(Arrays.asList(exportPartner1, exportPartner2));

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        service.getAlliancePartnerDataToExport(Arrays.asList(10, 11)).write(outputStream);

        assertTrue(outputStream.size() > 0);
        verify(alliancePartnerDao).exportAlliancePartners(Arrays.asList(10, 11));
    }

    private AlliancePartner mapPartnersPayload() {
        AlliancePartner alliancePartner = new AlliancePartner();
        alliancePartner.setId(1);
        alliancePartner.setAssociatedNetworkParticipants(Arrays.asList(
                participantWithId(202),
                participantWithId(303),
                participantWithId(404)));
        return alliancePartner;
    }

    private AlliancePartner existingAlliancePartner(int alliancePartnerId, int networkParticipantId) {
        AlliancePartner alliancePartner = new AlliancePartner();
        alliancePartner.setId(alliancePartnerId);
        alliancePartner.setNetworkParticipant(participantWithId(networkParticipantId));
        return alliancePartner;
    }

    private NetworkParticipant participantWithId(int id) {
        NetworkParticipant participant = new NetworkParticipant();
        participant.setId(id);
        return participant;
    }

    private void stubActiveParticipants(int... participantIds) {
        for (int participantId : participantIds) {
            NetworkParticipant participant = participantWithId(participantId);
            participant.setStatus("Active");
            when(mercuryCompanyService.getNetworkParticipantById(participantId)).thenReturn(participant);
        }
    }
}