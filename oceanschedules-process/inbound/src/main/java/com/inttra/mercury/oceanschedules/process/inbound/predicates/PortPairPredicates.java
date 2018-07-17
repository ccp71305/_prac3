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
    private static final Integer TRANSIT_TIME_UPPER_LIMIT_IN_MINUTES = Integer.parseInt(PortPairPredicateProperties.DATE_UPPER_LIMIT.getAttribute()) * 24 * 60;
    private static final Integer TRANSIT_TIME_LOWER_LIMIT_IN_MINUTES = Integer.parseInt(PortPairPredicateProperties.HOUR_LOWER_LIMIT.getAttribute()) * 60;

    public static Predicate<PortPairSchedule> buildPortPairScheduleValidator(InformationLogger informationLogger) {
        List<Predicate<PortPairSchedule>> predicateList = new ArrayList<>();
        predicateList.add(isOriginDestinationPortEqual(informationLogger));
        predicateList.add(isTransitTimeBeyondUpperLimit(informationLogger));
        predicateList.add(isTransitTimeBelowLowerLimit(informationLogger));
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

    private static Predicate<PortPairSchedule> isTransitTimeBeyondUpperLimit(InformationLogger informationLogger) {
        return p -> {
            if (upperLimitTest(p)) {
                return true;
            } else {
                informationLogger.addErrorLog(String.format("%s: %s", p.getConveyanceReferenceNumber(), DATE_RANGE_GREATER_THAN_UPPER_LIMIT));
                return false;
            }
        };
    }

    private static Predicate<PortPairSchedule> isTransitTimeBelowLowerLimit(InformationLogger informationLogger) {
        return p -> {
            if (lowerLimitTest(p)) {
                return true;
            } else {
                informationLogger.addErrorLog(String.format("%s: %s", p.getConveyanceReferenceNumber(), DATE_RANGE_LESS_THAN_LOWER_LIMIT));
                return false;
            }
        };
    }

    private static boolean upperLimitTest(PortPairSchedule portPairSchedule) {
        long diffInMinutes = ChronoUnit.MINUTES.between(
                portPairSchedule.getLoadPortDepartureDate(),
                portPairSchedule.getDestinationPortArrivalDate()
        );
        return diffInMinutes <= TRANSIT_TIME_UPPER_LIMIT_IN_MINUTES;
    }

    private static boolean lowerLimitTest(PortPairSchedule portPairSchedule) {
        long diffInMinutes = ChronoUnit.MINUTES.between(
                portPairSchedule.getLoadPortDepartureDate(),
                portPairSchedule.getDestinationPortArrivalDate()
        );
        return diffInMinutes > TRANSIT_TIME_LOWER_LIMIT_IN_MINUTES;
    }

}
