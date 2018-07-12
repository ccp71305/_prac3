package com.inttra.mercury.oceanschedules.process.inbound.predicates;

import com.inttra.mercury.oceanschedules.process.common.eventhandler.logging.InformationLogger;
import com.inttra.mercury.oceanschedules.process.common.model.PortPairSchedule;
import com.inttra.mercury.oceanschedules.process.inbound.util.PortPairPredicateProperties;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

@Slf4j
public class PortPairPredicates {

    private static final String ORIGIN_DESTINATION_PORT_EQUAL = "Origin Destination Port equal";
    private static final String DATE_RANGE_GREATER_THAN_UPPER_LIMIT = String.format("Date Range greater than %s days", PortPairPredicateProperties.DATE_UPPER_LIMIT.getAttribute()) ;
    private static final String DATE_RANGE_LESS_THAN_LOWER_LIMIT = String.format("Transit time Is less than %s hours", PortPairPredicateProperties.HOUR_LOWER_LIMIT.getAttribute());
    private static final String ARRIVAL_DATE_BEFORE_DEPARTURE_DATE = "Arrival Date before Departure Date";
    private static final double MINUTES_IN_DAY = 24.0 * 60.0;
    private static final Integer TRANSIT_TIME_UPPER_LIMIT = Integer.parseInt(PortPairPredicateProperties.DATE_UPPER_LIMIT.getAttribute());
    private static final Integer TRANSIT_TIME_LOWER_LIMIT = Integer.parseInt(PortPairPredicateProperties.HOUR_LOWER_LIMIT.getAttribute());

    public static Predicate<PortPairSchedule> buildPortPairScheduleValidator(InformationLogger informationLogger) {
        List<Predicate<PortPairSchedule>> predicateList = new ArrayList<>();
        predicateList.add(isOriginDestinationPortEqual(informationLogger));
        predicateList.add(isOriginDestinationDateValid(informationLogger));
        predicateList.add(isOriginDepartureDateBeforeDestinationArrivalDate(informationLogger));
        predicateList.add(isTransitTimeValid(informationLogger));
        return predicateList.stream().reduce(Predicate::and).orElse(p -> false);
    }

    private static Predicate<PortPairSchedule> isOriginDestinationPortEqual(InformationLogger informationLogger) {
        return p -> {
            if (p.getLoadPortLocationId().intValue() != p.getDestinationPortLocationId().intValue()) {
                return true;
            } else {
                informationLogger.addErrorLog(String.format("%s: %s", p.getConveyanceReferenceNumber(), ORIGIN_DESTINATION_PORT_EQUAL));
                return false;
            }
        };
    }

    private static Predicate<PortPairSchedule> isOriginDestinationDateValid(InformationLogger informationLogger) {
        return p -> {
            if (testDate(p)) {
                return true;
            } else {
                informationLogger.addErrorLog(String.format("%s: %s", p.getConveyanceReferenceNumber(), DATE_RANGE_GREATER_THAN_UPPER_LIMIT));
                return false;
            }
        };
    }

    private static Predicate<PortPairSchedule> isOriginDepartureDateBeforeDestinationArrivalDate(InformationLogger informationLogger) {
        return p -> {
            if (isArrivalAfterDeparture(p)) {
                return true;
            } else {
                informationLogger.addErrorLog(String.format("%s: %s", p.getConveyanceReferenceNumber(), ARRIVAL_DATE_BEFORE_DEPARTURE_DATE));
                return false;
            }
        };
    }

    private static Predicate<PortPairSchedule> isTransitTimeValid(InformationLogger informationLogger) {
        return p -> {
            if (compareDate(p)) {
                return true;
            } else {
                informationLogger.addErrorLog(String.format("%s: %s", p.getConveyanceReferenceNumber(), DATE_RANGE_LESS_THAN_LOWER_LIMIT));
                return false;
            }
        };
    }

    private static boolean testDate(PortPairSchedule portPairSchedule) {
        long diffInMinutes = ChronoUnit.MINUTES.between(
                portPairSchedule.getLoadPortDepartureDate(),
                portPairSchedule.getDestinationPortArrivalDate()
        );
        double difference = (diffInMinutes / MINUTES_IN_DAY );
        return difference <= TRANSIT_TIME_UPPER_LIMIT;
    }

    private static boolean compareDate(PortPairSchedule portPairSchedule) {
        long diffInMinutes = ChronoUnit.MINUTES.between(
                portPairSchedule.getLoadPortDepartureDate(),
                portPairSchedule.getDestinationPortArrivalDate()
        );
        double difference = (diffInMinutes / 60.0);
        return difference > TRANSIT_TIME_LOWER_LIMIT;
    }

    private static boolean isArrivalAfterDeparture(PortPairSchedule portPairSchedule) {
        return portPairSchedule.getDestinationPortArrivalDate().isAfter(
                portPairSchedule.getLoadPortDepartureDate()
        );
    }
}
