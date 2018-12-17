package com.inttra.mercury.oceanschedules.process.inbound.mappers;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.oceanschedules.process.common.eventhandler.logging.InformationLogger;
import com.inttra.mercury.oceanschedules.process.inbound.models.CanonicalSchedule;
import com.inttra.mercury.oceanschedules.process.inbound.models.InboundReport;
import com.inttra.mercury.oceanschedules.process.inbound.util.MessageType;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * This class maps the json file to a canonical schedule POJO
 * and also performs validations as per the business rules in the IG
 * for oceanschedules inbound EDI
 */
@Slf4j
@Singleton
public class InboundScheduleGenerator {

    private static final String IGNORE_DUPLICATE_CRN = "Conveyance reference number already exists. Ignoring duplicate version";
    private static final String REPLACE_DUPLICATE_CRN = "Newer version of conveyance reference number was found. Ignoring older version.";

    private final EdifactMapper edifactMapper;
    private final AnsiMapper ansiMapper;
    private final InformationLogger informationLogger;
    private final static String UNKNOWN_FILE_MESSAGE = "Unknown envelop type %s. Could not process file";

    @Inject
    public InboundScheduleGenerator(EdifactMapper edifactMapper,
                                    AnsiMapper ansiMapper,
                                    InformationLogger informationLogger) {
        this.edifactMapper = edifactMapper;
        this.ansiMapper = ansiMapper;
        this.informationLogger = informationLogger;
    }

    public List<CanonicalSchedule> getValidCanonicalSchedules(String processDate, String s3Content, String envelopeCode, String interchangeId) throws IOException {
        List<CanonicalSchedule> canonicalSchedules = getCanonicalObject(s3Content, envelopeCode, interchangeId);
        int mappedSize = canonicalSchedules.size();
        log.info("Created {} canonical schedules from inbound schedules", mappedSize);
        findDuplicates(canonicalSchedules);
        int removedDuplicateSize = canonicalSchedules.size();
        if (mappedSize != removedDuplicateSize) {
            log.warn("Removed {} duplicate canonical schedules", (mappedSize - removedDuplicateSize));
        }
        List<CanonicalSchedule> validCanonicalSchedules = removeCanonicalSchedulesWithErrors(processDate, canonicalSchedules);
        int validCanonicalSize = validCanonicalSchedules.size();
        if (validCanonicalSize != removedDuplicateSize) {
            log.warn("Removed {} failed canonical schedules", (removedDuplicateSize - validCanonicalSize));
        }
        return validCanonicalSchedules;
    }

    private List<CanonicalSchedule> getCanonicalObject(String s3Content, String envelopeCode, String interchangeId) throws IOException {
        if (MessageType.EDIFACT.getAttribute().equalsIgnoreCase(envelopeCode)) {
            return edifactMapper.mapStringToCanonical(s3Content, interchangeId);
        } else if (MessageType.ANSI.getAttribute().equalsIgnoreCase(envelopeCode)) {
            return ansiMapper.mapStringToCanonical(s3Content, interchangeId);
        } else {
            throw new IllegalArgumentException(UNKNOWN_FILE_MESSAGE);
        }
    }

    private void findDuplicates(List<CanonicalSchedule> canonicalSchedules) {
        Map<String, CanonicalSchedule> uniqueCanonicalSchedule = new HashMap<>();
        for (CanonicalSchedule canonicalSchedule : canonicalSchedules) {
            String scacCode = canonicalSchedule.getScacCode();
            String conveyanceReferenceNumber = canonicalSchedule.getConveyanceReferenceNumber();
            String key = scacCode + "_" + conveyanceReferenceNumber;
            if (uniqueCanonicalSchedule.containsKey(key)) {
                CanonicalSchedule existingSchedule = uniqueCanonicalSchedule.get(key);
                if (existingSchedule.getInterchangeTimestamp().isBefore(canonicalSchedule.getInterchangeTimestamp()) ||
                        existingSchedule.getInterchangeTimestamp().isEqual(canonicalSchedule.getInterchangeTimestamp())) {
                    if (canonicalSchedule.getErrors().size() == 0 || existingSchedule.getErrors().size() > 0 ) {
                        existingSchedule.addError(REPLACE_DUPLICATE_CRN);
                        uniqueCanonicalSchedule.put(key, canonicalSchedule);
                    } else {
                        canonicalSchedule.addError(IGNORE_DUPLICATE_CRN);
                    }
                } else if (existingSchedule.getInterchangeTimestamp().isAfter(canonicalSchedule.getInterchangeTimestamp())) {
                    canonicalSchedule.addError(REPLACE_DUPLICATE_CRN);
                }
            } else {
                uniqueCanonicalSchedule.put(key, canonicalSchedule);
            }
        }
    }

    private List<CanonicalSchedule> removeCanonicalSchedulesWithErrors(String processDate, List<CanonicalSchedule> canonicalSchedules) {
        return canonicalSchedules.stream()
                .filter(canonicalSchedule -> {
                    if (canonicalSchedule.getErrors().size() == 0) {
                        return true;
                    }
                    InboundReport.writeReport(processDate, canonicalSchedule, informationLogger);
                    return false;
                })
                .collect(Collectors.toList());
    }

}


