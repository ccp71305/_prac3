package com.inttra.mercury.oceanschedules.process.inbound.Predicates;

import com.inttra.mercury.oceanschedules.process.inbound.models.CanonicalSchedule;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

public class CanonicalPredicates {

    public static Predicate<CanonicalSchedule> buildCanonicalPredicates() {
        List<Predicate<CanonicalSchedule>> predicateList = new ArrayList<>();
        predicateList.add(isInterchangeDatePresent());
        predicateList.add(isActionTypePresent());
        predicateList.add(isScacCodePresent());
        predicateList.add(isConveyanceReferenceNumberPresent());
        predicateList.add(isVoyageNumberPresent());
        predicateList.add(isServiceNamePresent());
        return predicateList.stream().reduce(Predicate::and).orElse(p -> false);
    }

    private static Predicate<CanonicalSchedule> isInterchangeDatePresent() {
        return p -> !p.getInterchangeTimestamp().isEmpty();
    }

    private static Predicate<CanonicalSchedule> isActionTypePresent() {
        return p -> !p.getActionType().isEmpty();
    }

    private static Predicate<CanonicalSchedule> isScacCodePresent() {
        return p -> !p.getScacCode().isEmpty();
    }

    private static Predicate<CanonicalSchedule> isConveyanceReferenceNumberPresent() {
        return p -> !p.getConveyanceReferenceNumber().isEmpty();
    }

    private static Predicate<CanonicalSchedule> isVoyageNumberPresent() {
        return p -> !p.getVoyageNumber().isEmpty();
    }

    private static Predicate<CanonicalSchedule> isServiceNamePresent() {
        return p -> !p.getServiceName().isEmpty();
    }
}
