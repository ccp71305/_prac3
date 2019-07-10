package com.inttra.mercury.oceanschedules.service;

import com.amazonaws.services.s3.model.S3ObjectSummary;
import com.google.common.base.Strings;
import com.google.common.cache.CacheLoader;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Sets;
import com.google.inject.Inject;
import com.inttra.mercury.oceanschedules.client.networkservices.ServiceCache;
import com.inttra.mercury.oceanschedules.client.networkservices.participant.NetworkParticipantClient;
import com.inttra.mercury.oceanschedules.config.ElasticSearchConfig;
import com.inttra.mercury.oceanschedules.config.OceanSchedulesConfig;
import com.inttra.mercury.oceanschedules.rto.CarrierData;
import com.inttra.mercury.oceanschedules.util.s3.S3Service;
import io.searchbox.client.JestClient;
import io.searchbox.client.JestResult;
import io.searchbox.core.Search;
import io.searchbox.core.SearchResult;
import io.searchbox.core.search.aggregation.TermsAggregation;
import io.searchbox.indices.DeleteIndex;
import lombok.extern.slf4j.Slf4j;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.search.aggregations.AggregationBuilders;
import org.elasticsearch.search.aggregations.bucket.terms.TermsAggregationBuilder;
import org.elasticsearch.search.builder.SearchSourceBuilder;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
public class CarrierService {

    // Cache set of OS Carriers, same for all instances
    private static final String CACHE_KEY = "oc_carriers";
    private final ServiceCache<String, Set<CarrierData>> osCarriers;

    // Constants for Elasticsearch Unique Carrier List Request
    private static final String AGGREGATE_TERM = "unique_carrier_id";
    private static final String CARRIER_ID = "CARRIER_ID";
    private static final int RESULT_SIZE = 500;

    private static final String EDI = "EDI";
    private static final String API = "API";
    private static final Set<String> EXCLUDE_PATHS = Sets.newHashSet("archive", "temp");
    private static final int SCAC_INDEX = 2;
    private static final String HYPHEN = "-";
    private static final String ASTERISK = "*";
    private static final String PURGE_ES_INDEX_SUCCESS = "Successfully deleted Elasticsearch index";
    private static final String PURGE_ES_INDEX_FAILURE = "Failed to delete Elasticsearch index due to %s";
    private static final String PURGE_S3_PATH_SUCCESS = "Successfully deleted %s objects";
    private static final String PURGE_S3_PATH_FAILURE = "Failed to delete objects due to %s";
    private static final String PURGE_S3_PATH_NO_FOLDERS_FOUND = "No objects found in path";

    private final NetworkParticipantClient networkParticipantClient;
    private final S3Service s3Service;
    private final OceanSchedulesConfig oceanSchedulesConfig;
    private final JestClient jestClient;

    @Inject
    public CarrierService(NetworkParticipantClient networkParticipantClient,
                          S3Service s3Service,
                          OceanSchedulesConfig oceanSchedulesConfig,
                          JestClient jestClient) {
        this.networkParticipantClient = networkParticipantClient;
        this.s3Service = s3Service;
        this.oceanSchedulesConfig = oceanSchedulesConfig;
        this.jestClient = jestClient;
        osCarriers = new ServiceCache<>(createCacheLoader());
    }


    /**
     * Get a list of Carriers who provide Ocean Schedules data via EDI or API
     * List is derived from data in ElasticSearch and API configuration in YAML file
     * @return List of CarrierData objects
     */
    public List<CarrierData> getCarriers() {
        return new ArrayList<>(osCarriers.getValue(CACHE_KEY));
    }

    // Control loading and refreshing set of CarrierData objects
    //TODO; look into converting CarrierData.getOsDataSourceType() into a Set instead of a List
    private CacheLoader<String, Set<CarrierData>> createCacheLoader() {
        return new CacheLoader<String, Set<CarrierData>>() {
            @Override
            public Set<CarrierData> load(final String dummyString) throws Exception {
                List<CarrierData> allCarriers = networkParticipantClient.getAllCarrierData();
                Set<String> apiCarriers = getApiScacSet();
                Set<String> ediCarriers = getEdiCarrierIdSet();
                Set<CarrierData> osCarriers = new HashSet<>();
                for (CarrierData carrierData : allCarriers) {
                    boolean addCarrier = false;
                    if (apiCarriers.contains(carrierData.getScacCode())) {
                        if (!carrierData.getOsDataSourceType().contains(API)) {
                            carrierData.getOsDataSourceType().add(API);
                        }
                        addCarrier = true;
                    }
                    if (ediCarriers.contains(carrierData.getCarrierId())) {
                        if (!carrierData.getOsDataSourceType().contains(EDI)) {
                            carrierData.getOsDataSourceType().add(EDI);
                        }
                        addCarrier = true;
                    }
                    if (addCarrier) {
                        osCarriers.add(carrierData);
                    }
                }
                return osCarriers;
            }
        };
    }

    // Get set of scac codes configured for API access
    private Set<String> getApiScacSet() {
        Set<String> scacSet = new HashSet<>();
        if (oceanSchedulesConfig.getServiceDiscovery() != null &&
                oceanSchedulesConfig.getServiceDiscovery().getCarrierResources() != null) {
            scacSet.addAll(
                    oceanSchedulesConfig.getServiceDiscovery().getCarrierResources()
                            .stream()
                            .filter(definition -> !Strings.isNullOrEmpty(definition.getOwner()))
                            .map(definition -> definition.getOwner().toUpperCase())
                            .collect(Collectors.toList())
            );
        }

        if (oceanSchedulesConfig.getExternalServiceDefinitions() != null) {
            scacSet.addAll(
                    oceanSchedulesConfig.getExternalServiceDefinitions()
                            .stream()
                            .filter(definition -> definition.getScacs() != null)
                            .flatMap(definition -> definition.getScacs().stream())
                            .map(String::toUpperCase)
                            .collect(Collectors.toList())
            );
        }
        return scacSet;
    }

    // Get set of carrier IDs who are searchable (i.e send EDI data which is loaded into Elasticsearch)
    private Set<String> getEdiCarrierIdSet() {
        TermsAggregationBuilder aggTerm = AggregationBuilders.terms(AGGREGATE_TERM).field(CARRIER_ID).size(RESULT_SIZE);

        SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();
        searchSourceBuilder.query(QueryBuilders.matchAllQuery());
        searchSourceBuilder.aggregation(aggTerm);
        searchSourceBuilder.size(0);

        Search search = new Search.Builder(searchSourceBuilder.toString())
                .addIndex(oceanSchedulesConfig.getElasticSearchConfig().getOceanschedulesIndex())
                .build();
        try {
            SearchResult response = jestClient.execute(search);
            if (response.isSucceeded()) {
                TermsAggregation aggregateTerm = response.getAggregations().getTermsAggregation(AGGREGATE_TERM);
                return aggregateTerm.getBuckets().parallelStream().map(TermsAggregation.Entry::getKey).collect(Collectors.toSet());
            }
            throw new IOException(String.format("Carrier ID Elasticsearch search request failed due to : %s", response.getErrorMessage()));
        } catch (IOException e) {
            log.warn("Could not retrieve list of Carrier Id from ElasticSearch", e);
        }
        return Collections.emptySet();
    }

    /**
     * Get a list scac codes of Carrier who provide Ocean Schedules data via EDI
     * The list of scac codes is derived by searching S3 locations
     * @return List of Strings, where the values are scac codes
     */
    public Set<String> getCarrierScacCodesByEdiData() {
        String bucket = oceanSchedulesConfig.getS3Config().getOceanSchedulesBucket();
        List<String> osPaths = oceanSchedulesConfig.getS3Config().getOceanSchedulesPaths();
        return osPaths.stream()
                .map(path -> s3Service.listSubFolders(bucket, path))
                .flatMap(Collection::stream)
                .map(this::getScacFromS3Prefix)
                .filter(s -> !(Strings.isNullOrEmpty(s) || EXCLUDE_PATHS.contains(s)))
                .collect(Collectors.toSet());
    }

    private String getScacFromS3Prefix(String prefix) {
        if (Strings.isNullOrEmpty(prefix)) {
            return null;
        }
        String[] flds = prefix.split("/",-1);
        if (flds.length > 1 && !Strings.isNullOrEmpty(flds[SCAC_INDEX])) {
            return flds[SCAC_INDEX];
        }
        return null;
    }

    private String buildIndexName(String scac) {
        ElasticSearchConfig esConfig = oceanSchedulesConfig.getElasticSearchConfig();
        return esConfig.getOceanschedulesIndex() + HYPHEN + scac.toLowerCase() + HYPHEN + ASTERISK;
    }

    /**
     * Remove indices from Elastic Search for given scac
     * @param scac - SCAC code to purge from ElasticSearch
     * @return Map of scac code and result of deleting any indices
     */
    public Map<String, String> purgeElasticSearchData(String scac)  {
        String indexName = buildIndexName(scac);
        DeleteIndex indicesToDelete = new DeleteIndex.Builder(indexName).build();
        String deleteResult;
        try {
            JestResult result = jestClient.execute(indicesToDelete);
            if (result.isSucceeded()) {
                deleteResult = PURGE_ES_INDEX_SUCCESS;
                log.info("Index: {}, delete results: {}", indexName, deleteResult);
            } else {
                deleteResult = String.format(PURGE_ES_INDEX_FAILURE, result.getErrorMessage());
                log.error(deleteResult);
            }
        } catch (IOException io) {
            deleteResult = String.format(PURGE_ES_INDEX_FAILURE, io.getCause());
            log.error("Index: {}, delete results: {}", indexName, deleteResult, io);
        }
        return ImmutableMap.of(indexName, deleteResult);
    }

    /**
     * Move S3 carrier data to purge folder
     * @param scac - SCAC code to purge from S3
     * @return Map of scac code and result of purging SCAC
     */
    public Map<String, String> purgeS3Data(String scac)  {
        String bucket = oceanSchedulesConfig.getS3Config().getOceanSchedulesBucket();
        String purgePath = oceanSchedulesConfig.getS3Config().getOceanSchedulesPurgePath();
        List<String> osPaths = oceanSchedulesConfig.getS3Config().getOceanSchedulesPurgeSourcePath();
        Map<String, String> results = new HashMap<>();
        osPaths.forEach(path -> {
            String scacPath = path + scac + "/";
            results.put(scacPath, moveS3Objects(bucket, scacPath, bucket, purgePath));
        });
        return results;
    }

    private String moveS3Objects(String sourceBucket, String sourceFolder, String destinationBucket, String destinationFolder) {
        String result;
        try {
            List<S3ObjectSummary> s3Objects = s3Service.getS3Objects(sourceBucket, sourceFolder);
            if (s3Objects.isEmpty()) {
                log.info("No files found in {}", sourceFolder);
                result = PURGE_S3_PATH_NO_FOLDERS_FOUND;
            } else {
                log.info("Copying {} objects from {} to {}...", s3Objects.size(), sourceFolder, destinationFolder);
                s3Objects.parallelStream().forEach(summary -> {
                    String destinationKey = destinationFolder + summary.getKey();
                    s3Service.copyObject(summary.getBucketName(), summary.getKey(), destinationBucket, destinationKey);
                });

                int deletedObjects = s3Service.deleteFolder(sourceBucket, sourceFolder);
                log.info("Deleted {} objects from {}...", deletedObjects, sourceFolder);
                result = String.format(PURGE_S3_PATH_SUCCESS, deletedObjects);
            }
        } catch (Exception e) {
            result = String.format(PURGE_S3_PATH_FAILURE, e.getMessage());
            log.error("Purge error ", e);
        }
        return result;
    }
}
