package com.inttra.mercury.oceanschedules.client.external.elasticsearch;

import com.google.inject.Inject;
import com.inttra.mercury.oceanschedules.client.external.ExternalClientInterface;
import com.inttra.mercury.oceanschedules.client.external.elasticsearch.model.ElasticSearchLeg;
import com.inttra.mercury.oceanschedules.client.external.elasticsearch.model.ElasticSearchSchedule;
import com.inttra.mercury.oceanschedules.config.OceanSchedulesConfig;
import com.inttra.mercury.oceanschedules.model.InttraLeg;
import com.inttra.mercury.oceanschedules.model.InttraSchedule;
import com.inttra.mercury.oceanschedules.rto.SearchDateType;
import com.inttra.mercury.oceanschedules.util.SharedContants;
import com.inttra.mercury.oceanschedules.util.SharedUtil;
import com.inttra.mercury.oceanschedules.util.TimeAttribute;
import io.searchbox.client.JestClient;
import io.searchbox.core.Search;
import io.searchbox.core.SearchResult;
import lombok.extern.slf4j.Slf4j;
import org.elasticsearch.index.query.QueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.search.builder.SearchSourceBuilder;

import java.io.IOException;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * TODO: Complete implementation
 * Search Elasticsearch for Ocean Schedules, based on fixed query
 * Query is fairly static. Elements which can change are
 *  - Carriers
 *  - Date Type
 *  - Date range
 *  - Location codes
 */
@Slf4j
public class ElasticSearchClient implements ExternalClientInterface {
    private static final DateTimeFormatter SCHEDULE_QUERY_DATE_RANGE_PATTERN = DateTimeFormatter.ofPattern(TimeAttribute.SCHEDULE_QUERY_DATE_RANGE_PATTERN.getAttribute());
    private static final DateTimeFormatter ES_SCHEDULE_DATE_RANGE_PATTERN = DateTimeFormatter.ofPattern(TimeAttribute.SCHEDULE_DATE_PATTERN.getAttribute());

    // ES FIELD NAMES
    private static final String ES_TIME = " 00:00:00.0";
    private static final String LOAD_DEPARTURE_DATE = "LOAD_DEPARTURE_DATE";
    private static final String DESTINATION_ARRIVAL_DATE = "DESTINATION_ARRIVAL_DATE";
    private static final String CARRIER_ID = "CARRIER_ID";
    private static final String LOAD_PORT_UN_CODE = "LOAD_PORT_UN_CODE";
    private static final String DESTINATION_PORT_UN_CODE = "DESTINATION_PORT_UN_CODE";

    private final JestClient jestClient;
    private final OceanSchedulesConfig config;

    @Inject
    public ElasticSearchClient(JestClient jestClient, OceanSchedulesConfig config) {
        this.jestClient = jestClient;
        this.config = config;
    }

    @Override
    public List<InttraSchedule> getSchedules(Map<String, Object> inputQueryParams) {
        return Collections.emptyList();
    }

    public List<InttraSchedule> getSchedulesForExternalApiFailure(Map<String, Object> externalApiQueryParams) {
        QueryBuilder qb = buildSingleRequest(externalApiQueryParams);
        String scac = SharedUtil.getValueFromMap(SharedContants.SCACS, externalApiQueryParams);
        return processRequest(qb)
                .stream()
                .peek(inttraSchedule -> inttraSchedule.setScac(scac))
                .collect(Collectors.toList());

    }

    private QueryBuilder buildSingleRequest(Map<String, Object> externalApiQueryParams) {
        String carrierId = SharedUtil.getValueFromMap(SharedContants.ENRICH_CARRIER_ID, externalApiQueryParams);
        String dateType = getDateType(externalApiQueryParams);
        String startDate = SharedUtil.getValueFromMap(SharedContants.SEARCH_DATE, externalApiQueryParams);
        String endDate = getEndDate(startDate, externalApiQueryParams);
        String loadPort = (String)externalApiQueryParams.get(SharedContants.ORIGIN_PORT);
        String destinationPort = (String)externalApiQueryParams.get(SharedContants.DESTINATION_PORT);

        QueryBuilder carrierQuery = QueryBuilders.termsQuery(CARRIER_ID, carrierId);

        QueryBuilder dateQuery = QueryBuilders
                .rangeQuery(dateType)
                .from(startDate + ES_TIME)
                .to(endDate + ES_TIME)
                .includeLower(true)
                .includeUpper(false);

        QueryBuilder loadPortQuery = QueryBuilders.termsQuery(LOAD_PORT_UN_CODE, loadPort);

        QueryBuilder destinationPortQuery = QueryBuilders.termsQuery(DESTINATION_PORT_UN_CODE, destinationPort);

        return QueryBuilders.boolQuery()
                .must(carrierQuery)
                .filter(dateQuery)
                .filter(loadPortQuery)
                .filter(destinationPortQuery)
                ;
    }

    private List<InttraSchedule> processRequest(QueryBuilder qb) {
        SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();
        searchSourceBuilder.query(qb);
        searchSourceBuilder.from(0);
        searchSourceBuilder.size(500);

        Search search = new Search.Builder(searchSourceBuilder.toString())
                .addIndex(config.getElasticSearchConfig().getOceanschedulesIndex())
                .build();
        try {
            SearchResult result = jestClient.execute(search);
            if (result.isSucceeded()) {
                return mapSearchResultsToSchedules(result);
            }
            log.warn("Exception executing ES search {} due to {}", searchSourceBuilder.toString(), result.getErrorMessage());
        } catch (IOException e) {
            log.warn("Exception executing ES search {}", searchSourceBuilder.toString(), e);
        }
        return Collections.emptyList();
    }

    private List<InttraSchedule> mapSearchResultsToSchedules(SearchResult response) {
        List<ElasticSearchSchedule> esSchedules = response.getSourceAsObjectList(ElasticSearchSchedule.class, false);
        if (esSchedules == null || esSchedules.isEmpty()) {
            return Collections.emptyList();
        }
        return esSchedules
                .parallelStream()
                .map( esSchedule -> {
                    InttraSchedule inttraSchedule = new InttraSchedule();
                    inttraSchedule.setServiceName(esSchedule.getServiceName());
                    inttraSchedule.setVesselName(esSchedule.getVesselName());
                    inttraSchedule.setVoyageNumber(esSchedule.getVoyageNumber());
                    inttraSchedule.setImoNumber(esSchedule.getLloydsNumber());
                    inttraSchedule.setOriginUnloc(esSchedule.getLoadUncode());
                    inttraSchedule.setOriginDepartureDate(LocalDateTime.parse(esSchedule.getLoadDepartureDate(), ES_SCHEDULE_DATE_RANGE_PATTERN));
                    inttraSchedule.setDestinationUnloc(esSchedule.getDestinationUncode());
                    inttraSchedule.setDestinationArrivalDate(LocalDateTime.parse(esSchedule.getDestinationArrivalDate(), ES_SCHEDULE_DATE_RANGE_PATTERN));
                    int totalDuration = getDuration(inttraSchedule.getOriginDepartureDate(), inttraSchedule.getDestinationArrivalDate());
                    inttraSchedule.setTotalDuration(totalDuration);
                    setInttraLegs(inttraSchedule, esSchedule.getLegs());
                    return inttraSchedule;
                })
                .collect(Collectors.toList());
    }

    private String getDateType(Map<String, Object> externalApiQueryParams) {
        String requestedDateType = (String)externalApiQueryParams.get(SharedContants.SEARCH_DATE_TYPE);
        if (SearchDateType.ByDepartureDate.name().equalsIgnoreCase(requestedDateType)) {
            return LOAD_DEPARTURE_DATE;
        }
        return DESTINATION_ARRIVAL_DATE;
    }

    private String getEndDate(String startDate, Map<String, Object> externalApiQueryParams) {
        LocalDate startLocalDate = LocalDate.parse(startDate, SCHEDULE_QUERY_DATE_RANGE_PATTERN);
        int weeksOut = (int)externalApiQueryParams.get(SharedContants.WEEKS_OUT);
        return startLocalDate.plusWeeks(weeksOut).plusDays(1).format(SCHEDULE_QUERY_DATE_RANGE_PATTERN);
    }

    private int getDuration(LocalDateTime departureDate, LocalDateTime arrivalDate) {
        return (int) Duration.between(departureDate, arrivalDate).plusDays(1).toDays();
    }

    private void setInttraLegs(InttraSchedule inttraSchedule, List<ElasticSearchLeg> eslegs) {
        if (eslegs != null && eslegs.size() > 0) {
            List<InttraLeg> inttraLegs = eslegs
                    .stream()
                    .map( esLeg -> {
                        InttraLeg inttraLeg = new InttraLeg();
                        inttraLeg.setSequence((int)esLeg.getSequence());
                        inttraLeg.setTransportID(esLeg.getLloydsNumber());
                        inttraLeg.setServiceName(esLeg.getServiceName());
                        inttraLeg.setTransportType(SharedContants.LINER);
                        inttraLeg.setTransportName(esLeg.getVesselName());
                        inttraLeg.setConveyanceNumber(esLeg.getVoyageNumber());
                        inttraLeg.setDepartureUnloc(esLeg.getLoadUncode());
                        inttraLeg.setDepartureDate(LocalDateTime.parse(esLeg.getLoadDepartureDate(), ES_SCHEDULE_DATE_RANGE_PATTERN));
                        inttraLeg.setArrivalUnloc(esLeg.getDestinationUncode());
                        inttraLeg.setArrivalDate(LocalDateTime.parse(esLeg.getDestinationArrivalDate(), ES_SCHEDULE_DATE_RANGE_PATTERN));
                        if (inttraLeg.getSequence() > 1) {
                            inttraLeg.setTransshipmentIndicator(true);
                        } else {
                            inttraLeg.setTransshipmentIndicator(false);
                        }
                        int legDuration = getDuration(inttraLeg.getDepartureDate(), inttraLeg.getArrivalDate());
                        inttraLeg.setTransitDuration(legDuration);
                        return inttraLeg;
                    })
                    .collect(Collectors.toList());
            inttraSchedule.setLegs(inttraLegs);
            inttraSchedule.setScheduleType("transshipment");
        } else {
            inttraSchedule.setScheduleType("direct");
        }
    }
}
