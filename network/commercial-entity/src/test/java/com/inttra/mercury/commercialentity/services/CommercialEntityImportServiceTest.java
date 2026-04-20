package com.inttra.mercury.commercialentity.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Duration;
import java.util.Arrays;
import java.util.Collections;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.cloudsdk.storage.api.StorageClient;
import com.inttra.mercury.commercialentity.model.CommercialEntity;
import com.inttra.mercury.commercialentity.model.CommercialEntityContract;
import com.inttra.mercury.commercialentity.model.CommercialEntityImportFile;
import com.inttra.mercury.commercialentity.model.EntityPartnerType;
import com.inttra.mercury.commercialentity.persistance.CommercialEntityDao;
import com.inttra.mercury.commercialentity.persistance.CommercialEntityImportFileDao;
import com.inttra.mercury.commercialentity.persistance.CommercialEntityStagingDetailDao;
import com.inttra.mercury.commercialentity.util.CommercialEntityValidationHelper;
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

        verify(commercialEntityDao, never()).deleteCommercialEntityContractMapByCommercialEntityId(any());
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
}
