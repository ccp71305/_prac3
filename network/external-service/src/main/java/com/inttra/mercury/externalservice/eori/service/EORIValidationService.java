package com.inttra.mercury.externalservice.eori.service;

import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import com.google.inject.Inject;
import com.inttra.mercury.externalservice.eori.model.EORIValidation;
import com.inttra.mercury.externalservice.eori.model.EoriValidationResult;
import com.inttra.mercury.externalservice.eori.persistance.EORIValidationResultDao;
import com.inttra.mercury.externalservice.eori.model.EORIDetails;
import com.inttra.mercury.externalservice.module.ExternalServiceConfiguration;
import com.inttra.mercury.externalservice.module.SoapClientFactory;
import jakarta.xml.ws.soap.SOAPFaultException;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDateTime;
import java.time.ZonedDateTime;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Service class for validating EORI (Economic Operators Registration and Identification) numbers
 * using the EU SOAP validation service. This class handles caching of validation results,
 * batching of requests, error handling, and persistence of results.
 *
 * <p>Key responsibilities:
 * <ul>
 *   <li>Batching EORI numbers for efficient SOAP service calls</li>
 *   <li>Fetching and updating cached validation results from the database</li>
 *   <li>Handling SOAP faults and generic errors gracefully</li>
 *   <li>Persisting validation results with expiration and creation timestamps</li>
 * </ul>
 *
 * <p>Note: Input validation (null/empty check) is expected to be handled at the resource (API) layer.
 * This service assumes that the input set is non-null and non-empty.
 */
@Slf4j
public class EORIValidationService {
    private final EORIValidation eoriValidation;
    private final EORIValidationResultDao eoriValidationResultDao;
    private static final int BATCH_SIZE_EORI = 50;
    private final int EORI_CACHE_EXPIRATION_MINUTES;
    private final int EORI_CACHE_EXPIRATION_MINUTES_DEFAULT = 1440; // Default to 24 hours if not set
    private final int MAX_EORI_MESSAGE_LENGTH = 512;
    private final int CONNECT_TIMEOUT_MS;
    private final int REQUEST_TIMEOUT_MS;

    @Inject
    public EORIValidationService(EORIValidation eoriValidation,
                                 EORIValidationResultDao eoriValidationResultDao,
                                 ExternalServiceConfiguration externalServiceConfiguration) {
        this.CONNECT_TIMEOUT_MS = externalServiceConfiguration.getConnectTimeoutMs();
        this.REQUEST_TIMEOUT_MS = externalServiceConfiguration.getRequestTimeoutMs();
        this.eoriValidation = SoapClientFactory.configureTimeouts(eoriValidation, CONNECT_TIMEOUT_MS, REQUEST_TIMEOUT_MS) ;
        this.eoriValidationResultDao = eoriValidationResultDao;
        this.EORI_CACHE_EXPIRATION_MINUTES = externalServiceConfiguration.getEoriCacheExpirationMinutes() <= 0 ? this.EORI_CACHE_EXPIRATION_MINUTES_DEFAULT : externalServiceConfiguration.getEoriCacheExpirationMinutes();
    }

    /**
     * Validates a set of EORI numbers using the EU SOAP validation service.
     * <p>
     * This method first checks the database for cached validation results. Any EORI numbers not found
     * in the cache are batched and sent to the SOAP service for validation. Results are persisted and
     * returned as a set. Handles SOAP faults by retrying individual EORI numbers and marks unavailable
     * results with error messages.
     *
     * @param eoriSet Set of EORI numbers to validate (must be non-null and non-empty)
     * @return Set of EORIDetails containing validation results for each EORI number
     */
    public Set<EORIDetails> validateEORIList(Set<String> eoriSet) {
        // Fetch cached/valid EORI details in one DB call
        Set<EORIDetails> cachedSet = eoriValidationResultDao.findByEoriNumbers(eoriSet);
        Set<EORIDetails> resultSet = new HashSet<>(cachedSet);
        // Build a set of cached EORI numbers for fast lookup
        Set<String> cachedEoriSet = cachedSet.stream()
                .map(EORIDetails::getEoriNumber)
                .collect(Collectors.toSet());
        // Find which EORI numbers need validation (not in cache)
        List<String> toValidate = eoriSet.stream()
                .filter(eori -> !cachedEoriSet.contains(eori))
                .collect(Collectors.toList());
        if (!toValidate.isEmpty()) {
            for (List<String> batch : Lists.partition(toValidate, BATCH_SIZE_EORI)) {
                try {
                    // Validate batch and add results
                    resultSet.addAll(validateEORI(batch, true));
                } catch(SOAPFaultException soapFaultException) {
                    log.warn("SOAP Fault during EORI validation for batch: " + batch, soapFaultException);
                    // On SOAP fault, try validating each EORI individually
                    for (String eori : batch) {
                        resultSet.addAll(validateEORI(Collections.singletonList(eori), false));
                    }
                } catch (Exception ex) {
                    log.error("Error during EORI validation for batch: " + batch, ex);
                    // On other errors, mark all in batch as unavailable
                    for (String eori : batch) {
                        EORIDetails result = EORIDetails.builder()
                                .eoriNumber(eori)
                                .valid(false)
                                .message("Error: " + ex.getMessage())
                                .sourceAvailable(false)
                                .build();
                        resultSet.add(result);
                    }
                }
            }
        }
        return resultSet;
    }

    /**
     * Calls the SOAP validation service for a batch of EORI numbers.
     * <p>
     * If raiseFaultException is true, SOAPFaultException is propagated; otherwise, each EORI is validated
     * individually on fault. Results are persisted and returned as a list.
     *
     * @param eoriList List of EORI numbers to validate
     * @param raiseFaultException Whether to propagate SOAPFaultException or handle per EORI
     * @return List of EORIDetails results
     */
    private List<EORIDetails> validateEORI(List<String> eoriList, boolean raiseFaultException) {
      List<EORIDetails> results = Lists.newArrayList();
      try {
        EoriValidationResult soapResult = eoriValidation.validateEORI(eoriList);
        if(soapResult == null  || soapResult.getResult() == null || soapResult.getResult().isEmpty()) {
          throw new RuntimeException("No response from validation service");
        }
        soapResult.getResult().forEach(response -> {
          results.add(saveResult(response.getEori(), response.getStatus() == 0, response.getStatusDescr()));
        });
      }
      catch (SOAPFaultException soapFaultException) {
        if (raiseFaultException) {
          throw soapFaultException;
        }
        eoriList.forEach(eori -> {
          results.add(saveResult(eori, false, "SOAP Fault: " + soapFaultException.getMessage()));
        });
      }
      catch (Exception ex) {
          log.error("Error during EORI validation for list: {}", eoriList, ex);
        throw ex;
      }
      return  results;
    }

    /**
     * Saves the EORI validation result to the database and returns the entity.
     * <p>
     * Trims the error message if it exceeds the maximum allowed length. Always uses UTC for expiration
     * and created dates. The result is persisted using upsert semantics.
     *
     * @param eori EORI number
     * @param valid Whether the EORI is valid
     * @param message Validation or error message
     * @return EORIDetails entity (saved)
     */
    private EORIDetails saveResult(String eori, boolean valid, String message) {
        String trimmedMessage = !Strings.isNullOrEmpty(message) && message.length() > MAX_EORI_MESSAGE_LENGTH ? message.substring(0, MAX_EORI_MESSAGE_LENGTH) : message;
        LocalDateTime createdDateTime = ZonedDateTime.now(java.time.ZoneOffset.UTC).toLocalDateTime();
        EORIDetails entity = EORIDetails.builder()
                .eoriNumber(eori)
                .valid(valid)
                .message(trimmedMessage)
                .expirationDate(createdDateTime.plusMinutes(EORI_CACHE_EXPIRATION_MINUTES))
                .createdDate(createdDateTime)
                .build();
        eoriValidationResultDao.upsert(entity);
        return entity;
    }
}