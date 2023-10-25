package com.inttra.mercury.oceanschedules.client.external.elasticsearch;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.google.common.collect.Sets;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.oceanschedules.client.external.ExternalClientInterface;
import com.inttra.mercury.oceanschedules.client.external.elasticsearch.model.ElasticSearchLeg;
import com.inttra.mercury.oceanschedules.client.external.elasticsearch.model.ElasticSearchSchedule;
import com.inttra.mercury.oceanschedules.client.networkservices.participant.model.CarrierData;
import com.inttra.mercury.oceanschedules.config.OceanSchedulesConfig;
import com.inttra.mercury.oceanschedules.model.InttraLeg;
import com.inttra.mercury.oceanschedules.model.InttraSchedule;
import com.inttra.mercury.oceanschedules.util.SearchDateType;
import com.inttra.mercury.oceanschedules.service.CarrierService;
import com.inttra.mercury.oceanschedules.util.SharedUtil;
import io.searchbox.client.JestClient;
import io.searchbox.core.Search;
import io.searchbox.core.SearchResult;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.elasticsearch.index.query.QueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.search.builder.SearchSourceBuilder;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static com.inttra.mercury.oceanschedules.util.SharedConstants.DESTINATION_PORT;
import static com.inttra.mercury.oceanschedules.util.SharedConstants.ENRICH_DESTINATION_UNLOC_SET;
import static com.inttra.mercury.oceanschedules.util.SharedConstants.ENRICH_ORIGIN_UNLOC_SET;
import static com.inttra.mercury.oceanschedules.util.SharedConstants.ENRICH_SCAC_CODE_SET;
import static com.inttra.mercury.oceanschedules.util.SharedConstants.ORIGIN_PORT;
import static com.inttra.mercury.oceanschedules.util.SharedConstants.SCACS;
import static com.inttra.mercury.oceanschedules.util.SharedConstants.SCHEDULE_REQUEST_DATE_FORMATTER;
import static com.inttra.mercury.oceanschedules.util.SharedConstants.SEARCH_DATE;
import static com.inttra.mercury.oceanschedules.util.SharedConstants.SEARCH_DATE_TYPE;
import static com.inttra.mercury.oceanschedules.util.SharedConstants.TRANSSHIPMENT;
import static com.inttra.mercury.oceanschedules.util.SharedConstants.UNSPECIFIED;
import static com.inttra.mercury.oceanschedules.util.SharedConstants.WEEKS_OUT;
import static com.inttra.mercury.oceanschedules.util.SharedUtil.OBJECT_MAPPER;
import static com.inttra.mercury.oceanschedules.util.SharedUtil.getValueFromMap;

/**
 * Search Elasticsearch for Ocean Schedules, based on fixed query
 * Query is fairly static. Elements which can change are
 *  - Carriers
 *  - Date Type
 *  - Date range
 *  - Location codes
 */
@Singleton
@Slf4j
public class ElasticSearchClient implements ExternalClientInterface {
    private static final String ES_SCHEDULE_DATE_FORMAT = "yyyy-MM-dd HH:mm:ss.S";
    private static final DateTimeFormatter ES_SCHEDULE_DATE_FORMATTER = DateTimeFormatter.ofPattern(ES_SCHEDULE_DATE_FORMAT);

    // ES FIELD NAMES
    private static final String ES_TIME = " 00:00:00.0";
    public static final String CARRIER_ID = "carrierId";
    public static final String ORIGIN_DEPARTURE_DATE_KEYWORD = "originDepartureDate.keyword";
    public static final String DESTINATION_ARRIVAL_DATE_KEYWORD = "destinationArrivalDate.keyword";
    public static final String ORIGIN_UNLOC_KEYWORD = "originUnloc.keyword";
    public static final String DESTINATION_UNLOC_KEYWORD = "destinationUnloc.keyword";
    private final JestClient jestClient;
    private final OceanSchedulesConfig config;
    private final CarrierService carrierService;

    @Inject
    public ElasticSearchClient(JestClient jestClient,
                               OceanSchedulesConfig config,
                               CarrierService carrierService) {
        this.jestClient = jestClient;
        this.config = config;
        this.carrierService = carrierService;
    }

    @Override
    public List<InttraSchedule> getSchedules(Map<String, Object> inputQueryParams) {
        Set<String> scacs = getValueFromMap(ENRICH_SCAC_CODE_SET, inputQueryParams);
        Set<String> loadPorts = getValueFromMap(ENRICH_ORIGIN_UNLOC_SET, inputQueryParams);
        Set<String> destinationPorts = getValueFromMap(ENRICH_DESTINATION_UNLOC_SET, inputQueryParams);
        QueryBuilder qb;
        try {
            qb = buildElasticSearchRequest(scacs, loadPorts, destinationPorts, inputQueryParams);
        } catch (RuntimeException e) {
            return Collections.emptyList();
        }
        return processRequest(qb);
    }

    public List<InttraSchedule> getSchedulesForExternalApiFailure(Map<String, Object> externalApiQueryParams) {
        Set<String> scac = Sets.newHashSet((String) externalApiQueryParams.get(SCACS));
        Set<String> loadPort = Sets.newHashSet((String) externalApiQueryParams.get(ORIGIN_PORT));
        Set<String> destinationPort = Sets.newHashSet((String) externalApiQueryParams.get(DESTINATION_PORT));
        QueryBuilder qb;
        try {
            qb = buildElasticSearchRequest(scac, loadPort, destinationPort, externalApiQueryParams);
        } catch (RuntimeException e) {
            return Collections.emptyList();
        }
        return processRequest(qb);

    }

    private QueryBuilder buildElasticSearchRequest(Set<String> scacs, Set<String> loadPorts, Set<String> destinationPorts,
                                                   Map<String, Object> queryParams) {

        String startDate = getValueFromMap( SEARCH_DATE, queryParams);
        String searchDateType = getValueFromMap( SEARCH_DATE_TYPE, queryParams);
        int weeksOut = getValueFromMap( WEEKS_OUT, queryParams);
        return QueryBuilders.boolQuery()
                .must(createCarrierTerm(scacs.stream()))
                .filter(createDateTerm(startDate, searchDateType, weeksOut))
                .filter(createLoadPortTerm(loadPorts))
                .filter(createDestinationPortTerm(destinationPorts))
                ;
    }

    private QueryBuilder createCarrierTerm(Stream<String> scacs) {
        Set<Integer> carrierIds = scacs.map(scac -> {
            String carrierId = carrierService.getCarrierByScacCode(scac).getCarrierId();
            if (StringUtils.isNotBlank(carrierId)) {
                return Integer.parseInt(carrierService.getCarrierByScacCode(scac).getCarrierId());
            } else {
                log.error("CarrierId not set for scacs {}. Skipping elastic search fetch ", scac);
            }
            return null;
        }).filter(carrierId -> carrierId != null).collect(Collectors.toSet());
        if (carrierIds == null || carrierIds.size() == 0) {
            throw new RuntimeException("Carrier CarrierId not set for scacs");
        }
        return QueryBuilders.termsQuery(CARRIER_ID, carrierIds);
    }


    private QueryBuilder createDateTerm(String startDate, String searchDateType, int weeksOut) {
        String dateType = getDateType(searchDateType);
        String endDate = getEndDate(startDate, weeksOut);

        return QueryBuilders
              .rangeQuery(dateType)
              .from(startDate + ES_TIME)
              .to(endDate + ES_TIME)
              .includeLower(true)
              .includeUpper(false);
    }

    private String getDateType(String searchDateType) {
        if (SearchDateType.ByDepartureDate.name().equalsIgnoreCase(searchDateType)) {
            return ORIGIN_DEPARTURE_DATE_KEYWORD;
        }
        return DESTINATION_ARRIVAL_DATE_KEYWORD;
    }

    private String getEndDate(String startDate, int weeksOut) {
        LocalDate startLocalDate = LocalDate.parse(startDate, SCHEDULE_REQUEST_DATE_FORMATTER);
        return startLocalDate.plusWeeks(weeksOut).plusDays(1).format(SCHEDULE_REQUEST_DATE_FORMATTER);
    }

    private QueryBuilder createLoadPortTerm(Set<String> loadPorts) {
        return QueryBuilders.termsQuery(ORIGIN_UNLOC_KEYWORD, loadPorts);
    }

    private QueryBuilder createDestinationPortTerm(Set<String> destinationPorts) {
        return QueryBuilders.termsQuery(DESTINATION_UNLOC_KEYWORD, destinationPorts);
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
                log.info("ES Request: {} returned {} results", searchSourceBuilder.toString(), result.getTotal());
                return mapSearchResultsToSchedules(result);
            }
            log.warn("Failed ES search {}, due to {}", searchSourceBuilder.toString(), result.getErrorMessage());
        } catch (IOException e) {
            log.warn("Exception raised while executing ES search {}, due to {}", searchSourceBuilder.toString(), e.getMessage());
        }
        return Collections.emptyList();
    }

    private List<InttraSchedule> mapSearchResultsToSchedules(SearchResult response) {
        List<String> esResponse = response.getSourceAsStringList();
        List<InttraSchedule> esSchedules = null;

        esSchedules =  esResponse.parallelStream()
                .map(esSchedule -> {
                    try {
                        InttraSchedule inttraSchedule = OBJECT_MAPPER.readValue(esSchedule, InttraSchedule.class);
                        return inttraSchedule;
                    } catch (JsonProcessingException e) {
                        log.error("Exception in reading ES Response ", e);
                    }
                    return null;
                }).collect(Collectors.toList());

        if (esSchedules == null || esSchedules.isEmpty()) {
            return Collections.emptyList();
        }
        log.info("Elastic Response InttraSchedules Size {} ", esSchedules.size());
        return esSchedules;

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
                        inttraLeg.setTransportName(esLeg.getVesselName());
                        inttraLeg.setConveyanceNumber(esLeg.getVoyageNumber());
                        inttraLeg.setDepartureUnloc(esLeg.getLoadUncode());
                        inttraLeg.setArrivalUnloc(esLeg.getDestinationUncode());

                        inttraLeg.setDepartureDate(LocalDateTime.parse(esLeg.getLoadDepartureDate(), ES_SCHEDULE_DATE_FORMATTER));
                        inttraLeg.setArrivalDate(LocalDateTime.parse(esLeg.getDestinationArrivalDate(), ES_SCHEDULE_DATE_FORMATTER));
                        if (inttraLeg.getSequence() > 1) {
                            inttraLeg.setTransshipmentIndicator(true);
                        } else {
                            inttraLeg.setTransshipmentIndicator(false);
                        }
                        return inttraLeg;
                    })
                    .collect(Collectors.toList());
            inttraSchedule.setLegs(inttraLegs);
            inttraSchedule.setScheduleType(TRANSSHIPMENT);
        } else {
            inttraSchedule.setScheduleType(UNSPECIFIED);
        }
    }
}
