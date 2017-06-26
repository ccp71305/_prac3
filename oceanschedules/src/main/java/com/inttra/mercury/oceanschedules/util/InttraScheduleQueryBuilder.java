package com.inttra.mercury.oceanschedules.util;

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
import lombok.extern.slf4j.Slf4j;

/**
 * This class includes methods to build the schedule search query to
 * elastic-search
 *
 */
@Slf4j
public class InttraScheduleQueryBuilder {

    private static final int QUERY_FROM = 0;
    private static final int QUERY_RESULT_SIZE = 100;
    private static final long SINGLE_DAY_OFFSET = 1L;

    public static InternalScheduleSearch buildInternalScheduleSearchQuery(Set<String> carrierIds, Map<String, String> queryParams) {
        InternalScheduleSearch internalScheduleSearch = new InternalScheduleSearch();
        internalScheduleSearch.setFrom(QUERY_FROM);
        internalScheduleSearch.setSize(QUERY_RESULT_SIZE);
        internalScheduleSearch.setQuery(buildScheduleSearchQuery(carrierIds, queryParams));
        return internalScheduleSearch;
    }

    private static ScheduleQuery buildScheduleSearchQuery(Set<String> carrierIds, Map<String, String> queryParams) {
        ScheduleQuery scheduleQueryRTO = new ScheduleQuery();
        scheduleQueryRTO.setBool(buildScheduleBool(carrierIds, queryParams));
        return scheduleQueryRTO;
    }

    private static Bool buildScheduleBool(Set<String> carrierIds, Map<String, String> queryParams) {
        Bool boolRTO = new Bool();
        boolRTO.setMust(buildMustRTO(carrierIds));
        boolRTO.setFilter(buildFilterRTO(queryParams));
        return boolRTO;
    }

    private static List<ScheduleFilter> buildFilterRTO(Map<String, String> queryParams) {
        List<ScheduleFilter> filterList = new ArrayList<>();
        filterList.addAll(buildFilterRanges(queryParams));
        filterList.addAll(buildFilterTerms(queryParams));
        return filterList;
    }

    private static Must buildMustRTO(Set<String> carrierIds) {
        Must mustRTO = new Must();
        mustRTO.setTerms(buildMustTermsRTO(carrierIds));
        return mustRTO;
    }

    private static MustTerms buildMustTermsRTO(Set<String> carrierIds) {
        MustTerms mustTermsRTO = new MustTerms();
        mustTermsRTO.setCarrierIds(carrierIds);
        return mustTermsRTO;
    }

    private static List<ScheduleFilter> buildFilterRanges(Map<String, String> queryParams) {
        List<ScheduleFilter> filterRanges = new ArrayList<>();
        if (FunctionUtils.mapContainsKey(queryParams, ScheduleSearchRequiredCriteria.SEARCH_DATE_TYPE.getAttribute())
                && FunctionUtils.mapContainsKey(queryParams, ScheduleSearchRequiredCriteria.SEARCH_DATE.getAttribute())
                && FunctionUtils.mapContainsKey(queryParams, ScheduleSearchRequiredCriteria.WEEKS_OUT.getAttribute())) {
            RangeFilterType rangeFilter = new RangeFilterType();
            String searchDateType = queryParams.get(ScheduleSearchRequiredCriteria.SEARCH_DATE_TYPE.getAttribute());
            ZonedDateTime searchDateTime = parseStringToZonedDateTime(queryParams.get(ScheduleSearchRequiredCriteria.SEARCH_DATE.getAttribute()));
            int numWeeks = Integer.parseInt(queryParams.get(ScheduleSearchRequiredCriteria.WEEKS_OUT.getAttribute()));
            if (SearchDateType.ByDepartureDate.name().equalsIgnoreCase(searchDateType)) {
                rangeFilter.setRange(buildLoadDepartureDateRange(searchDateTime, numWeeks));
            } else if (SearchDateType.ByArrivalDate.name().equalsIgnoreCase(searchDateType)) {
                rangeFilter.setRange(buildDestinationArrivalDateRange(searchDateTime, numWeeks));
            }
            filterRanges.add(rangeFilter);
        }
        return filterRanges;
    }

    private static LoadDepartureDateRange buildLoadDepartureDateRange(ZonedDateTime searchDate, int weeksOut) {
        LoadDepartureDateRange loadDepartureDateRange = new LoadDepartureDateRange();
        DateRange dateRange = buildWeeksOutDateRange(searchDate, weeksOut);
        loadDepartureDateRange.setDateRange(dateRange);
        return loadDepartureDateRange;
    }

    private static DestinationArrivalDateRange buildDestinationArrivalDateRange(ZonedDateTime searchDate, int weeksOut) {
        DestinationArrivalDateRange destinationArrivalDateRange = new DestinationArrivalDateRange();
        DateRange dateRange = buildWeeksPriorDateRange(searchDate, weeksOut);
        destinationArrivalDateRange.setDateRange(dateRange);
        return destinationArrivalDateRange;
    }

    private static DateRange buildWeeksOutDateRange(ZonedDateTime searchDateTime, int numWeeksOut) {
        DateRange dateRange = new DateRange();
        dateRange.setGte(searchDateTime.format(DateTimeFormatter.ofPattern(TimeAttribute.ELASTIC_DATE_PATTERN.getAttribute())));
        dateRange.setLt(searchDateTime.plusWeeks(numWeeksOut).plusDays(SINGLE_DAY_OFFSET).format(DateTimeFormatter.ofPattern(TimeAttribute.ELASTIC_DATE_PATTERN.getAttribute())));
        dateRange.setFormat(TimeAttribute.ELASTIC_DATE_PATTERN.getAttribute());
        return dateRange;
    }

    private static DateRange buildWeeksPriorDateRange(ZonedDateTime searchDateTime, int numWeeksPrior) {
        DateRange dateRange = new DateRange();
        dateRange.setGte(searchDateTime.minusWeeks(numWeeksPrior).format(DateTimeFormatter.ofPattern(TimeAttribute.ELASTIC_DATE_PATTERN.getAttribute())));
        dateRange.setLt(searchDateTime.plusDays(SINGLE_DAY_OFFSET).format(DateTimeFormatter.ofPattern(TimeAttribute.ELASTIC_DATE_PATTERN.getAttribute())));
        dateRange.setFormat(TimeAttribute.ELASTIC_DATE_PATTERN.getAttribute());
        return dateRange;
    }

    private static ZonedDateTime parseStringToZonedDateTime(String dateString) {
        try {
            return ZonedDateTime.parse(dateString, new DateTimeFormatterBuilder().appendPattern(TimeAttribute.SCHEDULE_QUERY_DATE_RANGE_PATTERN.getAttribute())
                    .parseDefaulting(ChronoField.NANO_OF_DAY, 0)
                    .toFormatter()
                    .withZone(ZoneId.of(TimeAttribute.ZONE_ID_UTC.getAttribute())));
        } catch (DateTimeParseException dtpe) {
            log.error("DateTimeParseException occurred -> ", dtpe);
            throw new MercuryOSServiceException(MercuryOSServiceException.MER_OSSVC_EX.DATE_CONVERSION_EXCEPTION);
        }
    }

    private static List<ScheduleFilter> buildFilterTerms(Map<String, String> queryParams) {
        List<ScheduleFilter> filterTerms = new ArrayList<>();
        addOriginPortTermFilter(queryParams, filterTerms);
        addDestinationPortTermFilter(queryParams, filterTerms);
        addServicesTermFilter(queryParams, filterTerms);
        return filterTerms;
    }

    private static void addServicesTermFilter(Map<String, String> queryParams, List<ScheduleFilter> filterTerms) {
        if (FunctionUtils.mapContainsKey(queryParams, ScheduleSearchOptionalCriteria.SERVICES.getAttribute())) {
            TermsFilterType servicesTermFilter = new TermsFilterType();
            ServicesTerm servicesTerm = new ServicesTerm();
            servicesTerm.setServices(Arrays.asList(queryParams.get(ScheduleSearchOptionalCriteria.SERVICES.getAttribute()).split(Pattern.quote(","))));
            servicesTermFilter.setTerms(servicesTerm);
            filterTerms.add(servicesTermFilter);
        }
    }

    private static void addDestinationPortTermFilter(Map<String, String> queryParams, List<ScheduleFilter> filterTerms) {
        if (FunctionUtils.mapContainsKey(queryParams, ScheduleSearchRequiredCriteria.DESTINATION_PORT.getAttribute())) {
            String[] destinationPorts = queryParams.get(ScheduleSearchRequiredCriteria.DESTINATION_PORT.getAttribute()).toUpperCase().split(Pattern.quote(","));
            TermsFilterType destPortUnlocCodeTermFilter = new TermsFilterType();
            DestPortUnlocCodeTerm destPortUnlocCodeTerm = new DestPortUnlocCodeTerm();
            destPortUnlocCodeTerm.setDestinationPortUnlocCodes(destinationPorts);
            destPortUnlocCodeTermFilter.setTerms(destPortUnlocCodeTerm);
            filterTerms.add(destPortUnlocCodeTermFilter);
        }
    }

    private static void addOriginPortTermFilter(Map<String, String> queryParams, List<ScheduleFilter> filterTerms) {
        if (FunctionUtils.mapContainsKey(queryParams, ScheduleSearchRequiredCriteria.ORIGIN_PORT.getAttribute())) {
            String[] originPorts = queryParams.get(ScheduleSearchRequiredCriteria.ORIGIN_PORT.getAttribute()).toUpperCase().split(Pattern.quote(","));
            TermsFilterType loadPortUnlocCodeTermFilter = new TermsFilterType();
            LoadPortUnlocCodeTerm loadPortUnlocCodeTerm = new LoadPortUnlocCodeTerm();
            loadPortUnlocCodeTerm.setLoadPortUnlocCodes(originPorts);
            loadPortUnlocCodeTermFilter.setTerms(loadPortUnlocCodeTerm);
            filterTerms.add(loadPortUnlocCodeTermFilter);
        }
    }
}
