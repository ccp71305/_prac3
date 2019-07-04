package com.inttra.mercury.oceanschedules.service;

import com.amazonaws.services.s3.model.S3ObjectSummary;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.base.Strings;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import com.google.inject.Inject;
import com.inttra.mercury.oceanschedules.client.networkservices.participant.NetworkParticipantClient;
import com.inttra.mercury.oceanschedules.config.ElasticSearchConfig;
import com.inttra.mercury.oceanschedules.config.ExternalServiceDefinition;
import com.inttra.mercury.oceanschedules.config.OceanSchedulesConfig;
import com.inttra.mercury.oceanschedules.config.ServiceDiscoveryConfig;
import com.inttra.mercury.oceanschedules.exception.MercuryOSServiceException;
import com.inttra.mercury.oceanschedules.restclient.OceanSchedulesRestExchangeService;
import com.inttra.mercury.oceanschedules.rto.CarrierData;
import com.inttra.mercury.oceanschedules.service.locator.ServiceLocator;
import com.inttra.mercury.oceanschedules.util.InttraScheduleDataResponse;
import com.inttra.mercury.oceanschedules.util.s3.S3Service;
import io.searchbox.client.JestClient;
import io.searchbox.client.JestResult;
import io.searchbox.indices.DeleteIndex;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import static com.inttra.mercury.oceanschedules.util.function.FunctionUtils.mapContainsKey;

@Slf4j
public class CarrierService {

    // Constants for Elasticsearch Unique Carrier List Request
    private static final String ES_CARRIER_LIST_AGG_QUERY = "{\"size\":0,\"aggs\":{\"unique_carrier_id\":{\"terms\":{\"field\":\"CARRIER_ID\", \"size\": 500}}}}}";
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper()
            .enable(DeserializationFeature.ACCEPT_SINGLE_VALUE_AS_ARRAY)
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    private static final String APISUBSCRIBED = "apiSubscribed";
    private static final String ELASTIC = "elastic";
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

    private final Map<String,Object> carrierListPayloadForES = new HashMap<>();
    private final ServiceLocator serviceLocator;
    private final NetworkParticipantClient networkParticipantClient;
    private final OceanSchedulesRestExchangeService oceanSchedulesRestExchangeService;
    private final S3Service s3Service;
    private final OceanSchedulesConfig oceanSchedulesConfig;
    private final JestClient jestClient;

    @Inject
    public CarrierService(ServiceLocator serviceLocator,
                          NetworkParticipantClient networkParticipantClient,
                          OceanSchedulesRestExchangeService oceanSchedulesRestExchangeService,
                          S3Service s3Service,
                          OceanSchedulesConfig oceanSchedulesConfig,
                          JestClient jestClient) throws IOException {
        this.serviceLocator = serviceLocator;
        this.networkParticipantClient = networkParticipantClient;
        this.oceanSchedulesRestExchangeService = oceanSchedulesRestExchangeService;
        this.s3Service = s3Service;
        this.oceanSchedulesConfig = oceanSchedulesConfig;
        this.jestClient = jestClient;
        setCarrierPayloadForES();
    }

    private void setCarrierPayloadForES() throws IOException{
            carrierListPayloadForES.clear();
            TypeReference<HashMap<String,Object>> typeRef = new TypeReference<HashMap<String,Object>>() {};
            carrierListPayloadForES.putAll(OBJECT_MAPPER.readValue(ES_CARRIER_LIST_AGG_QUERY, typeRef));
   }

    /**
     * Get a list of Carriers who provide Ocean Schedules data via EDI or API
     * List is derived from data in ElasticSearch and API configuration in YAML file
     * @return List of CarrierData objects
     */
    public List<CarrierData> getCarriers() {
        log.debug("ES Carrier Search = {}",  carrierListPayloadForES);
        if (serviceLocator == null || networkParticipantClient == null) {
            throw new MercuryOSServiceException(
                    MercuryOSServiceException.MER_OSSVC_EX.RESOURCE_CREATE_EXCEPTION);
        }

        //Map to hold list of api subscribed and elastic carriers
        Map<String, Set<String>> carrierMap = new HashMap<>();

        Set<String> apiSubscribedCarrierIds = new HashSet<>();
        // Get "api subscribed carrier" (carriers with external API)
        getApiSubscribedCarriers(apiSubscribedCarrierIds);
        log.debug("apiSubscribedCarrierIds = {}", apiSubscribedCarrierIds);
        carrierMap.put(APISUBSCRIBED, apiSubscribedCarrierIds);

        Set<String> elasticCarrierIds = new HashSet<>();
        // Get "elastic carrier" (Distinct list from elasticsearch)
        getElasticCarriers(elasticCarrierIds);
        log.debug("elasticCarrierIds = {}", elasticCarrierIds);
        carrierMap.put(ELASTIC, elasticCarrierIds);

        List<CarrierData> carrierDataList = networkParticipantClient.getAllCarrierData();
        Set<CarrierData> carrierDataSet = Sets.newHashSet(carrierDataList);
        if (carrierDataSet == null) {
            throw new MercuryOSServiceException(
                    MercuryOSServiceException.MER_OSSVC_EX.NO_CARRIER_DATA_FOUND);
        }

        Set<String> carrierIds = new HashSet<>();
        carrierIds.addAll(apiSubscribedCarrierIds);
        carrierIds.addAll(elasticCarrierIds);

        carrierDataSet = carrierDataSet
                .stream()
                .filter((CarrierData carrier) -> carrierIds.contains(carrier.getCarrierId()))
                .map((CarrierData carrier) -> {
                    return setCarrierSourceType(carrier, carrierMap);
                })
                .collect(Collectors.toSet());

        carrierDataList = Lists.newArrayList(carrierDataSet);

        return carrierDataList;
    }

    private void getElasticCarriers(Set<String> carrierIds) {
        ServiceDiscoveryConfig elasticCarrierResource = serviceLocator.getInttraScheduleResource();
        elasticCarrierResource.setPayload(carrierListPayloadForES);
        List<Map> elasticResponse = oceanSchedulesRestExchangeService.exchange(elasticCarrierResource, Map.class);
        if (elasticResponse != null && !elasticResponse.isEmpty()) {
            Map elasticMap = elasticResponse.get(0);
            if (mapContainsKey(elasticMap, InttraScheduleDataResponse.AGGREGATIONS.getAttribute())) {
                HashMap aggregationsAttribute = (HashMap) elasticMap.get(InttraScheduleDataResponse.AGGREGATIONS.getAttribute());
                if (mapContainsKey(aggregationsAttribute, InttraScheduleDataResponse.UNIQUE_CARRIER_ID.getAttribute())) {
                    HashMap uniqueCarrierAttribute = (HashMap) aggregationsAttribute.get(InttraScheduleDataResponse.UNIQUE_CARRIER_ID.getAttribute());
                    if (mapContainsKey(uniqueCarrierAttribute, InttraScheduleDataResponse.BUCKETS.getAttribute())) {
                        List<Map<String, Object>> bucketAttribute = (List<Map<String, Object>>) uniqueCarrierAttribute.get(InttraScheduleDataResponse.BUCKETS.getAttribute());
                        for (Map<String, Object> document : bucketAttribute) {
                            if (mapContainsKey(document, InttraScheduleDataResponse.KEY.getAttribute())) {
                                carrierIds.add((String) document.get(InttraScheduleDataResponse.KEY.getAttribute()));
                            }
                        }
                    }
                }
            }
        }
    }

    private void getApiSubscribedCarriers(Set<String> carrierIds) {
        Map<String, ServiceDiscoveryConfig> subscribedCarriers = serviceLocator.
                buildSubscribedCarrierResourceMap();
        if (subscribedCarriers == null) {
            throw new MercuryOSServiceException(
                    MercuryOSServiceException.MER_OSSVC_EX.API_REQUEST_CONFIGURATOR_NOT_AVAILABLE);
        }

        carrierIds.addAll(subscribedCarriers.keySet());
        for (ExternalServiceDefinition def : oceanSchedulesConfig.getExternalServiceDefinitions()) {
            List<String> scacs = def.getScacs();
            if (scacs != null && scacs.size() > 0) {
                List<CarrierData> carrierDataList = networkParticipantClient.getCarrierDataByScacs(scacs);
                carrierDataList.parallelStream().forEach(carrierData -> carrierIds.add(carrierData.getCarrierId()));
            }
        }

        if (carrierIds == null) {
            throw new MercuryOSServiceException(
                    MercuryOSServiceException.MER_OSSVC_EX.API_REQUEST_CONFIGURATOR_NOT_AVAILABLE);
        }
    }

    private CarrierData setCarrierSourceType(CarrierData carrierData, Map<String, Set<String>> carrierMap) {
        List<String> osDataSourceType = new ArrayList<>();
        if (carrierMap.get(APISUBSCRIBED).contains(carrierData.getCarrierId())) {
            osDataSourceType.add(API);
            carrierData.setOsDataSourceType(osDataSourceType);
        }
        if (carrierMap.get(ELASTIC).contains(carrierData.getCarrierId())) {
            osDataSourceType.add(EDI);
            carrierData.setOsDataSourceType(osDataSourceType);
        }
        return carrierData;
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
