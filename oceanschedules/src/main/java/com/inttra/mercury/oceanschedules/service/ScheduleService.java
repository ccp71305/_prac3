package com.inttra.mercury.oceanschedules.service;

import com.google.inject.Inject;
import com.inttra.mercury.oceanschedules.config.ServiceDiscoveryConfig;
import com.inttra.mercury.oceanschedules.exception.MercuryOSRequestException;
import com.inttra.mercury.oceanschedules.exception.MercuryOSServiceException;
import com.inttra.mercury.oceanschedules.restclient.AbstractOSRestExchangeService;
import com.inttra.mercury.oceanschedules.rto.CarrierData;
import com.inttra.mercury.oceanschedules.rto.Schedule;
import com.inttra.mercury.oceanschedules.service.locator.ServiceLocator;
import com.inttra.mercury.oceanschedules.util.ResourceOwner;
import com.inttra.mercury.oceanschedules.util.ScheduleSearchHelper;
import com.inttra.mercury.oceanschedules.util.ScheduleSearchRequiredCriteria;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import javax.ws.rs.client.Client;
import javax.ws.rs.core.MultivaluedMap;
import lombok.extern.slf4j.Slf4j;

/**
 * This class handles the logic behind a call to the schedule resource. This
 * includes reaching out to any carrier api's and inttra databases, to receive
 * schedule data and maps them to a proper rest contract object
 */
@Slf4j
public class ScheduleService extends AbstractOSRestExchangeService {

    private static final int THREAD_POOL_SIZE = 60;
    private final CarrierDataService carrierDataService;
    private final TranslatorService translatorService;
    private final EnrichmentService enrichmentService;

    @Inject
    public ScheduleService(Client client, CarrierDataService carrierDataService, ServiceLocator serviceLocator, TranslatorService translatorService, EnrichmentService enrichmentService) {
        this.client = client;
        this.carrierDataService = carrierDataService;
        this.serviceLocator = serviceLocator;
        this.translatorService = translatorService;
        this.enrichmentService = enrichmentService;
    }

    /**
     * This method handles searching for schedule data based on input query
     * parameters
     *
     * @param filterMap
     * @return a list of schedules found based on input search criteria
     */
    public List<Schedule> getSchedules(MultivaluedMap<String, String> filterMap) {
        Map<String, String> queryParams = ScheduleSearchHelper.resolveAllQueryParameters(filterMap);
        applyNearbyPortsRequested(queryParams);
        final List<ServiceDiscoveryConfig> serviceDiscoveryApis = getApiServices(queryParams);
        if (null != serviceDiscoveryApis && !serviceDiscoveryApis.isEmpty()) {
            final List<Schedule> scheduleCollection = aggregateCarrierSchedules(serviceDiscoveryApis, queryParams);
            if (null != scheduleCollection) {
                enrichmentService.enrichScheduleData(scheduleCollection);
                return scheduleCollection;
            }
        }
        return null;
    }

    /*
    * build apiService objects which are required to be called to collect requested results
     */
    private List<ServiceDiscoveryConfig> getApiServices(final Map<String, String> resolvedQueryParams) {
        if (null == resolvedQueryParams) {
            throw new MercuryOSRequestException(MercuryOSRequestException.MER_OSREQ_EX.MISSING_REQUIRED_QUERY_PARAM);
        }
        List<String> requestedScacCodes = ScheduleSearchHelper.resolveRequestedScacCodes(resolvedQueryParams.get(ScheduleSearchRequiredCriteria.SCACS.getAttribute()));
        if (null != requestedScacCodes && !requestedScacCodes.isEmpty()) {
            List<CarrierData> carrierData = carrierDataService.getCarrierDataByScacs(requestedScacCodes);
            List<ServiceDiscoveryConfig> apiServices = new ArrayList<>();
            carrierDataService.addSubscribedCarrierApis(carrierData, resolvedQueryParams, apiServices);
            if (!carrierData.isEmpty()) {
                carrierDataService.addUnsubscribedCarrierApis(carrierData, resolvedQueryParams, apiServices);
            }
            return apiServices;
        } else {
            return null;
        }
    }

    private List<Schedule> aggregateCarrierSchedules(final List<ServiceDiscoveryConfig> serviceDiscoveryApis, final Map<String, String> queryParams) {
        if (null != serviceDiscoveryApis && serviceDiscoveryApis.size() > 0) {
            ExecutorService executorService = Executors.newFixedThreadPool(THREAD_POOL_SIZE);
            return IntStream.range(0, serviceDiscoveryApis.size()).parallel()
                    .boxed()
                    .map((Integer index) -> CompletableFuture.supplyAsync(() -> doPerformRestRequest(serviceDiscoveryApis.get(index), Map.class), executorService)
                    .exceptionally((Throwable t) -> {
                        log.error("aggregateCarrierSchedules() -> asynchronous rest request exception -> ", t);
                        return handleCarrierResourceCompletionException(index, serviceDiscoveryApis, queryParams, executorService);
                    })
                    .thenApply((List<Map> restResponses) -> mapResponse(serviceDiscoveryApis.get(index), restResponses))
                    )
                    .map(CompletableFuture::join)
                    .filter(Objects::nonNull)
                    .flatMap((List<Schedule> scheduleRTOs) -> scheduleRTOs.stream())
                    .collect(Collectors.toList());
        } else {
            return null;
        }
    }

    private List<Map> handleCarrierResourceCompletionException(int index, List<ServiceDiscoveryConfig> serviceDiscoveryApis, Map<String, String> queryParams, ExecutorService executorService) {
        if (null != serviceDiscoveryApis) {
            ServiceDiscoveryConfig serviceDiscoveryConfig = serviceDiscoveryApis.get(index);
            if (null != serviceDiscoveryConfig && !ResourceOwner.INTTRA.getOwner().equals(serviceDiscoveryConfig.getOwner())) {
                Set<String> carrierIds = buildCarrierIdSetFromConfig(serviceDiscoveryConfig);
                ServiceDiscoveryConfig configuredInttraFallbackResource = serviceLocator.buildFallbackScheduleDataResource(carrierIds, serviceDiscoveryConfig.getScacCodeMapping(), queryParams);
                serviceDiscoveryApis.set(index, configuredInttraFallbackResource);
                return handleFallback(configuredInttraFallbackResource, executorService);
            }
        }
        return null;
    }

    private List<Map> handleFallback(ServiceDiscoveryConfig fallbackResourceApi, ExecutorService executorService) {
        if (null == fallbackResourceApi) {
            log.debug("Falling back to inttra data -> no configuration set.");
            throw new MercuryOSServiceException(MercuryOSServiceException.MER_OSSVC_EX.INTTRA_FALLBACK_SCHEDULE_DATA_RESOURCE_NOT_DEFINED);
        }
        log.debug("Falling back to inttra data.");
        return CompletableFuture.supplyAsync(() -> doPerformRestRequest(fallbackResourceApi, Map.class), executorService)
                .exceptionally((Throwable tr) -> {
                    log.error("Asynchronous rest exception attempting search api call -> ", tr);
                    throw new MercuryOSServiceException(MercuryOSServiceException.MER_OSSVC_EX.INTTRA_FALLBACK_RESOURCE_COMMUNICATION_FAILURE);
                }).join();
    }

    private List<Schedule> mapResponse(ServiceDiscoveryConfig serviceDiscoveryRTO, List<Map> scheduleResults) {
        List<Schedule> schedules = null;
        if (null != scheduleResults && null != serviceDiscoveryRTO) {
            schedules = new ArrayList<>();
            List<Schedule> transformedScheduleData = translatorService.translateCarrierSchedules(serviceDiscoveryRTO.getOwner(), scheduleResults);
            translatorService.replaceCarrierIdWithScacCodes(transformedScheduleData, serviceDiscoveryRTO.getScacCodeMapping());
            if (null != transformedScheduleData) {
                schedules.addAll(transformedScheduleData);
            }
        }
        return schedules;
    }
    
    private void applyNearbyPortsRequested(Map<String, String> queryParams) {
        if (ScheduleSearchHelper.isIncludingNearbyOriginPorts(queryParams)) {
            log.info("request includes nearby origin ports.");
            queryParams.put(ScheduleSearchRequiredCriteria.ORIGIN_PORT.getAttribute(), serviceLocator.getNearbyPorts(queryParams.get(ScheduleSearchRequiredCriteria.ORIGIN_PORT.getAttribute())));
        }
        if (ScheduleSearchHelper.isIncludingNearbyDestinationPorts(queryParams)) {
            log.info("request includes nearby destination ports.");
            queryParams.put(ScheduleSearchRequiredCriteria.DESTINATION_PORT.getAttribute(), serviceLocator.getNearbyPorts(queryParams.get(ScheduleSearchRequiredCriteria.DESTINATION_PORT.getAttribute())));
        }
    }

    private Set<String> buildCarrierIdSetFromConfig(ServiceDiscoveryConfig serviceDiscoveryConfig) {
        Set<String> carrierIds = new HashSet<>();
        carrierIds.add(serviceDiscoveryConfig.getOwner());
        return carrierIds;
    }
}
