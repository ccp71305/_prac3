package com.inttra.mercury.oceanschedules.service;

import com.google.inject.Inject;
import com.inttra.mercury.config.ApplicationConfiguration;
import com.inttra.mercury.exception.MercuryUuidException;
import com.inttra.mercury.oceanschedules.config.OceanSchedulesConfig;
import com.inttra.mercury.oceanschedules.config.ServiceDiscoveryConfig;
import com.inttra.mercury.oceanschedules.exception.MercuryOSServiceException;
import com.inttra.mercury.oceanschedules.restclient.AbstractOSRestExchangeService;
import com.inttra.mercury.oceanschedules.rto.Schedule;
import com.inttra.mercury.oceanschedules.rto.TransportLeg;
import com.inttra.mercury.oceanschedules.transformation.DefaultCarrierScheduleTransformer;
import com.inttra.mercury.oceanschedules.util.ScheduleSearchHelper;
import java.beans.BeanInfo;
import java.beans.IntrospectionException;
import java.beans.Introspector;
import java.beans.PropertyDescriptor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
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

    private final String DEFAULT_SERVICE_DISCOVERY_TYPE = "schedule";
    private final List<ServiceDiscoveryConfig> allCarrierResources;
    private final List<ServiceDiscoveryConfig> inttraResources;

    @Inject
    public ScheduleService(Client client, ApplicationConfiguration config) {
        this.client = client;
        allCarrierResources = config.getServiceDiscovery().getCarrierResources();
        inttraResources = config.getServiceDiscovery().getInttraResources();
    }

    public List<Schedule> getSchedules(MultivaluedMap<String, String> filterMap) {
        ServiceDiscoveryConfig inttraFallbackScheduleResourceConfig = null;
        for (ServiceDiscoveryConfig inttraResource : inttraResources) {
            if (DEFAULT_SERVICE_DISCOVERY_TYPE.equals(inttraResource.getType())) {
                inttraFallbackScheduleResourceConfig = inttraResource;
            }
        }
        if (inttraFallbackScheduleResourceConfig != null) {
            final List<ServiceDiscoveryConfig> serviceDiscoveryApis = getApiServices(filterMap, allCarrierResources, inttraFallbackScheduleResourceConfig);
            final List<Schedule> scheduleCollection = aggregateCarrierSchedules(serviceDiscoveryApis, inttraFallbackScheduleResourceConfig);
            if (null != scheduleCollection) {
                //TODO call enricher logic
                return scheduleCollection;
            } else {
                return new ArrayList<>();
            }
        } else {
            throw new MercuryOSServiceException(MercuryOSServiceException.MER_OSSVC_EX.INTTRA_FALLBACK_SCHEDULE_DATA_RESOURCE_NOT_DEFINED);
        }
    }

    /*
    * build apiService objects which are required to be called to collect requested results
     */
    private List<ServiceDiscoveryConfig> getApiServices(final MultivaluedMap<String, String> filterMap, final List<ServiceDiscoveryConfig> allCarrierResources, final ServiceDiscoveryConfig inttraFallbackResource) {
        if (inttraFallbackResource == null) {
            throw new MercuryOSServiceException(MercuryOSServiceException.MER_OSSVC_EX.INTTRA_FALLBACK_SCHEDULE_DATA_RESOURCE_NOT_DEFINED);
        }
        //if query param contains scac codes, check validity, if no match return no matching api services
        List<String> requestedScacCodes = ScheduleSearchHelper.resolveRequestedScacCodes(filterMap);

        //match apiService to requested scac codes and return those objects
        if (null != requestedScacCodes && !requestedScacCodes.isEmpty()) {
            final Map<String, ServiceDiscoveryConfig> allCarrierResourcesMap = new HashMap<>();
            if (null != allCarrierResources) {
                allCarrierResources.stream()
                        .forEach((ServiceDiscoveryConfig serviceDiscoveryRTO) -> {
                            if (null != serviceDiscoveryRTO.getOwner()) {
                                allCarrierResourcesMap.put(serviceDiscoveryRTO.getOwner().toLowerCase(), serviceDiscoveryRTO);
                            }
                        });
            }
            List<ServiceDiscoveryConfig> apiServices = requestedScacCodes.stream()
                    .map((String scac) -> {
                        ServiceDiscoveryConfig subscribedCarrierResource = allCarrierResourcesMap.get(scac);
                        if (null != subscribedCarrierResource) {
                            return subscribedCarrierResource;
                        } else {
                            ServiceDiscoveryConfig unsubscribedFallbackResource = buildFallbackScheduleDataResource(inttraFallbackResource, scac);
                            return unsubscribedFallbackResource;
                        }
                    })
                    .collect(Collectors.toList());
            return apiServices;
        } else {
            return null;
        }
    }

    private List<Schedule> aggregateCarrierSchedules(final List<ServiceDiscoveryConfig> serviceDiscoveryApis, final ServiceDiscoveryConfig inttraFallbackScheduleDataResource) {
        if (null != serviceDiscoveryApis && serviceDiscoveryApis.size() > 0) {
            ExecutorService executorService = Executors.newFixedThreadPool(20);
            return IntStream.range(0, serviceDiscoveryApis.size()).parallel()
                    .boxed()
                    .map((Integer index) -> CompletableFuture.supplyAsync(() -> doPerformRestRequest(serviceDiscoveryApis.get(index), Map.class), executorService)
                    .exceptionally((Throwable t) -> {
                        if (!DEFAULT_SERVICE_DISCOVERY_TYPE.equals(serviceDiscoveryApis.get(index).getType())) {
                            if (null != inttraFallbackScheduleDataResource) {
                                log.debug("Falling back to inttra data.");
                                ServiceDiscoveryConfig configuredInttraFallbackResource = buildFallbackScheduleDataResource(inttraFallbackScheduleDataResource, serviceDiscoveryApis.get(index).getOwner());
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

    private ServiceDiscoveryConfig buildFallbackScheduleDataResource(ServiceDiscoveryConfig inttraFallbackResource, String scac) {
        ServiceDiscoveryConfig unsubscribedFallbackResource = new ServiceDiscoveryConfig();
        unsubscribedFallbackResource.setOwner(scac);
        unsubscribedFallbackResource.setType(inttraFallbackResource.getType());
        unsubscribedFallbackResource.setBaseUri(inttraFallbackResource.getBaseUri());
        unsubscribedFallbackResource.setDomain(inttraFallbackResource.getDomain());
        unsubscribedFallbackResource.setMethod(inttraFallbackResource.getMethod());
        unsubscribedFallbackResource.setPath(inttraFallbackResource.getPath());
        unsubscribedFallbackResource.setPort(inttraFallbackResource.getPort());
        unsubscribedFallbackResource.setProtocol(inttraFallbackResource.getProtocol());
        unsubscribedFallbackResource.setQueryParams(inttraFallbackResource.getQueryParams());
        unsubscribedFallbackResource.setPayload(ScheduleSearchHelper.buildInternalSchduleSearchPayload());
        return unsubscribedFallbackResource;
    }

    private List<Schedule> mapResponse(ServiceDiscoveryConfig serviceDiscoveryRTO, List<Map> scheduleResults) {
        List<Schedule> schedules = new ArrayList<>();
        if (null != scheduleResults && null != serviceDiscoveryRTO) {
            if(DEFAULT_SERVICE_DISCOVERY_TYPE.equals(serviceDiscoveryRTO.getType())) {
                List<Schedule> defaultScheduleData = DefaultCarrierScheduleTransformer.transformDefaultCarrierSchedules(scheduleResults);
                if(null != defaultScheduleData) {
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
}
