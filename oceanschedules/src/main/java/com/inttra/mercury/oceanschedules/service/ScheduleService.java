package com.inttra.mercury.oceanschedules.service;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.exception.MercuryUuidException;
import com.inttra.mercury.oceanschedules.config.OceanSchedulesConfig;
import com.inttra.mercury.oceanschedules.config.ServiceDiscoveryConfig;
import com.inttra.mercury.oceanschedules.exception.MercuryOSRequestException;
import com.inttra.mercury.oceanschedules.exception.MercuryOSServiceException;
import com.inttra.mercury.oceanschedules.restclient.AbstractOSRestExchangeService;
import com.inttra.mercury.oceanschedules.rto.Schedule;
import com.inttra.mercury.oceanschedules.rto.TransportLeg;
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
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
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
@Singleton
public class ScheduleService extends AbstractOSRestExchangeService {

    private final String INTTRA_OWNER = "inttra";
    private final List<ServiceDiscoveryConfig> allCarrierResources;
    private final List<ServiceDiscoveryConfig> inttraResources;

    @Inject
    public ScheduleService(Client client, OceanSchedulesConfig config) {
        this.client = client;
        allCarrierResources = config.getServiceDiscovery().getCarrierResources();
        inttraResources = config.getServiceDiscovery().getInttraResources();
    }

    public List<Schedule> getSchedules(MultivaluedMap<String, String> filterMap) {
        Optional<ServiceDiscoveryConfig> findFirst = inttraResources.stream().filter(e -> INTTRA_OWNER.equals(e.getOwner())).findFirst();
        if (findFirst.isPresent()) {
            ServiceDiscoveryConfig inttraFallbackScheduleResourceConfig = findFirst.get();
            if (inttraFallbackScheduleResourceConfig == null) {
                throw new MercuryOSServiceException(MercuryOSServiceException.MER_OSSVC_EX.INTTRA_FALLBACK_SCHEDULE_DATA_RESOURCE_NOT_DEFINED);
            }
            Map<String, String> queryParams = ScheduleSearchHelper.resolveAllQueryParameters(filterMap);
            final List<ServiceDiscoveryConfig> serviceDiscoveryApis = getApiServices(queryParams, allCarrierResources, inttraFallbackScheduleResourceConfig);
            final List<Schedule> scheduleCollection = aggregateCarrierSchedules(serviceDiscoveryApis, inttraFallbackScheduleResourceConfig, queryParams);
            if (null != scheduleCollection) {
                //TODO call enricher logic
                return scheduleCollection;
            }
        }
        return Collections.EMPTY_LIST;
    }

    /*
    * build apiService objects which are required to be called to collect requested results
     */
    private List<ServiceDiscoveryConfig> getApiServices(final Map<String, String> resolvedQueryParams, final List<ServiceDiscoveryConfig> allCarrierResources, final ServiceDiscoveryConfig inttraFallbackResource) {
        if (inttraFallbackResource == null) {
            throw new MercuryOSServiceException(MercuryOSServiceException.MER_OSSVC_EX.INTTRA_FALLBACK_SCHEDULE_DATA_RESOURCE_NOT_DEFINED);
        }
        if (null == resolvedQueryParams) {
            throw new MercuryOSRequestException(MercuryOSRequestException.MER_OSREQ_EX.MISSING_REQUIRED_QUERY_PARAM);
        }
        //if query param contains scac codes, check validity, if no match return no matching api services
        List<String> requestedScacCodes = ScheduleSearchHelper.resolveRequestedScacCodes(resolvedQueryParams.get(ScheduleSearchCriteria.SCAC.getAttribute()));
        //match apiService to requested scac codes and return those objects
        if (null != requestedScacCodes && !requestedScacCodes.isEmpty()) {
            Map<String, ServiceDiscoveryConfig> allCarrierResourcesMap = buildAllCarrierResourceMap(allCarrierResources);
            List<ServiceDiscoveryConfig> apiServices = new ArrayList<>();
            List<String> unsubscribedCarrierScacs = new ArrayList<>();
            requestedScacCodes.stream().parallel()
                    .forEach((String scac) -> {
                        ServiceDiscoveryConfig subscribedCarrierResource = allCarrierResourcesMap.get(scac);
                        if (null != subscribedCarrierResource) {
                            subscribedCarrierResource.setQueryParams(resolvedQueryParams);
                            apiServices.add(subscribedCarrierResource);
                        } else {
                            unsubscribedCarrierScacs.add(scac);
                        }
                    });
            if (!unsubscribedCarrierScacs.isEmpty()) {
                ServiceDiscoveryConfig configuredFallbackScheduleDataResource = buildFallbackScheduleDataResource(inttraFallbackResource, unsubscribedCarrierScacs, resolvedQueryParams);
                apiServices.add(configuredFallbackScheduleDataResource);
            }
            return apiServices;
        } else {
            return null;
        }
    }

    private List<Schedule> aggregateCarrierSchedules(final List<ServiceDiscoveryConfig> serviceDiscoveryApis, final ServiceDiscoveryConfig inttraFallbackScheduleDataResource, final Map<String, String> queryParams) {
        if (null != serviceDiscoveryApis && serviceDiscoveryApis.size() > 0) {
            ExecutorService executorService = Executors.newFixedThreadPool(20);
            return IntStream.range(0, serviceDiscoveryApis.size()).parallel()
                    .boxed()
                    .map((Integer index) -> CompletableFuture.supplyAsync(() -> doPerformRestRequest(serviceDiscoveryApis.get(index), Map.class), executorService)
                    .exceptionally((Throwable t) -> {
                        if (!INTTRA_OWNER.equals(serviceDiscoveryApis.get(index).getOwner())) {
                            if (null != inttraFallbackScheduleDataResource) {
                                log.debug("Falling back to inttra data.");
                                List<String> scacs = new ArrayList<>();
                                scacs.add(serviceDiscoveryApis.get(index).getOwner());
                                ServiceDiscoveryConfig configuredInttraFallbackResource = buildFallbackScheduleDataResource(inttraFallbackScheduleDataResource, scacs, queryParams);
                                return CompletableFuture.supplyAsync(() -> doPerformRestRequest(configuredInttraFallbackResource, Map.class), executorService)
                                        .exceptionally((tr) -> {
                                            return buildDefaultScheduleRTO(serviceDiscoveryApis.get(index));
                                        }).join();
                            } else {
                                log.debug("Falling back to inttra data -> no configuration set.");
                                return buildDefaultScheduleRTO(serviceDiscoveryApis.get(index));
                            }
                        }
                        log.debug("First request was already to inttra fallback -> continuing.");
                        return buildDefaultScheduleRTO(serviceDiscoveryApis.get(index));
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

    private ServiceDiscoveryConfig buildFallbackScheduleDataResource(ServiceDiscoveryConfig inttraFallbackResource, List<String> scacs, Map<String, String> queryParams) {
        ServiceDiscoveryConfig unsubscribedFallbackResource = new ServiceDiscoveryConfig();
        unsubscribedFallbackResource.setType(inttraFallbackResource.getType());
        unsubscribedFallbackResource.setBaseUri(inttraFallbackResource.getBaseUri());
        unsubscribedFallbackResource.setDomain(inttraFallbackResource.getDomain());
        unsubscribedFallbackResource.setMethod(inttraFallbackResource.getMethod());
        unsubscribedFallbackResource.setPath(inttraFallbackResource.getPath());
        unsubscribedFallbackResource.setPort(inttraFallbackResource.getPort());
        unsubscribedFallbackResource.setProtocol(inttraFallbackResource.getProtocol());
        unsubscribedFallbackResource.setPayload(ScheduleSearchHelper.buildInternalScheduleSearchPayload(scacs, queryParams));
        return unsubscribedFallbackResource;
    }

    private List<Schedule> mapResponse(ServiceDiscoveryConfig serviceDiscoveryRTO, List<Map> scheduleResults) {
        List<Schedule> schedules = new ArrayList<>();
        if (null != scheduleResults && null != serviceDiscoveryRTO) {
            if (INTTRA_OWNER.equals(serviceDiscoveryRTO.getOwner())) {
                List<Schedule> defaultScheduleData = DefaultCarrierScheduleTransformer.transformDefaultCarrierSchedules(scheduleResults);
                if (null != defaultScheduleData) {
                    schedules.addAll(defaultScheduleData);
                }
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
    
    private Map<String, ServiceDiscoveryConfig> buildAllCarrierResourceMap(final List<ServiceDiscoveryConfig> allCarrierResources1) {
        final Map<String, ServiceDiscoveryConfig> allCarrierResourcesMap = new HashMap<>();
        if (null != allCarrierResources1) {
            allCarrierResources1.stream().forEach((ServiceDiscoveryConfig serviceDiscoveryRTO) -> {
                if (null != serviceDiscoveryRTO.getOwner()) {
                    allCarrierResourcesMap.put(serviceDiscoveryRTO.getOwner().toLowerCase(), serviceDiscoveryRTO);
                }
            });
        }
        return allCarrierResourcesMap;
    }

}
