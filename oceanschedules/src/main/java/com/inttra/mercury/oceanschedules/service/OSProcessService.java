package com.inttra.mercury.oceanschedules.service;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.google.common.base.Strings;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.inject.Inject;
import com.inttra.mercury.oceanschedules.config.OceanSchedulesConfig;
import com.inttra.mercury.oceanschedules.model.CutoffOffset;
import com.inttra.mercury.oceanschedules.util.sns.SNSClient;
import com.inttra.mercury.oceanschedules.util.sns.model.MetaData;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
public class OSProcessService {
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss").withZone(ZoneOffset.UTC);
    private static final String SUCCESS = "Successfully submitted message to SNS";
    private static final String FAILURE = "Failed submission to SNS";
    private static final String INVALID_SCAC_FAILURE = "SCAC code is invalid";
    private static final String EMPTY_SCAC_FAILURE = "SCAC code is missing";
    private static final String EMPTY_SCAC = "";
    private static final String SCAC = "scac";
    private static final String INTTRA_COMPANY_ID = "inttraCompanyIds";
    private static final String INVALID_SCAC_OR_INTTRA_COMPANY_ID_FAILURE = "SCAC code or Inttra Company Id is invalid";
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
            .configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false);
    private final CarrierService carrierService;
    private final SNSClient snsClient;
    private final OceanSchedulesConfig oceanSchedulesConfig;


    @Inject
    public OSProcessService(CarrierService carrierService, SNSClient snsClient, OceanSchedulesConfig oceanSchedulesConfig) {
        this.carrierService = carrierService;
        this.snsClient = snsClient;
        this.oceanSchedulesConfig = oceanSchedulesConfig;
    }


    /**
     * Start staging process (send new MetaData message to Staging SNS)
     *
     * @param scacCodes - One or more scac codes to be processed
     * @return List of maps containing the result of each scac SNS submission
     */
    public List<Map> startStaging(List<String> scacCodes) {
        String snsTopic = oceanSchedulesConfig.getSNSConfig().getOceanSchedulesStagingArn();
        return startProcessByScac(scacCodes, snsTopic);
    }

    /**
     * Start loader process for the given metadata message
     * Sends MetaData message to Loader SNS
     *
     * @param metaData - Metadata object from staging process
     * @return List of maps containing the result of each SNS submission
     */
    public List<Map> startLoader(MetaData metaData) {
        String snsTopic = oceanSchedulesConfig.getSNSConfig().getOceanSchedulesLoaderArn();
        return startProcessByMetaData(metaData, snsTopic);
    }

    /**
     * Start loader process for the given SCAC Code
     * Sends new MetaData message to Loader SNS
     *
     * @param scacCodes - One or more scac codes to be processed
     * @return List of maps containing the result of each SNS submission
     */
    public List<Map> startLoader(List<String> scacCodes) {
        String snsTopic = oceanSchedulesConfig.getSNSConfig().getOceanSchedulesLoaderArn();
        return startProcessByScac(scacCodes, snsTopic);
    }

    /**
     * Start outbound process for the given metadata message
     * Sends MetaData message to Outbound SNS
     *
     * @param metaData - Metadata object from staging process
     * @return List of maps containing the result of each SNS submission
     */
    public List<Map> startOutbound(MetaData metaData) {
        String snsTopic = oceanSchedulesConfig.getSNSConfig().getOceanSchedulesOutboundArn();
        return startProcessByMetaData(metaData, snsTopic);
    }

    /**
     * Start outbound process for the given metadata message
     * Sends new MetaData message to Outbound SNS
     *
     * @param scacCodes - One or more scac codes to be processed
     * @return List of maps containing the result of each SNS submission
     */
    public List<Map> startOutbound(List<String> scacCodes) {
        String snsTopic = oceanSchedulesConfig.getSNSConfig().getOceanSchedulesOutboundArn();
        return startProcessByScac(scacCodes, snsTopic);
    }

    public List<Map> startOutbound(List<String> scacCodes, String inttraCompanyIds) {
        String snsTopic = oceanSchedulesConfig.getSNSConfig().getOceanSchedulesOutboundArn();
        return startProcessByScacAndInttraCompanyId(scacCodes, inttraCompanyIds, snsTopic);
    }

    private List<Map> startProcessByScac(List<String> scacCodes, String snsTopic) {
        Map<String, Boolean> validScacCodes = validateOrGetScacCodeList(scacCodes);
        return validScacCodes.entrySet().stream()
                .map(entry -> {
                    String scac = entry.getKey();
                    try {
                        if (entry.getValue()) {
                            sendSnsMessageByScac(scac, snsTopic);
                            log.info("Submitted SCAC code {} to SNS {}", scac, snsTopic);
                            return ImmutableMap.of(scac, createNewProcessStatus(SUCCESS));
                        } else {
                            log.error("Provided SCAC code is invalid {}", scac);
                            return ImmutableMap.of(scac, createNewProcessStatus(INVALID_SCAC_FAILURE));
                        }
                    } catch (Exception ex) {
                        log.error("Error while submitting staging message to SNS for carrier {}", scac, ex);
                        return ImmutableMap.of(scac, createNewProcessStatus(FAILURE));
                    }
                })
                .collect(Collectors.toList());
    }

    private List<Map> startProcessByMetaData(MetaData metaData, String snsTopic) {
        final Set<String> ediDataScacCodes = carrierService.getCarrierScacCodesByEdiData();
        final Set<String> apiScacCodes = carrierService.getCarrierScacCodesByApiData();
        final Set<String> combinedScacCodes = new HashSet<>();
        combinedScacCodes.addAll(ediDataScacCodes);
        combinedScacCodes.addAll(apiScacCodes);
        List<Map> result = new ArrayList<>();
        String scac = getScacFromMetaData(metaData);
        if (Strings.isNullOrEmpty(scac)) {
            log.error("SCAC code is null within MetaData {}", metaData);
            result.add(ImmutableMap.of(EMPTY_SCAC, createNewProcessStatus(EMPTY_SCAC_FAILURE)));
        } else if (!scacCodeIsValid(scac, combinedScacCodes)) {
            log.error("SCAC code is invalid within MetaData {}", metaData);
            result.add(ImmutableMap.of(scac, createNewProcessStatus(INVALID_SCAC_FAILURE)));
        } else {
            try {
                sendSnsMessageByMetaData(metaData, snsTopic);
                log.info("Submitted SCAC code {} to SNS {}", scac, snsTopic);
                result.add(ImmutableMap.of(scac, createNewProcessStatus(SUCCESS)));
            } catch (Exception ex) {
                log.error("Error while submitting loader message to SNS for carrier {}", scac, ex);
                result.add(ImmutableMap.of(scac, createNewProcessStatus(FAILURE)));
            }
        }
        return result;
    }

    private List<Map> startProcessByScacAndInttraCompanyId(List<String> scacCodes, String inttraCompanyIds, String snsTopic) {
        Map<String, Boolean> validScacCodes = validateOrGetScacCodeList(scacCodes);
        return validScacCodes.entrySet().stream()
                .map(entry -> {
                    String scac = entry.getKey();
                    try {
                        if (entry.getValue()) {
                            sendSnsMessageByScacAndInttraCompanyId(scac, inttraCompanyIds, snsTopic);
                            log.info("Submitted SCAC code {} with Inttra Company Ids {} to SNS {}", scac, inttraCompanyIds, snsTopic);
                            return ImmutableMap.of(scac, createNewProcessStatus(SUCCESS));
                        } else {
                            log.error("Provided SCAC code {} or Inttra Company Ids {} is invalid", scac, inttraCompanyIds);
                            return ImmutableMap.of(scac, createNewProcessStatus(INVALID_SCAC_OR_INTTRA_COMPANY_ID_FAILURE));
                        }
                    } catch (Exception ex) {
                        log.error("Error while submitting staging message to SNS for carrier {}", scac, ex);
                        return ImmutableMap.of(scac, createNewProcessStatus(FAILURE));
                    }
                })
                .collect(Collectors.toList());
    }

    /**
     * If scacCodes list to be validated is null or empty, then return all Scac Codes found in S3 folders (providied by EDI)
     * If scacCodes list to be validated is not null and not empty, then validate each scac code in list
     *
     * @param scacCodes - List of scac codes to be validated
     * @return Map with SCAC code as key and validated status as value
     */
    private Map<String, Boolean> validateOrGetScacCodeList(List<String> scacCodes) {
        final Set<String> ediDataScacCodes = carrierService.getCarrierScacCodesByEdiData();
        final Set<String> apiScacCodes = carrierService.getCarrierScacCodesByApiData();
        Set<String> combinedScacCodes= new HashSet<>();
        combinedScacCodes.addAll(ediDataScacCodes);
        combinedScacCodes.addAll(apiScacCodes);
        final Map<String, Boolean> validatedScac = new HashMap<>();
        if (scacCodes == null || scacCodes.isEmpty()) {
            combinedScacCodes.forEach(scac -> validatedScac.put(scac, true));
        } else {
            scacCodes.forEach(scac -> validatedScac.put(scac, scacCodeIsValid(scac, combinedScacCodes)));
        }
        return validatedScac;
    }

    /**
     * Validates Scac Code
     *
     * @param scacCode         - Code to be validated
     * @param ediDataScacCodes - List of scac codes from S3 bucket (provided via EDI)
     * @return True if scac code is found in list of known scac codes. False otherwise
     */
    private boolean scacCodeIsValid(String scacCode, Set<String> ediDataScacCodes) {
        return ediDataScacCodes.contains(scacCode);
    }

    private String getScacFromMetaData(MetaData metaData) {
        Map<String, String> projections = metaData.getProjections();
        if (projections != null) {
            return projections.get(SCAC);
        }
        return null;
    }

    private void sendSnsMessageByMetaData(MetaData metaData, String snsTopic) throws IOException {
        MetaData updatedMetaData = updateMetaData(metaData);
        sendSnsMessage(updatedMetaData, snsTopic);
    }

    private void sendSnsMessageByScac(String scac, String snsTopic) throws IOException {
        MetaData metaData = createMetaDataByScac(scac);
        sendSnsMessage(metaData, snsTopic);
    }

    private void sendSnsMessageByScacAndInttraCompanyId(String scac, String inttraCompanyIds, String snsTopic) throws IOException {
        MetaData metaData = createMetaDataByScacAndInttraCompanyId(scac, inttraCompanyIds);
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

    private MetaData createMetaDataByScacAndInttraCompanyId(String scac, String inttraCompanyIds) {
        MetaData metaData = createMetaDataByScac(scac);
        Map<String, String> projections = metaData.getProjections();
        projections.put(INTTRA_COMPANY_ID, inttraCompanyIds);
        metaData.setProjections(projections);
        return metaData;
    }

    private MetaData updateMetaData(MetaData metaData) {
        metaData.setMessageId(UUID.randomUUID().toString());
        metaData.setWorkflowId(UUID.randomUUID().toString());
        return metaData;
    }

    /**
     * Purge SCAC data
     *
     * @param scac - SCAC code to be deleted from Elastic Search and S3
     * @return List of maps containing the result of purge
     */
    public List<Map> purgeData(String scac) {
        Map<String, String> result = new HashMap<>();
        result.putAll(carrierService.purgeS3Data(scac));
        result.putAll(carrierService.purgeElasticSearchData(scac));
        return ImmutableList.of(result);
    }

    private CutoffOffset.OSProcessStatus createNewProcessStatus(String message) {
        return new CutoffOffset.OSProcessStatus(message, ZonedDateTime.now(ZoneId.of("UTC")).format(DATE_TIME_FORMATTER));
    }

    public List<Map> startAggregator(List<String> scacCodes) {
        String snsTopic = oceanSchedulesConfig.getSNSConfig().getOceanSchedulesAggregatorArn();
        return startProcessByScac(scacCodes, snsTopic);
    }


    public List<Map> startAggregator(MetaData metaData) {
        String snsTopic = oceanSchedulesConfig.getSNSConfig().getOceanSchedulesAggregatorArn();
        return startAggregatorProcessByMetaData(metaData, snsTopic);
    }


    private List<Map> startAggregatorProcessByMetaData(MetaData metaData, String snsTopic) {
        List<Map> result = new ArrayList<>();
        String scac = getScacFromMetaData(metaData);
        if (Strings.isNullOrEmpty(scac)) {
            log.error("SCAC code is null within MetaData {}", metaData);
            result.add(ImmutableMap.of(EMPTY_SCAC, createNewProcessStatus(EMPTY_SCAC_FAILURE)));
        } else {
            try {
                sendSnsMessageByMetaData(metaData, snsTopic);
                log.info("Submitted SCAC code {} to SNS {}", scac, snsTopic);
                result.add(ImmutableMap.of(scac, createNewProcessStatus(SUCCESS)));
            } catch (Exception ex) {
                log.error("Error while submitting Aggregator message to SNS for carrier {}", scac, ex);
                result.add(ImmutableMap.of(scac, createNewProcessStatus(FAILURE)));
            }
        }
        return result;
    }
}
