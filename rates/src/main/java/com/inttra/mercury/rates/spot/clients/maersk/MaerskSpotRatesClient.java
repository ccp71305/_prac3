package com.inttra.mercury.rates.spot.clients.maersk;

import com.google.inject.Inject;
import com.google.inject.name.Named;
import com.inttra.mercury.rates.common.ExternalClient;
import com.inttra.mercury.rates.common.ExternalRequest;
import com.inttra.mercury.rates.config.ExternalServiceDefinition;
import com.inttra.mercury.rates.networkservices.participant.model.NetworkParticipant;
import com.inttra.mercury.rates.spot.clients.SpotRatesClient;
import com.inttra.mercury.rates.spot.mapping.ContainerMapper;
import com.inttra.mercury.rates.spot.mapping.MaerskRateMapper;
import com.inttra.mercury.rates.spot.model.Audit;
import com.inttra.mercury.rates.spot.model.canonical.SpotRates;
import com.inttra.mercury.rates.spot.model.maersk.Offers;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.GenericType;
import javax.ws.rs.core.MultivaluedHashMap;
import javax.ws.rs.core.MultivaluedMap;
import javax.ws.rs.core.Response;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
public class MaerskSpotRatesClient implements SpotRatesClient {
    private final static String SERVICE_NAME = "maersk-spot-rates";
    private static final String BRAND_S_DEPARTURE_DATE_S = "/brand/%s/departuredate/%s?";
    private static final String INCLUDE_CONTAINER_INFO = "includeContainerInfo";
    private static final String CONTAINERS = "containers";
    private static final String X = "x";
    private static final String ORIGIN_UN_LOC_CODE = "originUnLocCode";
    private static final String DESTINATION_UN_LOC_CODE = "destinationUnLocCode";

    private final ExternalServiceDefinition spotRatesDefinition;
    private final ExternalClient client;
    private final ExternalRequest<Offers> externalRequest;
    private final ContainerMapper containerMapper;
    private final MultivaluedMap<String, Object> headers;
    private final MaerskRateMapper maerskRateMapper;
    //TODO: Inject SpotRatesDao
    //private final SpotRatesDao spotRatesDao;

    @Inject
    public MaerskSpotRatesClient(@Named(SERVICE_NAME) final ExternalServiceDefinition spotRatesDefinition,
                                 MaerskRateMapper maerskRateMapper,
                                 ExternalClient client,
                                 ContainerMapper containerMapper) {
        this.spotRatesDefinition = spotRatesDefinition;
        this.client = client;
        this.client.setConnectionTimeout(spotRatesDefinition.getConnectTimeout());
        this.client.setReadTimeout(spotRatesDefinition.getReadTimeout());
        this.externalRequest = client.createRequest(spotRatesDefinition.getMethod());
        this.maerskRateMapper = maerskRateMapper;
        this.containerMapper = containerMapper;

        this.headers = new MultivaluedHashMap<>(spotRatesDefinition.getHeaders());
        if ( !areHeadersValid(headers)) {
            throw new IllegalArgumentException("Maersk Spot ScheduleRate API Token is not Configured");
        }
    }

    @Override
    public Set<String> getScacs() {
        return spotRatesDefinition.getScacs();
    }

    @Override
    public SpotRates getSpotRates(NetworkParticipant networkParticipant,
                                  Audit audit,
                                  String departureDate,
                                  Set<com.inttra.mercury.rates.spot.model.canonical.Container> containers,
                                  String originUnloc,
                                  String destinationUnloc) {

        String serviceUri;
        if ( (serviceUri = buildUri(networkParticipant.getScacCode(), departureDate)) == null) {
            log.error("Maersk Spot ScheduleRate API URL is not Configured");
            return null;
        }

        try {
            MultivaluedMap<String, String> params = buildQueryParams(containers, originUnloc, destinationUnloc);
            Offers response = externalRequest.apply(serviceUri, params, headers, spotRatesDefinition.getRetries(), new GenericType<Offers>() {});
            SpotRates spotRates = maerskRateMapper.map(response);
            //TODO: Save Spot Rates
            /*
            if (spotRates != null) {
                spotRatesDao.saveSpotRates(Objects.toString(networkParticipant.getInttraCompanyId()), audit, JsonUtil.toJsonString(response), spotRates);
            }
            */
            return spotRates;
        } catch (IllegalArgumentException | WebApplicationException ex) {
            throw new WebApplicationException(ex.getMessage(), Response.Status.BAD_REQUEST);
        }
    }

    private String buildUri(String carrierScac, String departureDate) {
        String serviceUri = spotRatesDefinition.getUri() + String.format(BRAND_S_DEPARTURE_DATE_S, carrierScac, departureDate);
        if (StringUtils.isBlank(serviceUri)) {
            return null;
        }
        return serviceUri;
    }

    private boolean areHeadersValid(MultivaluedMap<String, Object> headers) {
        if (headers == null || headers.isEmpty()) {
            return false;
        }
        for (Map.Entry<String, List<Object>> entry : headers.entrySet()) {
            if (StringUtils.isBlank(entry.getKey()) || entry.getValue() == null || entry.getValue().isEmpty()) {
                return false;
            }
            for (Object value : entry.getValue()) {
                if (StringUtils.isBlank((String) value)) {
                    return false;
                }
            }
        }
        return true;
    }

    private MultivaluedMap<String, String> buildQueryParams(Set<com.inttra.mercury.rates.spot.model.canonical.Container> containers,
                                                            String originUnloc,
                                                            String destinationUnloc) {
        MultivaluedMap<String, String> params = new MultivaluedHashMap<>();
        if (containers != null && !containers.isEmpty()) {
            params.add(INCLUDE_CONTAINER_INFO, "true");
            Map<String, Integer> consolidatedContainers = containers
                    .stream()
                    .filter(c -> StringUtils.isNotBlank(c.getIsoCode()))
                    .collect(
                            Collectors.groupingBy(com.inttra.mercury.rates.spot.model.canonical.Container::getIsoCode,
                                    Collectors.summingInt(com.inttra.mercury.rates.spot.model.canonical.Container::getCount)));
            consolidatedContainers.forEach((type, count) ->
                    params.add(CONTAINERS, String.valueOf(count).concat(X).concat(containerMapper.getContainerNameFromIsoType(type)))
            );
        }
        if ( StringUtils.isNotBlank(originUnloc)) {
            params.add(ORIGIN_UN_LOC_CODE, originUnloc);
        }
        if ( StringUtils.isNotBlank(destinationUnloc)) {
            params.add(DESTINATION_UN_LOC_CODE, destinationUnloc);
        }
        if (params.size() == 0) {
            return null;
        }
        return params;
    }
}
