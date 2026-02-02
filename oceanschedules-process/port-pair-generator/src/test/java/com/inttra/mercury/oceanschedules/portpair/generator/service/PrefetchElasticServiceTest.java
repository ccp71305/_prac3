package com.inttra.mercury.oceanschedules.portpair.generator.service;

import com.inttra.mercury.oceanschedules.portpair.generator.config.CarrierConfig;
import com.inttra.mercury.oceanschedules.portpair.generator.config.PortPairGeneratorConfig;
import com.inttra.mercury.oceanschedules.portpair.generator.elastic.IndexDetail;
import com.inttra.mercury.oceanschedules.portpair.generator.elastic.PreFetchElasticIndexer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link PrefetchElasticService}.
 * Tests Elasticsearch prefetch index management operations.
 */
class PrefetchElasticServiceTest {

    @Mock
    private PreFetchElasticIndexer mockIndexer;

    @Mock
    private PortPairGeneratorConfig mockConfig;

    private PrefetchElasticService prefetchElasticService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        prefetchElasticService = new PrefetchElasticService(mockIndexer, mockConfig);
    }

    @Test
    void testConstructor() {
        assertNotNull(prefetchElasticService, "PrefetchElasticService should be instantiated");
    }

    @Test
    void testDeleteOldPrefetchIndexes_NoIndexes() {
        // Given: no existing indexes
        when(mockIndexer.getPreFetchIndexes()).thenReturn(Collections.emptyList());
        when(mockConfig.getCarrierConfigs()).thenReturn(createCarrierConfigs(Arrays.asList("MAEU")));

        // When: deleting old indexes
        prefetchElasticService.deleteOldPrefetchIndexes();

        // Then: no deletes should be called
        verify(mockIndexer, never()).deletePreFetchIndex(any(IndexDetail.class));
    }

    @Test
    void testDeleteOldPrefetchIndexes_NullIndexes() {
        // Given: null indexes
        when(mockIndexer.getPreFetchIndexes()).thenReturn(null);
        when(mockConfig.getCarrierConfigs()).thenReturn(createCarrierConfigs(Arrays.asList("MAEU")));

        // When: deleting old indexes
        prefetchElasticService.deleteOldPrefetchIndexes();

        // Then: no deletes should be called
        verify(mockIndexer, never()).deletePreFetchIndex(any(IndexDetail.class));
    }

    @Test
    void testDeleteOldPrefetchIndexes_OnlyOneIndexPerScac() {
        // Given: only one index per SCAC
        List<IndexDetail> indexes = Arrays.asList(
                createIndexDetail("prefetch-maeu-2024-01-01", Instant.now())
        );
        
        when(mockIndexer.getPreFetchIndexes()).thenReturn(indexes);
        when(mockConfig.getCarrierConfigs()).thenReturn(createCarrierConfigs(Arrays.asList("MAEU")));

        // When: deleting old indexes
        prefetchElasticService.deleteOldPrefetchIndexes();

        // Then: no deletes should be called (need at least 2 to keep 2)
        verify(mockIndexer, never()).deletePreFetchIndex(any(IndexDetail.class));
    }

    @Test
    void testDeleteOldPrefetchIndexes_TwoIndexesPerScac() {
        // Given: exactly two indexes per SCAC
        Instant now = Instant.now();
        List<IndexDetail> indexes = Arrays.asList(
                createIndexDetail("prefetch-maeu-2024-01-01", now.minus(1, ChronoUnit.DAYS)),
                createIndexDetail("prefetch-maeu-2024-01-02", now)
        );
        
        when(mockIndexer.getPreFetchIndexes()).thenReturn(indexes);
        when(mockConfig.getCarrierConfigs()).thenReturn(createCarrierConfigs(Arrays.asList("MAEU")));

        // When: deleting old indexes
        prefetchElasticService.deleteOldPrefetchIndexes();

        // Then: no deletes should be called (keep latest 2)
        verify(mockIndexer, never()).deletePreFetchIndex(any(IndexDetail.class));
    }

    @Test
    void testDeleteOldPrefetchIndexes_ThreeIndexesPerScac() {
        // Given: three indexes per SCAC, should delete oldest one
        Instant now = Instant.now();
        IndexDetail oldest = createIndexDetail("prefetch-maeu-2024-01-01", now.minus(2, ChronoUnit.DAYS));
        IndexDetail middle = createIndexDetail("prefetch-maeu-2024-01-02", now.minus(1, ChronoUnit.DAYS));
        IndexDetail newest = createIndexDetail("prefetch-maeu-2024-01-03", now);
        
        List<IndexDetail> indexes = Arrays.asList(oldest, middle, newest);
        
        when(mockIndexer.getPreFetchIndexes()).thenReturn(indexes);
        when(mockConfig.getCarrierConfigs()).thenReturn(createCarrierConfigs(Arrays.asList("MAEU")));

        // When: deleting old indexes
        prefetchElasticService.deleteOldPrefetchIndexes();

        // Then: should delete oldest index only
        verify(mockIndexer, times(1)).deletePreFetchIndex(oldest);
        verify(mockIndexer, never()).deletePreFetchIndex(middle);
        verify(mockIndexer, never()).deletePreFetchIndex(newest);
    }

    @Test
    void testDeleteOldPrefetchIndexes_FiveIndexesPerScac() {
        // Given: five indexes per SCAC, should delete oldest three
        Instant now = Instant.now();
        IndexDetail oldest1 = createIndexDetail("prefetch-maeu-2024-01-01", now.minus(4, ChronoUnit.DAYS));
        IndexDetail oldest2 = createIndexDetail("prefetch-maeu-2024-01-02", now.minus(3, ChronoUnit.DAYS));
        IndexDetail oldest3 = createIndexDetail("prefetch-maeu-2024-01-03", now.minus(2, ChronoUnit.DAYS));
        IndexDetail kept1 = createIndexDetail("prefetch-maeu-2024-01-04", now.minus(1, ChronoUnit.DAYS));
        IndexDetail kept2 = createIndexDetail("prefetch-maeu-2024-01-05", now);
        
        List<IndexDetail> indexes = Arrays.asList(oldest1, oldest2, oldest3, kept1, kept2);
        
        when(mockIndexer.getPreFetchIndexes()).thenReturn(indexes);
        when(mockConfig.getCarrierConfigs()).thenReturn(createCarrierConfigs(Arrays.asList("MAEU")));

        // When: deleting old indexes
        prefetchElasticService.deleteOldPrefetchIndexes();

        // Then: should delete oldest three indexes
        verify(mockIndexer, times(1)).deletePreFetchIndex(oldest1);
        verify(mockIndexer, times(1)).deletePreFetchIndex(oldest2);
        verify(mockIndexer, times(1)).deletePreFetchIndex(oldest3);
        verify(mockIndexer, never()).deletePreFetchIndex(kept1);
        verify(mockIndexer, never()).deletePreFetchIndex(kept2);
    }

    @Test
    void testDeleteOldPrefetchIndexes_MultipleScacs() {
        // Given: multiple SCACs with different index counts
        Instant now = Instant.now();
        
        // MAEU: 3 indexes (delete 1)
        IndexDetail maeuOld = createIndexDetail("prefetch-maeu-2024-01-01", now.minus(2, ChronoUnit.DAYS));
        IndexDetail maeuMid = createIndexDetail("prefetch-maeu-2024-01-02", now.minus(1, ChronoUnit.DAYS));
        IndexDetail maeuNew = createIndexDetail("prefetch-maeu-2024-01-03", now);
        
        // MSCU: 2 indexes (delete none)
        IndexDetail mscuOld = createIndexDetail("prefetch-mscu-2024-01-01", now.minus(1, ChronoUnit.DAYS));
        IndexDetail mscuNew = createIndexDetail("prefetch-mscu-2024-01-02", now);
        
        List<IndexDetail> indexes = Arrays.asList(maeuOld, maeuMid, maeuNew, mscuOld, mscuNew);
        
        when(mockIndexer.getPreFetchIndexes()).thenReturn(indexes);
        when(mockConfig.getCarrierConfigs()).thenReturn(
                createCarrierConfigs(Arrays.asList("MAEU", "MSCU")));

        // When: deleting old indexes
        prefetchElasticService.deleteOldPrefetchIndexes();

        // Then: should delete only MAEU's oldest
        verify(mockIndexer, times(1)).deletePreFetchIndex(maeuOld);
        verify(mockIndexer, never()).deletePreFetchIndex(maeuMid);
        verify(mockIndexer, never()).deletePreFetchIndex(maeuNew);
        verify(mockIndexer, never()).deletePreFetchIndex(mscuOld);
        verify(mockIndexer, never()).deletePreFetchIndex(mscuNew);
    }

    @Test
    void testDeleteOldPrefetchIndexes_CaseInsensitiveScac() {
        // Given: indexes with lowercase scac, config with uppercase
        Instant now = Instant.now();
        IndexDetail index1 = createIndexDetail("prefetch-maeu-2024-01-01", now.minus(2, ChronoUnit.DAYS));
        IndexDetail index2 = createIndexDetail("prefetch-maeu-2024-01-02", now.minus(1, ChronoUnit.DAYS));
        IndexDetail index3 = createIndexDetail("prefetch-maeu-2024-01-03", now);
        
        List<IndexDetail> indexes = Arrays.asList(index1, index2, index3);
        
        when(mockIndexer.getPreFetchIndexes()).thenReturn(indexes);
        when(mockConfig.getCarrierConfigs()).thenReturn(createCarrierConfigs(Arrays.asList("MAEU")));

        // When: deleting old indexes
        prefetchElasticService.deleteOldPrefetchIndexes();

        // Then: should match case-insensitively and delete oldest
        verify(mockIndexer, times(1)).deletePreFetchIndex(index1);
    }

    @Test
    void testDeleteOldPrefetchIndexes_MixedScacsInIndexes() {
        // Given: indexes for SCAC not in config should be ignored
        Instant now = Instant.now();
        IndexDetail maeuOld = createIndexDetail("prefetch-maeu-2024-01-01", now.minus(2, ChronoUnit.DAYS));
        IndexDetail maeuNew = createIndexDetail("prefetch-maeu-2024-01-02", now);
        IndexDetail otherOld = createIndexDetail("prefetch-other-2024-01-01", now.minus(2, ChronoUnit.DAYS));
        IndexDetail otherNew = createIndexDetail("prefetch-other-2024-01-02", now);
        
        List<IndexDetail> indexes = Arrays.asList(maeuOld, maeuNew, otherOld, otherNew);
        
        when(mockIndexer.getPreFetchIndexes()).thenReturn(indexes);
        when(mockConfig.getCarrierConfigs()).thenReturn(createCarrierConfigs(Arrays.asList("MAEU")));

        // When: deleting old indexes
        prefetchElasticService.deleteOldPrefetchIndexes();

        // Then: should only process MAEU indexes, not OTHER
        verify(mockIndexer, never()).deletePreFetchIndex(maeuOld); // only 2, keep both
        verify(mockIndexer, never()).deletePreFetchIndex(maeuNew);
        verify(mockIndexer, never()).deletePreFetchIndex(otherOld);
        verify(mockIndexer, never()).deletePreFetchIndex(otherNew);
    }

    @Test
    void testDeleteOldPrefetchIndexes_ExceptionHandling() {
        // Given: exception during get indexes
        when(mockIndexer.getPreFetchIndexes()).thenThrow(new RuntimeException("ES connection error"));
        when(mockConfig.getCarrierConfigs()).thenReturn(createCarrierConfigs(Arrays.asList("MAEU")));

        // When & Then: should not throw exception, just log it
        assertDoesNotThrow(() -> {
            prefetchElasticService.deleteOldPrefetchIndexes();
        });
    }

    @Test
    void testDeleteOldPrefetchIndexes_DeleteException() {
        // Given: exception during delete
        Instant now = Instant.now();
        IndexDetail index1 = createIndexDetail("prefetch-maeu-2024-01-01", now.minus(2, ChronoUnit.DAYS));
        IndexDetail index2 = createIndexDetail("prefetch-maeu-2024-01-02", now.minus(1, ChronoUnit.DAYS));
        IndexDetail index3 = createIndexDetail("prefetch-maeu-2024-01-03", now);
        
        List<IndexDetail> indexes = Arrays.asList(index1, index2, index3);
        
        when(mockIndexer.getPreFetchIndexes()).thenReturn(indexes);
        when(mockConfig.getCarrierConfigs()).thenReturn(createCarrierConfigs(Arrays.asList("MAEU")));
        doThrow(new RuntimeException("Delete failed")).when(mockIndexer).deletePreFetchIndex(any());

        // When & Then: should not throw exception, just log it
        assertDoesNotThrow(() -> {
            prefetchElasticService.deleteOldPrefetchIndexes();
        });
    }

    @Test
    void testDeleteOldPrefetchIndexes_EmptyCarrierConfigs() {
        // Given: empty carrier configs
        when(mockIndexer.getPreFetchIndexes()).thenReturn(createIndexList(3, "maeu"));
        when(mockConfig.getCarrierConfigs()).thenReturn(Collections.emptyList());

        // When: deleting old indexes
        prefetchElasticService.deleteOldPrefetchIndexes();

        // Then: no deletes should be called
        verify(mockIndexer, never()).deletePreFetchIndex(any(IndexDetail.class));
    }

    @Test
    void testDeleteOldPrefetchIndexes_CarrierWithMultipleScacs() {
        // Given: carrier config with multiple SCACs
        Instant now = Instant.now();
        
        // Indexes for first SCAC
        IndexDetail maeu1 = createIndexDetail("prefetch-maeu-2024-01-01", now.minus(2, ChronoUnit.DAYS));
        IndexDetail maeu2 = createIndexDetail("prefetch-maeu-2024-01-02", now.minus(1, ChronoUnit.DAYS));
        IndexDetail maeu3 = createIndexDetail("prefetch-maeu-2024-01-03", now);
        
        // Indexes for second SCAC
        IndexDetail seau1 = createIndexDetail("prefetch-seau-2024-01-01", now.minus(2, ChronoUnit.DAYS));
        IndexDetail seau2 = createIndexDetail("prefetch-seau-2024-01-02", now.minus(1, ChronoUnit.DAYS));
        IndexDetail seau3 = createIndexDetail("prefetch-seau-2024-01-03", now);
        
        List<IndexDetail> indexes = Arrays.asList(maeu1, maeu2, maeu3, seau1, seau2, seau3);
        
        when(mockIndexer.getPreFetchIndexes()).thenReturn(indexes);
        
        // Create carrier config with multiple SCACs
        CarrierConfig carrierConfig = new CarrierConfig();
        carrierConfig.setName("Maersk");
        carrierConfig.setScacs(Arrays.asList("MAEU", "SEAU"));
        when(mockConfig.getCarrierConfigs()).thenReturn(Collections.singletonList(carrierConfig));

        // When: deleting old indexes
        prefetchElasticService.deleteOldPrefetchIndexes();

        // Then: should delete oldest for each SCAC
        verify(mockIndexer, times(1)).deletePreFetchIndex(maeu1);
        verify(mockIndexer, times(1)).deletePreFetchIndex(seau1);
        verify(mockIndexer, never()).deletePreFetchIndex(maeu2);
        verify(mockIndexer, never()).deletePreFetchIndex(maeu3);
        verify(mockIndexer, never()).deletePreFetchIndex(seau2);
        verify(mockIndexer, never()).deletePreFetchIndex(seau3);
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

    private IndexDetail createIndexDetail(String indexName, Instant creationDate) {
        IndexDetail detail = new IndexDetail();
        detail.setIndex(indexName);
        detail.setCreationDate(Date.from(creationDate));
        return detail;
    }

    private List<IndexDetail> createIndexList(int count, String scac) {
        List<IndexDetail> indexes = new ArrayList<>();
        Instant now = Instant.now();
        for (int i = 0; i < count; i++) {
            indexes.add(createIndexDetail("prefetch-" + scac + "-2024-01-" + (i + 1),
                    now.minus(count - i, ChronoUnit.DAYS)));
        }
        return indexes;
    }
}
