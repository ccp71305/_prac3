package com.inttra.mercury.oceanschedules.service;

import com.amazonaws.services.s3.model.S3ObjectSummary;
import com.google.common.base.Strings;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Sets;
import com.google.inject.Inject;
import com.inttra.mercury.oceanschedules.client.networkservices.participant.NetworkParticipantClient;
import com.inttra.mercury.oceanschedules.client.networkservices.participant.model.CarrierData;
import com.inttra.mercury.oceanschedules.config.ElasticSearchConfig;
import com.inttra.mercury.oceanschedules.config.OceanSchedulesConfig;
import com.inttra.mercury.oceanschedules.persistence.portpair.PortPairDao;
import com.inttra.mercury.oceanschedules.persistence.portpair.model.PortPair;
import com.inttra.mercury.oceanschedules.util.s3.S3Service;
import io.searchbox.client.JestClient;
import io.searchbox.client.JestResult;
import io.searchbox.indices.DeleteIndex;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
public class CarrierService {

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
    private PortPairDao portPairDao;

    @Inject
    public CarrierService(NetworkParticipantClient networkParticipantClient,
                          S3Service s3Service,
                          OceanSchedulesConfig oceanSchedulesConfig,
                          JestClient jestClient,
                          PortPairDao portPairDao) {
        this.networkParticipantClient = networkParticipantClient;
        this.s3Service = s3Service;
        this.oceanSchedulesConfig = oceanSchedulesConfig;
        this.jestClient = jestClient;
        this.portPairDao = portPairDao;
    }


    /**
     * Get a list of Carriers who provide Ocean Schedules data via EDI or API
     * List is derived from data in ElasticSearch and API configuration in YAML file
     * @return List of CarrierData objects
     */
    public List<CarrierData> getCarriers() {
        return networkParticipantClient.getOsCarrierData();
    }

    /**
     * Find CarrierData object for the given Scac Code
     * @param scacCode Carrier SCAC Code
     * @return CarrierData Object with matching scac code
     */
    public CarrierData getCarrierByScacCode(String scacCode) {
        return networkParticipantClient.getCarrierDataByScacCode(scacCode);
    }

    /**
     * Find CarrierData object for the given Carrier ID
     * @param carrierId Carrier Id
     * @return CarrierData Object with matching carrier id
     */
    public CarrierData getCarrierByCarrierId(String carrierId) {
        return networkParticipantClient.getCarrierDataByCarrierId(carrierId);
    }

    /**
     * Get scac codes for OS Carriers
     * @return Set<String> represetning OS Carrier Scac Codes
     */
    public Set<String> getScacCodes() {
        return networkParticipantClient.getScacCodes();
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

    public List<PortPair> getAllCarrierPortPairs() {
        return portPairDao.getAllCarrierPortPairs();
    }

    public List<PortPair> getPortPairs(String scac, String loadPortUnCode, String destinationPortUnCode, Boolean supportedByCarrier) {
        return portPairDao.getPortPairs(scac, loadPortUnCode, destinationPortUnCode, supportedByCarrier);
    }

    public Optional<PortPair> getCarrierPortPairById(Integer id) {
        return portPairDao.getCarrierPortPairById(id);
    }

    public Optional<PortPair> addPortPair(PortPair portPair, String userId) {
        portPair.setScac(portPair.getScac().toUpperCase());
        portPair.setLoadPortUnCode(portPair.getLoadPortUnCode().toUpperCase());
        portPair.setDestinationPortUnCode(portPair.getDestinationPortUnCode().toUpperCase());

        portPairDao.addPortPair(portPair, userId);
        return portPairDao.getCarrierPortPairById(portPair.getId());
    }

    public void deletePortPair(Integer id) {
        portPairDao.deletePortPair(id);
    }

    public Optional<PortPair> updatePortPair(PortPair portPair, boolean supportedByCarrier, String userId) {
        portPair.setLastModifiedBy(userId);
        portPair.setSupportedByCarrier(supportedByCarrier);
        portPairDao.updatePortPair(portPair);
        return portPairDao.getCarrierPortPairById(portPair.getId());
    }
}
