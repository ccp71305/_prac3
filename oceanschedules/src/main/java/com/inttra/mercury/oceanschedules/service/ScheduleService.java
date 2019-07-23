package com.inttra.mercury.oceanschedules.service;

import com.google.inject.Inject;
import com.inttra.mercury.exception.MercurySecurityException;
import com.inttra.mercury.exception.MercuryUuidException;
import com.inttra.mercury.log.MDC_TAG;
import com.inttra.mercury.oceanschedules.client.networkservices.geography.GeographyClient;
import com.inttra.mercury.oceanschedules.client.networkservices.geography.model.Geography;
import com.inttra.mercury.oceanschedules.config.ServiceDiscoveryConfig;
import com.inttra.mercury.oceanschedules.exception.MercuryOSServiceException;
import com.inttra.mercury.oceanschedules.model.InttraSchedule;
import com.inttra.mercury.oceanschedules.restclient.OceanSchedulesRestExchangeService;
import com.inttra.mercury.oceanschedules.rto.Schedule;
import com.inttra.mercury.oceanschedules.service.locator.ServiceLocator;
import com.inttra.mercury.oceanschedules.util.ResourceOwner;
import com.inttra.mercury.oceanschedules.util.ScheduleSearchEnrichmentFields;
import com.inttra.mercury.oceanschedules.util.ScheduleSearchHelper;
import com.inttra.mercury.oceanschedules.util.ScheduleSearchOptionalCriteria;
import com.inttra.mercury.oceanschedules.util.ScheduleSearchRequiredCriteria;
import com.inttra.mercury.oceanschedules.util.UserSearchRequestValidator;
import com.inttra.mercury.oceanschedules.util.function.FunctionUtils;
import com.inttra.mercury.oceanschedules.util.thread.MdcThreadFactory;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;

import javax.ws.rs.core.MultivaluedMap;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * This class handles the logic behind a call to the schedule resource. This includes reaching out
 * to any carrier api's and inttra databases, to receive schedule data and maps them to a proper
 * rest contract object
 */
@Slf4j
public class ScheduleService {

    private static final String MDC_IDENTIFIER = MDC_TAG.ID.getValue();
    private static final int THREAD_POOL_SIZE = 60;
    private final OceanSchedulesRestExchangeService restExchangeService;
    private final CarrierApiBuilderService apiBuilderService;
    private final TranslatorService translatorService;
    private final EnrichmentService enrichmentService;
    protected ServiceLocator serviceLocator;
    private final GeographyClient geographyClient;
    private final UserSearchRequestValidator userSearchRequestValidator;
    private final InttraScheduleCollector inttraScheduleCollector;

    @Inject
    public ScheduleService(OceanSchedulesRestExchangeService restExchangeService,
                           CarrierApiBuilderService apiBuilderService, ServiceLocator serviceLocator,
                           TranslatorService translatorService, EnrichmentService enrichmentService,
                           GeographyClient geographyClient,
                           UserSearchRequestValidator userSearchRequestValidator,
                           InttraScheduleCollector inttraScheduleCollector) {
        this.restExchangeService = restExchangeService;
        this.apiBuilderService = apiBuilderService;
        this.serviceLocator = serviceLocator;
        this.translatorService = translatorService;
        this.enrichmentService = enrichmentService;
        this.geographyClient = geographyClient;
        this.inttraScheduleCollector = inttraScheduleCollector;
        this.userSearchRequestValidator = userSearchRequestValidator;
    }

    /**
     * This method handles searching for schedule data based on input query parameters
     *
     * @param filterMap
     * @return a list of schedules found based on input search criteria
     */
    public List<Schedule> getSchedules(MultivaluedMap<String, String> filterMap) {
        Map<String, Object> queryParams = ScheduleSearchHelper.resolveAllQueryParameters(filterMap);
        Geography originGeography = getSearchPortAsGeography(queryParams,
                ScheduleSearchRequiredCriteria.ORIGIN_PORT.getAttribute());
        queryParams.put(ScheduleSearchEnrichmentFields.ORIGIN_GEOGRAPHY.getAttribute(),
                originGeography);
        addSearchLocations(queryParams, originGeography, ScheduleSearchRequiredCriteria.ORIGIN_PORT.
                getAttribute(), ScheduleSearchOptionalCriteria.INCLUDE_NEARBY_ORIGIN_PORTS.
                getAttribute());

        Geography destinationGeography = getSearchPortAsGeography(queryParams,
                ScheduleSearchRequiredCriteria.DESTINATION_PORT.getAttribute());
        queryParams.put(ScheduleSearchEnrichmentFields.DESTINATION_GEOGRAPHY.getAttribute(),
                destinationGeography);
        addSearchLocations(queryParams, destinationGeography,
                ScheduleSearchRequiredCriteria.DESTINATION_PORT.getAttribute(),
                ScheduleSearchOptionalCriteria.INCLUDE_NEARBY_ORIGIN_PORTS.getAttribute());

        final List<ServiceDiscoveryConfig> serviceDiscoveryApis = apiBuilderService.getApiServices(
                queryParams);
        if (null != serviceDiscoveryApis && !serviceDiscoveryApis.isEmpty()) {
            return aggregateCarrierSchedules(serviceDiscoveryApis);
        }
        return Collections.emptyList();
    }

    /**
     * This method will retrieve a Geography object matching the requested unlocation code (from queryParams)
     * If unlocation code is not found, a Geography object will be created, setting unlocation code only
     *
     * @param queryParams
     * @param searchPortType
     * @return
     */
    private Geography getSearchPortAsGeography(Map<String, Object> queryParams,
                                               String searchPortType) {
        final String port = ScheduleSearchHelper.getQueryParameterValue(queryParams, searchPortType,
                String.class);
        return geographyClient.getGeoLocationDataByCode(port).orElseGet(() -> {
            Geography geography = new Geography();
            geography.setUnLocode(port);
            return geography;
        });
    }

    /**
     * This function will replace the requested un location code with a comma separated list
     * of unlocation codes, which will contain:
     * 1. The requested un location code
     * 2. Previously used un location codes and AKA un location codes
     * 3. Nearby ports
     *
     * @param geography
     * @param searchPortType
     */
    private void addSearchLocations(Map<String, Object> queryParams,
                                    Geography geography,
                                    String searchPortType,
                                    String includeNearbyType) {
        Set<String> unlocs = new HashSet<>();
        // 1. Add request un location code
        unlocs.add(geography.getUnLocode());

        // 2. Add previous un location codes
        unlocs.addAll(geography.getIdentifiersAndAssociations());

        // 3. Add nearby ports (if any and if requested)
        Boolean includeNearby = Boolean.parseBoolean(ScheduleSearchHelper.getQueryParameterValue(
                queryParams, includeNearbyType, String.class));
        if (includeNearby) {
            log.debug("request includes nearby ports. for {}", searchPortType);
            Set<String> nearbyPorts = serviceLocator.getNearbyPortsAsSet(geography.getUnLocode());
            unlocs.addAll(nearbyPorts);
        }

        // Convert set to comma separated list
        queryParams.put(searchPortType,
                unlocs.stream().collect(Collectors.joining(",")));
    }

    /**
     * This method loops through the list of serviceDiscoveryApis, and collects all the valid
     * schedule object responses
     *
     * @param serviceDiscoveryApis
     * @return
     */
    private List<Schedule> aggregateCarrierSchedules(
            final List<ServiceDiscoveryConfig> serviceDiscoveryApis) {
        if (null != serviceDiscoveryApis && serviceDiscoveryApis.size() > 0) {
            return IntStream.range(0, serviceDiscoveryApis.size()).parallel()
                    .boxed()
                    .map(executeScheduleListFuture(serviceDiscoveryApis))
                    .map(CompletableFuture::join)
                    .filter(Objects::nonNull)
                    .flatMap((List<Schedule> scheduleRTOs) -> scheduleRTOs.stream())
                    .collect(Collectors.toList());
        } else {
            return Collections.EMPTY_LIST;
        }
    }

    /**
     * This method is responsible for thread creation and execution flow for external schedule api
     * calls. A Future is submitted to a thread pool. The thread makes a REST call, translates the
     * schedule response, and handles enrichment of that response
     *
     * @param serviceDiscoveryApis are each submitted to individual threads for handling
     * consumer
     * @return
     */
    private Function<Integer, CompletableFuture<List<Schedule>>> executeScheduleListFuture(
            List<ServiceDiscoveryConfig> serviceDiscoveryApis) {
        final Map<String, String> contextMap = MDC.getCopyOfContextMap();
        String mdcValue;
        if (contextMap != null && contextMap.containsKey(MDC_IDENTIFIER)) {
            mdcValue = contextMap.get(MDC_IDENTIFIER);
        } else {
            mdcValue = UUID.randomUUID().toString();
            log.warn("MDC map is null or value is missing for key {}. Setting MDC value to: {}", MDC_IDENTIFIER, mdcValue);
        }
        //ExecutorService executorService = Executors.newFixedThreadPool(THREAD_POOL_SIZE, new MdcThreadFactory());
        ExecutorService executorService = Executors.newCachedThreadPool(new MdcThreadFactory());
        return (Integer index) -> CompletableFuture.supplyAsync(() -> {
            try {
                MDC.put(MDC_IDENTIFIER, mdcValue);
                log.debug("restExchangeService Set MDC value to {}, in thread {}", MDC.get(MDC_IDENTIFIER), Thread.currentThread().getName());
                return restExchangeService.exchange(serviceDiscoveryApis.get(index), Map.class);
            } catch (Exception ex) {
                logScheduleListFutureException(
                        "executeScheduleListFuture() -> asynchronous rest request exception -> ",
                        ex, serviceDiscoveryApis.get(index));
                return handleCarrierResourceCompletionException(ex, index,
                        serviceDiscoveryApis, executorService);
            }
        }).thenApply((List<Map> restResponses) -> {
            try {
                log.debug("translatorService MDC value is {}, in thread {}", MDC.get(MDC_IDENTIFIER), Thread.currentThread().getName());
                return translatorService.translateCarrierSchedules(serviceDiscoveryApis.get(
                        index), restResponses);
            } catch (Exception ex) {
                logScheduleListFutureException(
                        "executeScheduleListFuture() -> translator exception -> ", ex,
                        serviceDiscoveryApis.get(index));
                throw ex;
            }
        }).thenApply((List<Schedule> translatedScheduleData) -> {
            log.debug("enrichmentService MDC value is {}, in thread {}", MDC.get(MDC_IDENTIFIER), Thread.currentThread().getName());
            List<Schedule> enrichedSchedules;
            try {
                enrichedSchedules = enrichmentService.enrichScheduleData(serviceDiscoveryApis.get(index),
                        translatedScheduleData);
            } catch (Exception ex) {
                if (ex.getCause() instanceof MercurySecurityException) {
                    MercurySecurityException mse = (MercurySecurityException) ex.
                            getCause();
                    throw mse;
                }
                logScheduleListFutureException(
                        "executeScheduleListFuture() -> enrichment exception",
                        ex, serviceDiscoveryApis.get(index));
                enrichedSchedules = Collections.emptyList();
            }
            try {
                MDC.remove(MDC_IDENTIFIER);
            } catch (Exception e) {
                log.warn("Unexpected error removing MDC key", FunctionUtils.throwableToString(e));
            }
            return enrichedSchedules;
        });
    }

    private void logScheduleListFutureException(String message, Throwable throwable,
                                                ServiceDiscoveryConfig serviceDiscoveryConfig) {
        log.error("{}->{}"
                , message
                , restExchangeService.convertServiceConfigToRequestString(serviceDiscoveryConfig)
                , FunctionUtils.throwableToString(throwable));
    }

    private List<Map> handleCarrierResourceCompletionException(Throwable throwable, int index,
                                                               List<ServiceDiscoveryConfig> serviceDiscoveryApis, ExecutorService executorService) {
        if (null != serviceDiscoveryApis) {
            ServiceDiscoveryConfig serviceDiscoveryConfig = serviceDiscoveryApis.get(index);
            if (null != serviceDiscoveryConfig && !ResourceOwner.INTTRA.getOwner().equals(
                    serviceDiscoveryConfig.getOwner())) {
                ServiceDiscoveryConfig configuredInttraFallbackResource = apiBuilderService.
                        buildUnsubscribedCarrierApi(serviceDiscoveryConfig.getCarrierDataMapping(),
                                serviceDiscoveryConfig.getHandledRequestParameters());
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
        return CompletableFuture.supplyAsync(() -> {
            log.debug("fallback current thread is {}", Thread.currentThread().getName());
            return restExchangeService.exchange(fallbackResourceApi, Map.class);
        }, executorService)
                .exceptionally((Throwable tr) -> {
                    logScheduleListFutureException("Asynchronous FALLBACK rest request exception",
                            tr, fallbackResourceApi);
                    throw new MercuryOSServiceException(
                            MercuryOSServiceException.MER_OSSVC_EX.INTTRA_FALLBACK_RESOURCE_COMMUNICATION_FAILURE);
                }).join();
    }

    /**
     * This method handles searching for schedule data based on input query parameters
     *
     * @param searchCriteria
     * @return a list of schedules found based on input search criteria
     */
    public List<InttraSchedule> getSchedulesNewProcess(MultivaluedMap<String, String> searchCriteria) {
        Map<String, Object> validatedInputQueryParams = userSearchRequestValidator.validate(searchCriteria);
        List<InttraSchedule> inttraSchedules = inttraScheduleCollector.getSchedules(validatedInputQueryParams);
        enrichmentService.enrichSchedules(inttraSchedules, validatedInputQueryParams);
        return inttraSchedules;
    }
}
