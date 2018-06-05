package com.inttra.mercury.oceanschedules.process.inbound.mappers;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.oceanschedules.process.inbound.models.CanonicalSchedule;
import com.inttra.mercury.oceanschedules.process.inbound.models.Port;
import com.inttra.mercury.oceanschedules.process.inbound.models.edifact.EdifactPort;
import com.inttra.mercury.oceanschedules.process.inbound.models.edifact.EdifactSchedule;
import com.inttra.mercury.oceanschedules.process.inbound.models.edifact.EdifactScheduleWrapper;
import com.inttra.mercury.oceanschedules.process.inbound.resolver.EdifactCanonicalScheduleResolver;
import com.inttra.mercury.oceanschedules.process.inbound.util.DateResolver;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Singleton
public class EdifactMapper implements InboundToCanonicalScheduleMapper<EdifactSchedule> {

    protected final static ObjectMapper OBJECT_MAPPER = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
            .configure(DeserializationFeature.ACCEPT_EMPTY_STRING_AS_NULL_OBJECT, true);

    private final EdifactCanonicalScheduleResolver edifactCanonicalScheduleResolver;

    @Inject
    public EdifactMapper(EdifactCanonicalScheduleResolver edifactCanonicalScheduleResolver) {
        this.edifactCanonicalScheduleResolver = edifactCanonicalScheduleResolver;
    }

    @Override
    public List<CanonicalSchedule> getCanonicalSchedules(String content) throws IOException {
        EdifactScheduleWrapper edifactScheduleWrapper = OBJECT_MAPPER.readValue(content, EdifactScheduleWrapper.class);
        if (edifactScheduleWrapper == null) {
            return new ArrayList<>();
        }
        List<EdifactSchedule> edifactSchedules = edifactScheduleWrapper.getSchedules();
        if (edifactSchedules == null) {
            return new ArrayList<>();
        }
        List<CanonicalSchedule> canonicalSchedules = new ArrayList<>();
        for (EdifactSchedule edifactSchedule : edifactSchedules) {
            CanonicalSchedule canonicalSchedule = new CanonicalSchedule();
            setCanonicalScheduleValues(edifactSchedule, canonicalSchedule);
            edifactCanonicalScheduleResolver.resolveEdifactCanonicalSchedule().accept(edifactSchedule, canonicalSchedule);
            canonicalSchedules.add(canonicalSchedule);
        }
        return canonicalSchedules;
    }

    private void setCanonicalScheduleValues(EdifactSchedule edifactSchedule, CanonicalSchedule canonicalSchedule) {
        canonicalSchedule.setInterchangeTimestamp(setInterchangeTimestamp(edifactSchedule.getInterchangeTimestamp()));
        canonicalSchedule.setScacCode(edifactSchedule.getScacCode());
        canonicalSchedule.setConveyanceReferenceNumber(edifactSchedule.getConveyanceReferenceNumber());
        canonicalSchedule.setVesselOwner(edifactSchedule.getVesselOwner());
        canonicalSchedule.setLloydsNumber(edifactSchedule.getLloydsNumber());
        canonicalSchedule.setVesselName(edifactSchedule.getVesselName());
        if (edifactSchedule.getPorts() != null) {
            List<Port> ports = new ArrayList<>();
            for (EdifactPort edifactPort : edifactSchedule.getPorts()) {
                Port port = new Port();
                port.setUnLocCode(edifactPort.getUnLocCode());
                port.setName(edifactPort.getName());
                ports.add(port);
            }
            canonicalSchedule.setPorts(ports);
        }
    }

    private LocalDateTime setInterchangeTimestamp(String input) {
        LocalDateTime interchangeTimestamp;
        if (!Strings.isNullOrEmpty(input)) {
            interchangeTimestamp = LocalDateTime.parse(input, DateTimeFormatter.ofPattern(DateResolver.INTERCHANGE_DATE_TIME_PATTERN.getAttribute()));
        } else {
            interchangeTimestamp = null;
        }
        return interchangeTimestamp;
    }
}
