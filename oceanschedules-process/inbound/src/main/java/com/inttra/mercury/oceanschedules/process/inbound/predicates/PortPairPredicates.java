package com.inttra.mercury.oceanschedules.process.inbound.predicates;

import com.inttra.mercury.oceanschedules.process.common.eventhandler.logging.InformationLogger;
import com.inttra.mercury.oceanschedules.process.common.model.PortPairSchedule;
import com.inttra.mercury.oceanschedules.process.inbound.util.PortPairPredicateProperties;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

public class PortPairPredicates {

    private static final String ORIGIN_DESTINATION_PORT_EQUAL = "Origin Destination Port equal";
    private static final String DATE_RANGE_GREATER_THAN_90_DAYS = "Date Range greater than 90 days";
    private static final String DATE_RANGE_LESS_THAN_6_HOURS = "Transit time Is less than 6 hours";
    private static final String ARRIVAL_DATE_BEFORE_DEPARTURE_DATE = "Arrival Date before Departure Date";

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
                informationLogger.addErrorLog(String.format("%s: %s", p.getConveyanceReferenceNumber(), DATE_RANGE_GREATER_THAN_90_DAYS));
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
                informationLogger.addErrorLog(String.format("%s: %s", p.getConveyanceReferenceNumber(), DATE_RANGE_LESS_THAN_6_HOURS));
                return false;
            }
        };
    }

    private static boolean testDate(PortPairSchedule portPairSchedule) {
        LocalDateTime loadPortDepartureDate = portPairSchedule.getLoadPortDepartureDate().truncatedTo(ChronoUnit.HOURS);
        LocalDateTime destinationPortArrivalDate = portPairSchedule.getDestinationPortArrivalDate().truncatedTo(ChronoUnit.HOURS);
        long dayDifference = ChronoUnit.HOURS.between(loadPortDepartureDate, destinationPortArrivalDate);
        double difference = (Long.valueOf(dayDifference).intValue() / 24.0);
        if (difference <= Integer.parseInt(PortPairPredicateProperties.DATE_UPPER_LIMIT.getAttribute())) {
            return true;
        }
        return false;
    }

    private static boolean compareDate(PortPairSchedule portPairSchedule) {
        LocalDateTime loadPortDepartureDate = portPairSchedule.getLoadPortDepartureDate().truncatedTo(ChronoUnit.HOURS);
        LocalDateTime destinationPortArrivalDate = portPairSchedule.getDestinationPortArrivalDate().truncatedTo(ChronoUnit.HOURS);
        long hourDifference = ChronoUnit.HOURS.between(loadPortDepartureDate, destinationPortArrivalDate);
        int difference = Long.valueOf(hourDifference).intValue();
        if (difference > Integer.parseInt(PortPairPredicateProperties.HOUR_LOWER_LIMIT.getAttribute())) {
            return true;
        }
        return false;
    }

    private static boolean isArrivalAfterDeparture(PortPairSchedule portPairSchedule) {
        LocalDateTime loadPortDepartureDate = portPairSchedule.getLoadPortDepartureDate().truncatedTo(ChronoUnit.HOURS);
        LocalDateTime destinationPortArrivalDate = portPairSchedule.getDestinationPortArrivalDate().truncatedTo(ChronoUnit.HOURS);
        return destinationPortArrivalDate.isAfter(loadPortDepartureDate);
    }
}
