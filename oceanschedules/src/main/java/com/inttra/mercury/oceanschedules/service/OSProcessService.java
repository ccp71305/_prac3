package com.inttra.mercury.oceanschedules.service;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.google.common.base.Strings;
import com.google.common.collect.ImmutableMap;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.oceanschedules.config.OceanSchedulesConfig;
import com.inttra.mercury.oceanschedules.util.sns.SNSClient;
import com.inttra.mercury.oceanschedules.util.sns.model.MetaData;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Singleton
@Slf4j
public class OSProcessService {
    private static final String SUCCESS = "Successfully submitted message to SNS";
    private static final String FAILURE = "Failed submission to SNS";
    private static final long ELAPSE_MINUTES = 15;
    private static final String SCAC = "scac";
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
            .configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false);

    private final CarrierService carrierService;
    private final SNSClient snsClient;
    private final OceanSchedulesConfig oceanSchedulesConfig;

    private Set<String> ediDataScacCodes;
    private ZonedDateTime ediDataUpdateTime;

    @Inject
    public OSProcessService(CarrierService carrierService, SNSClient snsClient, OceanSchedulesConfig oceanSchedulesConfig){
        this.carrierService = carrierService;
        this.snsClient = snsClient;
        this.oceanSchedulesConfig = oceanSchedulesConfig;
        loadEdiDataScacCodes();
    }

    private void loadEdiDataScacCodes() {
        ZonedDateTime now = ZonedDateTime.now();
        if (ediDataUpdateTime == null || ediDataUpdateTime.plusMinutes(ELAPSE_MINUTES).isBefore(now)) {
            ediDataUpdateTime = now;
            ediDataScacCodes = carrierService.getCarrierScacCodesByEdiData();
        }
    }

    /**
     * Start staging process (send new MetaDaa message to Staging SNS)
     * @param scacCodes - One or more scac codes to be processed
     * @return List of maps should the result of each scac SNS submission
     */
    public List<Map> startStaging(List<String> scacCodes) {
        List<String> validScacCodes = validateOrGetScacCodes(scacCodes);
        return validScacCodes.stream()
                .map(scac -> {
                    try {
                        sendStagingMessage(scac);
                        return ImmutableMap.of(scac, SUCCESS);
                    } catch (Exception ex) {
                        log.error("Error while submitting staging message to SNS for carrier {}", scac);
                        return ImmutableMap.of(scac, FAILURE);
                    }
                })
                .collect(Collectors.toList());
    }


    /**
     * If scacCodes list is not null or empty, then ensure each scac code in list is valid
     * If scacCodes list is null or empty, then return all scac codes providing EDI data
     * @param scacCodes - List of scac codes
     * @return Validated list of scac codes or list of scac codes who provide EDI data
     */
    private List<String> validateOrGetScacCodes(List<String> scacCodes) {
        if (scacCodes == null || scacCodes.isEmpty()) {
            return new ArrayList<>(ediDataScacCodes);
        }
        return scacCodes
                .stream()
                .filter(scac -> {
                    if (scacCodeIsValid(scac)) {
                        return true;
                    }
                    log.warn("Invalid SCAC code {} was provided", scac);
                    return false;
                })
                .collect(Collectors.toList());
    }

    /**
     * Validates scac code again list of known scac code which provide EDI data
     * @param scacCode - Code to be valdated
     * @return True if scac code is found in list of known scac codes. False otherwise
     */
    private boolean scacCodeIsValid(String scacCode) {
        return ediDataScacCodes.contains(scacCode);
    }

    /**
     * Submit message to Start Staging Process for given scac
     * @param scac - SCAC code to be included in SNS message
     */
    private void sendStagingMessage(String scac) throws IOException {
        String snsTopic = oceanSchedulesConfig.getSNSConfig().getOceanSchedulesStagingArn();
        MetaData stagingMetaData =  buildStagingMetaData(scac);
        String snsContent = OBJECT_MAPPER.writeValueAsString(stagingMetaData);
        snsClient.sendMessage(snsTopic, snsContent);
    }

    private MetaData buildStagingMetaData(String scac) {
        MetaData metaData = new MetaData();
        String workflowId = UUID.randomUUID().toString();
        metaData.setMessageId(UUID.randomUUID().toString());
        metaData.setRootWorkflowId(workflowId);
        metaData.setParentWorkflowId(workflowId);
        metaData.setWorkflowId(workflowId);
        Map<String, String> projections = new HashMap<>();
        projections.put(SCAC, scac);
        metaData.setProjections(projections);
        return metaData;
    }
}
