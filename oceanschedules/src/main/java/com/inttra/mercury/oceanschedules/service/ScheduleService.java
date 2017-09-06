package com.inttra.mercury.oceanschedules.service;

import com.google.inject.Inject;
import com.inttra.mercury.exception.MercuryUuidException;
import com.inttra.mercury.oceanschedules.config.ServiceDiscoveryConfig;
import com.inttra.mercury.oceanschedules.exception.MercuryOSServiceException;
import com.inttra.mercury.oceanschedules.exception.MercurySecurityException;
import com.inttra.mercury.oceanschedules.restclient.OceanSchedulesRestExchangeService;
import com.inttra.mercury.oceanschedules.rto.Schedule;
import com.inttra.mercury.oceanschedules.service.locator.ServiceLocator;
import com.inttra.mercury.oceanschedules.util.ResourceOwner;
import com.inttra.mercury.oceanschedules.util.ScheduleSearchHelper;
import com.inttra.mercury.oceanschedules.util.ScheduleSearchRequiredCriteria;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import javax.ws.rs.core.MultivaluedMap;
import lombok.extern.slf4j.Slf4j;

/**
 * This class handles the logic behind a call to the schedule resource. This includes reaching out
 * to any carrier api's and inttra databases, to receive schedule data and maps them to a proper
 * rest contract object
 */
@Slf4j
public class ScheduleService {

    private static final int THREAD_POOL_SIZE = 60;
    private final OceanSchedulesRestExchangeService restExchangeService;
    private final CarrierApiBuilderService apiBuilderService;
    private final TranslatorService translatorService;
    private final EnrichmentService enrichmentService;
    protected ServiceLocator serviceLocator;

    @Inject
    public ScheduleService(OceanSchedulesRestExchangeService restExchangeService,
            CarrierApiBuilderService apiBuilderService, ServiceLocator serviceLocator,
            TranslatorService translatorService, EnrichmentService enrichmentService) {
        this.restExchangeService = restExchangeService;
        this.apiBuilderService = apiBuilderService;
        this.serviceLocator = serviceLocator;
        this.translatorService = translatorService;
        this.enrichmentService = enrichmentService;
    }

    /**
     * This method handles searching for schedule data based on input query parameters
     *
     * @param filterMap
     * @return a list of schedules found based on input search criteria
     */
    public List<Schedule> getSchedules(MultivaluedMap<String, String> filterMap) {
        Map<String, Object> queryParams = ScheduleSearchHelper.resolveAllQueryParameters(filterMap);
        addRequestedNearbyPorts(queryParams);
        final List<ServiceDiscoveryConfig> serviceDiscoveryApis = apiBuilderService.getApiServices(
                queryParams);
        if (null != serviceDiscoveryApis && !serviceDiscoveryApis.isEmpty()) {
            return aggregateCarrierSchedules(serviceDiscoveryApis, queryParams);
        }
        return null;
    }

    /**
     * This method loops through the list of serviceDiscoveryApis, and collects all the valid
     * schedule object responses
     *
     * @param serviceDiscoveryApis
     * @param queryParams
     * @return
     */
    private List<Schedule> aggregateCarrierSchedules(
            final List<ServiceDiscoveryConfig> serviceDiscoveryApis,
            final Map<String, Object> queryParams) {
        if (null != serviceDiscoveryApis && serviceDiscoveryApis.size() > 0) {
            return IntStream.range(0, serviceDiscoveryApis.size()).parallel()
                    .boxed()
                    .map(executeScheduleListFuture(serviceDiscoveryApis, queryParams))
                    .map(CompletableFuture::join)
                    .filter(Objects::nonNull)
                    .flatMap((List<Schedule> scheduleRTOs) -> scheduleRTOs.stream())
                    .collect(Collectors.toList());
        } else {
            return null;
        }
    }

    /**
     * This method is responsible for thread creation and execution flow for external schedule api
     * calls. A Future is submitted to a thread pool. The thread makes a REST call, translates the
     * schedule response, and handles enrichment of that response
     *
     * @param serviceDiscoveryApis are each submitted to individual threads for handling
     * @param queryParams are the original resolved query parameters submitted by the schedule api
     * consumer
     * @return
     */
    private Function<Integer, CompletableFuture<List<Schedule>>> executeScheduleListFuture(
            List<ServiceDiscoveryConfig> serviceDiscoveryApis, Map<String, Object> queryParams) {
        ExecutorService executorService = Executors.newFixedThreadPool(THREAD_POOL_SIZE);
        return (Integer index) -> CompletableFuture.supplyAsync(() -> restExchangeService.
                exchange(serviceDiscoveryApis.get(index), Map.class), executorService)
                .exceptionally((Throwable throwable) -> {
                    logScheduleListFutureException(
                            "executeScheduleListFuture() -> asynchronous rest request exception -> ",
                            throwable, serviceDiscoveryApis.get(index));
                    return handleCarrierResourceCompletionException(throwable, index,
                            serviceDiscoveryApis,
                            queryParams, executorService);
                })
                .thenApply((List<Map> restResponses) -> {
                    return translatorService.translateCarrierSchedules(serviceDiscoveryApis.get(
                            index), restResponses);
                })
                .exceptionally((Throwable throwable) -> {
                    logScheduleListFutureException(
                            "executeScheduleListFuture() -> translator exception -> ", throwable,
                            serviceDiscoveryApis.get(index));
                    return Collections.emptyList();
                })
                .thenApply((List<Schedule> translatedScheduleData) -> {
                    return enrichmentService.enrichScheduleData(serviceDiscoveryApis.get(index),
                            translatedScheduleData, queryParams);
                })
                .exceptionally((Throwable throwable) -> {
                    if (throwable.getCause() instanceof MercurySecurityException) {
                        MercurySecurityException mse = (MercurySecurityException) throwable.
                                getCause();
                        throw mse;
                    }
                    logScheduleListFutureException(
                            "executeScheduleListFuture() -> enrichment exception -> ",
                            throwable, serviceDiscoveryApis.get(index));
                    return Collections.emptyList();
                });
    }

    private void logScheduleListFutureException(String message, Throwable throwable,
            ServiceDiscoveryConfig serviceDiscoveryConfig) {
        log.error(
                message + serviceDiscoveryConfig.toString(), throwable);
    }

    private List<Map> handleCarrierResourceCompletionException(Throwable throwable, int index,
            List<ServiceDiscoveryConfig> serviceDiscoveryApis, Map<String, Object> queryParams,
            ExecutorService executorService) {
        if (null != serviceDiscoveryApis) {
            ServiceDiscoveryConfig serviceDiscoveryConfig = serviceDiscoveryApis.get(index);
            if (null != serviceDiscoveryConfig && !ResourceOwner.INTTRA.getOwner().equals(
                    serviceDiscoveryConfig.getOwner())) {
                ServiceDiscoveryConfig configuredInttraFallbackResource = apiBuilderService.
                        buildUnsubscribedCarrierApi(serviceDiscoveryConfig.getCarrierDataMapping(),
                                queryParams);
                serviceDiscoveryApis.set(index, configuredInttraFallbackResource);
                return handleFallback(configuredInttraFallbackResource, executorService);
            } else {
                if (throwable.getCause() instanceof MercuryUuidException) {
                    MercuryUuidException mue = (MercuryUuidException) throwable.getCause();
                    throw mue;
                }
            }
        }
        return null;
    }

    private List<Map> handleFallback(ServiceDiscoveryConfig fallbackResourceApi,
            ExecutorService executorService) {
        if (null == fallbackResourceApi) {
            log.debug("Falling back to inttra data -> no configuration set.");
            throw new MercuryOSServiceException(
                    MercuryOSServiceException.MER_OSSVC_EX.INTTRA_FALLBACK_SCHEDULE_DATA_RESOURCE_NOT_DEFINED);
        }
        log.debug("Falling back to inttra data.");
        return CompletableFuture.supplyAsync(() -> restExchangeService.exchange(
                fallbackResourceApi, Map.class), executorService)
                .exceptionally((Throwable tr) -> {
                    log.error("Asynchronous rest exception attempting search api call -> ", tr);
                    throw new MercuryOSServiceException(
                            MercuryOSServiceException.MER_OSSVC_EX.INTTRA_FALLBACK_RESOURCE_COMMUNICATION_FAILURE);
                }).join();
    }

    private void addRequestedNearbyPorts(Map<String, Object> queryParams) {
        if (ScheduleSearchHelper.isIncludingNearbyOriginPorts(queryParams)) {
            log.info("request includes nearby origin ports.");
            queryParams.put(ScheduleSearchRequiredCriteria.ORIGIN_PORT.getAttribute(),
                    serviceLocator.getNearbyPorts(queryParams.get(
                            ScheduleSearchRequiredCriteria.ORIGIN_PORT.getAttribute()).toString()));
        }
        if (ScheduleSearchHelper.isIncludingNearbyDestinationPorts(queryParams)) {
            log.info("request includes nearby destination ports.");
            queryParams.put(ScheduleSearchRequiredCriteria.DESTINATION_PORT.getAttribute(),
                    serviceLocator.getNearbyPorts(queryParams.get(
                            ScheduleSearchRequiredCriteria.DESTINATION_PORT.getAttribute()).
                            toString()));
        }
    }
}
