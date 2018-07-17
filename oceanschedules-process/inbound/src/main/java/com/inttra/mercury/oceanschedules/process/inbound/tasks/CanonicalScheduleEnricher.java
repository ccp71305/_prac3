package com.inttra.mercury.oceanschedules.process.inbound.tasks;

import com.google.common.base.Strings;
import com.inttra.mercury.oceanschedules.process.inbound.models.CanonicalSchedule;
import com.inttra.mercury.oceanschedules.process.inbound.util.EnrichmentProperties;

import java.util.function.Consumer;

/**
 * Adds Default values and trims fields in the Canonical Schedule Object after predicates are applied
 */
public class CanonicalScheduleEnricher {
    private static final int SERVICE_NAME_LENGTH = Integer.parseInt(EnrichmentProperties.SERVICE_NAME_LENGTH.getAttribute());

    public static Consumer<CanonicalSchedule> enrichCanonicalSchedule() {
        return (canonicalSchedule) -> {
            enrichLloydsNumber().accept(canonicalSchedule);
            enrichVesselName().accept(canonicalSchedule);
            enrichServiceName().accept(canonicalSchedule);
        };
    }

    private static Consumer<CanonicalSchedule> enrichLloydsNumber() {
        return (canonicalSchedule) -> {
            if (Strings.isNullOrEmpty(canonicalSchedule.getLloydsNumber())) {
                canonicalSchedule.setLloydsNumber(EnrichmentProperties.DEFAULT_LLOYDS_NUMBER.getAttribute());
            }
        };
    }

    private static Consumer<CanonicalSchedule> enrichVesselName() {
        return (canonicalSchedule) -> {
            if (Strings.isNullOrEmpty(canonicalSchedule.getVesselName())) {
                canonicalSchedule.setVesselName(EnrichmentProperties.DEFAULT_VESSEL_NAME.getAttribute());
            }
        };
    }

    private static Consumer<CanonicalSchedule> enrichServiceName() {
        return (canonicalSchedule) -> {
            String serviceName = canonicalSchedule.getServiceName();
            if (!Strings.isNullOrEmpty(serviceName) && serviceName.length() > SERVICE_NAME_LENGTH) {
                canonicalSchedule.setServiceName(serviceName.substring(0, SERVICE_NAME_LENGTH));
            }
        };
    }
}
