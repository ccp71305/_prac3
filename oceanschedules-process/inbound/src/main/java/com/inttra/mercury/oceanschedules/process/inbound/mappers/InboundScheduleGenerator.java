package com.inttra.mercury.oceanschedules.process.inbound.mappers;

import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.type.TypeFactory;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.oceanschedules.process.common.ObjectMapperUtil;
import com.inttra.mercury.oceanschedules.process.common.eventhandler.logging.InformationLogger;
import com.inttra.mercury.oceanschedules.process.inbound.models.CanonicalSchedule;
import com.inttra.mercury.oceanschedules.process.inbound.models.ansi.AnsiSchedule;
import com.inttra.mercury.oceanschedules.process.inbound.models.edifact.EdifactSchedule;
import com.inttra.mercury.oceanschedules.process.inbound.util.MessageType;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * This class maps the json file to a canonical schedule POJO
 * and also performs validations as per the business rules in the IG
 * for oceanschedules inbound EDI
 */
@Slf4j
@Singleton
public class InboundScheduleGenerator {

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

    public List<CanonicalSchedule> getCanonicalObject(String s3Content, String envelopeCode, String interchangeId) throws IOException {
        if (MessageType.EDIFACT.getAttribute().equalsIgnoreCase(envelopeCode)) {
            return edifactMapper.mapStringToCanonical(s3Content, interchangeId);
        } else if (MessageType.ANSI.getAttribute().equalsIgnoreCase(envelopeCode)) {
            return ansiMapper.mapStringToCanonical(s3Content, interchangeId);
        } else {
            throw new IllegalArgumentException(UNKNOWN_FILE_MESSAGE);
        }
    }


}


