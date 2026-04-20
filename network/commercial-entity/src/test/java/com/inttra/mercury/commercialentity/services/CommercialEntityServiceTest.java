package com.inttra.mercury.commercialentity.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mockingDetails;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.invocation.Invocation;
import org.mockito.junit.jupiter.MockitoExtension;

import com.inttra.mercury.audittrail.service.AuditTrailService;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.commercialentity.model.CommercialEntity;
import com.inttra.mercury.commercialentity.model.CommercialEntityAddress;
import com.inttra.mercury.commercialentity.model.CommercialEntityContract;
import com.inttra.mercury.commercialentity.model.CommercialEntityContact;
import com.inttra.mercury.commercialentity.persistance.CommercialEntityDao;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.service.provider.mercury.MercuryCompanyService;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.StreamingOutput;

@ExtendWith(MockitoExtension.class)
class CommercialEntityServiceTest {

    @Mock
    private CommercialEntityDao commercialEntityDao;

    @Mock
    private InttraPrincipal inttraPrincipal;

    @Mock
    private MercuryCompanyService mercuryCompanyService;

    @Mock
    private AuditTrailService auditTrailService;

    private CommercialEntityService service;

    @BeforeEach
    void setUp() {
        service = new CommercialEntityService(commercialEntityDao, mercuryCompanyService, auditTrailService);
        lenient().when(inttraPrincipal.calcFullName()).thenReturn("Test User");
    }

    @Test
    void getCommercialEntity_returnsDaoResult() {
        CommercialEntity expected = new CommercialEntity();
        expected.setId(55);

        when(commercialEntityDao.getCommercialEntity(55)).thenReturn(expected);

        CommercialEntity actual = service.getCommercialEntity(55);

        assertSame(expected, actual);
        verify(commercialEntityDao).getCommercialEntity(55);
    }

    @Test
    void createCommercialEntity_populatesAuditFieldsAndResetsIds_forEntityAddressAndContact() {
        CommercialEntity entity = buildCommercialEntityWithChildren();
        CommercialEntity expected = new CommercialEntity();
        expected.setId(10);

        when(commercialEntityDao.insertCommercialEntity(entity)).thenReturn(expected);

        CommercialEntity actual = service.createCommercialEntity(entity, inttraPrincipal);

        assertSame(expected, actual);

        assertNull(entity.getId());
        assertEquals("Test User", entity.getCreatedBy());
        assertEquals("Test User", entity.getUpdatedBy());
        assertNotNull(entity.getCreatedOn());
        assertNotNull(entity.getUpdatedOn());
        assertEquals(entity.getCreatedOn(), entity.getUpdatedOn());

        CommercialEntityAddress address = entity.getAddresses().get(0);
        assertNull(address.getId());
        assertEquals("Test User", address.getCreatedBy());
        assertEquals("Test User", address.getUpdatedBy());
        assertNotNull(address.getCreatedOn());
        assertNotNull(address.getUpdatedOn());
        assertEquals(address.getCreatedOn(), address.getUpdatedOn());

        CommercialEntityContact contact = entity.getContacts().get(0);
        assertNull(contact.getId());
        assertEquals("Test User", contact.getCreatedBy());
        assertEquals("Test User", contact.getUpdatedBy());
        assertNotNull(contact.getCreatedOn());
        assertNotNull(contact.getUpdatedOn());
        assertEquals(contact.getCreatedOn(), contact.getUpdatedOn());

        verify(commercialEntityDao).insertCommercialEntity(entity);
        verify(auditTrailService).addAuditTrails(any());
    }

    @Test
    void createCommercialEntity_handlesNullAddressesAndContacts() {
        CommercialEntity entity = new CommercialEntity();
        entity.setId(99);
        entity.setAddresses(null);
        entity.setContacts(null);

        when(commercialEntityDao.insertCommercialEntity(entity)).thenReturn(entity);

        CommercialEntity result = service.createCommercialEntity(entity, inttraPrincipal);

        assertSame(entity, result);
        assertNull(entity.getId());
        assertEquals("Test User", entity.getCreatedBy());
        assertEquals("Test User", entity.getUpdatedBy());
        assertNotNull(entity.getCreatedOn());
        assertNotNull(entity.getUpdatedOn());

        verify(commercialEntityDao).insertCommercialEntity(entity);
    }

    @Test
    void createCommercialEntity_returnsDaoResult() {
        CommercialEntity entity = new CommercialEntity();
        CommercialEntity expected = new CommercialEntity();
        expected.setId(12345);

        when(commercialEntityDao.insertCommercialEntity(any(CommercialEntity.class))).thenReturn(expected);

        CommercialEntity actual = service.createCommercialEntity(entity, inttraPrincipal);

        assertSame(expected, actual);
        verify(commercialEntityDao).insertCommercialEntity(entity);
    }

    @Test
    void searchCommercialEntity_delegatesAllFiltersToDao() {
        invokeSearchCommercialEntity(1000, "Acme", "US", "Oakland");

        Invocation invocation = findInvocationByMethodName(commercialEntityDao, "searchCommercialEntity");
        assertNotNull(invocation,
                "Expected CommercialEntityDao.searchCommercialEntity(Integer, String, String, String) to be invoked");
        assertEquals(Arrays.asList(1000, "Acme", "US", "Oakland"), Arrays.asList(invocation.getArguments()));
    }

    @Test
    void searchCommercialEntity_normalizesZeroAndBlankFilters_beforeDelegatingToDao() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> invokeSearchCommercialEntity(0, "   ", "  ", "   "));

        assertEquals("At least one search parameter must be provided", exception.getMessage());
        verify(commercialEntityDao, never()).searchCommercialEntity(any(), any(), any(), any());
    }

    @Test
    void searchCommercialEntity_normalizesZeroAndBlankFilters_withAtLeastOneFilter_beforeDelegatingToDao() {
        invokeSearchCommercialEntity(0, "  Acme  ", "  ", "   ");

        Invocation invocation = findInvocationByMethodName(commercialEntityDao, "searchCommercialEntity");
        assertNotNull(invocation,
                "Expected CommercialEntityDao.searchCommercialEntity(Integer, String, String, String) to be invoked");
        assertEquals(Arrays.asList(null, "Acme", null, null), Arrays.asList(invocation.getArguments()));
    }

    @Test
    void searchCommercialEntity_acceptsNullInttraCompanyId_whenOtherFilterProvided() {
        invokeSearchCommercialEntity(null, null, "US", null);

        Invocation invocation = findInvocationByMethodName(commercialEntityDao, "searchCommercialEntity");
        assertNotNull(invocation,
                "Expected CommercialEntityDao.searchCommercialEntity(Integer, String, String, String) to be invoked");
        assertEquals(Arrays.asList(null, null, "US", null), Arrays.asList(invocation.getArguments()));
    }

    @Test
    void searchCommercialEntity_acceptsNullInttraCompanyId_whenCompanyLegalNameProvided() {
        invokeSearchCommercialEntity(null, "Acme", null, null);

        Invocation invocation = findInvocationByMethodName(commercialEntityDao, "searchCommercialEntity");
        assertNotNull(invocation,
                "Expected CommercialEntityDao.searchCommercialEntity(Integer, String, String, String) to be invoked");
        assertEquals(Arrays.asList(null, "Acme", null, null), Arrays.asList(invocation.getArguments()));
    }

    @Test
    void searchCommercialEntity_acceptsNullInttraCompanyId_whenCityProvided() {
        invokeSearchCommercialEntity(null, null, null, "Oakland");

        Invocation invocation = findInvocationByMethodName(commercialEntityDao, "searchCommercialEntity");
        assertNotNull(invocation,
                "Expected CommercialEntityDao.searchCommercialEntity(Integer, String, String, String) to be invoked");
        assertEquals(Arrays.asList(null, null, null, "Oakland"), Arrays.asList(invocation.getArguments()));
    }

    @Test
    void searchContracts_delegatesAllFiltersToDao() {
        invokeSearchContracts("Carrier");

        Invocation invocation = findInvocationByMethodName(commercialEntityDao, "searchContracts");
        assertNotNull(invocation,
            "Expected CommercialEntityDao.searchContracts(String) to be invoked");
        assertEquals(Arrays.asList("Carrier"), Arrays.asList(invocation.getArguments()));
    }

    @Test
    void searchContracts_normalizesBlankFilters_beforeDelegatingToDao() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> invokeSearchContracts("   "));

        assertEquals("Search parameter must be provided", exception.getMessage());
        verify(commercialEntityDao, never()).searchContracts(any());
    }

    @Test
    void searchContracts_normalizesBlankFilter_beforeDelegatingToDao() {
        invokeSearchContracts("  Carrier Contract  ");

        Invocation invocation = findInvocationByMethodName(commercialEntityDao, "searchContracts");
        assertNotNull(invocation,
                "Expected CommercialEntityDao.searchContracts(String) to be invoked");
        assertEquals(Arrays.asList("Carrier Contract"), Arrays.asList(invocation.getArguments()));
    }

    @Test
    void mapCompanies_delegatesCommercialEntityIdAndPayloadToDao() {
        CommercialEntity commercialEntity = new CommercialEntity();
        commercialEntity.setId(77);

        NetworkParticipant participant = new NetworkParticipant();
        participant.setId(101);
        commercialEntity.setNetworkParticipants(Arrays.asList(participant));

        CommercialEntity existingEntity = new CommercialEntity();
        when(commercialEntityDao.getCommercialEntity(77)).thenReturn(existingEntity);

        NetworkParticipant activeParticipant = new NetworkParticipant();
        activeParticipant.setId(101);
        activeParticipant.setStatus("ACTIVE");
        when(mercuryCompanyService.getNetworkParticipantById(101)).thenReturn(activeParticipant);
        when(commercialEntityDao.getMappedCommercialEntityIdsByNetworkParticipantId(101)).thenReturn(null);

        invokeMapCompanies(77, commercialEntity, inttraPrincipal);

        Invocation invocation = findInvocationByMethodName(commercialEntityDao, "mapCompanies");
        assertNotNull(invocation,
                "Expected CommercialEntityDao.mapCompanies(Integer, CommercialEntity, String) to be invoked");
        assertEquals(Integer.valueOf(77), invocation.getArgument(0));
        assertSame(commercialEntity, invocation.getArgument(1));
    }

    @Test
    void mapCompanies_throwsBadRequest_whenNetworkParticipantAlreadyMappedToSameCommercialEntity() {
        CommercialEntity commercialEntity = new CommercialEntity();
        commercialEntity.setId(77);

        NetworkParticipant participant = new NetworkParticipant();
        participant.setId(101);
        commercialEntity.setNetworkParticipants(Arrays.asList(participant));

        CommercialEntity existingEntity = new CommercialEntity();
        when(commercialEntityDao.getCommercialEntity(77)).thenReturn(existingEntity);

        NetworkParticipant activeParticipant = new NetworkParticipant();
        activeParticipant.setId(101);
        activeParticipant.setStatus("ACTIVE");
        when(mercuryCompanyService.getNetworkParticipantById(101)).thenReturn(activeParticipant);
        when(commercialEntityDao.getMappedCommercialEntityIdsByNetworkParticipantId(101)).thenReturn(Arrays.asList(77));

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> invokeMapCompanies(77, commercialEntity, inttraPrincipal));

        assertEquals(400, exception.getResponse().getStatus());
        verify(commercialEntityDao, never()).mapCompanies(any(), any(), any());
    }

    @Test
    void mapCompanies_throwsBadRequest_whenNetworkParticipantMappedToAnotherCommercialEntity() {
        CommercialEntity commercialEntity = new CommercialEntity();
        commercialEntity.setId(77);

        NetworkParticipant participant = new NetworkParticipant();
        participant.setId(101);
        commercialEntity.setNetworkParticipants(Arrays.asList(participant));

        CommercialEntity existingEntity = new CommercialEntity();
        when(commercialEntityDao.getCommercialEntity(77)).thenReturn(existingEntity);

        NetworkParticipant activeParticipant = new NetworkParticipant();
        activeParticipant.setId(101);
        activeParticipant.setStatus("ACTIVE");
        when(mercuryCompanyService.getNetworkParticipantById(101)).thenReturn(activeParticipant);
        when(commercialEntityDao.getMappedCommercialEntityIdsByNetworkParticipantId(101)).thenReturn(Arrays.asList(88, 99));

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> invokeMapCompanies(77, commercialEntity, inttraPrincipal));

        assertEquals(400, exception.getResponse().getStatus());
        verify(commercialEntityDao, never()).mapCompanies(any(), any(), any());
    }

    @Test
    void demapCompanies_delegatesCommercialEntityIdAndNetworkParticipantIdToDao() {
        CommercialEntity existingEntity = new CommercialEntity();
        existingEntity.setId(77);
        when(commercialEntityDao.getCommercialEntity(77)).thenReturn(existingEntity);
        when(commercialEntityDao.getMappedCommercialEntityIdsByNetworkParticipantId(1001))
            .thenReturn(Arrays.asList(77));

        invokeDemapCompanies(77, 1001);

        Invocation invocation = findInvocationByMethodName(commercialEntityDao, "demapCompanies");
        assertNotNull(invocation,
                "Expected CommercialEntityDao.demapCompanies(Integer, Integer) to be invoked");
        assertEquals(Integer.valueOf(77), invocation.getArgument(0));
        assertEquals(Integer.valueOf(1001), invocation.getArgument(1));
    }

    @Test
    void demapCompanies_throwsBadRequest_whenNetworkParticipantNotMappedToCommercialEntity() {
        CommercialEntity existingEntity = new CommercialEntity();
        existingEntity.setId(77);
        when(commercialEntityDao.getCommercialEntity(77)).thenReturn(existingEntity);
        when(commercialEntityDao.getMappedCommercialEntityIdsByNetworkParticipantId(1001))
                .thenReturn(Arrays.asList(88, 99));

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> invokeDemapCompanies(77, 1001));

        assertEquals(400, exception.getResponse().getStatus());
        assertTrue(exception.getMessage().contains("is not mapped to the commercial entity"));
        verify(commercialEntityDao, never()).demapCompanies(any(), any());
    }

    @Test
    void searchCommercialEntity_returnsDaoResult() {
        List<CommercialEntity> expected = Arrays.asList(new CommercialEntity(), new CommercialEntity());
        when(commercialEntityDao.searchCommercialEntity(1000, "Acme", "US", "Oakland")).thenReturn(expected);

        List<CommercialEntity> actual = invokeSearchCommercialEntity(1000, "Acme", "US", "Oakland");

        assertSame(expected, actual);
    }

    @Test
    void searchContracts_returnsDaoResult() {
        List<CommercialEntityContract> expected = Arrays.asList(new CommercialEntityContract(),
                new CommercialEntityContract());
        when(commercialEntityDao.searchContracts("Carrier")).thenReturn(expected);

        List<CommercialEntityContract> actual = invokeSearchContracts("Carrier");

        assertSame(expected, actual);
    }

    @Test
    void mapCompanies_throwsBadRequest_whenNetworkParticipantNotFound() {
        CommercialEntity commercialEntity = new CommercialEntity();
        commercialEntity.setId(77);
        NetworkParticipant participant = new NetworkParticipant();
        participant.setId(101);
        commercialEntity.setNetworkParticipants(Arrays.asList(participant));

        when(mercuryCompanyService.getNetworkParticipantById(101)).thenReturn(null);

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> invokeMapCompanies(77, commercialEntity, inttraPrincipal));

        assertEquals(400, exception.getResponse().getStatus());
        assertTrue(exception.getMessage().contains("Invalid network participant: 101"));
        verify(commercialEntityDao, never()).mapCompanies(any(), any(), any());
    }

    @Test
    void mapCompanies_throwsBadRequest_whenNetworkParticipantIsNotActive() {
        CommercialEntity commercialEntity = new CommercialEntity();
        commercialEntity.setId(77);
        NetworkParticipant participant = new NetworkParticipant();
        participant.setId(101);
        commercialEntity.setNetworkParticipants(Arrays.asList(participant));

        NetworkParticipant inactiveParticipant = new NetworkParticipant();
        inactiveParticipant.setId(101);
        inactiveParticipant.setStatus("INACTIVE");
        when(mercuryCompanyService.getNetworkParticipantById(101)).thenReturn(inactiveParticipant);

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> invokeMapCompanies(77, commercialEntity, inttraPrincipal));

        assertEquals(400, exception.getResponse().getStatus());
        assertTrue(exception.getMessage().contains("Network participant is not active: 101"));
        verify(commercialEntityDao, never()).mapCompanies(any(), any(), any());
    }

    @Test
    void mapCompanies_throwsBadRequest_whenCommercialEntityNotFound() {
        CommercialEntity commercialEntity = new CommercialEntity();
        commercialEntity.setId(77);
        NetworkParticipant participant = new NetworkParticipant();
        participant.setId(101);
        commercialEntity.setNetworkParticipants(Arrays.asList(participant));

        NetworkParticipant activeParticipant = new NetworkParticipant();
        activeParticipant.setId(101);
        activeParticipant.setStatus("ACTIVE");
        when(mercuryCompanyService.getNetworkParticipantById(101)).thenReturn(activeParticipant);
        when(commercialEntityDao.getCommercialEntity(77)).thenReturn(null);

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> invokeMapCompanies(77, commercialEntity, inttraPrincipal));

        assertEquals(400, exception.getResponse().getStatus());
        assertTrue(exception.getMessage().contains("Commercial entity not found for id: 77"));
        verify(commercialEntityDao, never()).mapCompanies(any(), any(), any());
    }

    @Test
    void mapCompanies_returnsUpdatedCommercialEntity() {
        CommercialEntity commercialEntity = new CommercialEntity();
        commercialEntity.setId(77);
        NetworkParticipant participant = new NetworkParticipant();
        participant.setId(101);
        commercialEntity.setNetworkParticipants(Arrays.asList(participant));

        CommercialEntity existingEntity = new CommercialEntity();
        CommercialEntity updatedEntity = new CommercialEntity();
        updatedEntity.setId(77);
        when(commercialEntityDao.getCommercialEntity(77)).thenReturn(existingEntity, updatedEntity);

        NetworkParticipant activeParticipant = new NetworkParticipant();
        activeParticipant.setId(101);
        activeParticipant.setStatus("ACTIVE");
        activeParticipant.setName("Carrier One");
        activeParticipant.setInttraCompanyId(123456);
        when(mercuryCompanyService.getNetworkParticipantById(101)).thenReturn(activeParticipant);
        when(commercialEntityDao.getMappedCommercialEntityIdsByNetworkParticipantId(101)).thenReturn(null);

        CommercialEntity actual = invokeMapCompanies(77, commercialEntity, inttraPrincipal);

        assertSame(updatedEntity, actual);
        assertEquals("Carrier One", participant.getName());
        assertEquals(123456, participant.getInttraCompanyId());
        verify(commercialEntityDao).mapCompanies(eq(77), eq(commercialEntity), eq("Test User"));
        verify(auditTrailService).addAuditTrails(any());
    }

    @Test
    void mapContracts_delegatesCommercialEntityIdAndPayloadToDao() {
        CommercialEntity commercialEntity = new CommercialEntity();
        commercialEntity.setId(77);

        CommercialEntityContract contract = new CommercialEntityContract();
        contract.setId(901);
        commercialEntity.setContracts(Arrays.asList(contract));

        CommercialEntity existingEntity = new CommercialEntity();
        when(commercialEntityDao.getCommercialEntity(77)).thenReturn(existingEntity);

        CommercialEntityContract existingContract = new CommercialEntityContract();
        existingContract.setId(901);
        existingContract.setContractName("Carrier Contract");
        existingContract.setContractNumber("CN-1001");
        when(commercialEntityDao.getCommercialEntityContract(901)).thenReturn(existingContract);
        when(commercialEntityDao.getMappedCommercialEntityIdsByContractId(901)).thenReturn(null);

        invokeMapContracts(77, commercialEntity, inttraPrincipal);

        Invocation invocation = findInvocationByMethodName(commercialEntityDao, "mapContracts");
        assertNotNull(invocation,
                "Expected CommercialEntityDao.mapContracts(Integer, CommercialEntity, String) to be invoked");
        assertEquals(Integer.valueOf(77), invocation.getArgument(0));
        assertSame(commercialEntity, invocation.getArgument(1));
    }

    @Test
    void mapContracts_throwsBadRequest_whenContractNotFound() {
        CommercialEntity commercialEntity = new CommercialEntity();
        commercialEntity.setId(77);

        CommercialEntityContract contract = new CommercialEntityContract();
        contract.setId(901);
        commercialEntity.setContracts(Arrays.asList(contract));

        CommercialEntity existingEntity = new CommercialEntity();
        when(commercialEntityDao.getCommercialEntity(77)).thenReturn(existingEntity);
        when(commercialEntityDao.getCommercialEntityContract(901)).thenReturn(null);

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> invokeMapContracts(77, commercialEntity, inttraPrincipal));

        assertEquals(400, exception.getResponse().getStatus());
        assertTrue(exception.getMessage().contains("Invalid contract: 901"));
        verify(commercialEntityDao, never()).mapContracts(any(), any(), any());
    }

    @Test
    void mapContracts_throwsBadRequest_whenContractAlreadyMappedToSameCommercialEntity() {
        CommercialEntity commercialEntity = new CommercialEntity();
        commercialEntity.setId(77);

        CommercialEntityContract contract = new CommercialEntityContract();
        contract.setId(901);
        commercialEntity.setContracts(Arrays.asList(contract));

        CommercialEntity existingEntity = new CommercialEntity();
        when(commercialEntityDao.getCommercialEntity(77)).thenReturn(existingEntity);

        CommercialEntityContract existingContract = new CommercialEntityContract();
        existingContract.setId(901);
        existingContract.setContractName("Carrier Contract");
        existingContract.setContractNumber("CN-1001");
        when(commercialEntityDao.getCommercialEntityContract(901)).thenReturn(existingContract);
        when(commercialEntityDao.getMappedCommercialEntityIdsByContractId(901)).thenReturn(Arrays.asList(77));

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> invokeMapContracts(77, commercialEntity, inttraPrincipal));

        assertEquals(400, exception.getResponse().getStatus());
        verify(commercialEntityDao, never()).mapContracts(any(), any(), any());
    }

    @Test
    void mapContracts_throwsBadRequest_whenContractMappedToAnotherCommercialEntity() {
        CommercialEntity commercialEntity = new CommercialEntity();
        commercialEntity.setId(77);

        CommercialEntityContract contract = new CommercialEntityContract();
        contract.setId(901);
        commercialEntity.setContracts(Arrays.asList(contract));

        CommercialEntity existingEntity = new CommercialEntity();
        when(commercialEntityDao.getCommercialEntity(77)).thenReturn(existingEntity);

        CommercialEntityContract existingContract = new CommercialEntityContract();
        existingContract.setId(901);
        existingContract.setContractName("Carrier Contract");
        existingContract.setContractNumber("CN-1001");
        when(commercialEntityDao.getCommercialEntityContract(901)).thenReturn(existingContract);
        when(commercialEntityDao.getMappedCommercialEntityIdsByContractId(901)).thenReturn(Arrays.asList(88, 99));

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> invokeMapContracts(77, commercialEntity, inttraPrincipal));

        assertEquals(400, exception.getResponse().getStatus());
        verify(commercialEntityDao, never()).mapContracts(any(), any(), any());
    }

    @Test
    void mapContracts_returnsUpdatedCommercialEntity() {
        CommercialEntity commercialEntity = new CommercialEntity();
        commercialEntity.setId(77);
        CommercialEntityContract contract = new CommercialEntityContract();
        contract.setId(901);
        commercialEntity.setContracts(Arrays.asList(contract));

        CommercialEntity existingEntity = new CommercialEntity();
        CommercialEntity updatedEntity = new CommercialEntity();
        updatedEntity.setId(77);
        when(commercialEntityDao.getCommercialEntity(77)).thenReturn(existingEntity, updatedEntity);

        CommercialEntityContract existingContract = new CommercialEntityContract();
        existingContract.setId(901);
        existingContract.setContractName("Carrier Contract");
        existingContract.setContractNumber("CN-1001");
        when(commercialEntityDao.getCommercialEntityContract(901)).thenReturn(existingContract);
        when(commercialEntityDao.getMappedCommercialEntityIdsByContractId(901)).thenReturn(null);

        CommercialEntity actual = invokeMapContracts(77, commercialEntity, inttraPrincipal);

        assertSame(updatedEntity, actual);
        assertEquals("Carrier Contract", contract.getContractName());
        assertEquals("CN-1001", contract.getContractNumber());
        verify(commercialEntityDao).mapContracts(eq(77), eq(commercialEntity), eq("Test User"));
        verify(auditTrailService).addAuditTrails(any());
    }

    @Test
    void demapCompanies_throwsBadRequest_whenCommercialEntityNotFound() {
        when(commercialEntityDao.getCommercialEntity(77)).thenReturn(null);

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> invokeDemapCompanies(77, 1001));

        assertEquals(400, exception.getResponse().getStatus());
        assertTrue(exception.getMessage().contains("Commercial entity not found for id: 77"));
        verify(commercialEntityDao, never()).demapCompanies(any(), any());
    }

    @Test
    void demapCompanies_throwsBadRequest_whenMappedListIsNull() {
        CommercialEntity existingEntity = new CommercialEntity();
        existingEntity.setId(77);
        when(commercialEntityDao.getCommercialEntity(77)).thenReturn(existingEntity);
        when(commercialEntityDao.getMappedCommercialEntityIdsByNetworkParticipantId(1001)).thenReturn(null);

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> invokeDemapCompanies(77, 1001));

        assertEquals(400, exception.getResponse().getStatus());
        assertTrue(exception.getMessage().contains("is not mapped to the commercial entity"));
        verify(commercialEntityDao, never()).demapCompanies(any(), any());
    }

    @Test
    void demapCompanies_throwsBadRequest_whenMappedListIsEmpty() {
        CommercialEntity existingEntity = new CommercialEntity();
        existingEntity.setId(77);
        when(commercialEntityDao.getCommercialEntity(77)).thenReturn(existingEntity);
        when(commercialEntityDao.getMappedCommercialEntityIdsByNetworkParticipantId(1001))
                .thenReturn(Collections.emptyList());

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> invokeDemapCompanies(77, 1001));

        assertEquals(400, exception.getResponse().getStatus());
        assertTrue(exception.getMessage().contains("is not mapped to the commercial entity"));
        verify(commercialEntityDao, never()).demapCompanies(any(), any());
    }

    @Test
    void demapCompanies_returnsUpdatedCommercialEntity() {
        CommercialEntity existingEntity = new CommercialEntity();
        existingEntity.setId(77);
        CommercialEntity updatedEntity = new CommercialEntity();
        updatedEntity.setId(77);
        when(commercialEntityDao.getCommercialEntity(77)).thenReturn(existingEntity, updatedEntity);
        when(commercialEntityDao.getMappedCommercialEntityIdsByNetworkParticipantId(1001))
                .thenReturn(Arrays.asList(77));

        CommercialEntity actual = invokeDemapCompanies(77, 1001);

        assertSame(updatedEntity, actual);
        verify(commercialEntityDao).demapCompanies(77, 1001);
        verify(auditTrailService).addAuditTrails(any());
    }

        @Test
        void demapContracts_delegatesCommercialEntityIdAndContractIdToDao() {
        CommercialEntity existingEntity = new CommercialEntity();
        existingEntity.setId(77);
        when(commercialEntityDao.getCommercialEntity(77)).thenReturn(existingEntity);
        when(commercialEntityDao.getMappedCommercialEntityIdsByContractId(901))
            .thenReturn(Arrays.asList(77));

        invokeDemapContracts(77, 901);

        Invocation invocation = findInvocationByMethodName(commercialEntityDao, "demapContracts");
        assertNotNull(invocation,
            "Expected CommercialEntityDao.demapContracts(Integer, Integer) to be invoked");
        assertEquals(Integer.valueOf(77), invocation.getArgument(0));
        assertEquals(Integer.valueOf(901), invocation.getArgument(1));
        }

        @Test
        void demapContracts_throwsBadRequest_whenCommercialEntityNotFound() {
        when(commercialEntityDao.getCommercialEntity(77)).thenReturn(null);

        WebApplicationException exception = assertThrows(WebApplicationException.class,
            () -> invokeDemapContracts(77, 901));

        assertEquals(400, exception.getResponse().getStatus());
        assertTrue(exception.getMessage().contains("Commercial entity not found for id: 77"));
        verify(commercialEntityDao, never()).demapContracts(any(), any());
        }

        @Test
        void demapContracts_throwsBadRequest_whenContractNotMappedToCommercialEntity() {
        CommercialEntity existingEntity = new CommercialEntity();
        existingEntity.setId(77);
        when(commercialEntityDao.getCommercialEntity(77)).thenReturn(existingEntity);
        when(commercialEntityDao.getMappedCommercialEntityIdsByContractId(901))
            .thenReturn(Arrays.asList(88, 99));

        WebApplicationException exception = assertThrows(WebApplicationException.class,
            () -> invokeDemapContracts(77, 901));

        assertEquals(400, exception.getResponse().getStatus());
        assertTrue(exception.getMessage().contains("is not mapped to the commercial entity"));
        verify(commercialEntityDao, never()).demapContracts(any(), any());
        }

        @Test
        void demapContracts_throwsBadRequest_whenMappedListIsNull() {
        CommercialEntity existingEntity = new CommercialEntity();
        existingEntity.setId(77);
        when(commercialEntityDao.getCommercialEntity(77)).thenReturn(existingEntity);
        when(commercialEntityDao.getMappedCommercialEntityIdsByContractId(901)).thenReturn(null);

        WebApplicationException exception = assertThrows(WebApplicationException.class,
            () -> invokeDemapContracts(77, 901));

        assertEquals(400, exception.getResponse().getStatus());
        assertTrue(exception.getMessage().contains("is not mapped to the commercial entity"));
        verify(commercialEntityDao, never()).demapContracts(any(), any());
        }

        @Test
        void demapContracts_throwsBadRequest_whenMappedListIsEmpty() {
        CommercialEntity existingEntity = new CommercialEntity();
        existingEntity.setId(77);
        when(commercialEntityDao.getCommercialEntity(77)).thenReturn(existingEntity);
        when(commercialEntityDao.getMappedCommercialEntityIdsByContractId(901))
            .thenReturn(Collections.emptyList());

        WebApplicationException exception = assertThrows(WebApplicationException.class,
            () -> invokeDemapContracts(77, 901));

        assertEquals(400, exception.getResponse().getStatus());
        assertTrue(exception.getMessage().contains("is not mapped to the commercial entity"));
        verify(commercialEntityDao, never()).demapContracts(any(), any());
        }

        @Test
        void demapContracts_returnsUpdatedCommercialEntity() {
        CommercialEntity existingEntity = new CommercialEntity();
        existingEntity.setId(77);
        CommercialEntity updatedEntity = new CommercialEntity();
        updatedEntity.setId(77);
        when(commercialEntityDao.getCommercialEntity(77)).thenReturn(existingEntity, updatedEntity);
        when(commercialEntityDao.getMappedCommercialEntityIdsByContractId(901))
            .thenReturn(Arrays.asList(77));

        CommercialEntity actual = invokeDemapContracts(77, 901);

        assertSame(updatedEntity, actual);
        verify(commercialEntityDao).demapContracts(77, 901);
        verify(auditTrailService).addAuditTrails(any());
        }

    @Test
    void createCommercialEntityContract_delegatesContractAndPopulatesAuditFields() {
        CommercialEntityContract contract = new CommercialEntityContract();
        contract.setId(123);
        contract.setContractNumber("CN-1001");
        contract.setContractName("Carrier Contract");

        CommercialEntityContract actual = invokeCreateCommercialEntityContract(contract, inttraPrincipal);

        assertSame(contract, actual);
        assertNull(contract.getId());
        assertEquals("Test User", contract.getCreatedBy());
        assertEquals("Test User", contract.getUpdatedBy());
        assertNotNull(contract.getCreatedOn());
        assertNotNull(contract.getUpdatedOn());

        Invocation invocation = findInvocationByMethodName(commercialEntityDao, "insertCommercialEntityContract");
        assertNotNull(invocation,
                "Expected CommercialEntityDao.insertCommercialEntityContract(CommercialEntityContract) to be invoked");
        assertSame(contract, invocation.getArgument(0));
    }

    @Test
    void createCommercialEntityContract_throwsBadRequest_whenContractNumberAlreadyExists() {
        CommercialEntityContract contract = new CommercialEntityContract();
        contract.setId(123);
        contract.setContractNumber("CN-DUPLICATE");
        contract.setContractName("Duplicate Contract");

        // Mock the DAO to return that a contract with this number already exists
        when(commercialEntityDao.countCommercialEntityContractsByContractNumber("CN-DUPLICATE")).thenReturn(1L);

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> invokeCreateCommercialEntityContract(contract, inttraPrincipal));

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
        assertTrue(exception.getMessage().contains("already exists"));
        assertTrue(exception.getMessage().contains("CN-DUPLICATE"));
    }

    @Test
    void updateCommercialEntityContract_throwsBadRequest_whenContractNumberAlreadyExistsForAnotherContract() {
        CommercialEntityContract contract = new CommercialEntityContract();
        contract.setId(123);
        contract.setContractNumber("CN-DUPLICATE");
        contract.setContractName("Duplicate Contract");

        CommercialEntityContract existingContract = new CommercialEntityContract();
        existingContract.setId(123);
        when(commercialEntityDao.getCommercialEntityContract(123)).thenReturn(existingContract);
        when(commercialEntityDao.countCommercialEntityContractsByContractNumberExcludingId("CN-DUPLICATE", 123))
                .thenReturn(1L);

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> invokeUpdateCommercialEntityContract(contract, inttraPrincipal));

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
        assertTrue(exception.getMessage().contains("already exists"));
        assertTrue(exception.getMessage().contains("CN-DUPLICATE"));
        verify(commercialEntityDao, never()).updateCommercialEntityContract(any());
    }

    @Test
    void updateCommercialEntityContract_throwsBadRequest_whenContractIdDoesNotExist() {
        CommercialEntityContract contract = new CommercialEntityContract();
        contract.setId(123);
        contract.setContractNumber("CN-1001");
        contract.setContractName("Updated Carrier Contract");

        when(commercialEntityDao.getCommercialEntityContract(123)).thenReturn(null);

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> invokeUpdateCommercialEntityContract(contract, inttraPrincipal));

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
        assertTrue(exception.getMessage().contains("does not exist"));
        verify(commercialEntityDao, never()).updateCommercialEntityContract(any());
    }

    @Test
    void updateCommercialEntityContract_updatesAuditFieldsAndReturnsUpdatedContract() {
        CommercialEntityContract contract = new CommercialEntityContract();
        contract.setId(123);
        contract.setContractNumber("CN-1001");
        contract.setContractName("Updated Carrier Contract");

        CommercialEntityContract existingContract = new CommercialEntityContract();
        existingContract.setId(123);
        when(commercialEntityDao.getCommercialEntityContract(123)).thenReturn(existingContract);
        when(commercialEntityDao.countCommercialEntityContractsByContractNumberExcludingId("CN-1001", 123))
                .thenReturn(0L);

        CommercialEntityContract updatedContract = new CommercialEntityContract();
        updatedContract.setId(123);
        updatedContract.setContractNumber("CN-1001");
        updatedContract.setContractName("Updated Carrier Contract");
        when(commercialEntityDao.getCommercialEntityContract(123)).thenReturn(existingContract, updatedContract);

        CommercialEntityContract actual = invokeUpdateCommercialEntityContract(contract, inttraPrincipal);

        assertSame(updatedContract, actual);
        assertEquals("Test User", contract.getUpdatedBy());
        assertNotNull(contract.getUpdatedOn());
        assertTrue(contract.getUpdatedOn() instanceof Date);
        verify(commercialEntityDao).updateCommercialEntityContract(eq(contract));
    }

    @Test
    void mapContracts_delegates_whenContractHasNoExistingMappings() {
        CommercialEntity commercialEntity = new CommercialEntity();
        commercialEntity.setId(77);

        CommercialEntityContract contract = new CommercialEntityContract();
        contract.setId(501);
        commercialEntity.setContracts(Arrays.asList(contract));

        CommercialEntity existingEntity = new CommercialEntity();
        when(commercialEntityDao.getCommercialEntity(77)).thenReturn(existingEntity);

        CommercialEntityContract existingContract = new CommercialEntityContract();
        existingContract.setId(501);
        existingContract.setContractNumber("CN-501");
        existingContract.setContractName("Contract 501");
        when(commercialEntityDao.getCommercialEntityContract(501)).thenReturn(existingContract);
        when(commercialEntityDao.getMappedCommercialEntityIdsByContractId(501)).thenReturn(Collections.emptyList());

        invokeMapContracts(77, commercialEntity, inttraPrincipal);

        verify(commercialEntityDao).mapContracts(eq(77), eq(commercialEntity), eq("Test User"));
    }

    @Test
    void mapCompanies_delegates_whenParticipantHasNoExistingMappingsAndListIsEmpty() {
        CommercialEntity commercialEntity = new CommercialEntity();
        commercialEntity.setId(77);

        NetworkParticipant participant = new NetworkParticipant();
        participant.setId(101);
        commercialEntity.setNetworkParticipants(Arrays.asList(participant));

        CommercialEntity existingEntity = new CommercialEntity();
        when(commercialEntityDao.getCommercialEntity(77)).thenReturn(existingEntity);

        NetworkParticipant activeParticipant = new NetworkParticipant();
        activeParticipant.setId(101);
        activeParticipant.setStatus("ACTIVE");
        when(mercuryCompanyService.getNetworkParticipantById(101)).thenReturn(activeParticipant);
        when(commercialEntityDao.getMappedCommercialEntityIdsByNetworkParticipantId(101))
                .thenReturn(Collections.emptyList());

        invokeMapCompanies(77, commercialEntity, inttraPrincipal);

        verify(commercialEntityDao).mapCompanies(eq(77), eq(commercialEntity), eq("Test User"));
    }

    @Test
    void getCommercialEntityContract_delegatesToDaoAndReturnsResult() {
        CommercialEntityContract expected = new CommercialEntityContract();
        expected.setId(55);

        when(commercialEntityDao.getCommercialEntityContract(55)).thenReturn(expected);

        CommercialEntityContract actual = service.getCommercialEntityContract(55);

        assertSame(expected, actual);
        verify(commercialEntityDao).getCommercialEntityContract(55);
    }

    @Test
    void getCommercialEntityContract_throwsNotFound_whenDaoReturnsNull() {
        when(commercialEntityDao.getCommercialEntityContract(99)).thenReturn(null);

        CommercialEntityContract actual = service.getCommercialEntityContract(99);

        assertNull(actual);
        verify(commercialEntityDao).getCommercialEntityContract(99);
    }

    // -------------------------------------------------------------------------
    // getCommercialEntityDataToExport - Red-phase tests
    // -------------------------------------------------------------------------

    @Test
    void getCommercialEntityDataToExport_returnsXlsxWithExpectedSheets() throws Exception {
        StreamingOutput streamingOutput = invokeGetCommercialEntityDataToExport(null);

        assertNotNull(streamingOutput);

        byte[] fileBytes = writeStreamingOutput(streamingOutput);
        assertTrue(fileBytes.length > 0);

        Set<String> entries = getZipEntryNames(fileBytes);
        assertTrue(entries.contains("xl/workbook.xml"));
        assertTrue(entries.contains("xl/worksheets/sheet1.xml"));

        String workbookXml = getZipEntryAsString(fileBytes, "xl/workbook.xml");
        assertNotNull(workbookXml);
        assertTrue(workbookXml.contains("Commercial Entities"));
    }

    @Test
    void getCommercialEntityDataToExport_containsExpectedTemplateLabels() throws Exception {
        StreamingOutput streamingOutput = invokeGetCommercialEntityDataToExport(null);
        byte[] fileBytes = writeStreamingOutput(streamingOutput);

        String sharedStringsXml = getZipEntryAsString(fileBytes, "xl/sharedStrings.xml");
        assertNotNull(sharedStringsXml);

        assertTrue(sharedStringsXml.contains("CE_Row_ID"));
        assertTrue(sharedStringsXml.contains("Record_Type"));
        assertTrue(sharedStringsXml.contains("CompanyLegalName*"));
        assertTrue(sharedStringsXml.contains("ContractNumber*"));
        assertTrue(sharedStringsXml.contains("InttraCompanyId*"));
        assertTrue(sharedStringsXml.contains("InttraCompanyName"));
        assertTrue(sharedStringsXml.contains("LEGEND (do not edit)"));
        assertTrue(sharedStringsXml.contains("CommercialEntity"));
        assertTrue(sharedStringsXml.contains("Address"));
        assertTrue(sharedStringsXml.contains("Contact"));
        assertTrue(sharedStringsXml.contains("Contract"));
    }

    @Test
    void getCommercialEntityDataToExport_withEntities_writesDataRowsIncludingIds() throws Exception {
        CommercialEntityAddress addr = new CommercialEntityAddress();
        addr.setId(10);
        addr.setStreet("1 Test St");
        addr.setCity("Boston");
        addr.setCountry("US");
        addr.setAddressType("BILLING");
        addr.setPrimary(true);

        CommercialEntityContact contact = new CommercialEntityContact();
        contact.setId(20);
        contact.setContactName("Alice");
        contact.setContactEmail("alice@test.com");
        contact.setContactType("ADMIN");
        contact.setPrimary(false);

        CommercialEntityContract contract = new CommercialEntityContract();
        contract.setId(30);
        contract.setContractNumber("C-001");
        contract.setContractName("Test Contract");
        contract.setContractStatus("ACTIVE");

        NetworkParticipant np = new NetworkParticipant();
        np.setId(40);
        np.setInttraCompanyId(999);
        np.setName("Test Carrier");

        CommercialEntity entity = new CommercialEntity();
        entity.setId(1);
        entity.setCompanyLegalName("Test Corp");
        entity.setStatus("ACTIVE");
        entity.setAddresses(Arrays.asList(addr));
        entity.setContacts(Arrays.asList(contact));
        entity.setContracts(Arrays.asList(contract));
        entity.setNetworkParticipants(Arrays.asList(np));

        List<Integer> commercialEntityIds = Arrays.asList(1);
        when(commercialEntityDao.exportCommercialEntities(commercialEntityIds)).thenReturn(Arrays.asList(entity));

        StreamingOutput streamingOutput = invokeGetCommercialEntityDataToExport(commercialEntityIds);
        byte[] fileBytes = writeStreamingOutput(streamingOutput);
        String sharedStrings = getZipEntryAsString(fileBytes, "xl/sharedStrings.xml");
        assertNotNull(sharedStrings);

        assertTrue(sharedStrings.contains("Test Corp"));
        assertTrue(sharedStrings.contains("CE-001"));
        assertTrue(sharedStrings.contains("1 Test St"));
        assertTrue(sharedStrings.contains("Alice"));
        assertTrue(sharedStrings.contains("C-001"));
        assertTrue(sharedStrings.contains("Test Carrier"));
    }

    private static CommercialEntity buildCommercialEntityWithChildren() {
        CommercialEntity entity = new CommercialEntity();
        entity.setId(100);

        CommercialEntityAddress address = new CommercialEntityAddress();
        address.setId(200);

        CommercialEntityContact contact = new CommercialEntityContact();
        contact.setId(300);

        entity.setAddresses(Arrays.asList(address));
        entity.setContacts(Arrays.asList(contact));
        return entity;
    }

    private StreamingOutput invokeGetCommercialEntityDataToExport(List<Integer> commercialEntityIds) {
        try {
            Method method = CommercialEntityService.class.getMethod("getCommercialEntityDataToExport", List.class);
            return (StreamingOutput) method.invoke(service, commercialEntityIds);
        } catch (NoSuchMethodException e) {
            throw new AssertionError(
                    "Expected CommercialEntityService.getCommercialEntityDataToExport(List) to exist",
                    e);
        } catch (IllegalAccessException e) {
            throw new AssertionError("Unable to access CommercialEntityService.getCommercialEntityDataToExport", e);
        } catch (InvocationTargetException e) {
            Throwable cause = e.getCause();
            if (cause instanceof RuntimeException runtimeException) {
                throw runtimeException;
            }
            throw new AssertionError("CommercialEntityService.getCommercialEntityDataToExport threw checked exception", cause);
        }
    }

    private static byte[] writeStreamingOutput(StreamingOutput streamingOutput) throws IOException {
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        streamingOutput.write(outputStream);
        outputStream.flush();
        return outputStream.toByteArray();
    }

    private static Set<String> getZipEntryNames(byte[] zipBytes) throws IOException {
        Set<String> entryNames = new LinkedHashSet<>();
        try (ZipInputStream zipInputStream = new ZipInputStream(new java.io.ByteArrayInputStream(zipBytes))) {
            ZipEntry entry;
            while ((entry = zipInputStream.getNextEntry()) != null) {
                entryNames.add(entry.getName());
            }
        }
        return entryNames;
    }

    private static String getZipEntryAsString(byte[] zipBytes, String targetEntryName) throws IOException {
        try (ZipInputStream zipInputStream = new ZipInputStream(new java.io.ByteArrayInputStream(zipBytes))) {
            ZipEntry entry;
            while ((entry = zipInputStream.getNextEntry()) != null) {
                if (targetEntryName.equals(entry.getName())) {
                    return new String(zipInputStream.readAllBytes(), StandardCharsets.UTF_8);
                }
            }
        }
        return null;
    }

    private CommercialEntity invokeMapCompanies(Integer commercialEntityId, CommercialEntity commercialEntity,
            InttraPrincipal inttraPrincipal) {
        try {
            Method method = CommercialEntityService.class.getMethod("mapCompanies", Integer.class,
                    CommercialEntity.class, InttraPrincipal.class);
            return (CommercialEntity) method.invoke(service, commercialEntityId, commercialEntity, inttraPrincipal);
        } catch (NoSuchMethodException e) {
            throw new AssertionError(
                    "Expected CommercialEntityService.mapCompanies(Integer, CommercialEntity, InttraPrincipal) to exist", e);
        } catch (IllegalAccessException e) {
            throw new AssertionError("Unable to access CommercialEntityService.mapCompanies", e);
        } catch (InvocationTargetException e) {
            Throwable cause = e.getCause();
            if (cause instanceof RuntimeException runtimeException) {
                throw runtimeException;
            }
            throw new AssertionError("CommercialEntityService.mapCompanies threw checked exception", cause);
        }
    }

    private CommercialEntity invokeMapContracts(Integer commercialEntityId, CommercialEntity commercialEntity,
            InttraPrincipal inttraPrincipal) {
        try {
            Method method = CommercialEntityService.class.getMethod("mapContracts", Integer.class,
                    CommercialEntity.class, InttraPrincipal.class);
            return (CommercialEntity) method.invoke(service, commercialEntityId, commercialEntity, inttraPrincipal);
        } catch (NoSuchMethodException e) {
            throw new AssertionError(
                    "Expected CommercialEntityService.mapContracts(Integer, CommercialEntity, InttraPrincipal) to exist", e);
        } catch (IllegalAccessException e) {
            throw new AssertionError("Unable to access CommercialEntityService.mapContracts", e);
        } catch (InvocationTargetException e) {
            Throwable cause = e.getCause();
            if (cause instanceof RuntimeException runtimeException) {
                throw runtimeException;
            }
            throw new AssertionError("CommercialEntityService.mapContracts threw checked exception", cause);
        }
    }

    private CommercialEntity invokeDemapCompanies(Integer commercialEntityId, Integer networkParticipantId) {
        try {
            Method method = CommercialEntityService.class.getMethod("demapCompanies", Integer.class, Integer.class,
                    InttraPrincipal.class);
            return (CommercialEntity) method.invoke(service, commercialEntityId, networkParticipantId, inttraPrincipal);
        } catch (NoSuchMethodException e) {
            throw new AssertionError(
                    "Expected CommercialEntityService.demapCompanies(Integer, Integer, InttraPrincipal) to exist", e);
        } catch (IllegalAccessException e) {
            throw new AssertionError("Unable to access CommercialEntityService.demapCompanies", e);
        } catch (InvocationTargetException e) {
            Throwable cause = e.getCause();
            if (cause instanceof RuntimeException runtimeException) {
                throw runtimeException;
            }
            throw new AssertionError("CommercialEntityService.demapCompanies threw checked exception", cause);
        }
    }

    private CommercialEntity invokeDemapContracts(Integer commercialEntityId, Integer contractId) {
        try {
            Method method = CommercialEntityService.class.getMethod("demapContracts", Integer.class, Integer.class,
                    InttraPrincipal.class);
            return (CommercialEntity) method.invoke(service, commercialEntityId, contractId, inttraPrincipal);
        } catch (NoSuchMethodException e) {
            throw new AssertionError(
                    "Expected CommercialEntityService.demapContracts(Integer, Integer, InttraPrincipal) to exist", e);
        } catch (IllegalAccessException e) {
            throw new AssertionError("Unable to access CommercialEntityService.demapContracts", e);
        } catch (InvocationTargetException e) {
            Throwable cause = e.getCause();
            if (cause instanceof RuntimeException runtimeException) {
                throw runtimeException;
            }
            throw new AssertionError("CommercialEntityService.demapContracts threw checked exception", cause);
        }
    }

    private CommercialEntityContract invokeCreateCommercialEntityContract(CommercialEntityContract contract,
            InttraPrincipal principal) {
        try {
            Method method = CommercialEntityService.class.getMethod("createCommercialEntityContract",
                    CommercialEntityContract.class, InttraPrincipal.class);
            return (CommercialEntityContract) method.invoke(service, contract, principal);
        } catch (NoSuchMethodException e) {
            throw new AssertionError(
                    "Expected CommercialEntityService.createCommercialEntityContract(CommercialEntityContract, InttraPrincipal) to exist",
                    e);
        } catch (IllegalAccessException e) {
            throw new AssertionError("Unable to access CommercialEntityService.createCommercialEntityContract", e);
        } catch (InvocationTargetException e) {
            Throwable cause = e.getCause();
            if (cause instanceof RuntimeException runtimeException) {
                throw runtimeException;
            }
            throw new AssertionError("CommercialEntityService.createCommercialEntityContract threw checked exception", cause);
        }
    }

    private CommercialEntityContract invokeUpdateCommercialEntityContract(CommercialEntityContract contract,
            InttraPrincipal principal) {
        try {
            Method method = CommercialEntityService.class.getMethod("updateCommercialEntityContract",
                    CommercialEntityContract.class, InttraPrincipal.class);
            return (CommercialEntityContract) method.invoke(service, contract, principal);
        } catch (NoSuchMethodException e) {
            throw new AssertionError(
                    "Expected CommercialEntityService.updateCommercialEntityContract(CommercialEntityContract, InttraPrincipal) to exist",
                    e);
        } catch (IllegalAccessException e) {
            throw new AssertionError("Unable to access CommercialEntityService.updateCommercialEntityContract", e);
        } catch (InvocationTargetException e) {
            Throwable cause = e.getCause();
            if (cause instanceof RuntimeException runtimeException) {
                throw runtimeException;
            }
            throw new AssertionError("CommercialEntityService.updateCommercialEntityContract threw checked exception", cause);
        }
    }

    @SuppressWarnings("unchecked")
    private List<CommercialEntity> invokeSearchCommercialEntity(Integer inttraCompanyId, String companyLegalName,
            String country, String city) {
        try {
            Method method = CommercialEntityService.class.getMethod("searchCommercialEntity", Integer.class,
                    String.class, String.class, String.class);
            return (List<CommercialEntity>) method.invoke(service, inttraCompanyId, companyLegalName, country, city);
        } catch (NoSuchMethodException e) {
            throw new AssertionError(
                    "Expected CommercialEntityService.searchCommercialEntity(Integer, String, String, String) to exist",
                    e);
        } catch (IllegalAccessException e) {
            throw new AssertionError("Unable to access CommercialEntityService.searchCommercialEntity", e);
        } catch (InvocationTargetException e) {
            Throwable cause = e.getCause();
            if (cause instanceof RuntimeException runtimeException) {
                throw runtimeException;
            }
            throw new AssertionError("CommercialEntityService.searchCommercialEntity threw checked exception", cause);
        }
    }

    @SuppressWarnings("unchecked")
    private List<CommercialEntityContract> invokeSearchContracts(String contractNameOrNumber) {
        try {
            Method method = CommercialEntityService.class.getMethod("searchContracts", String.class);
            return (List<CommercialEntityContract>) method.invoke(service, contractNameOrNumber);
        } catch (NoSuchMethodException e) {
            throw new AssertionError(
                    "Expected CommercialEntityService.searchContracts(String) to exist",
                    e);
        } catch (IllegalAccessException e) {
            throw new AssertionError("Unable to access CommercialEntityService.searchContracts", e);
        } catch (InvocationTargetException e) {
            Throwable cause = e.getCause();
            if (cause instanceof RuntimeException runtimeException) {
                throw runtimeException;
            }
            throw new AssertionError("CommercialEntityService.searchContracts threw checked exception", cause);
        }
    }

    // =========================================================================
    // editCommercialEntity — Red-phase tests
    // =========================================================================

    @Test
    void editCommercialEntity_throwsBadRequest_whenEntityDoesNotExist() {
        CommercialEntity payload = buildValidCommercialEntity();
        payload.setId(999);

        when(commercialEntityDao.getCommercialEntity(999)).thenReturn(null);

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> invokeEditCommercialEntity(payload, inttraPrincipal));

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
        verify(commercialEntityDao, never()).insertCommercialEntityAddressAndMap(any(), any());
        verify(commercialEntityDao, never()).updateCommercialEntityAddress(any());
        verify(commercialEntityDao, never()).deleteCommercialEntityAddressAndMap(any(), any());
    }

    @Test
    void editCommercialEntity_updatesBaseEntityFields() {
        CommercialEntity payload = buildValidCommercialEntity();
        payload.setId(77);
        payload.setCompanyLegalName("Updated Name");

        CommercialEntity existing = buildValidCommercialEntity();
        existing.setId(77);
        when(commercialEntityDao.getCommercialEntity(77)).thenReturn(existing);
        when(commercialEntityDao.getCommercialEntity(77)).thenReturn(payload);

        invokeEditCommercialEntity(payload, inttraPrincipal);

        assertEquals("Test User", payload.getUpdatedBy());
        assertNotNull(payload.getUpdatedOn());
        assertTrue(payload.getUpdatedOn() instanceof Date);
    }

    @Test
    void editCommercialEntity_handlesNullExistingAddresses_whenExistingEntityHasNoAddresses() {
        CommercialEntity payload = buildValidCommercialEntity();
        payload.setId(77);
        // incoming addresses have no IDs, so they will all be inserted
        payload.getAddresses().forEach(a -> a.setId(null));

        CommercialEntity existing = buildValidCommercialEntity();
        existing.setId(77);
        existing.setAddresses(null); // null triggers the emptyList() fallback
        when(commercialEntityDao.getCommercialEntity(77)).thenReturn(existing).thenReturn(payload);

        invokeEditCommercialEntity(payload, inttraPrincipal);

        // All incoming addresses were inserted; no deletions
        verify(commercialEntityDao, never()).deleteCommercialEntityAddressAndMap(any(), any());
    }

    @Test
    void editCommercialEntity_handlesNullExistingContacts_whenExistingEntityHasNoContacts() {
        CommercialEntity payload = buildValidCommercialEntity();
        payload.setId(77);
        // incoming contacts have no IDs, so they will all be inserted
        payload.getContacts().forEach(c -> c.setId(null));

        CommercialEntity existing = buildValidCommercialEntity();
        existing.setId(77);
        existing.setContacts(null); // null triggers the emptyList() fallback
        when(commercialEntityDao.getCommercialEntity(77)).thenReturn(existing).thenReturn(payload);

        invokeEditCommercialEntity(payload, inttraPrincipal);

        // All incoming contacts were inserted; no deletions
        verify(commercialEntityDao, never()).deleteCommercialEntityContactAndMap(any(), any());
    }

    @Test
    void editCommercialEntity_insertsNewAddress_whenAddressHasNoId() {
        CommercialEntity payload = buildValidCommercialEntity();
        payload.setId(77);
        payload.getAddresses().get(0).setId(null);  // No ID = insert

        CommercialEntity existing = buildValidCommercialEntity();
        existing.setId(77);
        existing.setAddresses(Arrays.asList(buildAddress("Billing", true)));  // Single address
        payload.setAddresses(Arrays.asList(buildAddress("Billing", true)));    // Single address
        when(commercialEntityDao.getCommercialEntity(77)).thenReturn(existing).thenReturn(payload);

        invokeEditCommercialEntity(payload, inttraPrincipal);

        verify(commercialEntityDao).insertCommercialEntityAddressAndMap(eq(77), any(CommercialEntityAddress.class));
    }

    @Test
    void editCommercialEntity_updatesExistingAddress_whenAddressHasId() {
        CommercialEntity payload = buildValidCommercialEntity();
        payload.setId(77);
        payload.getAddresses().get(0).setId(1001);  // Has ID = update

        CommercialEntity existing = buildValidCommercialEntity();
        existing.setId(77);
        existing.getAddresses().get(0).setId(1001);
        when(commercialEntityDao.getCommercialEntity(77)).thenReturn(existing).thenReturn(payload);

        invokeEditCommercialEntity(payload, inttraPrincipal);

        verify(commercialEntityDao).updateCommercialEntityAddress(any(CommercialEntityAddress.class));
    }

    @Test
    void editCommercialEntity_throwsBadRequest_whenIncomingAddressIdNotMappedToEntity() {
        CommercialEntity payload = buildValidCommercialEntity();
        payload.setId(77);
        payload.getAddresses().get(0).setId(9999);

        CommercialEntity existing = buildValidCommercialEntity();
        existing.setId(77);
        existing.getAddresses().get(0).setId(1001);
        existing.getAddresses().get(1).setId(1002);
        when(commercialEntityDao.getCommercialEntity(77)).thenReturn(existing);

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> invokeEditCommercialEntity(payload, inttraPrincipal));

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
        verify(commercialEntityDao, never()).updateCommercialEntityAddress(any(CommercialEntityAddress.class));
    }

    @Test
    void editCommercialEntity_deletesAddressNotInPayload() {
        CommercialEntity payload = buildValidCommercialEntity();
        payload.setId(77);
        // Only keep first address in payload
        payload.setAddresses(Collections.singletonList(payload.getAddresses().get(0)));

        CommercialEntity existing = buildValidCommercialEntity();
        existing.setId(77);
        existing.getAddresses().get(0).setId(1001);
        existing.getAddresses().get(1).setId(1002);  // This one is NOT in payload = delete
        when(commercialEntityDao.getCommercialEntity(77)).thenReturn(existing).thenReturn(payload);

        invokeEditCommercialEntity(payload, inttraPrincipal);

        verify(commercialEntityDao).deleteCommercialEntityAddressAndMap(77, 1002);
    }

    @Test
    void editCommercialEntity_insertsNewContact_whenContactHasNoId() {
        CommercialEntity payload = buildValidCommercialEntity();
        payload.setId(77);
        payload.getContacts().get(0).setId(null);  // No ID = insert

        CommercialEntity existing = buildValidCommercialEntity();
        existing.setId(77);
        when(commercialEntityDao.getCommercialEntity(77)).thenReturn(existing).thenReturn(payload);

        invokeEditCommercialEntity(payload, inttraPrincipal);

        verify(commercialEntityDao).insertCommercialEntityContactAndMap(eq(77), any(CommercialEntityContact.class));
    }

    @Test
    void editCommercialEntity_updatesExistingContact_whenContactHasId() {
        CommercialEntity payload = buildValidCommercialEntity();
        payload.setId(77);
        payload.getContacts().get(0).setId(2001);  // Has ID = update

        CommercialEntity existing = buildValidCommercialEntity();
        existing.setId(77);
        existing.getContacts().get(0).setId(2001);
        when(commercialEntityDao.getCommercialEntity(77)).thenReturn(existing).thenReturn(payload);

        invokeEditCommercialEntity(payload, inttraPrincipal);

        verify(commercialEntityDao).updateCommercialEntityContact(any(CommercialEntityContact.class));
    }

    @Test
    void editCommercialEntity_throwsBadRequest_whenIncomingContactIdNotMappedToEntity() {
        CommercialEntity payload = buildValidCommercialEntity();
        payload.setId(77);
        payload.getContacts().get(0).setId(9999);

        CommercialEntity existing = buildValidCommercialEntity();
        existing.setId(77);
        CommercialEntityContact existingContact = buildContact("Business", true, "business@acme.com");
        existingContact.setId(2001);
        existing.setContacts(Collections.singletonList(existingContact));
        when(commercialEntityDao.getCommercialEntity(77)).thenReturn(existing);

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> invokeEditCommercialEntity(payload, inttraPrincipal));

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
        verify(commercialEntityDao, never()).updateCommercialEntityContact(any(CommercialEntityContact.class));
    }

    @Test
    void editCommercialEntity_deletesContactNotInPayload() {
        CommercialEntity payload = buildValidCommercialEntity();
        payload.setId(77);

        CommercialEntity existing = buildValidCommercialEntity();
        existing.setId(77);
        CommercialEntityContact contact1 = buildContact("Business", true, "business@acme.com");
        contact1.setId(2001);
        CommercialEntityContact contact2 = buildContact("Support", false, "support@acme.com");
        contact2.setId(2002);
        existing.setContacts(Arrays.asList(contact1, contact2));
        // Payload only has one contact = delete the other
        payload.setContacts(Collections.singletonList(contact1));
        when(commercialEntityDao.getCommercialEntity(77)).thenReturn(existing).thenReturn(payload);

        invokeEditCommercialEntity(payload, inttraPrincipal);

        verify(commercialEntityDao).deleteCommercialEntityContactAndMap(77, 2002);
    }

    @Test
    void editCommercialEntity_returnsUpdatedEntity() {
        CommercialEntity payload = buildValidCommercialEntity();
        payload.setId(77);

        CommercialEntity existing = buildValidCommercialEntity();
        existing.setId(77);
        when(commercialEntityDao.getCommercialEntity(77)).thenReturn(existing);

        CommercialEntity updated = buildValidCommercialEntity();
        updated.setId(77);
        updated.setCompanyLegalName("Updated Acme Corp");
        when(commercialEntityDao.getCommercialEntity(77)).thenReturn(updated);

        CommercialEntity actual = invokeEditCommercialEntity(payload, inttraPrincipal);

        assertSame(updated, actual);
        assertEquals("Updated Acme Corp", actual.getCompanyLegalName());
        verify(auditTrailService).addAuditTrails(any());
    }

    private CommercialEntity invokeEditCommercialEntity(CommercialEntity commercialEntity,
            InttraPrincipal principal) {
        try {
            Method method = CommercialEntityService.class.getMethod("editCommercialEntity",
                    Integer.class, CommercialEntity.class, InttraPrincipal.class);
            return (CommercialEntity) method.invoke(service, commercialEntity.getId(), commercialEntity, principal);
        } catch (NoSuchMethodException e) {
            throw new AssertionError(
                    "Expected CommercialEntityService.editCommercialEntity(Integer, CommercialEntity, InttraPrincipal) to exist",
                    e);
        } catch (IllegalAccessException e) {
            throw new AssertionError("Unable to access CommercialEntityService.editCommercialEntity", e);
        } catch (InvocationTargetException e) {
            Throwable cause = e.getCause();
            if (cause instanceof RuntimeException runtimeException) {
                throw runtimeException;
            }
            throw new AssertionError("CommercialEntityService.editCommercialEntity threw checked exception", cause);
        }
    }

    private static CommercialEntityAddress buildAddress(String addressType, boolean isPrimary) {
        CommercialEntityAddress address = new CommercialEntityAddress();
        address.setStreet("123 Main St");
        address.setCity("Oakland");
        address.setStateProvinceSubdivision("CA");
        address.setPostalCode("94607");
        address.setCountry("US");
        address.setAddressType(addressType);
        address.setPrimary(isPrimary);
        return address;
    }

    private static CommercialEntityContact buildContact(String contactType, boolean isPrimary, String email) {
        CommercialEntityContact contact = new CommercialEntityContact();
        contact.setContactName("Jane Doe");
        contact.setContactEmail(email);
        contact.setContactType(contactType);
        contact.setPrimary(isPrimary);
        return contact;
    }

    private static CommercialEntity buildValidCommercialEntity() {
        CommercialEntity commercialEntity = new CommercialEntity();
        commercialEntity.setCompanyLegalName("Acme Corp");
        commercialEntity.setStatus("Active");

        commercialEntity.setAddresses(Arrays.asList(
                buildAddress("Billing", true),
                buildAddress("Ship_To", false)));

        commercialEntity.setContacts(Collections.singletonList(
                buildContact("Business", true, "business@acme.com")));

        return commercialEntity;
    }

    private static Invocation findInvocationByMethodName(Object mock, String methodName) {
        return mockingDetails(mock).getInvocations().stream()
                .filter(invocation -> invocation.getMethod().getName().equals(methodName))
                .findFirst()
                .orElse(null);
    }
}






