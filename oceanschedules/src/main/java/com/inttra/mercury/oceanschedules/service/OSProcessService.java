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
    private static final String INVALID_OR_EMPTY_SCAC_FAILURE = "SCAC code is missing or invalid";
    private static final long ELAPSE_MINUTES = 15;
    private static final String EMPTY_SCAC = "";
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
     * Start staging process (send new MetaData message to Staging SNS)
     * @param scacCodes - One or more scac codes to be processed
     * @return List of maps containing the result of each scac SNS submission
     */
    public List<Map> startStaging(List<String> scacCodes) {
        String snsTopic = oceanSchedulesConfig.getSNSConfig().getOceanSchedulesStagingArn();
        return startProcessByScac(scacCodes, snsTopic);
    }

    /**
     * Start loader process for the given metadata message
     * Sends new MetaData message to Loader SNS
     * @param metaData - Metadata object from staging process
     * @return List of maps containing the result of each SNS submission
     */
    public List<Map> startLoader(MetaData metaData) {
        String snsTopic = oceanSchedulesConfig.getSNSConfig().getOceanSchedulesLoaderArn();
        return startProcessByMetaData(metaData, snsTopic);
    }

    /**
     * Start outbound process for the given metadata message
     * Sends new MetaData message to Outbound SNS
     * @param metaData - Metadata object from staging process
     * @return List of maps containing the result of each SNS submission
     */
    public List<Map> startOutbound(MetaData metaData) {
        String snsTopic = oceanSchedulesConfig.getSNSConfig().getOceanSchedulesOutboundArn();
        return startProcessByMetaData(metaData, snsTopic);
    }

    private List<Map> startProcessByScac(List<String> scacCodes, String snsTopic) {
        List<String> validScacCodes = validateOrGetScacCodes(scacCodes);
        return validScacCodes.stream()
                .map(scac -> {
                    try {
                        sendSnsMessageByScac(scac, snsTopic);
                        return ImmutableMap.of(scac, SUCCESS);
                    } catch (Exception ex) {
                        log.error("Error while submitting staging message to SNS for carrier {}", scac, ex);
                        return ImmutableMap.of(scac, FAILURE);
                    }
                })
                .collect(Collectors.toList());
    }

    private List<Map> startProcessByMetaData(MetaData metaData, String snsTopic) {
        List<Map> result = new ArrayList<>();
        String scac = getScacFromMetaData(metaData);
        if (Strings.isNullOrEmpty(scac)) {
            log.error("SCAC code is null within Staging MetaData {}", metaData);
            result.add( ImmutableMap.of(EMPTY_SCAC, INVALID_OR_EMPTY_SCAC_FAILURE));
        } else {
            try {
                sendSnsMessageByMetaData(metaData, snsTopic);
                result.add( ImmutableMap.of(scac, SUCCESS));
            } catch (Exception ex) {
                log.error("Error while submitting loader message to SNS for carrier {}", scac, ex);
                result.add( ImmutableMap.of(scac, FAILURE));
            }
        }
        return result;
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
     * @param scacCode - Code to be validated
     * @return True if scac code is found in list of known scac codes. False otherwise
     */
    private boolean scacCodeIsValid(String scacCode) {
        return ediDataScacCodes.contains(scacCode);
    }

    private String getScacFromMetaData(MetaData metaData) {
        Map<String,String> projections = metaData.getProjections();
        if (projections != null) {
            String scac = projections.get(SCAC);
            if (scacCodeIsValid(scac)) {
                return scac;
            }
        }
        return null;
    }

    private void sendSnsMessageByMetaData(MetaData metaData, String snsTopic) throws IOException {
        MetaData updatedMetaData =  updateMetaData(metaData);
        sendSnsMessage(updatedMetaData, snsTopic);
    }

    private void sendSnsMessageByScac(String scac, String snsTopic) throws IOException {
        MetaData metaData =  createMetaDataByScac(scac);
        sendSnsMessage(metaData, snsTopic);
    }

    private void sendSnsMessage(MetaData metaData, String snsTopic) throws IOException {
        String snsContent = OBJECT_MAPPER.writeValueAsString(metaData);
        snsClient.sendMessage(snsTopic, snsContent);
    }

    private MetaData createMetaDataByScac(String scac) {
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

    private MetaData updateMetaData(MetaData metaData) {
        metaData.setMessageId(UUID.randomUUID().toString());
        metaData.setWorkflowId(UUID.randomUUID().toString());
        return metaData;
    }

}
