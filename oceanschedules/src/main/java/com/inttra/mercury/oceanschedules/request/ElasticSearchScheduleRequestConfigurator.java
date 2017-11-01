package com.inttra.mercury.oceanschedules.request;

import com.google.common.collect.Sets;
import com.inttra.mercury.oceanschedules.config.ServiceDiscoveryConfig;
import com.inttra.mercury.oceanschedules.exception.MercuryOSServiceException;
import com.inttra.mercury.oceanschedules.rto.SearchDateType;
import com.inttra.mercury.oceanschedules.rto.elastic.searchquery.Bool;
import com.inttra.mercury.oceanschedules.rto.elastic.searchquery.DateRange;
import com.inttra.mercury.oceanschedules.rto.elastic.searchquery.DestPortUnlocCodeTerm;
import com.inttra.mercury.oceanschedules.rto.elastic.searchquery.DestinationArrivalDateRange;
import com.inttra.mercury.oceanschedules.rto.elastic.searchquery.InternalScheduleSearch;
import com.inttra.mercury.oceanschedules.rto.elastic.searchquery.LoadDepartureDateRange;
import com.inttra.mercury.oceanschedules.rto.elastic.searchquery.LoadPortUnlocCodeTerm;
import com.inttra.mercury.oceanschedules.rto.elastic.searchquery.Must;
import com.inttra.mercury.oceanschedules.rto.elastic.searchquery.MustTerms;
import com.inttra.mercury.oceanschedules.rto.elastic.searchquery.RangeFilterType;
import com.inttra.mercury.oceanschedules.rto.elastic.searchquery.ScheduleFilter;
import com.inttra.mercury.oceanschedules.rto.elastic.searchquery.ScheduleQuery;
import com.inttra.mercury.oceanschedules.rto.elastic.searchquery.ServicesTerm;
import com.inttra.mercury.oceanschedules.rto.elastic.searchquery.TermsFilterType;
import com.inttra.mercury.oceanschedules.util.ScheduleSearchOptionalCriteria;
import com.inttra.mercury.oceanschedules.util.ScheduleSearchRequiredCriteria;
import com.inttra.mercury.oceanschedules.util.TimeAttribute;
import com.inttra.mercury.oceanschedules.util.function.FunctionUtils;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoField;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;

/**
 * Consumes an elastic search ServiceDiscoveryConfig for schedule data and
 * applies the necessary mapping configuration from Inttra schedule request
 * parameters to elastic search api specific requirements
 *
 */
@Slf4j
public class ElasticSearchScheduleRequestConfigurator implements ApiRequestConfiguratorFunction {

    public static final String CARRIER_IDS_QUERY_PARAM = "carrierIds";
    public static final String MAX_RESULTS_SIZE_QUERY_PARAM = "maxResults";
    private static final int QUERY_FROM = 0;
    private static final long SINGLE_DAY_OFFSET = 1L;

    @Override
    public Set<ServiceDiscoveryConfig> apply(ServiceDiscoveryConfig serviceDiscoveryConfig,
            Map<String, Object> requestQueryParameters) {
        serviceDiscoveryConfig.
                setPayload(buildInternalScheduleSearchPayload(requestQueryParameters));
        Map<String, Object> map = requestQueryParameters.keySet().stream().collect(Collectors.toMap(
                (String key) -> key, (String key) -> requestQueryParameters.get(key)));
        serviceDiscoveryConfig.setHandledRequestParameters(map);
        return Sets.newHashSet(serviceDiscoveryConfig);
    }

    private Object buildInternalScheduleSearchPayload(Map<String, Object> queryParams) {
        InternalScheduleSearch internalScheduleSearchRTO = buildInternalScheduleSearchQuery(
                queryParams);
        return internalScheduleSearchRTO;
    }

    public InternalScheduleSearch buildInternalScheduleSearchQuery(Map<String, Object> queryParams) {
        InternalScheduleSearch internalScheduleSearch = new InternalScheduleSearch();
        internalScheduleSearch.setFrom(QUERY_FROM);
        if (FunctionUtils.mapContainsKey(queryParams, MAX_RESULTS_SIZE_QUERY_PARAM)) {
            internalScheduleSearch.setSize(Integer.parseInt(queryParams.get(
                    MAX_RESULTS_SIZE_QUERY_PARAM).toString()));
        }
        internalScheduleSearch.setQuery(buildScheduleSearchQuery(queryParams));
        return internalScheduleSearch;
    }

    private ScheduleQuery buildScheduleSearchQuery(Map<String, Object> queryParams) {
        ScheduleQuery scheduleQueryRTO = new ScheduleQuery();
        scheduleQueryRTO.setBool(buildScheduleBool(queryParams));
        return scheduleQueryRTO;
    }

    private Bool buildScheduleBool(Map<String, Object> queryParams) {
        Bool boolRTO = new Bool();
        boolRTO.setMust(buildMustRTO(queryParams));
        boolRTO.setFilter(buildFilterRTO(queryParams));
        return boolRTO;
    }

    private List<ScheduleFilter> buildFilterRTO(Map<String, Object> queryParams) {
        List<ScheduleFilter> filterList = new ArrayList<>();
        filterList.addAll(buildFilterRanges(queryParams));
        filterList.addAll(buildFilterTerms(queryParams));
        return filterList;
    }

    private Must buildMustRTO(Map<String, Object> queryParams) {
        Must mustRTO = new Must();
        mustRTO.setTerms(buildMustTermsRTO(queryParams));
        return mustRTO;
    }

    private MustTerms buildMustTermsRTO(Map<String, Object> queryParams) {
        MustTerms mustTermsRTO = new MustTerms();
        mustTermsRTO.setCarrierIds((Set<String>) queryParams.get(CARRIER_IDS_QUERY_PARAM));
        return mustTermsRTO;
    }

    private List<ScheduleFilter> buildFilterRanges(Map<String, Object> queryParams) {
        List<ScheduleFilter> filterRanges = new ArrayList<>();
        if (FunctionUtils.mapContainsKey(queryParams,
                ScheduleSearchRequiredCriteria.SEARCH_DATE_TYPE.getAttribute()) &&
                FunctionUtils.mapContainsKey(queryParams,
                        ScheduleSearchRequiredCriteria.SEARCH_DATE.getAttribute()) &&
                FunctionUtils.mapContainsKey(queryParams, ScheduleSearchRequiredCriteria.WEEKS_OUT.
                        getAttribute())) {
            RangeFilterType rangeFilter = new RangeFilterType();
            String searchDateType = queryParams.get(ScheduleSearchRequiredCriteria.SEARCH_DATE_TYPE.
                    getAttribute()).toString();
            ZonedDateTime searchDateTime = parseStringToZonedDateTime(queryParams.get(
                    ScheduleSearchRequiredCriteria.SEARCH_DATE.getAttribute()).toString());
            int numWeeks = Integer.parseInt(queryParams.get(
                    ScheduleSearchRequiredCriteria.WEEKS_OUT.getAttribute()).toString());
            if (SearchDateType.ByDepartureDate.name().equalsIgnoreCase(searchDateType)) {
                rangeFilter.setRange(buildLoadDepartureDateRange(searchDateTime, numWeeks));
            } else if (SearchDateType.ByArrivalDate.name().equalsIgnoreCase(searchDateType)) {
                rangeFilter.setRange(buildDestinationArrivalDateRange(searchDateTime, numWeeks));
            }
            filterRanges.add(rangeFilter);
        }
        return filterRanges;
    }

    private LoadDepartureDateRange buildLoadDepartureDateRange(ZonedDateTime searchDate,
            int weeksOut) {
        LoadDepartureDateRange loadDepartureDateRange = new LoadDepartureDateRange();
        DateRange dateRange = buildWeeksOutDateRange(searchDate, weeksOut);
        loadDepartureDateRange.setDateRange(dateRange);
        return loadDepartureDateRange;
    }

    private DestinationArrivalDateRange buildDestinationArrivalDateRange(ZonedDateTime searchDate,
            int weeksOut) {
        DestinationArrivalDateRange destinationArrivalDateRange = new DestinationArrivalDateRange();
        DateRange dateRange = buildWeeksOutDateRange(searchDate, weeksOut);
        destinationArrivalDateRange.setDateRange(dateRange);
        return destinationArrivalDateRange;
    }

    private DateRange buildWeeksOutDateRange(ZonedDateTime searchDateTime, int numWeeksOut) {
        DateRange dateRange = new DateRange();
        dateRange.setGte(searchDateTime.format(DateTimeFormatter.ofPattern(
                TimeAttribute.SCHEDULE_DATE_PATTERN.getAttribute())));
        dateRange.setLt(searchDateTime.plusWeeks(numWeeksOut).plusDays(SINGLE_DAY_OFFSET).format(
                DateTimeFormatter.ofPattern(TimeAttribute.SCHEDULE_DATE_PATTERN.getAttribute())));
        dateRange.setFormat(TimeAttribute.SCHEDULE_DATE_PATTERN.getAttribute());
        return dateRange;
    }

    private ZonedDateTime parseStringToZonedDateTime(String dateString) {
        try {
            return ZonedDateTime.parse(dateString, new DateTimeFormatterBuilder().appendPattern(
                    TimeAttribute.SCHEDULE_QUERY_DATE_RANGE_PATTERN.getAttribute())
                    .parseDefaulting(ChronoField.NANO_OF_DAY, 0)
                    .toFormatter()
                    .withZone(ZoneId.of(TimeAttribute.ZONE_ID_UTC.getAttribute())));
        } catch (DateTimeParseException dtpe) {
            log.error("DateTimeParseException occurred -> ", dtpe);
            throw new MercuryOSServiceException(
                    MercuryOSServiceException.MER_OSSVC_EX.DATE_CONVERSION_EXCEPTION);
        }
    }

    private List<ScheduleFilter> buildFilterTerms(Map<String, Object> queryParams) {
        List<ScheduleFilter> filterTerms = new ArrayList<>();
        addOriginPortTermFilter(queryParams, filterTerms);
        addDestinationPortTermFilter(queryParams, filterTerms);
        addServicesTermFilter(queryParams, filterTerms);
        return filterTerms;
    }

    private void addServicesTermFilter(Map<String, Object> queryParams,
            List<ScheduleFilter> filterTerms) {
        if (FunctionUtils.mapContainsKey(queryParams, ScheduleSearchOptionalCriteria.SERVICES.
                getAttribute())) {
            TermsFilterType servicesTermFilter = new TermsFilterType();
            ServicesTerm servicesTerm = new ServicesTerm();
            servicesTerm.setServices(Arrays.asList(queryParams.get(
                    ScheduleSearchOptionalCriteria.SERVICES.getAttribute()).toString().split(
                    Pattern.quote(","))));
            servicesTermFilter.setTerms(servicesTerm);
            filterTerms.add(servicesTermFilter);
        }
    }

    private void addDestinationPortTermFilter(Map<String, Object> queryParams,
            List<ScheduleFilter> filterTerms) {
        if (FunctionUtils.mapContainsKey(queryParams,
                ScheduleSearchRequiredCriteria.DESTINATION_PORT.getAttribute())) {
            String[] destinationPorts = queryParams.get(
                    ScheduleSearchRequiredCriteria.DESTINATION_PORT.getAttribute()).toString().
                    toUpperCase().split(Pattern.quote(","));
            TermsFilterType destPortUnlocCodeTermFilter = new TermsFilterType();
            DestPortUnlocCodeTerm destPortUnlocCodeTerm = new DestPortUnlocCodeTerm();
            destPortUnlocCodeTerm.setDestinationPortUnlocCodes(destinationPorts);
            destPortUnlocCodeTermFilter.setTerms(destPortUnlocCodeTerm);
            filterTerms.add(destPortUnlocCodeTermFilter);
        }
    }

    private void addOriginPortTermFilter(Map<String, Object> queryParams,
            List<ScheduleFilter> filterTerms) {
        if (FunctionUtils.mapContainsKey(queryParams, ScheduleSearchRequiredCriteria.ORIGIN_PORT.
                getAttribute())) {
            String[] originPorts = queryParams.get(ScheduleSearchRequiredCriteria.ORIGIN_PORT.
                    getAttribute()).toString().toUpperCase().split(Pattern.quote(","));
            TermsFilterType loadPortUnlocCodeTermFilter = new TermsFilterType();
            LoadPortUnlocCodeTerm loadPortUnlocCodeTerm = new LoadPortUnlocCodeTerm();
            loadPortUnlocCodeTerm.setLoadPortUnlocCodes(originPorts);
            loadPortUnlocCodeTermFilter.setTerms(loadPortUnlocCodeTerm);
            filterTerms.add(loadPortUnlocCodeTermFilter);
        }
    }
}
