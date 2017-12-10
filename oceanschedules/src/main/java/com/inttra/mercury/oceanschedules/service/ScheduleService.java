package com.inttra.mercury.oceanschedules.service;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.exception.MercurySecurityException;
import com.inttra.mercury.exception.MercuryUuidException;
import com.inttra.mercury.oceanschedules.client.GeographyClient;
import com.inttra.mercury.oceanschedules.config.ServiceDiscoveryConfig;
import com.inttra.mercury.oceanschedules.exception.MercuryOSServiceException;
import com.inttra.mercury.oceanschedules.restclient.OceanSchedulesRestExchangeService;
import com.inttra.mercury.oceanschedules.rto.Schedule;
import com.inttra.mercury.oceanschedules.rto.geography.Geography;
import com.inttra.mercury.oceanschedules.service.locator.ServiceLocator;
import com.inttra.mercury.oceanschedules.util.ResourceOwner;
import com.inttra.mercury.oceanschedules.util.ScheduleSearchEnrichmentFields;
import com.inttra.mercury.oceanschedules.util.ScheduleSearchHelper;
import com.inttra.mercury.oceanschedules.util.ScheduleSearchOptionalCriteria;
import com.inttra.mercury.oceanschedules.util.ScheduleSearchRequiredCriteria;
import com.inttra.mercury.oceanschedules.util.thread.MdcThreadFactory;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.core.MultivaluedMap;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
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

    private static final int THREAD_POOL_SIZE = 60;
    private final OceanSchedulesRestExchangeService restExchangeService;
    private final CarrierApiBuilderService apiBuilderService;
    private final TranslatorService translatorService;
    private final EnrichmentService enrichmentService;
    protected ServiceLocator serviceLocator;
    private final GeographyClient geographyClient;

    @Inject
    public ScheduleService(OceanSchedulesRestExchangeService restExchangeService,
            CarrierApiBuilderService apiBuilderService, ServiceLocator serviceLocator,
            TranslatorService translatorService, EnrichmentService enrichmentService,
            GeographyClient geographyClient) {
        this.restExchangeService = restExchangeService;
        this.apiBuilderService = apiBuilderService;
        this.serviceLocator = serviceLocator;
        this.translatorService = translatorService;
        this.enrichmentService = enrichmentService;
        this.geographyClient = geographyClient;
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
        return null;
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
            return null;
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
        ExecutorService executorService = Executors.newFixedThreadPool(Runtime.getRuntime().availableProcessors(), new MdcThreadFactory());
        return (Integer index) -> CompletableFuture.supplyAsync(() -> {
            try {
                return restExchangeService.exchange(serviceDiscoveryApis.get(index), Map.class);
            } catch (Exception ex) {
                /*
                logScheduleListFutureException(
                        "executeScheduleListFuture() -> asynchronous rest request exception -> ",
                        ex, serviceDiscoveryApis.get(index));
                */
                return handleCarrierResourceCompletionException(ex, index,
                        serviceDiscoveryApis, executorService);
            }
        },executorService).thenApply((List<Map> restResponses) -> {
            try {
                return translatorService.translateCarrierSchedules(serviceDiscoveryApis.get(
                        index), restResponses);
            } catch (Exception ex) {
                logScheduleListFutureException(
                        "executeScheduleListFuture() -> translator exception -> ", ex,
                        serviceDiscoveryApis.get(index));
                throw ex;
            }
        }).thenApply((List<Schedule> translatedScheduleData) -> {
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
                        "executeScheduleListFuture() -> enrichment exception -> ",
                        ex, serviceDiscoveryApis.get(index));
                enrichedSchedules =  Collections.emptyList();
            }
            return enrichedSchedules;
        });
    }

    private String buildRequestFromServiceConfig(ServiceDiscoveryConfig config) {
        StringBuilder sb = new StringBuilder(256);
        if (config == null) {
            sb.append("MISSING API CONFIGURATION");
        }
        sb.append(config.getProtocol())
                .append("://")
                .append(config.getDomain());
        if (!Strings.isNullOrEmpty(config.getPort())) {
            sb.append(":").append(config.getPort());
        }
        sb.append(config.getBaseUri());
        if (!Strings.isNullOrEmpty(config.getPath())) {
            sb.append(config.getPath());
        }
        Map<String, Object> queryParameters = config.getQueryParams();
        if (null != queryParameters) {
            sb.append("?");
            for (Map.Entry queryParam : queryParameters.entrySet()) {
                sb.append(queryParam.getKey().toString())
                        .append("=")
                        .append(queryParam.getValue())
                        .append("&");
            }
            if (sb.length() > 1) {
                sb.setLength(sb.length() - 1);
            }
        }
        return sb.toString();
    }

    private void logScheduleListFutureException(String message, Throwable throwable,
            ServiceDiscoveryConfig serviceDiscoveryConfig) {
        log.error(
                message + serviceDiscoveryConfig.toString(), throwable);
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
        return CompletableFuture.supplyAsync(() -> restExchangeService.exchange(
                fallbackResourceApi, Map.class), executorService)
                .exceptionally((Throwable tr) -> {
                    log.error("Asynchronous rest exception attempting search api call -> ", tr);
                    throw new MercuryOSServiceException(
                            MercuryOSServiceException.MER_OSSVC_EX.INTTRA_FALLBACK_RESOURCE_COMMUNICATION_FAILURE);
                }).join();
    }
}
