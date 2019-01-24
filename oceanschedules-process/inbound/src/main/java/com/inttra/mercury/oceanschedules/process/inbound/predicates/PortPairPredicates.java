package com.inttra.mercury.oceanschedules.process.inbound.predicates;

import com.inttra.mercury.oceanschedules.process.common.eventhandler.logging.InformationLogger;
import com.inttra.mercury.oceanschedules.process.common.model.PortPairSchedule;
import com.inttra.mercury.oceanschedules.process.inbound.models.CanonicalSchedule;
import com.inttra.mercury.oceanschedules.process.inbound.models.InboundReport;
import com.inttra.mercury.oceanschedules.process.inbound.util.PortPairPredicateProperties;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiPredicate;
import java.util.function.Predicate;

@Slf4j
public class PortPairPredicates {

    private static final String ORIGIN_PORT_MISSING = "Origin Port missing due to prior error";
    private static final String DESTINATION_PORT_MISSING = "Destination Port missing due to prior error";
    private static final String ORIGIN_DESTINATION_PORT_EQUAL = "Origin Destination Port equal";
    private static final String DATE_RANGE_GREATER_THAN_UPPER_LIMIT = String.format("Date Range greater than %s days", PortPairPredicateProperties.DATE_UPPER_LIMIT.getAttribute()) ;
    private static final String DATE_RANGE_LESS_THAN_LOWER_LIMIT = String.format("Transit time must be greater than %s hours", PortPairPredicateProperties.HOUR_LOWER_LIMIT.getAttribute());
    private static final Integer TRANSIT_TIME_UPPER_LIMIT_IN_MINUTES = Integer.parseInt(PortPairPredicateProperties.DATE_UPPER_LIMIT.getAttribute()) * 24 * 60;
    private static final Integer TRANSIT_TIME_LOWER_LIMIT_IN_MINUTES = Integer.parseInt(PortPairPredicateProperties.HOUR_LOWER_LIMIT.getAttribute()) * 60;

    public static BiPredicate<CanonicalSchedule, PortPairSchedule> buildPortPairScheduleValidator(String processDate, InformationLogger informationLogger) {
        List<BiPredicate<CanonicalSchedule, PortPairSchedule>> predicateList = new ArrayList<>();
        predicateList.add(hasOriginAndDestinationPort(processDate, informationLogger));
        predicateList.add(isOriginDestinationPortEqual(processDate, informationLogger));
        predicateList.add(isTransitTimeBeyondUpperLimit(processDate, informationLogger));
        predicateList.add(isTransitTimeBelowLowerLimit(processDate, informationLogger));
        return predicateList.stream().reduce(BiPredicate::and).orElse((canonicalSchedule, portPairSchedule) -> false);
    }

    private static BiPredicate<CanonicalSchedule, PortPairSchedule> hasOriginAndDestinationPort(String processDate, InformationLogger informationLogger) {
        return (canonicalSchedule, portPairSchedule) -> {
            if (portPairSchedule.getLoadPortLocationId() == null) {
                InboundReport.writeReport(processDate, canonicalSchedule, informationLogger, ORIGIN_PORT_MISSING);
                return false;
            } else if (portPairSchedule.getDestinationPortLocationId() == null) {
                InboundReport.writeReport(processDate, canonicalSchedule, informationLogger, DESTINATION_PORT_MISSING);
                return false;
            } else {
                return true;
            }
        };
    }

    private static BiPredicate<CanonicalSchedule, PortPairSchedule> isOriginDestinationPortEqual(String processDate, InformationLogger informationLogger) {
        return (canonicalSchedule, portPairSchedule) -> {
            if (portPairSchedule.getLoadPortLocationId().intValue() != portPairSchedule.getDestinationPortLocationId().intValue()) {
                return true;
            } else {
                InboundReport.writeReport(processDate, canonicalSchedule, informationLogger, ORIGIN_DESTINATION_PORT_EQUAL);
                return false;
            }
        };
    }

    private static BiPredicate<CanonicalSchedule, PortPairSchedule> isTransitTimeBeyondUpperLimit(String processDate, InformationLogger informationLogger) {
        return (canonicalSchedule, portPairSchedule) -> {
            if (upperLimitTest(portPairSchedule)) {
                return true;
            } else {
                InboundReport.writeReport(processDate, canonicalSchedule, informationLogger, DATE_RANGE_GREATER_THAN_UPPER_LIMIT);
                return false;
            }
        };
    }

    private static BiPredicate<CanonicalSchedule, PortPairSchedule> isTransitTimeBelowLowerLimit(String processDate, InformationLogger informationLogger) {
        return (canonicalSchedule, portPairSchedule) -> {
            if (lowerLimitTest(portPairSchedule)) {
                return true;
            } else {
                InboundReport.writeReport(processDate, canonicalSchedule, informationLogger, DATE_RANGE_LESS_THAN_LOWER_LIMIT);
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
