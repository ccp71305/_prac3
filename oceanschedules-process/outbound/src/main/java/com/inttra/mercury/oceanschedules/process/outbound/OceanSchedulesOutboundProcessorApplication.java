package com.inttra.mercury.oceanschedules.process.outbound;

import com.amazonaws.services.elasticmapreduce.AmazonElasticMapReduce;
import com.amazonaws.services.elasticmapreduce.AmazonElasticMapReduceClientBuilder;
import com.amazonaws.services.elasticmapreduce.model.InstanceFleet;
import com.amazonaws.services.elasticmapreduce.model.InstanceFleetProvisioningSpecifications;
import com.amazonaws.services.elasticmapreduce.model.InstanceFleetStatus;
import com.amazonaws.services.elasticmapreduce.model.InstanceFleetTimeline;
import com.amazonaws.services.elasticmapreduce.model.ListInstanceFleetsRequest;
import com.amazonaws.services.elasticmapreduce.model.ListInstanceFleetsResult;
import com.amazonaws.services.elasticmapreduce.model.SpotProvisioningSpecification;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import com.google.common.base.Strings;
import com.google.inject.Guice;
import com.google.inject.Injector;
import com.inttra.mercury.oceanschedules.process.common.ObjectMapperUtil;
import com.inttra.mercury.oceanschedules.process.common.config.AWSClientConfiguration;
import com.inttra.mercury.oceanschedules.process.common.listener.Listener;
import com.inttra.mercury.oceanschedules.process.common.networkservices.auth.AuthUtil;
import com.inttra.mercury.oceanschedules.process.outbound.config.OceanSchedulesOutboundProcessorConfiguration;
import com.inttra.mercury.oceanschedules.process.outbound.module.OceanSchedulesOutboundProcessModule;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FileUtils;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.util.Date;
import java.util.List;
import java.util.Map;

@Slf4j
public class OceanSchedulesOutboundProcessorApplication {

    private static OceanSchedulesOutboundProcessorConfiguration oceanSchedulesOutboundProcessorConfiguration;

    public static void main(String[] args) {
        if (args == null || args.length != 1 || Strings.isNullOrEmpty(args[0])) {
            throw new IllegalArgumentException("Must provide environment label of configuration file");
        }
        try {
            oceanSchedulesOutboundProcessorConfiguration = loadConfig(args[0]);
            setEMRBlockDurationFromClustDefinition();
            AuthUtil.setClientIdAndClientSecret(oceanSchedulesOutboundProcessorConfiguration.getServiceDefinitions(), AuthUtil.DEFAULT_AUTH_SERVICE_NAME);
            final Injector injector = Guice.createInjector(new OceanSchedulesOutboundProcessModule(oceanSchedulesOutboundProcessorConfiguration));
            Listener sqsListener = injector.getInstance(Listener.class);
            sqsListener.startup();
        } catch (Exception e) {
            log.error("PROCESS FAILED", e);
            System.exit(-1);
        }
        log.info("PROCESS COMPLETED SUCCESSFULLY");
    }

    private static OceanSchedulesOutboundProcessorConfiguration loadConfig(String env) throws IOException {
        String configPath = "/conf/" + env + "/config.yaml";
        InputStream in = OceanSchedulesOutboundProcessorApplication.class.getResourceAsStream(configPath);
        if (in == null) {
            throw new NullPointerException("Could not find resource file: " + configPath);
        }
        File file = new File("config.yaml");
        FileUtils.copyInputStreamToFile(in, file);
        log.info("Mapping YAML to Config Object");
        if (file.exists()) {
            final ObjectMapper mapper = new ObjectMapper(new YAMLFactory());
            return mapper.readValue(file, OceanSchedulesOutboundProcessorConfiguration.class);
        } else {
            throw new FileNotFoundException("Could not find file: " + configPath);
        }
    }

    private static void setEMRBlockDurationFromClustDefinition() {
        Integer emrBlockDuration = 0;
        Date emrStartDate = null;
        try {
            String emrClusterId = getClusterId();
            InstanceFleet instanceFleet = getFirstInstanceFleetFromEmrCluster(emrClusterId);
            emrBlockDuration = getBlockDuration(instanceFleet);
            emrStartDate = getStartTime(instanceFleet);
        } catch (Exception e) {
            log.error("Error retrieving EMR Block Duration", e);
        }
        oceanSchedulesOutboundProcessorConfiguration.setEmrBlockDuration(emrBlockDuration);
        oceanSchedulesOutboundProcessorConfiguration.setEmrStartDate(emrStartDate);
    }

    private static String getClusterId() throws IOException {
        String emrClusterJobFileName = "/mnt/var/lib/info/job-flow.json";
        File emrJsonFile = new File(emrClusterJobFileName);
        if (emrJsonFile.exists()) {
            String emrJson = new String(Files.readAllBytes(emrJsonFile.toPath()));
            Map emrMap = ObjectMapperUtil.fromJsonString(emrJson,Map.class);
            return (String)emrMap.getOrDefault("jobFlowId",null);
        }
        log.warn("File not found {}", emrClusterJobFileName);
        return null;
    }

    private static InstanceFleet getFirstInstanceFleetFromEmrCluster(String emrClusterId) {
        if (emrClusterId != null) {
            AmazonElasticMapReduce emrClient = AmazonElasticMapReduceClientBuilder.standard().withClientConfiguration(AWSClientConfiguration.sns_publish).build();
            ListInstanceFleetsRequest listInstanceFleetsRequest = new ListInstanceFleetsRequest();
            listInstanceFleetsRequest.setClusterId(emrClusterId);
            ListInstanceFleetsResult listInstanceFleetsResult = emrClient.listInstanceFleets(listInstanceFleetsRequest);
            List<InstanceFleet> instanceFleets = listInstanceFleetsResult.getInstanceFleets();
            if (instanceFleets != null && instanceFleets.size() > 0) {
                return instanceFleets.get(0);
            }
        }
        return null;
    }

    private static Integer getBlockDuration(InstanceFleet instanceFleet) {
        if (instanceFleet != null ) {
            InstanceFleetProvisioningSpecifications launchSpecifications =  instanceFleet.getLaunchSpecifications();
            SpotProvisioningSpecification spotProvisioningSpecification = launchSpecifications.getSpotSpecification();
            return spotProvisioningSpecification.getBlockDurationMinutes();
        }
        return 0;
    }

    private static Date getStartTime(InstanceFleet instanceFleet) {
        if (instanceFleet != null ) {
            InstanceFleetStatus instanceFleetStatus =  instanceFleet.getStatus();
            InstanceFleetTimeline timeline = instanceFleetStatus.getTimeline();
            return timeline.getReadyDateTime();
        }
        return null;
    }
}
