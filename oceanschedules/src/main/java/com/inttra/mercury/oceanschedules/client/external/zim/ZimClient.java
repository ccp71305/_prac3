package com.inttra.mercury.oceanschedules.client.external.zim;

import com.google.inject.Inject;
import com.google.inject.name.Named;
import com.inttra.mercury.oceanschedules.client.external.ExternalClient;
import com.inttra.mercury.oceanschedules.client.external.elasticsearch.ElasticSearchClient;
import com.inttra.mercury.oceanschedules.client.external.zim.auth.ZimAuthClient;
import com.inttra.mercury.oceanschedules.client.external.zim.auth.model.ZimToken;
import com.inttra.mercury.oceanschedules.client.external.zim.model.*;
import com.inttra.mercury.oceanschedules.config.ExternalServiceDefinition;
import com.inttra.mercury.oceanschedules.config.OceanSchedulesConfig;
import com.inttra.mercury.oceanschedules.config.ZimAuthServiceDefinition;
import com.inttra.mercury.oceanschedules.model.InttraLeg;
import com.inttra.mercury.oceanschedules.model.InttraSchedule;
import com.inttra.mercury.oceanschedules.persistence.cache.RealTimeCacheDao;
import com.inttra.mercury.oceanschedules.util.SearchDateType;
import org.apache.commons.lang3.StringUtils;

import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.MultivaluedHashMap;
import jakarta.ws.rs.core.MultivaluedMap;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

import static com.inttra.mercury.oceanschedules.util.SharedConstants.*;
import static com.inttra.mercury.oceanschedules.util.SharedUtil.parseDate;

import com.inttra.mercury.oceanschedules.client.networkservices.geography.GeographyClient;
import lombok.extern.slf4j.Slf4j;



@Slf4j
public class ZimClient extends ExternalClient<ZimResponse> {
    public static final String ZIM_ORIGIN_PORT = "originCode";
    public static final String ZIM_DESTINATION_PORT = "destCode";
    public static final String ZIM_SEARCH_TO_DATE = "toDate";
    public static final String ZIM_SEARCH_FROM_DATE = "fromDate";
    public static final String ZIM_sortByDepartureOrArrival = "sortByDepartureOrArrival";

    private static final String OCP_APIM_SUBSCRIPTION_KEY = "Ocp-Apim-Subscription-Key";
    private static final String AUTHORIZATION = "Authorization";
    public static final String ZIM_SCAC = "ZIMU";
    private static final String ORIGIN_DATE_TYPE = "Origin Departure Date";
    private static final String DESTINATION_DATE_TYPE = "Destination Arrival Date";
    private static final String LEG_DEPARTURE_DATE_TYPE = "Leg Departure Date";
    private static final String LEG_ARRIVAL_DATE_TYPE = "Leg Arrival Date";
    private static final String LAND_TRANS = "Land Trans";
    private static final String FEEDER = "Feeder";
    private static final GenericType<ZimResponse> responseType = new GenericType<>() {
    };
    private static final DateTimeFormatter ZIM_REQUEST_DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter ZIM_RESPONSE_DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private final ZimAuthClient zimAuthClient;
    private ZimAuthServiceDefinition definition;

    @Inject
    public ZimClient(@Named(ZIM_DEF_KEY) ExternalServiceDefinition externalServiceDefinition,
                     Client client,
                     ElasticSearchClient elasticSearchClient,
                     ZimAuthClient zimAuthClient, RealTimeCacheDao realTimeCacheDao, ExternalServiceDefinition externalServiceDefinition1, OceanSchedulesConfig osConfig) {
        super(externalServiceDefinition, client, elasticSearchClient, realTimeCacheDao);
        this.zimAuthClient = zimAuthClient;
        this.definition = osConfig.getZimAuthServiceDefinitions();
    }

    @Override
    protected MultivaluedMap<String, Object> getHeaders() {
        MultivaluedMap<String, Object> headers = super.getHeaders();
        ZimToken token = zimAuthClient.getToken();
        headers.add(OCP_APIM_SUBSCRIPTION_KEY, definition.getOcpApimSubscriptionKey());
        headers.add(AUTHORIZATION, "Bearer " + token.getAccessToken());
        return headers;
    }

    @Override
    protected MultivaluedMap<String, Object> mapInputQueryParamsToCarrierRequestQueryParams(Map<String, Object> inputQueryParam) {
        MultivaluedMap<String, Object> zimRequest = new MultivaluedHashMap<>();
        zimRequest.add(ZIM_ORIGIN_PORT, inputQueryParam.get(ORIGIN_PORT));
        zimRequest.add(ZIM_DESTINATION_PORT, inputQueryParam.get(DESTINATION_PORT));
        setZimRequestDate(zimRequest, inputQueryParam);
        zimRequest.add(ZIM_sortByDepartureOrArrival, SearchDateType.ByDepartureDate.name().equalsIgnoreCase((String) inputQueryParam.get(SEARCH_DATE_TYPE)) ? "Departure" : "Arrival");
        return zimRequest;
    }

    private void setZimRequestDate(MultivaluedMap<String, Object> zimRequest, Map<String, Object> inputQueryParam) {
        LocalDate fromDate = LocalDate.parse((String) inputQueryParam.get(SEARCH_DATE), ZIM_REQUEST_DATE_FORMATTER);
        Integer weeksOut = (Integer) inputQueryParam.get(WEEKS_OUT);
        int days = weeksOut * 7;
        LocalDate toDate = fromDate.plusDays(days);
        zimRequest.add(ZIM_SEARCH_FROM_DATE, fromDate);
        zimRequest.add(ZIM_SEARCH_TO_DATE, toDate);
    }

    @Override
    protected GenericType<ZimResponse> getResponseType() {
        return responseType;
    }

    @Override
    protected List<InttraSchedule> mapCarrierResponseToSchedules(ZimResponse carrierResponse) {
        if (carrierResponse == null) {
            return Collections.emptyList();
        }
        List<Route> zimRoutes = carrierResponse.getResponse().getRoutes();
        if (zimRoutes == null || zimRoutes.isEmpty()) {
            return Collections.emptyList();
        }

        return zimRoutes
                .parallelStream()
                .map(this::createInttraSchedule)
                .collect(Collectors.toList());
    }

    private InttraSchedule createInttraSchedule(Route route){

        List<RouteLeg> routeLegs = route.getRouteLegs();
        List<InttraLeg> inttraLegs = createlegs(route);
        int noOfLegs = inttraLegs.size();
        Optional<InttraLeg> firstNonLandTransInttraLeg = getFirstNonLandTransInttraLeg(inttraLegs);
        Optional<InttraLeg> firstNonLandTransAndNonFeederInttraLeg = getFirstNonLandTransAndNonFeederInttraLeg(inttraLegs);
        Optional<InttraLeg> firstInttraLeg = Optional.ofNullable(inttraLegs.get(0));
        Optional<RouteLeg> firstZimLeg = Optional.ofNullable(routeLegs.get(0));
        Optional<InttraLeg> lastInttraLeg = Optional.ofNullable(inttraLegs.get(noOfLegs - 1));
        Boolean isFirstInttraLegLandTrans = firstInttraLeg.isPresent() && firstInttraLeg.get().getTransportName() != null ? firstInttraLeg.get().getTransportName().equals(LAND_TRANS):Boolean.FALSE;
        Boolean isFirstInttraLegLandTransOrFedder = firstInttraLeg.isPresent() && firstInttraLeg.get().getTransportName() != null ? firstInttraLeg.get().getTransportName().equals(LAND_TRANS) || firstInttraLeg.get().getTransportName().equals(FEEDER):Boolean.FALSE;
        Optional<InttraLeg> vesselLeg = isFirstInttraLegLandTransOrFedder? firstNonLandTransAndNonFeederInttraLeg :firstInttraLeg;
        InttraSchedule inttraSchedule = InttraSchedule.builder()
                .scac(ZIM_SCAC)
                .serviceName(vesselLeg.map(InttraLeg::getServiceName).orElse(null))
                .vesselName(isFirstInttraLegLandTrans?firstNonLandTransInttraLeg.map(InttraLeg::getTransportName).orElse(null):firstInttraLeg.map(InttraLeg::getTransportName).orElse(null))
                .voyageNumber(isFirstInttraLegLandTransOrFedder ? getFirstConveyenceNumber(inttraLegs) : firstInttraLeg.map(InttraLeg::getConveyanceNumber).orElse(null))
                .imoNumber(vesselLeg.map(InttraLeg::getTransportID).orElse(null))
                .originUnloc(firstInttraLeg.map(InttraLeg::getDepartureUnloc).orElse(null))
                .destinationUnloc(lastInttraLeg.map(InttraLeg::getArrivalUnloc).orElse(null))
                .originDepartureDate(firstInttraLeg.map(InttraLeg::getDepartureDate).orElse(null))
                .destinationArrivalDate(lastInttraLeg.map(InttraLeg::getArrivalDate).orElse(null))
                .terminalCutoff(parseDate(ORIGIN_DATE_TYPE, formatDate(firstZimLeg.map(RouteLeg::getContainerClosingDate).orElse(null)), ZIM_RESPONSE_DATE_FORMATTER))
                .siCutoff(countryIsUSorNot(routeLegs.get(noOfLegs - 1).getArrivalPort()) ? parseDate(ORIGIN_DATE_TYPE, formatDate(firstZimLeg.map(RouteLeg::getUsDocClosingDate).orElse(null)), ZIM_RESPONSE_DATE_FORMATTER) : parseDate(ORIGIN_DATE_TYPE, formatDate(firstZimLeg.map(RouteLeg::getDocClosingDate).orElse(null)), ZIM_RESPONSE_DATE_FORMATTER))
                .hazBkCutoff(parseDate(ORIGIN_DATE_TYPE, formatDate(firstZimLeg.map(RouteLeg::getHazardousDocsCutOff).orElse(null)), ZIM_RESPONSE_DATE_FORMATTER))
                .vgmCutoff(parseDate(ORIGIN_DATE_TYPE, formatDate(firstZimLeg.map(RouteLeg::getVgmClosingDate).orElse(null)), ZIM_RESPONSE_DATE_FORMATTER))
                .reeferCutoff(parseDate(ORIGIN_DATE_TYPE, formatDate(firstZimLeg.map(RouteLeg::getReeferEntryPortCutOffDate).orElse(null)), ZIM_RESPONSE_DATE_FORMATTER))
                .legs(inttraLegs)
                .build();

        if(inttraSchedule.getLegs()!=null && inttraSchedule.getLegs().size() > 1){
            inttraSchedule.setScheduleType(TRANSSHIPMENT);
        }else {
            inttraSchedule.setScheduleType(DIRECT);
            inttraSchedule.setLegs(null);
        }
        return inttraSchedule;
    }

    private Optional<InttraLeg> getFirstNonLandTransAndNonFeederInttraLeg(List<InttraLeg> inttraLegs) {
        return Optional.ofNullable(inttraLegs.stream().filter(inttraLeg -> !(LAND_TRANS.equals(inttraLeg.getTransportType()) || FEEDER.equals(inttraLeg.getTransportType()))).findFirst().orElse(null));
    }

    private String getFirstConveyenceNumber(List<InttraLeg> inttraLegs) {
        Optional<InttraLeg> firstConveyenceNumberLeg =  Optional.ofNullable(inttraLegs.stream().filter(inttraLeg -> inttraLeg.getConveyanceNumber()!=null).findFirst().orElse(null));
        if(firstConveyenceNumberLeg.isPresent()){
            return firstConveyenceNumberLeg.get().getConveyanceNumber();
        }
        return null;
    }

    private Optional<InttraLeg> getFirstLinerLeg(List<InttraLeg> inttraLegs){
        return Optional.ofNullable(inttraLegs.stream().filter(inttraLeg -> LINER.equals(inttraLeg.getTransportType())).findFirst().orElse(null));
    }

    private Optional<InttraLeg> getFirstNonLandTransInttraLeg(List<InttraLeg> inttraLegs){
        return Optional.ofNullable(inttraLegs.stream().filter(inttraLeg -> !LAND_TRANS.equals(inttraLeg.getTransportType())).findFirst().orElse(null));
    }


    private List<InttraLeg> createlegs(Route zimRoutes) {
        List<RouteLeg> routeLegs = zimRoutes.getRouteLegs();
        if (routeLegs == null || routeLegs.isEmpty()) {
            return null;
        }
        AtomicInteger sequence = new AtomicInteger();
        return routeLegs
                .stream()
                .map(routeLeg -> {
                    sequence.getAndIncrement();
                    return InttraLeg.builder()
                            .sequence(sequence.get())
                            .transportID(routeLeg.getLloydsCode())
                            .serviceName(routeLeg.getLine())
                            .transportType(StringUtils.isNotEmpty(routeLeg.getLloydsCode()) ? LINER : routeLeg.getVesselName())
                            .transportName(StringUtils.isNotEmpty(routeLeg.getVesselName())?routeLeg.getVesselName():null)
                            .conveyanceNumber(getConveyanceNumber(routeLeg))
                            .departureUnloc(routeLeg.getDeparturePort())
                            .departureDate(parseDate(LEG_DEPARTURE_DATE_TYPE, formatDate(routeLeg.getDepartureDate()), ZIM_RESPONSE_DATE_FORMATTER))
                            .arrivalUnloc(routeLeg.getArrivalPort())
                            .arrivalDate(parseDate(LEG_ARRIVAL_DATE_TYPE, formatDate(routeLeg.getArrivalDate()), ZIM_RESPONSE_DATE_FORMATTER))
                            .transshipmentIndicator(sequence.get() != 1)
                            .build();
                })
                .collect(Collectors.toList());
    }

    private String getConveyanceNumber(RouteLeg routeLeg) {
        String conveyanceNumber = (StringUtils.isNotEmpty(routeLeg.getVoyage())?StringUtils.trim(routeLeg.getVoyage()):"") + (StringUtils.isNotEmpty(routeLeg.getLeg())?StringUtils.trim(routeLeg.getLeg()):"");
        return StringUtils.isNotBlank(conveyanceNumber)?conveyanceNumber:null;
    }

    private String formatDate(String date){
        if (StringUtils.isNotEmpty(date)) {
            OffsetDateTime odt = OffsetDateTime.parse(date);
            return ZIM_RESPONSE_DATE_FORMATTER.format(odt);
        }
        else {
            return null;
        }
    }
    private boolean countryIsUSorNot(String unLocCode){
        if (StringUtils.isNotEmpty(unLocCode) && unLocCode.length()>=2) {
            return unLocCode.substring(0, 2).equalsIgnoreCase("US");
        }
        else {
            return false;
        }
    }
}
