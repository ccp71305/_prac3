package com.inttra.mercury.oceanschedules.portpair.generator.service;

import com.google.inject.Inject;
import com.google.inject.Injector;
import com.google.inject.Singleton;
import com.inttra.mercury.InttraServer;
import com.inttra.mercury.oceanschedules.portpair.generator.config.CarrierConfig;
import com.inttra.mercury.oceanschedules.portpair.generator.config.OceanSchedulesPortPairGeneratorConfig;
import com.inttra.mercury.oceanschedules.portpair.generator.config.PortPairGeneratorConfig;
import com.inttra.mercury.oceanschedules.portpair.generator.elastic.IndexDetail;
import com.inttra.mercury.oceanschedules.portpair.generator.elastic.PreFetchElasticIndexer;
import lombok.extern.slf4j.Slf4j;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Singleton
public class PrefetchElasticService {

    private final PreFetchElasticIndexer indexer;
    private final PortPairGeneratorConfig config;

    @Inject
    public PrefetchElasticService(PreFetchElasticIndexer indexer,PortPairGeneratorConfig config) {
        this.indexer = indexer;
        this.config =config;

    }

    public void deleteOldPrefetchIndexes() {
        try {
            log.info("Start prefetch index delete");
            List<IndexDetail> preFetchIndexes = indexer.getPreFetchIndexes();
            if (preFetchIndexes != null && !preFetchIndexes.isEmpty()) {
                log.info("Existing prefetch Indexes {} ", preFetchIndexes);
                List<CarrierConfig> carrierConfigs = config.getCarrierConfigs();
                carrierConfigs.stream().forEach(carrierConfig -> carrierConfig.getScacs().forEach(scac -> {
                    List<IndexDetail> sortedIndexForScac = preFetchIndexes.stream().
                            filter(index -> index.getIndex().contains(scac.toLowerCase())).
                            sorted(Comparator.comparing(IndexDetail::getCreationDate).reversed())
                            .collect(Collectors.toList());
                    if (sortedIndexForScac.size() >= 2) {
                        List<IndexDetail> indexesToRemove = sortedIndexForScac.subList(2, (sortedIndexForScac.size()));
                        log.info("for scac {} prefetch indexes to remove {} ", scac, indexesToRemove.toString());
                        indexesToRemove.stream().forEach(indexToRemove -> indexer.deletePreFetchIndex(indexToRemove));
                    }
                }));
                log.info("prefetch index delete complete");
            }
        } catch (Exception e) {
            log.error("Exception in deleting prefetch indexes", e);
        }
    }


}
