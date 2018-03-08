package com.inttra.mercury.oceanschedules.process.inbound.Predicates;

import com.inttra.mercury.oceanschedules.process.inbound.models.PortPairSchedule;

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
        LocalDateTime loadPortDepartureDate = portPairSchedule.getLoadPortDepartureDate().truncatedTo(ChronoUnit.DAYS);
        LocalDateTime destinationPortArrivalDate = portPairSchedule.getDestinationPortArrivalDate().truncatedTo(ChronoUnit.DAYS);
        long dayDifference = ChronoUnit.DAYS.between(loadPortDepartureDate, destinationPortArrivalDate);
        int difference = Long.valueOf(dayDifference).intValue();
        if (difference <= 90) {
            return true;
        }
        return false;
    }

    private static boolean compareDate(PortPairSchedule portPairSchedule) {
        LocalDateTime loadPortDepartureDate = portPairSchedule.getLoadPortDepartureDate().truncatedTo(ChronoUnit.HOURS);
        LocalDateTime destinationPortArrivalDate = portPairSchedule.getDestinationPortArrivalDate().truncatedTo(ChronoUnit.HOURS);
        long hourDifference = ChronoUnit.HOURS.between(loadPortDepartureDate, destinationPortArrivalDate);
        int difference = Long.valueOf(hourDifference).intValue();
        if (difference > 6) {
            return true;
        }
        return false;
    }
}
