package com.inttra.mercury.oceanschedules.process.inbound.mappers;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.oceanschedules.process.common.eventhandler.logging.InformationLogger;
import com.inttra.mercury.oceanschedules.process.inbound.models.CanonicalPort;
import com.inttra.mercury.oceanschedules.process.inbound.models.CanonicalSchedule;
import com.inttra.mercury.oceanschedules.process.inbound.resolver.CanonicalScheduleResolver;
import com.inttra.mercury.oceanschedules.process.inbound.util.MessageType;
import lombok.extern.slf4j.Slf4j;

import static com.inttra.mercury.oceanschedules.process.inbound.tasks.CanonicalScheduleEnricher.enrichCanonicalSchedule;
import static com.inttra.mercury.oceanschedules.process.inbound.predicates.CanonicalPredicates.buildCanonicalScheduleValidator;
import static com.inttra.mercury.oceanschedules.process.inbound.predicates.PortPredicates.buildPortValidator;
import static com.inttra.mercury.oceanschedules.process.inbound.predicates.FilterSchedules.filterCanonicalSchedules;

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
@Slf4j
@Singleton
public class InboundScheduleGenerator {

    private final CanonicalScheduleResolver canonicalScheduleResolver;
    private final EdifactMapper edifactMapper;
    private final AnsiMapper ansiMapper;
    private final Predicate<CanonicalSchedule> canonicalSchedulePredicate;
    private final Predicate<CanonicalPort> portPredicate;
    private final InformationLogger informationLogger;
    private final static String EDIFACT_FILE = "Processing Edifact file";
    private final static String ANSI_FILE = "Processing Ansi file";

    @Inject
    public InboundScheduleGenerator(CanonicalScheduleResolver canonicalScheduleResolver,
                                    EdifactMapper edifactMapper,
                                    AnsiMapper ansiMapper,
                                    InformationLogger informationLogger) {
        this.canonicalScheduleResolver = canonicalScheduleResolver;
        this.edifactMapper = edifactMapper;
        this.ansiMapper = ansiMapper;
        this.informationLogger = informationLogger;
        canonicalSchedulePredicate = buildCanonicalScheduleValidator(informationLogger);
        portPredicate = buildPortValidator(informationLogger);
    }

    public List<CanonicalSchedule> getCanonicalObject(String responseString, String envelopeCode) throws IOException, IllegalAccessException, InvocationTargetException {
        if (responseString != null) {
            List<CanonicalSchedule> canonicalSchedules = new ArrayList<>();
            if (MessageType.EDIFACT.getAttribute().equalsIgnoreCase(envelopeCode)) {
                informationLogger.addInfoLog(EDIFACT_FILE);
                canonicalSchedules = edifactMapper.getCanonicalSchedules(responseString);
            } else if (MessageType.ANSI.getAttribute().equalsIgnoreCase(envelopeCode)) {
                informationLogger.addInfoLog(ANSI_FILE);
                canonicalSchedules = ansiMapper.getCanonicalSchedules(responseString);
            }
            if (canonicalSchedules != null) {
                informationLogger.addInfoLog(String.format("Canonical Schedules before validation: %d", canonicalSchedules.size()));
                canonicalSchedules.forEach(canonicalScheduleResolver.resolveCanonicalSchedule());
                canonicalSchedules = filterCanonicalSchedules(canonicalSchedules, canonicalSchedulePredicate, portPredicate);
                informationLogger.addInfoLog(String.format("Canonical Schedules after validation: %d", canonicalSchedules.size()));
                if (!canonicalSchedules.isEmpty()) {
                    canonicalSchedules.forEach(enrichCanonicalSchedule());
                    return canonicalSchedules;
                }
            }
        }
        return null;
    }
}


