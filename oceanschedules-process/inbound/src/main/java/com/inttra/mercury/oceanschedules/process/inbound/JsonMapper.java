package com.inttra.mercury.oceanschedules.process.inbound;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.inttra.mercury.oceanschedules.process.inbound.models.CanonicalSchedule;
import com.inttra.mercury.oceanschedules.process.inbound.models.CanonicalScheduleWrapper;
import com.inttra.mercury.oceanschedules.process.inbound.models.Port;

import static com.inttra.mercury.oceanschedules.process.inbound.CanonicalScheduleEnricher.enrichCanonicalSchedules;
import static com.inttra.mercury.oceanschedules.process.inbound.EdifactCanonicalScheduleResolver.resolveCanonicalSchedules;
import static com.inttra.mercury.oceanschedules.process.inbound.Predicates.EdifactCanonicalPredicates.buildCanonicalScheduleValidator;
import static com.inttra.mercury.oceanschedules.process.inbound.Predicates.EdifactPortPredicates.buildPortValidator;
import static com.inttra.mercury.oceanschedules.process.inbound.Predicates.filterSchedules.filterCanonicalSchedules;

import java.io.IOException;
import java.util.List;
import java.util.function.Predicate;

/**
 * This class maps the json file to a canonical schedule POJO
 * and also performs validations as per the business rules in the IG
 * for oceanschedules inbound EDI
 */
public class JsonMapper {

    protected final static ObjectMapper OBJECT_MAPPER = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
            .configure(DeserializationFeature.ACCEPT_EMPTY_STRING_AS_NULL_OBJECT, true);

    public static List<CanonicalSchedule> getCanonicalObject(String responseString) throws IOException {
        if (responseString != null) {
            CanonicalScheduleWrapper canonicalScheduleWrapper = OBJECT_MAPPER.readValue(responseString, CanonicalScheduleWrapper.class);
            Predicate<CanonicalSchedule> canonicalSchedulePredicate = buildCanonicalScheduleValidator();
            Predicate<Port> portPredicate = buildPortValidator();
            List<CanonicalSchedule> canonicalSchedules = canonicalScheduleWrapper.getSchedule();
            canonicalSchedules.forEach(resolveCanonicalSchedules());
            canonicalSchedules = filterCanonicalSchedules(canonicalSchedules, canonicalSchedulePredicate, portPredicate);
            canonicalSchedules.forEach(enrichCanonicalSchedules());
            return canonicalSchedules;
        }
        return null;
    }
}

