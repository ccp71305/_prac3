package com.inttra.mercury.oceanschedules.client.external.maersk;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.inttra.mercury.oceanschedules.client.external.PortPairRequestBuilder;
import com.inttra.mercury.oceanschedules.client.external.maersk.model.MaerskLocation;
import com.inttra.mercury.oceanschedules.config.ExternalServiceDefinition;
import com.inttra.mercury.oceanschedules.persistence.portpair.model.PortPair;
import com.inttra.mercury.oceanschedules.util.SharedUtil;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.core.MultivaluedHashMap;
import javax.ws.rs.core.MultivaluedMap;
import java.util.List;

import static com.inttra.mercury.oceanschedules.util.SharedConstants.MAERSK_DEF_KEY;

@Singleton
@Slf4j
public class MaerskClient implements PortPairRequestBuilder {
    public static final String MAERSK_ORIGIN_PORT = "collectionOriginUNLocationCode";
    public static final String MAERSK_ORIGIN_CITY_NAME = "collectionOriginCityName";
    public static final String MAERSK_ORIGIN_COUNTRY_CODE = "collectionOriginCountryCode";
    public static final String MAERSK_DESTINATION_PORT = "deliveryDestinationUNLocationCode";
    public static final String MAERSK_DESTINATION_CITY_NAME = "deliveryDestinationCityName";
    public static final String MAERSK_DESTINATION_COUNTRY_CODE = "deliveryDestinationCountryCode";

    public static final String VESSEL_OPERATOR_CARRIER_CODE = "vesselOperatorCarrierCode";
    public static final String DATE_RANGE = "dateRange";
    public static final String DATE_RANGE_VALUE = "P8W";
    private static final ObjectMapper MAPPER = new ObjectMapper();
    private final MaerskLocationClient maerskLocationClient;
    private final ExternalServiceDefinition serviceDefinition;
    @Inject
    public MaerskClient(@Named(MAERSK_DEF_KEY) ExternalServiceDefinition externalServiceDefinition,
                        MaerskLocationClient maerskLocationClient) {
        this.maerskLocationClient = maerskLocationClient;
        this.serviceDefinition = externalServiceDefinition;
    }

    @Override
    public List<String> getScacs() {
        return this.serviceDefinition.getScacs();
    }

    @Override
    public MultivaluedMap<String, Object> buildRequestFromPortPair(PortPair portPair) {
        MaerskLocation origin = maerskLocationClient.resolveLocation(portPair.getLoadPortUnCode());
        if (origin == null) {
            log.warn("Origin location {} not found. Did not create request", portPair.getLoadPortUnCode());
            return null;
        }
        MaerskLocation destination = maerskLocationClient.resolveLocation(portPair.getDestinationPortUnCode());
        if (destination == null) {
            log.warn("Destination location {} not found. Did not create request", portPair.getDestinationPortUnCode());
            return null;
        }

        MultivaluedMap<String, Object> requestPayload = new MultivaluedHashMap<>();

        requestPayload.putSingle(MAERSK_ORIGIN_PORT, portPair.getLoadPortUnCode());
        requestPayload.putSingle(MAERSK_ORIGIN_CITY_NAME, origin.getCityName());
        requestPayload.putSingle(MAERSK_ORIGIN_COUNTRY_CODE, origin.getCountryCode());

        requestPayload.putSingle(MAERSK_DESTINATION_PORT, portPair.getDestinationPortUnCode());
        requestPayload.putSingle(MAERSK_DESTINATION_CITY_NAME, destination.getCityName());
        requestPayload.putSingle(MAERSK_DESTINATION_COUNTRY_CODE, destination.getCountryCode());

        requestPayload.putSingle(VESSEL_OPERATOR_CARRIER_CODE, portPair.getScac());
        requestPayload.putSingle(DATE_RANGE, DATE_RANGE_VALUE);

        return requestPayload;
    }

    @Override
    public String buildJsonRequestFromPortPair(PortPair portPair) {
        MultivaluedMap<String, Object> request = buildRequestFromPortPair(portPair);
        return (request == null)
                ? null
                : SharedUtil.toJsonString(request);
    }

}
