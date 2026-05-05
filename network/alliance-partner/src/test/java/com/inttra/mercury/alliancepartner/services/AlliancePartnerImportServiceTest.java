package com.inttra.mercury.alliancepartner.services;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.never;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.inttra.mercury.alliancepartner.model.AlliancePartner;
import com.inttra.mercury.alliancepartner.model.AlliancePartnerEntityType;
import com.inttra.mercury.alliancepartner.model.AlliancePartnerImportFile;
import com.inttra.mercury.alliancepartner.model.AlliancePartnerStagingDetails;
import com.inttra.mercury.alliancepartner.persistance.AlliancePartnerDao;
import com.inttra.mercury.alliancepartner.persistance.AlliancePartnerImportFileDao;
import com.inttra.mercury.alliancepartner.persistance.AlliancePartnerStagingDetailDao;
import com.inttra.mercury.audittrail.service.AuditTrailService;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.cloudsdk.storage.api.StorageClient;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.service.provider.mercury.MercuryCompanyService;

@ExtendWith(MockitoExtension.class)
class AlliancePartnerImportServiceTest {

    @Mock
    private AlliancePartnerImportFileDao importFileDao;

    @Mock
    private AlliancePartnerStagingDetailDao stagingDetailDao;

    @Mock
    private AlliancePartnerDao alliancePartnerDao;

    @Mock
    private AlliancePartnerService alliancePartnerService;

    @Mock
    private MercuryCompanyService mercuryCompanyService;

    @Mock
    private AuditTrailService auditTrailService;

    @Mock
    private StorageClient s3Client;

    @Mock
    private InttraPrincipal inttraPrincipal;

    private AlliancePartnerImportService importService;

    @BeforeEach
    void setUp() {
        importService = new AlliancePartnerImportService(
                importFileDao,
                stagingDetailDao,
                alliancePartnerDao,
                alliancePartnerService,
                mercuryCompanyService,
                auditTrailService,
                s3Client,
                "test-storage");
    }

    @Test
    void constructor_injectsAllDependencies() {
        assertNotNull(importService);
    }

    @Test
    void getImportFiles_delegatesToDaoWithCorrectParameters() {
        AlliancePartnerImportFile file1 = AlliancePartnerImportFile.builder().fileId(1).build();
        AlliancePartnerImportFile file2 = AlliancePartnerImportFile.builder().fileId(2).build();
        List<AlliancePartnerImportFile> expectedFiles = Arrays.asList(file1, file2);

        when(importFileDao.getAllImportFiles(AlliancePartnerEntityType.AlliancePartner, 10, 0))
                .thenReturn(expectedFiles);

        List<AlliancePartnerImportFile> actualFiles = importService.getImportFiles(10, 0);

        assertSame(expectedFiles, actualFiles);
        verify(importFileDao).getAllImportFiles(AlliancePartnerEntityType.AlliancePartner, 10, 0);
    }

    @Test
    void applyBulkImportAlliancePartner_createsNewAlliancePartnerWhenIdIsNull() {
        AlliancePartner newPartner = new AlliancePartner();
        newPartner.setAlliancePartnerName("New Alliance Partner");
        newPartner.setId(null);

        AlliancePartner createdPartner = new AlliancePartner();
        createdPartner.setId(100);
        createdPartner.setAlliancePartnerName("New Alliance Partner");

        when(alliancePartnerService.createAlliancePartner(newPartner, inttraPrincipal))
                .thenReturn(createdPartner);
        when(alliancePartnerDao.getAlliancePartner(100))
                .thenReturn(createdPartner);

        AlliancePartner result = importService.applyBulkImportAlliancePartner(newPartner, inttraPrincipal);

        assertEquals(100, newPartner.getId());
        assertSame(createdPartner, result);
        verify(alliancePartnerService).createAlliancePartner(newPartner, inttraPrincipal);
        verify(auditTrailService).addAuditTrails(any());
    }

    @Test
    void applyBulkImportAlliancePartner_deletesMappingsForExistingAlliancePartner() {
        AlliancePartner existingPartner = new AlliancePartner();
        existingPartner.setId(200);
        existingPartner.setAlliancePartnerName("Existing Alliance Partner");
        existingPartner.setAlliancePartnerType("Reseller");

        AlliancePartner previousPartner = new AlliancePartner();
        previousPartner.setId(200);
        previousPartner.setAlliancePartnerName("Existing Alliance Partner");
        previousPartner.setAlliancePartnerType("Reseller");

        when(alliancePartnerDao.getAlliancePartner(200))
                .thenReturn(previousPartner)
                .thenReturn(existingPartner);

        AlliancePartner result = importService.applyBulkImportAlliancePartner(existingPartner, inttraPrincipal);

        verify(alliancePartnerDao).demapAllPartnersByAlliancePartnerId(200);
        assertSame(existingPartner, result);
    }

    @Test
    void applyBulkImportAlliancePartner_mapsPartnerAssociationsWhenNotEmpty() {
        NetworkParticipant participant1 = new NetworkParticipant();
        participant1.setId(1001);
        List<NetworkParticipant> participants = Arrays.asList(participant1);

        AlliancePartner existingPartner = new AlliancePartner();
        existingPartner.setId(300);
        existingPartner.setAlliancePartnerName("Alliance Partner With Associations");
        existingPartner.setAlliancePartnerType("Reseller");
        existingPartner.setAssociatedNetworkParticipants(participants);

        AlliancePartner previousPartner = new AlliancePartner();
        previousPartner.setId(300);
        previousPartner.setAlliancePartnerType("Reseller");

        when(alliancePartnerDao.getAlliancePartner(300))
                .thenReturn(previousPartner)
                .thenReturn(existingPartner);
        when(inttraPrincipal.calcFullName()).thenReturn("Test User");

        AlliancePartner result = importService.applyBulkImportAlliancePartner(existingPartner, inttraPrincipal);

        verify(alliancePartnerDao).demapAllPartnersByAlliancePartnerId(300);
        verify(alliancePartnerDao).mapPartners(300, existingPartner, "Test User");
        assertSame(existingPartner, result);
    }

    @Test
    void applyBulkImportAlliancePartner_recordsAuditTrailForUpdate() {
        AlliancePartner existingPartner = new AlliancePartner();
        existingPartner.setId(400);
        existingPartner.setAlliancePartnerType("Reseller");

        AlliancePartner previousPartner = new AlliancePartner();
        previousPartner.setId(400);
        previousPartner.setAlliancePartnerType("Reseller");

        AlliancePartner updatedPartner = new AlliancePartner();
        updatedPartner.setId(400);
        updatedPartner.setAlliancePartnerType("Reseller");

        when(alliancePartnerDao.getAlliancePartner(400))
                .thenReturn(previousPartner)
                .thenReturn(updatedPartner);

        importService.applyBulkImportAlliancePartner(existingPartner, inttraPrincipal);

        verify(auditTrailService).addAuditTrails(any());
    }

    @Test
    void applyBulkImportAlliancePartner_doNotMapPartnerAssociationsWhenEmpty() {
        AlliancePartner existingPartner = new AlliancePartner();
        existingPartner.setId(500);
        existingPartner.setAlliancePartnerType("Reseller");
        existingPartner.setAssociatedNetworkParticipants(new ArrayList<>());

        AlliancePartner previousPartner = new AlliancePartner();
        previousPartner.setId(500);
        previousPartner.setAlliancePartnerType("Reseller");

        when(alliancePartnerDao.getAlliancePartner(500))
                .thenReturn(previousPartner)
                .thenReturn(existingPartner);

        importService.applyBulkImportAlliancePartner(existingPartner, inttraPrincipal);

        verify(alliancePartnerDao).demapAllPartnersByAlliancePartnerId(500);
        verify(alliancePartnerDao, never()).mapPartners(any(Integer.class), any(AlliancePartner.class), any(String.class));
    }

    @Test
    void normalizeAndValidateForImport_doesNotThrowForValidPartner() {
        AlliancePartner partner = new AlliancePartner();
        partner.setAlliancePartnerName("Valid Partner");
        partner.setAlliancePartnerType("Reseller");
        partner.setNetworkParticipant(new NetworkParticipant());
        partner.getNetworkParticipant().setInttraCompanyId(12345);

        NetworkParticipant resolved = new NetworkParticipant();
        resolved.setId(999);
        resolved.setInttraCompanyId(12345);
        resolved.setStatus("ACTIVE");
        when(mercuryCompanyService.getNetworkParticipantByInttraCompanyId("12345")).thenReturn(resolved);

        // Should not throw
        importService.normalizeAndValidateForImport(partner);
    }

    @Test
    void normalizeAndValidateForImport_throwsWhenPartnerIsNull() {
        try {
            importService.normalizeAndValidateForImport(null);
            org.junit.jupiter.api.Assertions.fail("expected IllegalArgumentException");
        } catch (IllegalArgumentException ex) {
            assertEquals("Alliance Partner cannot be null", ex.getMessage());
        }
    }

    @Test
    void normalizeAndValidateForImport_throwsWhenPartnerInttraCompanyIdMissing() {
        AlliancePartner partner = new AlliancePartner();
        partner.setAlliancePartnerType("Reseller");
        try {
            importService.normalizeAndValidateForImport(partner);
            org.junit.jupiter.api.Assertions.fail("expected IllegalArgumentException");
        } catch (IllegalArgumentException ex) {
            assertEquals("partnerInttraCompanyId is required", ex.getMessage());
        }
    }

    @Test
    void normalizeAndValidateForImport_throwsWhenPartnerTypeMissing() {
        AlliancePartner partner = new AlliancePartner();
        partner.setNetworkParticipant(new NetworkParticipant());
        partner.getNetworkParticipant().setInttraCompanyId(12345);
        try {
            importService.normalizeAndValidateForImport(partner);
            org.junit.jupiter.api.Assertions.fail("expected IllegalArgumentException");
        } catch (IllegalArgumentException ex) {
            assertEquals("partnerType is required", ex.getMessage());
        }
    }

    @Test
    void normalizeAndValidateForImport_throwsWhenPartnerTypeInvalid() {
        AlliancePartner partner = new AlliancePartner();
        partner.setAlliancePartnerType("BogusType");
        partner.setNetworkParticipant(new NetworkParticipant());
        partner.getNetworkParticipant().setInttraCompanyId(12345);
        try {
            importService.normalizeAndValidateForImport(partner);
            org.junit.jupiter.api.Assertions.fail("expected IllegalArgumentException");
        } catch (IllegalArgumentException ex) {
            org.junit.jupiter.api.Assertions.assertTrue(ex.getMessage().contains("Invalid partnerType"));
        }
    }

    @Test
    void normalizeAndValidateForImport_throwsWhenCompanyNotFound() {
        AlliancePartner partner = new AlliancePartner();
        partner.setAlliancePartnerType("Reseller");
        partner.setNetworkParticipant(new NetworkParticipant());
        partner.getNetworkParticipant().setInttraCompanyId(99999);
        when(mercuryCompanyService.getNetworkParticipantByInttraCompanyId("99999")).thenReturn(null);
        try {
            importService.normalizeAndValidateForImport(partner);
            org.junit.jupiter.api.Assertions.fail("expected IllegalArgumentException");
        } catch (IllegalArgumentException ex) {
            org.junit.jupiter.api.Assertions.assertTrue(ex.getMessage().contains("Invalid partnerInttraCompanyId"));
        }
    }

    @Test
    void normalizeAndValidateForImport_throwsWhenCompanyInactive() {
        AlliancePartner partner = new AlliancePartner();
        partner.setAlliancePartnerType("Reseller");
        partner.setNetworkParticipant(new NetworkParticipant());
        partner.getNetworkParticipant().setInttraCompanyId(123);
        NetworkParticipant resolved = new NetworkParticipant();
        resolved.setId(123);
        resolved.setInttraCompanyId(123);
        resolved.setStatus("INACTIVE");
        when(mercuryCompanyService.getNetworkParticipantByInttraCompanyId("123")).thenReturn(resolved);
        try {
            importService.normalizeAndValidateForImport(partner);
            org.junit.jupiter.api.Assertions.fail("expected IllegalArgumentException");
        } catch (IllegalArgumentException ex) {
            org.junit.jupiter.api.Assertions.assertTrue(ex.getMessage().contains("not active"));
        }
    }

    @Test
    void getImportFilesTotalCount_delegatesToDao() {
        when(importFileDao.getImportFilesTotalCount(AlliancePartnerEntityType.AlliancePartner)).thenReturn(42);
        assertEquals(42, importService.getImportFilesTotalCount());
    }
}
