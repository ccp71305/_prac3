package com.inttra.mercury.oceanschedules.process.inbound.predicates;

import com.inttra.mercury.oceanschedules.process.common.model.PortPairSchedule;
import com.inttra.mercury.oceanschedules.process.inbound.util.PortPairPredicateProperties;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

public class PortPairPredicates {

    public static Predicate<PortPairSchedule> buildPortPairScheduleValidator() {
        List<Predicate<PortPairSchedule>> predicateList = new ArrayList<>();
        predicateList.add(isOriginDestinationPortEqual());
        predicateList.add(isOriginDestinationDateValid());
        predicateList.add(isOriginDepartureDateBeforeDestinationArrivalDate());
        return predicateList.stream().reduce(Predicate::and).orElse(p -> false);
    }

    private static Predicate<PortPairSchedule> isOriginDestinationPortEqual() {
        return p -> p.getLoadPortLocationId().intValue() != p.getDestinationPortLocationId().intValue();
    }

    private static Predicate<PortPairSchedule> isOriginDestinationDateValid() {
        return p -> testDate(p);
    }

    private static Predicate<PortPairSchedule> isOriginDepartureDateBeforeDestinationArrivalDate() {
        return p -> compareDate(p);
    }

    private static boolean testDate(PortPairSchedule portPairSchedule) {
        if (portPairSchedule != null) {
            LocalDateTime loadPortDepartureDate = portPairSchedule.getLoadPortDepartureDate().truncatedTo(ChronoUnit.DAYS);
            LocalDateTime destinationPortArrivalDate = portPairSchedule.getDestinationPortArrivalDate().truncatedTo(ChronoUnit.DAYS);
            long dayDifference = ChronoUnit.DAYS.between(loadPortDepartureDate, destinationPortArrivalDate);
            int difference = Long.valueOf(dayDifference).intValue();
            if (difference <= Integer.parseInt(PortPairPredicateProperties.DATE_UPPER_LIMIT.getAttribute())) {
                return true;
            }
            return false;
        }
        return true;
    }

    private static boolean compareDate(PortPairSchedule portPairSchedule) {
        if (portPairSchedule != null) {
            LocalDateTime loadPortDepartureDate = portPairSchedule.getLoadPortDepartureDate().truncatedTo(ChronoUnit.HOURS);
            LocalDateTime destinationPortArrivalDate = portPairSchedule.getDestinationPortArrivalDate().truncatedTo(ChronoUnit.HOURS);
            long hourDifference = ChronoUnit.HOURS.between(loadPortDepartureDate, destinationPortArrivalDate);
            int difference = Long.valueOf(hourDifference).intValue();
            if (difference > Integer.parseInt(PortPairPredicateProperties.HOUR_LOWER_LIMIT.getAttribute())) {
                return true;
            }
            return false;
        }
        return true;
    }
}
