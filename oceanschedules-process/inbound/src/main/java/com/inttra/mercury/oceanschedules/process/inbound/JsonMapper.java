package com.inttra.mercury.oceanschedules.process.inbound;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.inttra.mercury.oceanschedules.process.inbound.models.CanonicalSchedule;
import com.inttra.mercury.oceanschedules.process.inbound.models.CanonicalScheduleWrapper;
import com.inttra.mercury.oceanschedules.process.inbound.models.Port;
import com.inttra.mercury.oceanschedules.process.inbound.util.EnrichmentProperties;

import static com.inttra.mercury.oceanschedules.process.inbound.Predicates.CanonicalPredicates.buildCanonicalScheduleValidator;
import static com.inttra.mercury.oceanschedules.process.inbound.Predicates.PortPredicates.buildPortValidator;
import static com.inttra.mercury.oceanschedules.process.inbound.Predicates.filterSchedules.filterCanonicalSchedules;

import java.io.IOException;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Predicate;

/**
 * This class maps the json file to a canonical schedule POJO
 * and also performs validations as per the business rules in the IG
 * for oceanschedules inbound EDI
 */
public class JsonMapper {

    protected final static ObjectMapper OBJECT_MAPPER = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    public static List<CanonicalSchedule> getCanonicalObject(String responseString) throws IOException {
        if (responseString != null) {
            CanonicalScheduleWrapper canonicalScheduleWrapper = OBJECT_MAPPER.readValue(responseString, CanonicalScheduleWrapper.class);
            Predicate<CanonicalSchedule> canonicalSchedulePredicate = buildCanonicalScheduleValidator();
            Predicate<Port> portPredicate = buildPortValidator();
            List<CanonicalSchedule> canonicalSchedules = filterCanonicalSchedules(canonicalScheduleWrapper.getSchedule(), canonicalSchedulePredicate, portPredicate);
            canonicalSchedules.forEach(enrichCanonicalSchedules());
            return canonicalSchedules;
        }
        return null;
    }

    private static Consumer<CanonicalSchedule> enrichCanonicalSchedules() {
        return (canonicalSchedule) -> {
            if (canonicalSchedule.getLloydsNumber().isEmpty()) {
                canonicalSchedule.setLloydsNumber(EnrichmentProperties.DEFAULT_LLOYDS_NUMBER.getAttribute());
            }
            if (canonicalSchedule.getVesselName().isEmpty()) {
                canonicalSchedule.setVesselName(EnrichmentProperties.DEFAULT_VESSEL_NAME.getAttribute());
            }
            if (canonicalSchedule.getServiceName().length() > Integer.parseInt(EnrichmentProperties.SERVICE_NAME_LENGTH.getAttribute())) {
                canonicalSchedule.setServiceName(canonicalSchedule.getServiceName().substring(0, Integer.parseInt(EnrichmentProperties.SERVICE_NAME_LENGTH.getAttribute())));
            }
        };
    }
}

