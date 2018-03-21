package com.inttra.mercury.oceanschedules.process.inbound;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.oceanschedules.process.inbound.models.CanonicalSchedule;
import com.inttra.mercury.oceanschedules.process.inbound.models.Port;
import com.inttra.mercury.oceanschedules.process.inbound.util.MessageType;

import static com.inttra.mercury.oceanschedules.process.inbound.CanonicalScheduleEnricher.enrichCanonicalSchedule;
import static com.inttra.mercury.oceanschedules.process.inbound.Predicates.CanonicalPredicates.buildCanonicalScheduleValidator;
import static com.inttra.mercury.oceanschedules.process.inbound.Predicates.PortPredicates.buildPortValidator;
import static com.inttra.mercury.oceanschedules.process.inbound.Predicates.FilterSchedules.filterCanonicalSchedules;

import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

/**
 * This class maps the json file to a canonical schedule POJO
 * and also performs validations as per the business rules in the IG
 * for oceanschedules inbound EDI
 */
@Singleton
public class JsonMapper {

    private final CanonicalScheduleResolver canonicalScheduleResolver;
    private final EdifactMapper edifactMapper;
    private final Predicate<CanonicalSchedule> canonicalSchedulePredicate = buildCanonicalScheduleValidator();
    private final Predicate<Port> portPredicate = buildPortValidator();

    @Inject
    public JsonMapper(CanonicalScheduleResolver canonicalScheduleResolver, EdifactMapper edifactMapper) {
        this.canonicalScheduleResolver = canonicalScheduleResolver;
        this.edifactMapper = edifactMapper;
    }

    public List<CanonicalSchedule> getCanonicalObject(String responseString, String envelopeCode) throws IOException, IllegalAccessException, InvocationTargetException {
        if (responseString != null) {
            List<CanonicalSchedule> canonicalSchedules = new ArrayList<>();
            if (MessageType.EDIFACT.getAttribute().equalsIgnoreCase(envelopeCode)) {
                canonicalSchedules = edifactMapper.getCanonicalObject(responseString);
            }
            if (canonicalSchedules != null) {
                canonicalSchedules.forEach(canonicalScheduleResolver.resolveCanonicalSchedule());
                canonicalSchedules = filterCanonicalSchedules(canonicalSchedules, canonicalSchedulePredicate, portPredicate);
                if (!canonicalSchedules.isEmpty()) {
                    canonicalSchedules.forEach(enrichCanonicalSchedule());
                    return canonicalSchedules;
                }
            }
        }
        return null;
    }
}


