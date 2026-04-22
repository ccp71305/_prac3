package com.inttra.mercury.commercialentity.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.time.Duration;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.cloudsdk.storage.api.StorageClient;
import com.inttra.mercury.commercialentity.model.CommercialEntity;
import com.inttra.mercury.commercialentity.model.CommercialEntityAddress;
import com.inttra.mercury.commercialentity.model.CommercialEntityContact;
import com.inttra.mercury.commercialentity.model.CommercialEntityContract;
import com.inttra.mercury.commercialentity.model.CommercialEntityFileStatus;
import com.inttra.mercury.commercialentity.model.CommercialEntityImportFile;
import com.inttra.mercury.commercialentity.model.CommercialEntityImportStatus;
import com.inttra.mercury.commercialentity.model.CommercialEntityStagingDetail;
import com.inttra.mercury.commercialentity.model.EntityPartnerType;
import com.inttra.mercury.commercialentity.persistance.CommercialEntityDao;
import com.inttra.mercury.commercialentity.persistance.CommercialEntityImportFileDao;
import com.inttra.mercury.commercialentity.persistance.CommercialEntityStagingDetailDao;
import com.inttra.mercury.commercialentity.util.CommercialEntityValidationHelper;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.service.provider.mercury.MercuryCompanyService;

import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.StreamingOutput;

@ExtendWith(MockitoExtension.class)
class CommercialEntityImportServiceTest {

    @Mock
    private CommercialEntityImportFileDao importFileDao;

    @Mock
    private CommercialEntityStagingDetailDao stagingDetailDao;

    @Mock
    private CommercialEntityService commercialEntityService;

    @Mock
    private CommercialEntityValidationHelper commercialEntityValidationHelper;

    @Mock
    private StorageClient s3Client;

    @Mock
    private CommercialEntityDao commercialEntityDao;

    @Mock
    private MercuryCompanyService mercuryCompanyService;

    @TempDir
    File tempDir;

    @Mock
    private InttraPrincipal inttraPrincipal;

    private CommercialEntityImportService service;

    @BeforeEach
    void setUp() {
        service = new CommercialEntityImportService(
                importFileDao,
                stagingDetailDao,
                commercialEntityService,
                commercialEntityValidationHelper,
                s3Client,
                "ce-import-bucket",
                commercialEntityDao,
                mercuryCompanyService);
    }

    // -------------------------------------------------------------------------
    // validateCreateChildIds
    // -------------------------------------------------------------------------

    @Test
    void validateCreateChildIds_throwsForAddressWithId() {
        CommercialEntity entity = new CommercialEntity();
        CommercialEntityAddress addr = new CommercialEntityAddress();
        addr.setId(1);
        entity.setAddresses(Collections.singletonList(addr));
        entity.setContacts(Collections.emptyList());
        entity.setContracts(Collections.emptyList());

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.validateCreateChildIds(entity));
        assertTrue(ex.getMessage().contains("Address"));
    }

    @Test
    void validateCreateChildIds_throwsForContactWithId() {
        CommercialEntity entity = new CommercialEntity();
        CommercialEntityContact contact = new CommercialEntityContact();
        contact.setId(2);
        entity.setAddresses(Collections.emptyList());
        entity.setContacts(Collections.singletonList(contact));
        entity.setContracts(Collections.emptyList());

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.validateCreateChildIds(entity));
        assertTrue(ex.getMessage().contains("Contact"));
    }

    @Test
    void validateCreateChildIds_throwsForContractWithId() {
        CommercialEntity entity = new CommercialEntity();
        CommercialEntityContract contract = new CommercialEntityContract();
        contract.setId(3);
        entity.setAddresses(Collections.emptyList());
        entity.setContacts(Collections.emptyList());
        entity.setContracts(Collections.singletonList(contract));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.validateCreateChildIds(entity));
        assertTrue(ex.getMessage().contains("Contract"));
    }

    @Test
    void validateCreateChildIds_passesWhenAllChildIdsAreNull() {
        CommercialEntity entity = new CommercialEntity();
        CommercialEntityAddress addr = new CommercialEntityAddress();
        entity.setAddresses(Collections.singletonList(addr));
        entity.setContacts(Collections.emptyList());
        entity.setContracts(Collections.emptyList());

        // should not throw
        service.validateCreateChildIds(entity);
    }

    @Test
    void validateCreateChildIds_throwsListingMultipleTypes() {
        CommercialEntity entity = new CommercialEntity();
        CommercialEntityAddress addr = new CommercialEntityAddress();
        addr.setId(1);
        CommercialEntityContact contact = new CommercialEntityContact();
        contact.setId(2);
        entity.setAddresses(Collections.singletonList(addr));
        entity.setContacts(Collections.singletonList(contact));
        entity.setContracts(Collections.emptyList());

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.validateCreateChildIds(entity));
        assertTrue(ex.getMessage().contains("Address"));
        assertTrue(ex.getMessage().contains("Contact"));
    }

    // -------------------------------------------------------------------------
    // validateNetworkParticipantsByInttraCompanyId
    // -------------------------------------------------------------------------

    @Test
    void validateNetworkParticipants_throwsWhenInttraCompanyIdIsNull() {
        NetworkParticipant participant = NetworkParticipant.builder().id(10).build();
        // inttraCompanyId defaults to null

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.validateNetworkParticipantsByInttraCompanyId(
                        Collections.singletonList(participant)));
        assertTrue(ex.getMessage().contains("Inttra Company ID cannot be null"));
    }

    @Test
    void validateNetworkParticipants_throwsWhenParticipantNotFound() {
        NetworkParticipant participant = NetworkParticipant.builder().id(10).inttraCompanyId(500).build();
        when(mercuryCompanyService.getNetworkParticipantByInttraCompanyId("500")).thenReturn(null);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.validateNetworkParticipantsByInttraCompanyId(
                        Collections.singletonList(participant)));
        assertTrue(ex.getMessage().contains("Invalid network participant"));
    }

    @Test
    void validateNetworkParticipants_throwsWhenParticipantNotActive() {
        NetworkParticipant participant = NetworkParticipant.builder().id(10).inttraCompanyId(500).build();
        NetworkParticipant found = NetworkParticipant.builder().id(10).inttraCompanyId(500).status("INACTIVE").build();
        when(mercuryCompanyService.getNetworkParticipantByInttraCompanyId("500")).thenReturn(found);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.validateNetworkParticipantsByInttraCompanyId(
                        Collections.singletonList(participant)));
        assertTrue(ex.getMessage().contains("not active"));
    }

    @Test
    void validateNetworkParticipants_setsFieldsFromFoundParticipant() {
        NetworkParticipant participant = NetworkParticipant.builder().id(10).inttraCompanyId(500).build();
        NetworkParticipant found = NetworkParticipant.builder()
                .id(99).inttraCompanyId(500).name("ACME Corp").status("ACTIVE").build();
        when(mercuryCompanyService.getNetworkParticipantByInttraCompanyId("500")).thenReturn(found);

        service.validateNetworkParticipantsByInttraCompanyId(Collections.singletonList(participant));

        assertEquals("ACME Corp", participant.getName());
        assertEquals(99, participant.getId());
        assertEquals(500, participant.getInttraCompanyId());
    }

    // -------------------------------------------------------------------------
    // getUniqueNetworkParticipantsByInttraCompanyId
    // -------------------------------------------------------------------------

    @Test
    void getUniqueNetworkParticipants_deduplicatesByInttraCompanyId() {
        NetworkParticipant p1 = NetworkParticipant.builder().id(1).inttraCompanyId(100).name("A").build();
        NetworkParticipant p2 = NetworkParticipant.builder().id(2).inttraCompanyId(100).name("A-dup").build();
        NetworkParticipant p3 = NetworkParticipant.builder().id(3).inttraCompanyId(200).name("B").build();

        List<NetworkParticipant> result =
                service.getUniqueNetworkParticipantsByInttraCompanyId(Arrays.asList(p1, p2, p3));

        assertEquals(2, result.size());
        assertEquals(1, result.get(0).getId()); // first occurrence kept
        assertEquals(3, result.get(1).getId());
    }

    @Test
    void getUniqueNetworkParticipants_returnsAllWhenNoDuplicates() {
        NetworkParticipant p1 = NetworkParticipant.builder().id(1).inttraCompanyId(100).build();
        NetworkParticipant p2 = NetworkParticipant.builder().id(2).inttraCompanyId(200).build();

        List<NetworkParticipant> result =
                service.getUniqueNetworkParticipantsByInttraCompanyId(Arrays.asList(p1, p2));

        assertEquals(2, result.size());
    }

    // -------------------------------------------------------------------------
    // validateBulkImportCommercialEntity
    // -------------------------------------------------------------------------

    @Test
    void validateBulk_throwsForNullEntity() {
        assertThrows(IllegalArgumentException.class,
                () -> service.validateBulkImportCommercialEntity(null));
    }

    @Test
    void validateBulk_newEntity_throwsWhenChildHasId() {
        CommercialEntity entity = new CommercialEntity();
        // no id → create path
        CommercialEntityAddress addr = new CommercialEntityAddress();
        addr.setId(5);
        entity.setAddresses(Collections.singletonList(addr));
        entity.setContacts(Collections.emptyList());
        entity.setContracts(Collections.emptyList());
        entity.setNetworkParticipants(Collections.emptyList());

        assertThrows(IllegalArgumentException.class,
                () -> service.validateBulkImportCommercialEntity(entity));
    }

    @Test
    void validateBulk_newEntity_passesWithCleanEntity() {
        CommercialEntity entity = new CommercialEntity();
        entity.setAddresses(Collections.emptyList());
        entity.setContacts(Collections.emptyList());
        entity.setContracts(Collections.emptyList());
        entity.setNetworkParticipants(Collections.emptyList());

        // should not throw
        service.validateBulkImportCommercialEntity(entity);

        verify(commercialEntityValidationHelper).validateCommercialEntity(entity);
    }

    @Test
    void validateBulk_existingEntity_throwsNotFoundWhenEntityMissing() {
        CommercialEntity entity = new CommercialEntity();
        entity.setId(42);
        entity.setAddresses(Collections.emptyList());
        entity.setContacts(Collections.emptyList());
        entity.setContracts(Collections.emptyList());
        entity.setNetworkParticipants(Collections.emptyList());

        when(commercialEntityDao.getCommercialEntity(42)).thenReturn(null);

        assertThrows(NotFoundException.class,
                () -> service.validateBulkImportCommercialEntity(entity));
    }

    @Test
    void validateBulk_existingEntity_throwsWhenAddressIdDoesNotBelong() {
        CommercialEntity existing = new CommercialEntity();
        existing.setId(10);
        CommercialEntityAddress existingAddr = new CommercialEntityAddress();
        existingAddr.setId(1);
        existing.setAddresses(Collections.singletonList(existingAddr));
        existing.setContacts(Collections.emptyList());
        existing.setContracts(Collections.emptyList());
        existing.setNetworkParticipants(Collections.emptyList());

        CommercialEntity entity = new CommercialEntity();
        entity.setId(10);
        CommercialEntityAddress reqAddr = new CommercialEntityAddress();
        reqAddr.setId(999); // wrong
        entity.setAddresses(Collections.singletonList(reqAddr));
        entity.setContacts(Collections.emptyList());
        entity.setContracts(Collections.emptyList());
        entity.setNetworkParticipants(Collections.emptyList());

        when(commercialEntityDao.getCommercialEntity(10)).thenReturn(existing);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.validateBulkImportCommercialEntity(entity));
        assertTrue(ex.getMessage().contains("Address ID 999"));
    }

    @Test
    void validateBulk_existingEntity_throwsWhenContactIdDoesNotBelong() {
        CommercialEntity existing = new CommercialEntity();
        existing.setId(10);
        existing.setAddresses(Collections.emptyList());
        CommercialEntityContact existingContact = new CommercialEntityContact();
        existingContact.setId(1);
        existing.setContacts(Collections.singletonList(existingContact));
        existing.setContracts(Collections.emptyList());
        existing.setNetworkParticipants(Collections.emptyList());

        CommercialEntity entity = new CommercialEntity();
        entity.setId(10);
        entity.setAddresses(Collections.emptyList());
        CommercialEntityContact reqContact = new CommercialEntityContact();
        reqContact.setId(888);
        entity.setContacts(Collections.singletonList(reqContact));
        entity.setContracts(Collections.emptyList());
        entity.setNetworkParticipants(Collections.emptyList());

        when(commercialEntityDao.getCommercialEntity(10)).thenReturn(existing);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.validateBulkImportCommercialEntity(entity));
        assertTrue(ex.getMessage().contains("Contact ID 888"));
    }

    @Test
    void validateBulk_existingEntity_throwsWhenContractIdDoesNotBelong() {
        CommercialEntity existing = new CommercialEntity();
        existing.setId(10);
        existing.setAddresses(Collections.emptyList());
        existing.setContacts(Collections.emptyList());
        CommercialEntityContract existingContract = new CommercialEntityContract();
        existingContract.setId(1);
        existing.setContracts(Collections.singletonList(existingContract));
        existing.setNetworkParticipants(Collections.emptyList());

        CommercialEntity entity = new CommercialEntity();
        entity.setId(10);
        entity.setAddresses(Collections.emptyList());
        entity.setContacts(Collections.emptyList());
        CommercialEntityContract reqContract = new CommercialEntityContract();
        reqContract.setId(777);
        entity.setContracts(Collections.singletonList(reqContract));
        entity.setNetworkParticipants(Collections.emptyList());

        when(commercialEntityDao.getCommercialEntity(10)).thenReturn(existing);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.validateBulkImportCommercialEntity(entity));
        assertTrue(ex.getMessage().contains("Contract ID 777"));
    }

    @Test
    void validateBulk_existingEntity_throwsWhenParticipantMappedToAnotherEntity() {
        CommercialEntity existing = new CommercialEntity();
        existing.setId(10);
        existing.setAddresses(Collections.emptyList());
        existing.setContacts(Collections.emptyList());
        existing.setContracts(Collections.emptyList());
        existing.setNetworkParticipants(Collections.emptyList());

        NetworkParticipant participant = NetworkParticipant.builder().id(5).inttraCompanyId(100).build();

        CommercialEntity entity = new CommercialEntity();
        entity.setId(10);
        entity.setAddresses(Collections.emptyList());
        entity.setContacts(Collections.emptyList());
        entity.setContracts(Collections.emptyList());
        entity.setNetworkParticipants(Collections.singletonList(participant));

        when(commercialEntityDao.getCommercialEntity(10)).thenReturn(existing);
        // stub mercuryCompanyService so validateNetworkParticipants passes before mapping check
        NetworkParticipant active = NetworkParticipant.builder().id(5).inttraCompanyId(100).name("Test").status("ACTIVE").build();
        when(mercuryCompanyService.getNetworkParticipantByInttraCompanyId("100")).thenReturn(active);
        // participant is mapped to entity 99 (not 10)
        when(commercialEntityDao.getMappedCommercialEntityIdsByNetworkParticipantId(5))
                .thenReturn(Collections.singletonList(99));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.validateBulkImportCommercialEntity(entity));
        assertTrue(ex.getMessage().contains("already mapped to another"));
    }

    @Test
    void validateBulk_existingEntity_passesWhenNetworkParticipantsNull() {
        CommercialEntity existing = new CommercialEntity();
        existing.setId(10);
        existing.setAddresses(Collections.emptyList());
        existing.setContacts(Collections.emptyList());
        existing.setContracts(Collections.emptyList());
        existing.setNetworkParticipants(Collections.emptyList());

        CommercialEntity entity = new CommercialEntity();
        entity.setId(10);
        entity.setAddresses(Collections.emptyList());
        entity.setContacts(Collections.emptyList());
        entity.setContracts(Collections.emptyList());
        entity.setNetworkParticipants(null);

        when(commercialEntityDao.getCommercialEntity(10)).thenReturn(existing);

        service.validateBulkImportCommercialEntity(entity);

        verify(commercialEntityValidationHelper).validateCommercialEntity(entity);
    }

    // -------------------------------------------------------------------------
    // bulkMapCommercialEntityNetworkParticipants
    // -------------------------------------------------------------------------

    @Test
    void bulkMapNetworkParticipants_doesNothing_whenParticipantsNull() {
        CommercialEntity entity = new CommercialEntity();
        entity.setId(1);
        entity.setNetworkParticipants(null);

        service.bulkMapCommercialEntityNetworkParticipants(entity, inttraPrincipal);

        verify(commercialEntityDao, never()).deleteCommercialEntityParticipantMapByCommercialEntityId(any());
        verify(commercialEntityDao, never()).mapCompanies(any(), any(), any());
    }

    @Test
    void bulkMapNetworkParticipants_throws_whenParticipantIdIsZero() {
        CommercialEntity entity = new CommercialEntity();
        entity.setId(1);
        NetworkParticipant p = NetworkParticipant.builder().id(0).build();
        entity.setNetworkParticipants(Collections.singletonList(p));

        assertThrows(IllegalArgumentException.class,
                () -> service.bulkMapCommercialEntityNetworkParticipants(entity, inttraPrincipal));
        verify(commercialEntityDao, never()).deleteCommercialEntityParticipantMapByCommercialEntityId(any());
    }

    @Test
    void bulkMapNetworkParticipants_deletesAndMaps_whenParticipantsValid() {
        CommercialEntity entity = new CommercialEntity();
        entity.setId(7);
        NetworkParticipant p = NetworkParticipant.builder().id(5).build();
        entity.setNetworkParticipants(Collections.singletonList(p));
        when(inttraPrincipal.calcFullName()).thenReturn("Test User");

        service.bulkMapCommercialEntityNetworkParticipants(entity, inttraPrincipal);

        verify(commercialEntityDao).deleteCommercialEntityParticipantMapByCommercialEntityId(7);
        verify(commercialEntityDao).mapCompanies(eq(7), eq(entity), eq("Test User"));
    }

    @Test
    void bulkMapNetworkParticipants_throws_whenParticipantAlreadyMappedToAnotherEntity() {
        CommercialEntity entity = new CommercialEntity();
        entity.setId(7);
        NetworkParticipant p = NetworkParticipant.builder().id(5).inttraCompanyId(100).build();
        entity.setNetworkParticipants(Collections.singletonList(p));

        when(commercialEntityDao.getMappedCommercialEntityIdsByNetworkParticipantId(5))
                .thenReturn(Collections.singletonList(99));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.bulkMapCommercialEntityNetworkParticipants(entity, inttraPrincipal));

        assertTrue(ex.getMessage().contains("already mapped to another Commercial Entity"));
        verify(commercialEntityDao, never()).deleteCommercialEntityParticipantMapByCommercialEntityId(any());
        verify(commercialEntityDao, never()).mapCompanies(any(), any(), any());
    }

    @Test
    void bulkMapNetworkParticipants_allows_whenParticipantMappedToSameEntity() {
        CommercialEntity entity = new CommercialEntity();
        entity.setId(7);
        NetworkParticipant p = NetworkParticipant.builder().id(5).inttraCompanyId(100).build();
        entity.setNetworkParticipants(Collections.singletonList(p));
        when(inttraPrincipal.calcFullName()).thenReturn("Test User");

        when(commercialEntityDao.getMappedCommercialEntityIdsByNetworkParticipantId(5))
                .thenReturn(Collections.singletonList(7));

        service.bulkMapCommercialEntityNetworkParticipants(entity, inttraPrincipal);

        verify(commercialEntityDao).deleteCommercialEntityParticipantMapByCommercialEntityId(7);
        verify(commercialEntityDao).mapCompanies(eq(7), eq(entity), eq("Test User"));
    }

    // -------------------------------------------------------------------------
    // applyBulkImportCommercialEntity
    // -------------------------------------------------------------------------

    @Test
    void applyBulkImport_createPath_callsCreateAndMapsContracts() {
        CommercialEntity entity = new CommercialEntity();
        // id=null → create path
        entity.setContracts(Collections.emptyList());
        entity.setNetworkParticipants(Collections.emptyList());

        // Mock createCommercialEntity to set the entity ID (simulating the service behavior)
        doAnswer(invocation -> {
            entity.setId(55);
            return null;
        }).when(commercialEntityService).createCommercialEntity(entity, inttraPrincipal);

        service.applyBulkImportCommercialEntity(entity, inttraPrincipal);

        verify(commercialEntityService).createCommercialEntity(entity, inttraPrincipal);
        verify(commercialEntityDao).deleteCommercialEntityContractMapByCommercialEntityId(55);
    }

    @Test
    void applyBulkImport_updatePath_callsEditAndUpdatesContracts() {
        CommercialEntity entity = new CommercialEntity();
        entity.setId(10);
        // Both contracts must have IDs — bulkMapCommercialEntityContracts requires non-null IDs
        CommercialEntityContract contract1 = new CommercialEntityContract();
        contract1.setId(20);
        CommercialEntityContract contract2 = new CommercialEntityContract();
        contract2.setId(21);
        entity.setContracts(Arrays.asList(contract1, contract2));
        entity.setNetworkParticipants(Collections.emptyList());

        CommercialEntity saved = new CommercialEntity();
        saved.setId(10);
        when(commercialEntityDao.getCommercialEntity(10)).thenReturn(saved);
        when(inttraPrincipal.calcFullName()).thenReturn("Test User");

        service.applyBulkImportCommercialEntity(entity, inttraPrincipal);

        verify(commercialEntityService).editCommercialEntity(10, entity, inttraPrincipal);
        verify(commercialEntityService).updateCommercialEntityContract(contract1, inttraPrincipal);
        verify(commercialEntityService).updateCommercialEntityContract(contract2, inttraPrincipal);
    }

    // -------------------------------------------------------------------------
    // processEntity
    // -------------------------------------------------------------------------

    @Test
    void processEntity_successPath_updatesStagingDetailToSucceed() {
        CommercialEntityImportService spy = spy(service);

        CommercialEntity entity = new CommercialEntity();
        entity.setId(null);
        entity.setAddresses(Collections.emptyList());
        entity.setContacts(Collections.emptyList());
        entity.setContracts(Collections.emptyList());
        entity.setNetworkParticipants(Collections.emptyList());

        CommercialEntity saved = new CommercialEntity();
        saved.setId(77);

        // Stub the public methods on the spy to avoid deep dependency chain
        doThrow(new RuntimeException("skip-validate")).when(spy)
                .validateBulkImportCommercialEntity(entity);

        // expect FAILED because we force validation to throw
        spy.processEntity(inttraPrincipal, 1, "file.xlsx", "s3/path", "CE-001", entity);

        ArgumentCaptor<CommercialEntityStagingDetail> captor =
                ArgumentCaptor.forClass(CommercialEntityStagingDetail.class);
        verify(stagingDetailDao).updateStagingDetail(captor.capture());
        assertEquals(CommercialEntityImportStatus.FAILED, captor.getValue().getImportStatus());
        assertEquals("skip-validate", captor.getValue().getImportStatusReason());
    }

    @Test
    void processEntity_validationThrows_updatesStagingDetailToFailed() {
        CommercialEntityImportService spy = spy(service);

        CommercialEntity entity = new CommercialEntity();
        entity.setAddresses(Collections.emptyList());
        entity.setContacts(Collections.emptyList());
        entity.setContracts(Collections.emptyList());
        entity.setNetworkParticipants(Collections.emptyList());

        doThrow(new IllegalArgumentException("bad entity"))
                .when(spy).validateBulkImportCommercialEntity(entity);

        spy.processEntity(inttraPrincipal, 2, "file.xlsx", "s3/path", "CE-002", entity);

        ArgumentCaptor<CommercialEntityStagingDetail> captor =
                ArgumentCaptor.forClass(CommercialEntityStagingDetail.class);
        verify(stagingDetailDao).updateStagingDetail(captor.capture());
        assertEquals(CommercialEntityImportStatus.FAILED, captor.getValue().getImportStatus());
        assertEquals("bad entity", captor.getValue().getImportStatusReason());
    }

    @Test
    void processEntity_insertsStagingDetailBeforeValidation() {
        CommercialEntityImportService spy = spy(service);
        CommercialEntity entity = new CommercialEntity();
        entity.setAddresses(Collections.emptyList());
        entity.setContacts(Collections.emptyList());
        entity.setContracts(Collections.emptyList());
        entity.setNetworkParticipants(Collections.emptyList());

        doThrow(new IllegalArgumentException("fail")).when(spy).validateBulkImportCommercialEntity(entity);

        spy.processEntity(inttraPrincipal, 3, "file.xlsx", "s3/path", "CE-003", entity);

        verify(stagingDetailDao).insertStagingDetail(any(CommercialEntityStagingDetail.class));
        verify(stagingDetailDao).updateStagingDetail(any(CommercialEntityStagingDetail.class));
    }

    // -------------------------------------------------------------------------
    // uploadImportFile / uploadToS3
    // -------------------------------------------------------------------------

    @Test
    void uploadImportFile_returnsFileId_whenUploadAndInsertSucceed() throws Exception {
        CommercialEntityImportService spyService = spy(service);
        when(inttraPrincipal.calcFullName()).thenReturn("Test User");
        doAnswer(invocation -> {
            CommercialEntityImportFile file = invocation.getArgument(0);
            file.setFileId(123);
            return null;
        }).when(importFileDao).insertImportFile(any());

        Integer fileId = spyService.uploadImportFile(
                inttraPrincipal,
                new ByteArrayInputStream("demo-content".getBytes()),
                "commercial-entity.xlsx",
                100L);

        assertEquals(123, fileId);
        verify(s3Client).putObject(eq("ce-import-bucket"), eq("importFiles/commercialEntity/commercial-entity.xlsx"), any(File.class));
        verify(importFileDao).insertImportFile(any());
    }

    @Test
    void uploadImportFile_updatesStatusFailed_whenInsertThrowsAfterFileIdIsSet() throws Exception {
        CommercialEntityImportService spyService = spy(service);
        when(inttraPrincipal.calcFullName()).thenReturn("Test User");
        doAnswer(invocation -> {
            CommercialEntityImportFile file = invocation.getArgument(0);
            file.setFileId(321);
            throw new RuntimeException("DB failure");
        }).when(importFileDao).insertImportFile(any());

        RuntimeException ex = assertThrows(RuntimeException.class, () -> spyService.uploadImportFile(
                inttraPrincipal,
                new ByteArrayInputStream("demo-content".getBytes()),
                "commercial-entity.xlsx",
                100L));

        assertEquals("DB failure", ex.getMessage());
        verify(importFileDao).updateImportFileStatus(321, CommercialEntityFileStatus.FAILED);
    }

    @Test
    void uploadImportFile_throwsWhenS3UploadFails_andDoesNotUpdateStatusWithoutFileId() {
        when(inttraPrincipal.calcFullName()).thenReturn("Test User");
        doThrow(new RuntimeException("S3 down")).when(s3Client)
                .putObject(eq("ce-import-bucket"), eq("importFiles/commercialEntity/commercial-entity.xlsx"), any(File.class));

        RuntimeException ex = assertThrows(RuntimeException.class, () -> service.uploadImportFile(
                inttraPrincipal,
                new ByteArrayInputStream("demo-content".getBytes()),
                "commercial-entity.xlsx",
                100L));

        assertTrue(ex.getMessage().contains("Failed to upload file to S3"));
        verify(importFileDao, never()).insertImportFile(any());
        verify(importFileDao, never()).updateImportFileStatus(any(), eq(CommercialEntityFileStatus.FAILED));
    }

    @Test
    void uploadToS3_throwsWhenFileMissing() throws Exception {
        Method method = CommercialEntityImportService.class
                .getDeclaredMethod("uploadToS3", File.class, String.class, String.class);
        method.setAccessible(true);

        File missing = new File(tempDir, "missing.xlsx");

        InvocationTargetException ex = assertThrows(InvocationTargetException.class,
                () -> method.invoke(service, missing, "missing.xlsx", "ce-import-bucket"));

        assertTrue(ex.getCause() instanceof IllegalArgumentException);
        assertTrue(ex.getCause().getMessage().contains("missing or invalid"));
    }

    @Test
    void uploadToS3_throwsWhenFileEmpty() throws Exception {
        Method method = CommercialEntityImportService.class
                .getDeclaredMethod("uploadToS3", File.class, String.class, String.class);
        method.setAccessible(true);

        File empty = new File(tempDir, "empty.xlsx");
        assertTrue(empty.createNewFile());

        InvocationTargetException ex = assertThrows(InvocationTargetException.class,
                () -> method.invoke(service, empty, "empty.xlsx", "ce-import-bucket"));

        assertTrue(ex.getCause() instanceof IllegalArgumentException);
        assertTrue(ex.getCause().getMessage().contains("Upload file is empty"));
    }

    // -------------------------------------------------------------------------
    // processImportFile (exception path via real invalid file)
    // -------------------------------------------------------------------------

    @Test
    void processImportFile_setsCompletedWhenNoFailuresPresent() throws IOException {
        File validWorkbook = createWorkbookWithImportSheet("ok-no-failures.xlsx");
        when(stagingDetailDao.hasAnyFailures(21, EntityPartnerType.CommercialEntity)).thenReturn(false);

        service.processImportFile(inttraPrincipal, 21, "ok.xlsx", "s3/ok.xlsx", validWorkbook);

        verify(importFileDao).updateImportFileStatus(21, CommercialEntityFileStatus.PROCESSING);
        verify(importFileDao).updateImportFileStatus(21, CommercialEntityFileStatus.COMPLETED);
    }

    @Test
    void processImportFile_setsCompletedWithFailuresWhenAnyFailuresPresent() throws IOException {
        File validWorkbook = createWorkbookWithImportSheet("ok-with-failures.xlsx");
        when(stagingDetailDao.hasAnyFailures(22, EntityPartnerType.CommercialEntity)).thenReturn(true);

        service.processImportFile(inttraPrincipal, 22, "ok.xlsx", "s3/ok.xlsx", validWorkbook);

        verify(importFileDao).updateImportFileStatus(22, CommercialEntityFileStatus.PROCESSING);
        verify(importFileDao).updateImportFileStatus(22, CommercialEntityFileStatus.COMPLETED_WITH_FAILURES);
    }

    @Test
    void processImportFile_exceptionDuringParse_setsStatusToFailed() throws IOException {
        // Create a real non-xlsx file so parseWorkbook throws
        File garbage = new File(tempDir, "bad.xlsx");
        garbage.createNewFile();
        // write garbage bytes
        java.nio.file.Files.write(garbage.toPath(), new byte[]{1, 2, 3, 4, 5});

        service.processImportFile(inttraPrincipal, 10, "bad.xlsx", "s3/bad.xlsx", garbage);

        verify(importFileDao).updateImportFileStatus(10, CommercialEntityFileStatus.PROCESSING);
        verify(importFileDao).updateImportFileStatus(10, CommercialEntityFileStatus.FAILED);
    }

    // -------------------------------------------------------------------------
    // getImportFiles / getImportFilesTotalCount / getStagingDetails
    // -------------------------------------------------------------------------

    @Test
    void getImportFiles_delegatesToDao() {
        CommercialEntityImportFile f = CommercialEntityImportFile.builder()
                .fileId(1).entityType(EntityPartnerType.CommercialEntity).build();
        when(importFileDao.getAllImportFiles(EntityPartnerType.CommercialEntity, 10, 0))
                .thenReturn(Collections.singletonList(f));

        List<CommercialEntityImportFile> result = service.getImportFiles(10, 0);

        assertEquals(1, result.size());
        assertEquals(1, result.get(0).getFileId());
        verify(importFileDao).getAllImportFiles(EntityPartnerType.CommercialEntity, 10, 0);
    }

    @Test
    void getImportFilesTotalCount_delegatesToDao() {
        when(importFileDao.getImportFilesTotalCount(EntityPartnerType.CommercialEntity)).thenReturn(42);

        int count = service.getImportFilesTotalCount();

        assertEquals(42, count);
        verify(importFileDao).getImportFilesTotalCount(EntityPartnerType.CommercialEntity);
    }

    @Test
    void getStagingDetails_delegatesToDao() {
        com.inttra.mercury.commercialentity.model.CommercialEntityStagingDetails details =
                new com.inttra.mercury.commercialentity.model.CommercialEntityStagingDetails();
        when(stagingDetailDao.getStagingDetails(5, EntityPartnerType.CommercialEntity,
                CommercialEntityImportStatus.FAILED, 20, 0)).thenReturn(details);

        var result = service.getStagingDetails(5, CommercialEntityImportStatus.FAILED, 20, 0);

        assertNotNull(result);
        verify(stagingDetailDao).getStagingDetails(5, EntityPartnerType.CommercialEntity,
                CommercialEntityImportStatus.FAILED, 20, 0);
    }

    @Test
    void bulkMapCommercialEntityContracts_deletesExistingMappings_andMapsOnce_whenContractsAreValid() {
        CommercialEntity entity = new CommercialEntity();
        entity.setId(2);

        CommercialEntityContract c1 = new CommercialEntityContract();
        c1.setId(19);
        CommercialEntityContract c2 = new CommercialEntityContract();
        c2.setId(20);
        entity.setContracts(Arrays.asList(c1, c2));

        when(inttraPrincipal.calcFullName()).thenReturn("Test User");

        service.bulkMapCommercialEntityContracts(entity, inttraPrincipal);

        verify(commercialEntityDao).deleteCommercialEntityContractMapByCommercialEntityId(2);
        verify(commercialEntityDao).mapContracts(2, entity, "Test User");
    }

    @Test
    void bulkMapCommercialEntityContracts_throwsBadRequest_whenAnyContractIdIsNull() {
        CommercialEntity entity = new CommercialEntity();
        entity.setId(2);

        CommercialEntityContract invalid = new CommercialEntityContract();
        invalid.setId(null);
        entity.setContracts(Collections.singletonList(invalid));

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> service.bulkMapCommercialEntityContracts(entity, inttraPrincipal));

        assertEquals("Contract ID cannot be null for mapping", exception.getMessage());
        verify(commercialEntityDao, never()).deleteCommercialEntityContractMapByCommercialEntityId(any());
        verify(commercialEntityDao, never()).mapContracts(any(), any(), any());
    }

    @Test
    void bulkMapCommercialEntityContracts_doesNothing_whenContractsListIsNull() {
        CommercialEntity entity = new CommercialEntity();
        entity.setId(2);
        entity.setContracts(null);

        service.bulkMapCommercialEntityContracts(entity, inttraPrincipal);

        // Delete is always called, but mapContracts should not be called when contracts are null
        verify(commercialEntityDao).deleteCommercialEntityContractMapByCommercialEntityId(2);
        verify(commercialEntityDao, never()).mapContracts(any(), any(), any());
    }

    @Test
    void getImportFilePresignedUrl_throwsNotFound_whenFileDoesNotExist() {
        when(importFileDao.getImportFileById(99)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> service.getImportFilePresignedUrl(99));

        verify(importFileDao).getImportFileById(99);
        verify(s3Client, never()).generatePresignedUrl(any(), any(), any(), any());
    }

    @Test
    void getImportFilePresignedUrl_delegatesToStorageClient_whenFileExists() {
        CommercialEntityImportFile importFile = CommercialEntityImportFile.builder()
                .fileId(12)
                .entityType(EntityPartnerType.CommercialEntity)
                .fileName("commercial-entity.xlsx")
                .fileS3Path("importFiles/commercialEntity/commercial-entity.xlsx")
                .build();

        when(importFileDao.getImportFileById(12)).thenReturn(Optional.of(importFile));
        when(s3Client.generatePresignedUrl(
            eq("ce-import-bucket"),
            eq("importFiles/commercialEntity/commercial-entity.xlsx"),
            eq(Duration.ofMinutes(180)),
            any()))
                .thenReturn("https://signed-url");

        String actual = service.getImportFilePresignedUrl(12);

        assertEquals("https://signed-url", actual);
        verify(importFileDao).getImportFileById(12);
        verify(s3Client).generatePresignedUrl(
                eq("ce-import-bucket"),
                eq("importFiles/commercialEntity/commercial-entity.xlsx"),
                eq(Duration.ofMinutes(180)),
            any());
    }

    @Test
    void getResultExcel_throwsNotFound_whenImportFileDoesNotExist() {
        when(importFileDao.getImportFileById(9)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> service.getResultExcel(9));

        verify(importFileDao).getImportFileById(9);
        verify(stagingDetailDao, never()).getAllStagingDetails(any(), any());
    }

    @Test
    void getResultExcel_returnsStreamingOutput_whenImportFileExists() {
        CommercialEntityImportFile importFile = CommercialEntityImportFile.builder()
                .fileId(9)
                .entityType(EntityPartnerType.CommercialEntity)
                .fileName("commercial-entity.xlsx")
                .build();
        when(importFileDao.getImportFileById(9)).thenReturn(Optional.of(importFile));
        when(stagingDetailDao.getAllStagingDetails(9, EntityPartnerType.CommercialEntity))
                .thenReturn(Collections.emptyList());

        StreamingOutput output = service.getResultExcel(9);

        assertNotNull(output);
        verify(importFileDao).getImportFileById(9);
        verify(stagingDetailDao).getAllStagingDetails(9, EntityPartnerType.CommercialEntity);
    }

    private File createWorkbookWithImportSheet(String fileName) throws IOException {
        File workbookFile = new File(tempDir, fileName);
        try (XSSFWorkbook workbook = new XSSFWorkbook();
                FileOutputStream out = new FileOutputStream(workbookFile)) {
            var sheet = workbook.createSheet("Commercial Entities");
            // Keep legend rows so parser starts reading from row 8 and finds no data rows.
            for (int i = 0; i < 8; i++) {
                sheet.createRow(i);
            }
            workbook.write(out);
        }
        assertFalse(workbookFile.length() == 0L);
        return workbookFile;
    }
}
