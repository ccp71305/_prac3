package com.inttra.mercury.oceanschedules.service;

import com.google.inject.Inject;
import com.inttra.mercury.exception.MercuryUuidException;
import com.inttra.mercury.oceanschedules.config.ServiceDiscoveryConfig;
import com.inttra.mercury.oceanschedules.exception.MercuryOSRequestException;
import com.inttra.mercury.oceanschedules.restclient.AbstractOSRestExchangeService;
import com.inttra.mercury.oceanschedules.rto.CarrierData;
import com.inttra.mercury.oceanschedules.rto.Schedule;
import com.inttra.mercury.oceanschedules.rto.TransportLeg;
import com.inttra.mercury.oceanschedules.service.locator.ServiceLocator;
import com.inttra.mercury.oceanschedules.transformation.DefaultCarrierScheduleTransformer;
import com.inttra.mercury.oceanschedules.util.ScheduleSearchCriteria;
import com.inttra.mercury.oceanschedules.util.ScheduleSearchHelper;
import java.beans.BeanInfo;
import java.beans.IntrospectionException;
import java.beans.Introspector;
import java.beans.PropertyDescriptor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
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

    private static final String INTTRA_OWNER = "inttra";
    private static final int THREAD_POOL_SIZE = 60;
    private final CarrierDataService carrierDataService;
    private final TransformerService transformerService;

    @Inject
    public ScheduleService(Client client, CarrierDataService carrierDataService, ServiceLocator serviceLocator, TransformerService transformerService) {
        this.client = client;
        this.carrierDataService = carrierDataService;
        this.serviceLocator = serviceLocator;
        this.transformerService = transformerService;
    }

    public List<Schedule> getSchedules(MultivaluedMap<String, String> filterMap) {
        Map<String, String> queryParams = ScheduleSearchHelper.resolveAllQueryParameters(filterMap);
        final List<ServiceDiscoveryConfig> serviceDiscoveryApis = getApiServices(queryParams);
        if (null != serviceDiscoveryApis && !serviceDiscoveryApis.isEmpty()) {
            final List<Schedule> scheduleCollection = aggregateCarrierSchedules(serviceDiscoveryApis, queryParams);
            if (null != scheduleCollection) {
                //TODO call enricher logic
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
        List<String> requestedScacCodes = ScheduleSearchHelper.resolveRequestedScacCodes(resolvedQueryParams.get(ScheduleSearchCriteria.SCACS.getAttribute()));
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
                        return handleFallback(serviceDiscoveryApis.get(index), queryParams, executorService);
                    })
                    .thenApply((List<Map> restResponses) -> mapResponse(serviceDiscoveryApis.get(index), restResponses))
                    )
                    .map(CompletableFuture::join)
                    .flatMap((List<Schedule> scheduleRTOs) -> scheduleRTOs.stream())
                    .collect(Collectors.toList());
        } else {
            return null;
        }
    }

    private List<Map> handleFallback(ServiceDiscoveryConfig carrierApi, Map<String, String> queryParams, ExecutorService executorService) {
        if (!INTTRA_OWNER.equals(carrierApi.getOwner())) {
            log.debug("Falling back to inttra data.");
            Set<String> carrierIds = new HashSet<>();
            carrierIds.add(carrierApi.getOwner());
            ServiceDiscoveryConfig configuredInttraFallbackResource = serviceLocator.buildFallbackScheduleDataResource(carrierIds, queryParams);
            if (null != configuredInttraFallbackResource) {
                return CompletableFuture.supplyAsync(() -> doPerformRestRequest(configuredInttraFallbackResource, Map.class), executorService)
                        .exceptionally((tr) -> {
                            log.error("Asynchronous rest exception attempting search api call -> ", tr);
                            return buildDefaultScheduleRTO(carrierApi);
                        }).join();
            } else {
                log.debug("Falling back to inttra data -> no configuration set.");
                return buildDefaultScheduleRTO(carrierApi);
            }
        }
        log.debug("First request was already to inttra fallback -> continuing.");
        return buildDefaultScheduleRTO(carrierApi);
    }

    private List<Schedule> mapResponse(ServiceDiscoveryConfig serviceDiscoveryRTO, List<Map> scheduleResults) {
        List<Schedule> schedules = new ArrayList<>();
        if (null != scheduleResults && null != serviceDiscoveryRTO) {
            List<Schedule> transformedScheduleData;
            if (INTTRA_OWNER.equals(serviceDiscoveryRTO.getOwner())) {
                transformedScheduleData = transformerService.transformCarrierSchedules(serviceDiscoveryRTO, scheduleResults);
            } else {
                transformedScheduleData = transformerService.transformCarrierSchedules(serviceDiscoveryRTO, scheduleResults);
            }
            if (null != transformedScheduleData) {
                schedules.addAll(transformedScheduleData);
            }
        }
        return schedules;
    }

    private List<Map> buildDefaultScheduleRTO(ServiceDiscoveryConfig serviceDiscoveryRTO) {
        try {
            List<Map> schedules = new ArrayList<>();
            Schedule scheduleRTO = new Schedule();
            scheduleRTO.setScac(serviceDiscoveryRTO.getOwner());
            TransportLeg transportLeg = new TransportLeg();
            List<TransportLeg> legs = new ArrayList<>();
            legs.add(transportLeg);
            legs.add(transportLeg);
            legs.add(transportLeg);
            scheduleRTO.setLegs(legs);

            Map<String, Object> objectAsMap = new HashMap<>();
            BeanInfo info = Introspector.getBeanInfo(scheduleRTO.getClass());
            for (PropertyDescriptor pd : info.getPropertyDescriptors()) {
                Method reader = pd.getReadMethod();
                if (reader != null) {
                    objectAsMap.put(pd.getName(), reader.invoke(scheduleRTO));
                }
            }
            schedules.add(objectAsMap);
            return schedules;
        } catch (IntrospectionException | IllegalAccessException | IllegalArgumentException | InvocationTargetException ex) {
            throw new MercuryUuidException(0, "Reflection error creating default scheduleRTO.");
        }
    }
}
