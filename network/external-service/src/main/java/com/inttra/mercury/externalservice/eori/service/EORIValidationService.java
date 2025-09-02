package com.inttra.mercury.externalservice.eori.service;

import com.google.common.collect.Lists;
import com.google.inject.Inject;
import com.inttra.mercury.externalservice.eori.model.EORIValidation;
import com.inttra.mercury.externalservice.eori.model.EoriResponse;
import com.inttra.mercury.externalservice.eori.model.EoriValidationResult;
import com.inttra.mercury.externalservice.eori.persistance.EORIValidationResultDao;
import com.inttra.mercury.externalservice.eori.model.EORIDetails;
import com.inttra.mercury.externalservice.module.ExternalServiceConfiguration;
import jakarta.xml.ws.BindingProvider;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
public class EORIValidationService {
    private final EORIValidation eoriValidationPort;
    private final EORIValidationResultDao eoriValidationResultDao;
    private static final int BATCH_SIZE_EORI = 5;
    private final ExternalServiceConfiguration externalServiceConfiguration;

    @Inject
    public EORIValidationService(EORIValidation eoriValidationPort,
                                 EORIValidationResultDao eoriValidationResultDao,
                                 ExternalServiceConfiguration externalServiceConfiguration) {
        this.eoriValidationPort = eoriValidationPort;
        this.eoriValidationResultDao = eoriValidationResultDao;
        this.externalServiceConfiguration = externalServiceConfiguration;
        System.out.println("[EORIValidationService:constructor] eoriCacheExpirationMinutes from config: " + externalServiceConfiguration.getEoriCacheExpirationMinutes());
    }

    private void saveResult(Map<String, EORIDetails> resultMap, String eori, boolean valid, String message, boolean sourceAvailable) {
        int expirationMinutes = externalServiceConfiguration.getEoriCacheExpirationMinutes();
        System.out.println("[EORIValidationService] eoriCacheExpirationMinutes from config: " + expirationMinutes);
        // Trim error message if longer than 512 characters
        String trimmedMessage = message != null && message.length() > 512 ? message.substring(0, 512) : message;
        EORIDetails entity = EORIDetails.builder()
                .eoriNumber(eori)
                .valid(valid)
                .errorMessage(trimmedMessage)
                .sourceAvailable(sourceAvailable)
                .expirationDate(LocalDateTime.now().plusMinutes(expirationMinutes))
                .lastModifiedDate(LocalDateTime.now())
                .build();
        eoriValidationResultDao.upsert(entity);
        resultMap.put(eori, entity);
    }

    public List<EORIDetails> validateEORIList(List<String> eoriList) {
        if (eoriList == null || eoriList.isEmpty()) {
            return java.util.Collections.emptyList();
        }
        // Make EORI list unique
        List<String> uniqueEoriList = eoriList.stream().distinct().collect(Collectors.toList());
        Map<String, EORIDetails> resultMap = new HashMap<>();
        // Fetch cached/valid EORI details in one DB call
        List<EORIDetails> cachedList = eoriValidationResultDao.findByEoriNumbers(uniqueEoriList);
        for (EORIDetails cached : cachedList) {
            resultMap.put(cached.getEoriNumber(), cached);
        }
        // Find which need validation
        List<String> toValidate = uniqueEoriList.stream()
                .filter(eori -> !resultMap.containsKey(eori))
                .collect(Collectors.toList());
        if (!toValidate.isEmpty()) {
            for (List<String> batch : Lists.partition(toValidate, BATCH_SIZE_EORI)) {
                boolean sourceAvailable = true;
                try {
                    configureTimeouts(eoriValidationPort);
                    EoriValidationResult soapResult = eoriValidationPort.validateEORI(batch);
                    processValidationResult(soapResult, resultMap, true);

                }

                catch (Exception ex) {
//                    sourceAvailable = false;
                    for (String eori : batch) {
                        validateSingleEORI(eori, resultMap);

                    }
                    for (String eori : batch) {
                        if (!resultMap.containsKey(eori)) {
                            saveResult(resultMap, eori, false, "No response from validation service", sourceAvailable);
                        }
                    }
                }
            }
        }
        // Return results in input order
        return eoriList.stream()
                .map(resultMap::get)
                .collect(Collectors.toList());
    }

    private void configureTimeouts(Object port) {
        try {
            Map<String, Object> ctx = ((BindingProvider) port).getRequestContext();
            ctx.put("javax.xml.ws.client.connectionTimeout", "5000"); // 5 seconds
            ctx.put("javax.xml.ws.client.receiveTimeout", "5000");
        } catch (Exception e) {
            log.warn("Failed to configure SOAP timeouts", e);
        }
    }

    private void processValidationResult(EoriValidationResult result, Map<String, EORIDetails> resultMap, boolean sourceAvailable) {
        if (result != null && result.getResult() != null) {
            for (EoriResponse resp : result.getResult()) {
                String eori = resp.getEori();
                boolean valid = resp.getStatus() == 0;
                String message = resp.getStatusDescr();
                saveResult(resultMap, eori, valid, message, sourceAvailable);
            }
        } else {
            log.warn("Empty response from EORI validation service.");
        }
    }

    private void validateSingleEORI(String eori, Map<String, EORIDetails> resultMap) {
        try {
            configureTimeouts(eoriValidationPort);
            EoriValidationResult result = eoriValidationPort.validateEORI(Collections.singletonList(eori));
            if (result != null && result.getResult() != null && !result.getResult().isEmpty()) {
                EoriResponse resp = result.getResult().get(0);
                boolean valid = resp.getStatus() == 0;
                String message = resp.getStatusDescr();
                saveResult(resultMap, eori, valid, message, true);
            } else {
                saveResult(resultMap, eori, false, "No response from validation service", false);
            }
        } catch (Exception ex) {
            saveResult(resultMap, eori, false, "Error: " + ex.getMessage(), false);
            log.error("Single EORI validation failed for: {}", eori, ex);
        }
    }

//                    if (soapResult != null && soapResult.getResult() != null) {
//                        for (EoriResponse eoriResp : soapResult.getResult()) {
//                            String eori = eoriResp.getEori();
//                            boolean valid = eoriResp.getStatus() == 0;
//                            String message = eoriResp.getStatusDescr();
//                            saveResult(resultMap, eori, valid, message);
//                        }
//                    }

    //                        try {
//                            EoriValidationResult singleResult = eoriValidationPort.validateEORI(Collections.singletonList(eori));
//                            if (singleResult != null && singleResult.getResult() != null && !singleResult.getResult().isEmpty()) {
//                                EoriResponse eoriResp = singleResult.getResult().get(0);
//                                boolean valid = eoriResp.getStatus() == 0;
//                                String message = eoriResp.getStatusDescr();
//                                saveResult(resultMap, eori, valid, message);
//                            } else {
//                                saveResult(resultMap, eori, false, "No response from validation service");
//                            }
//                        } catch (Exception singleEx) {
//                            saveResult(resultMap, eori, false, "Error: " + singleEx.getMessage());
//                        }


}
