package com.inttra.mercury;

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

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;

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

    // Locations
    public static final String AUMEL = "AUMEL";
    public static final String USNYC = "USNYC";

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
        sd.setName("participants");
        sd.setUri("https://api-alpha.inttra.com/network/reference/participants");
        return Arrays.asList(sd);
    }

    public List<ExternalServiceDefinition> createExternalServiceDefinitions() {
        ExternalServiceDefinition esd = new ExternalServiceDefinition();
        esd.setName("cma");
        esd.setUri("https://digital-services-apis-pre.cma-cgm.com/vesseloperation/route/v1/routings");
        esd.setMethod("GET");
        esd.setScacs(Arrays.asList(CMDU, APLU));
        return Arrays.asList(esd);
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

}
