package com.inttra.mercury.oceanschedules.service;

import com.amazonaws.services.s3.model.S3ObjectSummary;
import com.google.common.base.Strings;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Sets;
import com.google.inject.Inject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.oceanschedules.client.external.PortPairBuilderFactory;
import com.inttra.mercury.oceanschedules.client.external.PortPairRequestBuilder;
import com.inttra.mercury.oceanschedules.client.networkservices.geography.GeographyClient;
import com.inttra.mercury.oceanschedules.client.networkservices.participant.NetworkParticipantClient;
import com.inttra.mercury.oceanschedules.client.networkservices.participant.model.CarrierData;
import com.inttra.mercury.oceanschedules.config.ElasticSearchConfig;
import com.inttra.mercury.oceanschedules.config.OceanSchedulesConfig;
import com.inttra.mercury.oceanschedules.persistence.portpair.PortPairDao;
import com.inttra.mercury.oceanschedules.persistence.portpair.SchedulesProStagingDao;
import com.inttra.mercury.oceanschedules.persistence.portpair.model.PortPair;
import com.inttra.mercury.oceanschedules.persistence.serviceenablement.ServiceEnablement;
import com.inttra.mercury.oceanschedules.util.s3.S3Service;
import io.searchbox.client.JestClient;
import io.searchbox.client.JestResult;
import io.searchbox.indices.DeleteIndex;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import java.io.IOException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.time.LocalDateTime;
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
    private static final String PRE_FETCH_INDEX = "os-pre-fetch-";
    private static final String PURGE_ES_INDEX_SUCCESS = "Successfully deleted Elasticsearch index";
    private static final String PURGE_ES_INDEX_FAILURE = "Failed to delete Elasticsearch index due to %s";
    private static final String PURGE_S3_PATH_SUCCESS = "Successfully deleted %s objects";
    private static final String PURGE_S3_PATH_FAILURE = "Failed to delete objects due to %s";
    private static final String PURGE_S3_PATH_NO_FOLDERS_FOUND = "No objects found in path";

    public static final String PORT_PAIR_IS_REQUIRED = "Carrier Port Pair is required";

    public static final String EMPTY_OR_NULL_NOT_ALLOWED = "Null or Empty value not allowed for scac, loadPortUnCode and destinationPortUnCode";
    public static final String INVALID_SCAC_CODE_BAD_REQUEST = "Provided Scac code is invalid";
    public static final String INVALID_LOAD_AND_DESTINATION_PORT_CODE_BAD_REQUEST = "Provided LoadPortUnCode or DestinationPortUnCode is invalid";
    public static final String SAME_LOAD_AND_DESTINATION_PORT_CODE_BAD_REQUEST = "LoadPortUnCode and DestinationPortUnCode cannot be the same UnCode";

    private final NetworkParticipantClient networkParticipantClient;
    private final GeographyClient geographyClient;
    private final S3Service s3Service;
    private final OceanSchedulesConfig oceanSchedulesConfig;
    private final JestClient jestClient;
    private final PortPairDao portPairDao;
    private final PortPairBuilderFactory portPairBuilderFactory;
    private final SchedulesProStagingDao schedulesProStagingDao;

    @Inject
    public CarrierService(NetworkParticipantClient networkParticipantClient,
                          GeographyClient geographyClient,
                          S3Service s3Service,
                          OceanSchedulesConfig oceanSchedulesConfig,
                          JestClient jestClient,
                          PortPairDao portPairDao,
                          PortPairBuilderFactory portPairBuilderFactory,
                          SchedulesProStagingDao schedulesProStagingDao) {
        this.networkParticipantClient = networkParticipantClient;
        this.geographyClient = geographyClient;
        this.s3Service = s3Service;
        this.oceanSchedulesConfig = oceanSchedulesConfig;
        this.jestClient = jestClient;
        this.portPairDao = portPairDao;
        this.portPairBuilderFactory = portPairBuilderFactory;
        this.schedulesProStagingDao = schedulesProStagingDao;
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

    private String buildPreFetchIndexName(String scac) {
        return PRE_FETCH_INDEX + scac.toLowerCase() + HYPHEN + ASTERISK;
    }

    private Map<String, String> purgeElasticsearchIndexes(String indexName) {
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
     * Remove indices from Elastic Search for given scac
     * @param scac - SCAC code to purge from ElasticSearch
     * @return Map of scac code and result of deleting any indices
     */
    public Map<String, String> purgeElasticSearchData(String scac)  {
        Map<String, String> results = new HashMap<>();

        // remove standard index name "oceanschedulesdata-SCAC-*"
        String indexName = buildIndexName(scac);
        results.putAll(purgeElasticsearchIndexes(indexName));

        // remove prefetch index name "os-pre-fetch-SCAC-*"
        indexName = buildPreFetchIndexName(scac);
        results.putAll(purgeElasticsearchIndexes(indexName));

        return results;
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

    /**
     * Get list of all carrier port-pairs
     * @return List<PortPair>
     */
    public List<PortPair> getAllCarrierPortPairs() {
        return portPairDao.getAllCarrierPortPairs();
    }

    /**
     * Get list of filtered carrier port-pairs
     * @param scac - Scac Code Filter - Select carrier port pairs where scacCode = parameter value
     * @param loadPortUnCode - Load Port Filter - Select carrier port pairs where loadPortUnCode = parameter value
     * @param destinationPortUnCode - Destination Port Filter - Select carrier port pairs where destinationPortUnCode = parameter value
     * @param supportedByCarrier - Supported Filter - Select carrier port pairs where supportedByCarrier = parameter value
     * @return List<PortPair>
     */
    public List<PortPair> getPortPairs(String scac, String loadPortUnCode, String destinationPortUnCode, Boolean supportedByCarrier) {
        return portPairDao.getPortPairs(scac, loadPortUnCode, destinationPortUnCode, supportedByCarrier);
    }

    /**
     * Get Carrier Port Pair by ID
     * @param id - Carrier port pair Id
     * @return Carrier Port Pair
     * @throws WebApplicationException - When input is invalid
     */
    public PortPair getCarrierPortPairById(Integer id) {
        return verifyPortPairId(id);
    }

    /**
     * Add Carrier Port Pair
     * @param portPair Carrier Port Pair to be added
     * @param userId User ID of person adding the Carrier Port Pair
     * @return New Carrier Port Pair
     * @throws WebApplicationException - When input is invalid
     */
    public PortPair addPortPair(PortPair portPair, String userId) throws WebApplicationException {
        validatePortPair(portPair);

        portPair.setScac(portPair.getScac().toUpperCase().trim());
        portPair.setLoadPortUnCode(portPair.getLoadPortUnCode().toUpperCase().trim());
        portPair.setDestinationPortUnCode(portPair.getDestinationPortUnCode().toUpperCase().trim());

        PortPairRequestBuilder builder = portPairBuilderFactory.getBuilder(portPair.getScac());
        if (builder != null) {
            String requestPayload = builder.buildJsonRequestFromPortPair(portPair);
            portPair.setRequestPayload(requestPayload);
            portPairDao.addPortPair(portPair, userId);
            return verifyPortPairId(portPair.getId());
        }
        throw new WebApplicationException("Carrier not supported", Response.Status.BAD_REQUEST);
    }

    private void validatePortPair(PortPair portPair) {
        if (portPair == null) {
            throw new WebApplicationException(PORT_PAIR_IS_REQUIRED, Response.Status.BAD_REQUEST);
        }
        /*Removing the scac validation since fo API only carriers ,
         first time portpair addition will fail if validated agaisnt elastic or schedules_pro_staging dynaomo table*/
       // validateScac(portPair.getScac());
        validateUnLocCode(portPair.getLoadPortUnCode());
        validateUnLocCode(portPair.getDestinationPortUnCode());
        if (portPair.getLoadPortUnCode().equalsIgnoreCase(portPair.getDestinationPortUnCode())) {
            throw new WebApplicationException(SAME_LOAD_AND_DESTINATION_PORT_CODE_BAD_REQUEST, Response.Status.BAD_REQUEST);
        };
    }

    private void validateScac(String scac) {
        CarrierData carrierData = null;
        if (StringUtils.isBlank(scac) || (carrierData = getCarrierByScacCode(scac)) == null || carrierData.getCarrierId() == null) {
            throw new WebApplicationException(INVALID_SCAC_CODE_BAD_REQUEST, Response.Status.BAD_REQUEST);
        }
    }


    private void validateUnLocCode(String unLocCode) {
        if (StringUtils.isBlank(unLocCode) ||
                (geographyClient.getGeoLocationDataByCode(unLocCode.toUpperCase())).isEmpty()) {
            throw new WebApplicationException(INVALID_LOAD_AND_DESTINATION_PORT_CODE_BAD_REQUEST, Response.Status.BAD_REQUEST);
        }
    }

    public boolean deletePortPair(Integer id) {
        PortPair portPair = verifyPortPairId(id);
        return portPairDao.deletePortPair(portPair.getId()) == 1;
    }

    /**
     * Update supportedByCarrier value for a Carrier PortPair
     * @param portPairId ID (primary key) of a Carrier Port Pair to be updated
     * @param supportedByCarrier Flag indicating port-pair is support (true) or not (false)
     * @param userId User ID of person updating the Carrier Port Pair
     * @return Updated Carrier Port Pair
     * @throws WebApplicationException - When input is invalid
     */
    public PortPair updateSupportedByCarrier(Integer portPairId, boolean supportedByCarrier, String userId) throws WebApplicationException {
        PortPair portPair = verifyPortPairId(portPairId);
        portPair.setLastModifiedBy(userId);
        portPair.setSupportedByCarrier(supportedByCarrier);
        portPairDao.updateSupportedByCarrier(portPair);
        return verifyPortPairId(portPair.getId());
    }

    /**
     * Refresh request payload for a Carrier Port Pair
     * @param portPairId ID (primary key) of a Carrier Port Pair to be updated
     * @param userId User ID of person updating the Carrier Port Pair
     * @return Updated Carrier Port Pair
     * @throws WebApplicationException - When input is invalid
     */
    public PortPair refreshRequestPayload(Integer portPairId, String userId) throws WebApplicationException {
        PortPair portPair = verifyPortPairId(portPairId);

        PortPairRequestBuilder builder = portPairBuilderFactory.getBuilder(portPair.getScac());
        String requestPayload = builder.buildJsonRequestFromPortPair(portPair);
        portPair.setRequestPayload(requestPayload);
        portPair.setLastModifiedBy(userId);

        portPairDao.updateRequestPayload(portPair);
        return verifyPortPairId(portPair.getId());
    }

    private PortPair verifyPortPairId(Integer portPairId) {
        if (portPairId == null ) {
            throw new WebApplicationException("Port Pair Id is required", Response.Status.BAD_REQUEST);
        }
        Optional<PortPair> optPortPair = portPairDao.getCarrierPortPairById(portPairId);
        if (optPortPair.isEmpty()) {
            throw new NotFoundException(String.format("Port Pair Id %s is invalid", portPairId));
        }
        return optPortPair.get();
    }

    public Set<String> getCarrierScacCodesByApiData() {
        Set<String> scacCodes = portPairDao.getScacsFromPortpair();
        Set<String> validAPIScacs = schedulesProStagingDao.getExistingAPICarrierScacCodes(scacCodes);
        return validAPIScacs;

    }

    public List<ServiceEnablement> getAllServiceEnablements() {
        return portPairDao.getAllServiceEnablements();
    }

    public ServiceEnablement addServiceEnablement(ServiceEnablement serviceEnablement, InttraPrincipal user) {
        LocalDateTime now = LocalDateTime.now();
        serviceEnablement.setCreatedBy(user.getName());
        serviceEnablement.setLastModifiedBy(user.getName());
        serviceEnablement.setCreatedDate(now);
        serviceEnablement.setLastModifiedDate(now);
        try {
            return portPairDao.addServiceEnablement(serviceEnablement);
        }catch (Exception e) {
            log.error("Error adding service enablement: {}", e.getMessage(), e);
            if(e.getMessage() !=null && e.getMessage().contains("Duplicate entry")) {
                throw new WebApplicationException("ServiceEnablement record already exist for externalServiceName : "+serviceEnablement.getExternalServiceName(), Response.Status.INTERNAL_SERVER_ERROR);
            }
            throw new WebApplicationException("Failed to add service enablement" +e.getMessage(), Response.Status.INTERNAL_SERVER_ERROR);
        }
    }

    public ServiceEnablement updateServiceEnablement(ServiceEnablement serviceEnablement, InttraPrincipal user) {

        LocalDateTime now = LocalDateTime.now();
        serviceEnablement.setLastModifiedBy(user.getName());
        serviceEnablement.setLastModifiedDate(now);

        return portPairDao.updateServiceEnablement(serviceEnablement);
    }
}
