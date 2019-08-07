package com.inttra.mercury;

import com.google.common.base.Strings;
import com.google.common.collect.Sets;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.oceanschedules.client.networkservices.participant.model.CarrierData;
import com.inttra.mercury.oceanschedules.client.networkservices.participant.model.CarrierDataField;
import com.inttra.mercury.oceanschedules.client.networkservices.participant.model.Identifier;
import com.inttra.mercury.oceanschedules.client.networkservices.participant.model.NetworkParticipant;
import com.inttra.mercury.oceanschedules.config.ElasticSearchConfig;
import com.inttra.mercury.oceanschedules.config.ExternalServiceDefinition;
import com.inttra.mercury.oceanschedules.config.OceanSchedulesConfig;
import com.inttra.mercury.oceanschedules.config.S3Config;
import com.inttra.mercury.oceanschedules.config.ServiceDiscovery;
import com.inttra.mercury.oceanschedules.config.ServiceDiscoveryConfig;
import com.inttra.mercury.oceanschedules.rto.SearchDateType;
import com.inttra.mercury.oceanschedules.util.SharedConstants;

import javax.ws.rs.HttpMethod;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class TestHelper {

    public static final String BUCKET = "bucket";
    public static final List<String> PATHS = Arrays.asList("staging/", "current/");
    public static final String PURGE_PATHS = "purge/";
    public static final String ED_INDEX_NAME = "os";

    // Carriers
    public static final String INTTRA = "INTTRA";
    public static final String INTTRA_ID = "0";
    public static final String MAEU = "MAEU";
    public static final String MAEU_ID = "1";
    public static final String CMDU = "CMDU";
    public static final String CMDU_ID = "2";
    public static final String SUDU = "SUDU";
    public static final String SUDU_ID = "3";
    public static final String APLU = "APLU";
    public static final String APLU_ID = "5";
    public static final String CA20 = "CA20";
    public static final String CA20_ID = "5";
    public static final String SPNU = "SPNU";
    public static final String SPNU_ID = "6";
    public static final String WECC = "WECC";
    public static final String WECC_ID = "7";
    public static final String MFUS = "MFUS";
    public static final String MFUS_ID = "8";

    // Locations
    public static final String AUMEL = "AUMEL"; //nearby 1
    public static final String AUABD = "AUABD"; //nearby 2
    public static final String AUBGW = "AUBGW"; //nearby 3

    public static final String USNYC = "USNYC"; //nearby 1
    public static final String USEWR = "USEWR"; //nearby 2

    public static final String DEHAM = "DEHAM";

    // Search Request values
    public static final String DEFAULT_ORIGIN = AUMEL;
    public static final String DEFAULT_DESTINATION = USNYC;
    public static final String DEFAULT_SEARCH_DATE = "2019-07-01";
    public static final String DEFAULT_END_DATE = "2019-08-05";
    public static final String DEFAULT_SEARCH_DATE_TYPE = SearchDateType.ByDepartureDate.name();
    public static final Integer DEFAULT_WEEKS_OUT = 5;
    public static final String DEFAULT_SCACS = CMDU;
    public static final String DEFAULT_DIRECT_ONLY = "false";
    public static final String DEFAULT_INCLUDE_NEARBY_ORIGIN_PORTS = "false";
    public static final String DEFAULT_INCLUDE_NEARBY_DESTINATION_PORTS = "false";

    public static final String PARTICIPANTS = "participants";
    public static final String PARTICIPANTS_URL = "https://api-alpha.inttra.com/network/reference/participants";
    public static final String CMA = "cma";
    public static final String CMA_URL = "https://cma-address.com";
    public static final String HS = "hs";
    public static final String HS_URL = "https://hs-address.com";

    public OceanSchedulesConfig createConfig() {
        OceanSchedulesConfig oceanSchedulesConfig = new OceanSchedulesConfig();
        oceanSchedulesConfig.setS3Config(createS3Config());
        oceanSchedulesConfig.setElasticSearchConfig(createEsConfig());
        oceanSchedulesConfig.setServiceDefinitions(createServiceDefinitions());
        oceanSchedulesConfig.setExternalServiceDefinitions(createExternalServiceDefinitions());
        oceanSchedulesConfig.setServiceDiscovery(createServiceDiscovery());
        return oceanSchedulesConfig;
    }

    public S3Config createS3Config() {
        S3Config s3Config = new S3Config();
        s3Config.setOceanSchedulesBucket(BUCKET);
        s3Config.setOceanSchedulesPurgeSourcePath(PATHS);
        s3Config.setOceanSchedulesPaths(PATHS);
        s3Config.setOceanSchedulesPurgePath(PURGE_PATHS);
        return s3Config;
    }

    public ElasticSearchConfig createEsConfig() {
        ElasticSearchConfig esConfig = new ElasticSearchConfig();
        esConfig.setOceanschedulesIndex(ED_INDEX_NAME);
        return esConfig;
    }

    public List<ServiceDefinition> createServiceDefinitions() {
        ServiceDefinition sd = new ServiceDefinition();
        sd.setName(PARTICIPANTS);
        sd.setUri(PARTICIPANTS_URL);
        return Arrays.asList(sd);
    }

    public List<ExternalServiceDefinition> createExternalServiceDefinitions() {
        ExternalServiceDefinition cmaApi = new ExternalServiceDefinition();
        cmaApi.setName(CMA);
        cmaApi.setUri(CMA_URL);
        cmaApi.setMethod(HttpMethod.GET);
        cmaApi.setScacs(Arrays.asList(CMDU, APLU));

        ExternalServiceDefinition hsApi = new ExternalServiceDefinition();
        hsApi.setName(HS);
        hsApi.setUri(HS_URL);
        cmaApi.setMethod(HttpMethod.GET);
        hsApi.setScacs(Arrays.asList(SUDU));

        return Arrays.asList(cmaApi, hsApi);
    }

    public ServiceDiscovery createServiceDiscovery() {
        ServiceDiscovery sd = new ServiceDiscovery();
        ServiceDiscoveryConfig inttraService = new ServiceDiscoveryConfig();
        inttraService.setType("geography-by-code");
        inttraService.setId(INTTRA_ID);
        inttraService.setOwner(INTTRA.toLowerCase());
        inttraService.setMethod("GET");
        inttraService.setProtocol("https");
        inttraService.setDomain("api-alpha.inttra.com");
        inttraService.setBaseUri("/network/reference/geography");

        ServiceDiscoveryConfig carrierService = new ServiceDiscoveryConfig();
        carrierService.setType("schedule");
        carrierService.setId(SUDU_ID);
        carrierService.setOwner(SUDU.toLowerCase());
        carrierService.setMethod("GET");
        carrierService.setProtocol("https");
        carrierService.setDomain("hsvk14nbqe.execute-api.eu-central-1.amazonaws.com");
        carrierService.setBaseUri("/api/v1");
        carrierService.setPath("/schedules/pointtopoint");

        sd.setInttraResources(Arrays.asList(inttraService));
        sd.setCarrierResources(Arrays.asList(carrierService));
        return sd;
    }

    public List<CarrierData> createCarrierDataList() {
        return Arrays.asList(
                createCarrierData(MAEU_ID, MAEU),
                createCarrierData(CMDU_ID, CMDU),
                createCarrierData(SUDU_ID, SUDU),
                createCarrierData(APLU_ID, APLU),
                createCarrierData(CA20_ID, CA20)
        );
    }

    public CarrierData createCarrierData(String carrierId, String scac) {
        CarrierData carrierData = new CarrierData();
        carrierData.setCarrierId(carrierId);
        carrierData.setScacCode(scac);
        carrierData.setCarrierName(scac);
        carrierData.setOsDataSourceType(new HashSet<>());
        return carrierData;
    }

    public List<NetworkParticipant> createNetworkParticipantList() {
        return Arrays.asList(
                createNetworkParticipant(MAEU_ID, MAEU),
                createNetworkParticipant(CMDU_ID, CMDU),
                createNetworkParticipant(SUDU_ID, SUDU),
                createNetworkParticipant(APLU_ID, APLU),
                createNetworkParticipant(CA20_ID, CA20)
        );
    }

    public NetworkParticipant createNetworkParticipant(String carrierId, String scac) {
        NetworkParticipant networkParticipant = new NetworkParticipant();
        networkParticipant.setGlobalId(carrierId);
        networkParticipant.setId(Integer.valueOf(carrierId));
        networkParticipant.setName(scac);
        Identifier cid = new Identifier();
        cid.setType(CarrierDataField.CARRIER_ID_TYPE.getField());
        cid.setValue(carrierId);
        Identifier sid = new Identifier();
        sid.setType(CarrierDataField.SCAC_CODE_TYPE.getField());
        sid.setValue(scac);
        networkParticipant.setIdentifier(Arrays.asList(cid, sid));
        return networkParticipant;
    }

    public Map<String, Object> buildValidatedRequest(String scacs,
                                                     String origin,
                                                     String destination,
                                                     String dateType,
                                                     String searchDate,
                                                     int weeksOut,
                                                     String directOnly,
                                                     String includeNearbyOrigin,
                                                     String includeNearbyDestination,
                                                     Set<String> validScacs,
                                                     Set<String> validOrigins,
                                                     Set<String> validDestinations) {
        Map<String, Object> inputQueryParam = new HashMap<>();
        if (!Strings.isNullOrEmpty(scacs)) {
            inputQueryParam.put(SharedConstants.SCACS, scacs);
        }
        inputQueryParam.put(SharedConstants.ORIGIN_PORT, origin);
        inputQueryParam.put(SharedConstants.DESTINATION_PORT, destination);
        inputQueryParam.put(SharedConstants.SEARCH_DATE_TYPE, dateType);
        inputQueryParam.put(SharedConstants.SEARCH_DATE, searchDate);
        inputQueryParam.put(SharedConstants.WEEKS_OUT, weeksOut);
        if (!Strings.isNullOrEmpty(directOnly)) {
            inputQueryParam.put(SharedConstants.DIRECT, directOnly);
        }
        if (!Strings.isNullOrEmpty(includeNearbyOrigin)) {
            inputQueryParam.put(SharedConstants.INCLUDE_NEARBY_ORIGIN_PORTS, includeNearbyOrigin);
        }
        if (!Strings.isNullOrEmpty(includeNearbyDestination)) {
            inputQueryParam.put(SharedConstants.INCLUDE_NEARBY_DESTINATION_PORTS, includeNearbyDestination);
        }
        if (validScacs != null && !validScacs.isEmpty()) {
            inputQueryParam.put(SharedConstants.ENRICH_SCAC_CODE_SET, validScacs);
        }
        if (validOrigins != null && !validOrigins.isEmpty()) {
            inputQueryParam.put(SharedConstants.ENRICH_ORIGIN_UNLOC_SET, validOrigins);
        }
        if (validDestinations != null && !validDestinations.isEmpty()) {
            inputQueryParam.put(SharedConstants.ENRICH_DESTINATION_UNLOC_SET, validDestinations);
        }
        return inputQueryParam;
    }

    public Map<String, Object> buildSingleDefaultRequest() {
        return buildValidatedRequest(
                DEFAULT_SCACS,
                DEFAULT_ORIGIN,
                DEFAULT_DESTINATION,
                DEFAULT_SEARCH_DATE_TYPE,
                DEFAULT_SEARCH_DATE,
                DEFAULT_WEEKS_OUT,
                DEFAULT_DIRECT_ONLY,
                DEFAULT_INCLUDE_NEARBY_ORIGIN_PORTS,
                DEFAULT_INCLUDE_NEARBY_DESTINATION_PORTS,
                Sets.newHashSet(DEFAULT_SCACS),
                Sets.newHashSet(DEFAULT_ORIGIN),
                Sets.newHashSet(DEFAULT_DESTINATION)
        );
    }

    public Map<String, Object> buildMultiDefaultRequest() {
        return buildValidatedRequest(
                DEFAULT_SCACS + "," + SUDU,
                DEFAULT_ORIGIN,
                DEFAULT_DESTINATION,
                DEFAULT_SEARCH_DATE_TYPE,
                DEFAULT_SEARCH_DATE,
                DEFAULT_WEEKS_OUT,
                DEFAULT_DIRECT_ONLY,
                "true",
                "true",
                Sets.newHashSet(DEFAULT_SCACS, SUDU),
                Sets.newHashSet(DEFAULT_ORIGIN, AUABD, AUBGW),
                Sets.newHashSet(DEFAULT_DESTINATION, USEWR)
        );
    }
}
