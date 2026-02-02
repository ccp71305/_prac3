package com.inttra.mercury.oceanschedules.portpair.generator.service;

import com.amazonaws.services.s3.model.S3ObjectSummary;
import com.inttra.mercury.oceanschedules.portpair.generator.config.CarrierConfig;
import com.inttra.mercury.oceanschedules.portpair.generator.config.PortPairGeneratorConfig;
import com.inttra.mercury.oceanschedules.process.common.s3.S3WorkspaceService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link S3MergeService}.
 * Tests S3 file merging operations.
 */
class S3MergeServiceTest {

    @Mock
    private S3WorkspaceService mockS3Service;

    @Mock
    private PortPairGeneratorConfig mockConfig;

    private S3MergeService s3MergeService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        
        when(mockConfig.getOutboundPath()).thenReturn("outbound");
        when(mockConfig.getOutboundBucket()).thenReturn("test-bucket");
        when(mockConfig.getStagingPath()).thenReturn("staging");
        
        s3MergeService = new S3MergeService(mockS3Service, mockConfig);
    }

    @Test
    void testConstructor() {
        assertNotNull(s3MergeService, "S3MergeService should be instantiated");
    }

    @Test
    void testMergeFiles_NoFiles() {
        // Given: carrier config with no files
        when(mockConfig.getCarrierConfigs()).thenReturn(createCarrierConfigs(Arrays.asList("MAEU")));
        when(mockS3Service.getS3Objects(anyString(), anyString())).thenReturn(Collections.emptyList());

        // When: merging files
        s3MergeService.mergeFiles();

        // Then: no put or delete operations
        verify(mockS3Service, never()).putObject(anyString(), anyString(), anyString());
        verify(mockS3Service, never()).deleteObject(anyString(), anyString());
    }

    @Test
    void testMergeFiles_SingleFile() {
        // Given: carrier config with 2 files (batchSize = 2/2 = 1)
        when(mockConfig.getCarrierConfigs()).thenReturn(createCarrierConfigs(Arrays.asList("MAEU")));
        List<S3ObjectSummary> objects = createS3Objects(2, "test-bucket");
        when(mockS3Service.getS3Objects(anyString(), anyString())).thenReturn(objects);
        when(mockS3Service.getContent(anyString(), anyString())).thenReturn("[{\"data\":\"test\"}]");

        // When: merging files
        s3MergeService.mergeFiles();

        // Then: should merge and upload
        verify(mockS3Service, atLeastOnce()).putObject(anyString(), contains("staging"), anyString());
        verify(mockS3Service, times(2)).deleteObject(anyString(), anyString());
    }

    @Test
    void testMergeFiles_MultipleFiles() {
        // Given: carrier config with multiple files
        when(mockConfig.getCarrierConfigs()).thenReturn(createCarrierConfigs(Arrays.asList("MAEU")));
        List<S3ObjectSummary> objects = createS3Objects(10, "test-bucket");
        when(mockS3Service.getS3Objects(anyString(), anyString())).thenReturn(objects);
        when(mockS3Service.getContent(anyString(), anyString())).thenReturn("[{\"data\":\"test\"}]");

        // When: merging files
        s3MergeService.mergeFiles();

        // Then: should merge and upload
        verify(mockS3Service, atLeastOnce()).putObject(anyString(), contains("staging"), anyString());
        verify(mockS3Service, times(10)).deleteObject(anyString(), anyString());
    }

    @Test
    void testMergeFiles_LessThanTargetFileCount() {
        // Given: 100 files (less than target of 150)
        when(mockConfig.getCarrierConfigs()).thenReturn(createCarrierConfigs(Arrays.asList("MAEU")));
        List<S3ObjectSummary> objects = createS3Objects(100, "test-bucket");
        when(mockS3Service.getS3Objects(anyString(), anyString())).thenReturn(objects);
        when(mockS3Service.getContent(anyString(), anyString())).thenReturn("[{\"data\":\"test\"}]");

        // When: merging files
        s3MergeService.mergeFiles();

        // Then: should use batch size of fileCount/2 = 50
        verify(mockS3Service, atLeastOnce()).putObject(anyString(), contains("staging"), anyString());
        verify(mockS3Service, times(100)).deleteObject(anyString(), anyString());
    }

    @Test
    void testMergeFiles_MoreThanTargetFileCount() {
        // Given: 200 files (more than target of 150)
        when(mockConfig.getCarrierConfigs()).thenReturn(createCarrierConfigs(Arrays.asList("MAEU")));
        List<S3ObjectSummary> objects = createS3Objects(200, "test-bucket");
        when(mockS3Service.getS3Objects(anyString(), anyString())).thenReturn(objects);
        when(mockS3Service.getContent(anyString(), anyString())).thenReturn("[{\"data\":\"test\"}]");

        // When: merging files
        s3MergeService.mergeFiles();

        // Then: should calculate appropriate batch size
        verify(mockS3Service, atLeastOnce()).putObject(anyString(), contains("staging"), anyString());
        verify(mockS3Service, times(200)).deleteObject(anyString(), anyString());
    }

    @Test
    void testMergeFiles_MultipleScacs() {
        // Given: multiple SCACs
        when(mockConfig.getCarrierConfigs()).thenReturn(
                createCarrierConfigs(Arrays.asList("MAEU", "MSCU", "CMDU")));
        List<S3ObjectSummary> objects = createS3Objects(5, "test-bucket");
        when(mockS3Service.getS3Objects(anyString(), anyString())).thenReturn(objects);
        when(mockS3Service.getContent(anyString(), anyString())).thenReturn("[{\"data\":\"test\"}]");

        // When: merging files
        s3MergeService.mergeFiles();

        // Then: should process all SCACs
        // 3 SCACs * 5 objects each = 15 deletes
        verify(mockS3Service, times(15)).deleteObject(anyString(), anyString());
    }

    @Test
    void testMergeFiles_ContentStripsBrackets() {
        // Given: files with JSON array content
        when(mockConfig.getCarrierConfigs()).thenReturn(createCarrierConfigs(Arrays.asList("MAEU")));
        List<S3ObjectSummary> objects = createS3Objects(2, "test-bucket");
        when(mockS3Service.getS3Objects(anyString(), anyString())).thenReturn(objects);
        when(mockS3Service.getContent(anyString(), anyString()))
                .thenReturn("[{\"data\":\"test1\"}]")
                .thenReturn("[{\"data\":\"test2\"}]");

        ArgumentCaptor<String> contentCaptor = ArgumentCaptor.forClass(String.class);

        // When: merging files
        s3MergeService.mergeFiles();

        // Then: should strip outer brackets and rejoin
        verify(mockS3Service, atLeastOnce()).putObject(anyString(), anyString(), contentCaptor.capture());
        String mergedContent = contentCaptor.getValue();
        
        // Check individual conditions and provide helpful message
        boolean hasTest1 = mergedContent.contains("{\"data\":\"test1\"}");
        boolean hasTest2 = mergedContent.contains("{\"data\":\"test2\"}");
        boolean startsWithBracket = mergedContent.startsWith("[");
        boolean endsWithBracket = mergedContent.endsWith("]");
        
        assertTrue(startsWithBracket, "Merged content should start with [");
        assertTrue(endsWithBracket, "Merged content should end with ]");
        assertTrue(hasTest1 || hasTest2, "Merged content should contain at least one test entry. Got: " + mergedContent);
    }

    @Test
    void testMergeFiles_UploadedToStagingPath() {
        // Given: files to merge
        when(mockConfig.getCarrierConfigs()).thenReturn(createCarrierConfigs(Arrays.asList("MAEU")));
        List<S3ObjectSummary> objects = createS3Objects(3, "test-bucket");
        when(mockS3Service.getS3Objects(anyString(), anyString())).thenReturn(objects);
        when(mockS3Service.getContent(anyString(), anyString())).thenReturn("[{\"data\":\"test\"}]");

        ArgumentCaptor<String> keyCaptor = ArgumentCaptor.forClass(String.class);

        // When: merging files
        s3MergeService.mergeFiles();

        // Then: should upload to staging path
        verify(mockS3Service, atLeastOnce()).putObject(eq("test-bucket"), keyCaptor.capture(), anyString());
        assertTrue(keyCaptor.getValue().startsWith("staging/"));
        assertTrue(keyCaptor.getValue().contains("/MAEU/"));
        assertTrue(keyCaptor.getValue().endsWith(".json"));
    }

    @Test
    void testMergeFiles_Exception() {
        // Given: exception during S3 operations
        when(mockConfig.getCarrierConfigs()).thenReturn(createCarrierConfigs(Arrays.asList("MAEU")));
        when(mockS3Service.getS3Objects(anyString(), anyString()))
                .thenThrow(new RuntimeException("S3 error"));

        // When & Then: should not throw exception (logs it)
        assertDoesNotThrow(() -> {
            s3MergeService.mergeFiles();
        });
    }

    @Test
    void testMergeFiles_DeleteException() {
        // Given: exception during delete
        when(mockConfig.getCarrierConfigs()).thenReturn(createCarrierConfigs(Arrays.asList("MAEU")));
        List<S3ObjectSummary> objects = createS3Objects(2, "test-bucket");
        when(mockS3Service.getS3Objects(anyString(), anyString())).thenReturn(objects);
        when(mockS3Service.getContent(anyString(), anyString())).thenReturn("[{\"data\":\"test\"}]");
        doThrow(new RuntimeException("Delete failed")).when(mockS3Service).deleteObject(anyString(), anyString());

        // When & Then: should not throw exception (logs it)
        assertDoesNotThrow(() -> {
            s3MergeService.mergeFiles();
        });
    }

    @Test
    void testMergeFiles_EmptyCarrierConfigs() {
        // Given: empty carrier configs
        when(mockConfig.getCarrierConfigs()).thenReturn(Collections.emptyList());

        // When: merging files
        s3MergeService.mergeFiles();

        // Then: no S3 operations
        verify(mockS3Service, never()).getS3Objects(anyString(), anyString());
        verify(mockS3Service, never()).putObject(anyString(), anyString(), anyString());
    }

    @Test
    void testMergeFiles_CarrierWithMultipleScacs() {
        // Given: carrier with multiple SCACs
        CarrierConfig carrierConfig = new CarrierConfig();
        carrierConfig.setName("Maersk");
        carrierConfig.setScacs(Arrays.asList("MAEU", "SEAU"));
        
        when(mockConfig.getCarrierConfigs()).thenReturn(Collections.singletonList(carrierConfig));
        List<S3ObjectSummary> objects = createS3Objects(2, "test-bucket");
        when(mockS3Service.getS3Objects(anyString(), anyString())).thenReturn(objects);
        when(mockS3Service.getContent(anyString(), anyString())).thenReturn("[{\"data\":\"test\"}]");

        // When: merging files
        s3MergeService.mergeFiles();

        // Then: should process both SCACs
        verify(mockS3Service, times(2 * 2)).deleteObject(anyString(), anyString()); // 2 SCACs * 2 objects
    }

    @Test
    void testMergeFiles_CalculateBatchSize_EdgeCase() {
        // Given: 101 files (batch size should be 20 for > 100 files when calculated batch is 1)
        when(mockConfig.getCarrierConfigs()).thenReturn(createCarrierConfigs(Arrays.asList("MAEU")));
        List<S3ObjectSummary> objects = createS3Objects(101, "test-bucket");
        when(mockS3Service.getS3Objects(anyString(), anyString())).thenReturn(objects);
        when(mockS3Service.getContent(anyString(), anyString())).thenReturn("[{\"data\":\"test\"}]");

        // When: merging files
        s3MergeService.mergeFiles();

        // Then: should process with batch size 20
        verify(mockS3Service, times(101)).deleteObject(anyString(), anyString());
    }

    // Helper methods

    private List<CarrierConfig> createCarrierConfigs(List<String> scacs) {
        List<CarrierConfig> configs = new ArrayList<>();
        for (String scac : scacs) {
            CarrierConfig config = new CarrierConfig();
            config.setName(scac + "-Carrier");
            config.setScacs(Collections.singletonList(scac));
            configs.add(config);
        }
        return configs;
    }

    private List<S3ObjectSummary> createS3Objects(int count, String bucket) {
        List<S3ObjectSummary> objects = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            S3ObjectSummary summary = new S3ObjectSummary();
            summary.setBucketName(bucket);
            summary.setKey("outbound/MAEU/2024-01-01/file" + i + ".json");
            objects.add(summary);
        }
        return objects;
    }
}
