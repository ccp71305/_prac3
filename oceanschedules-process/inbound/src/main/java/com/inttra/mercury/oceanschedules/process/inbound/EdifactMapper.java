package com.inttra.mercury.oceanschedules.process.inbound;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.oceanschedules.process.inbound.models.CanonicalSchedule;
import com.inttra.mercury.oceanschedules.process.inbound.models.Port;
import com.inttra.mercury.oceanschedules.process.inbound.models.edifact.EdifactPort;
import com.inttra.mercury.oceanschedules.process.inbound.models.edifact.EdifactSchedule;
import com.inttra.mercury.oceanschedules.process.inbound.models.edifact.EdifactScheduleWrapper;

import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Singleton
public class EdifactMapper {

    protected final static ObjectMapper OBJECT_MAPPER = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
            .configure(DeserializationFeature.ACCEPT_EMPTY_STRING_AS_NULL_OBJECT, true);

    private final EdifactCanonicalScheduleResolver edifactCanonicalScheduleResolver;

    @Inject
    public EdifactMapper(EdifactCanonicalScheduleResolver edifactCanonicalScheduleResolver) {
        this.edifactCanonicalScheduleResolver = edifactCanonicalScheduleResolver;
    }

    public List<CanonicalSchedule> getCanonicalObject(String responseString) throws IOException, IllegalAccessException, InvocationTargetException {
        try {
            EdifactScheduleWrapper edifactScheduleWrapper = OBJECT_MAPPER.readValue(responseString, EdifactScheduleWrapper.class);
            List<EdifactSchedule> edifactSchedules = edifactScheduleWrapper.getSchedule();
            List<CanonicalSchedule> canonicalSchedules = new ArrayList<>();
            for (EdifactSchedule edifactSchedule : edifactSchedules) {
                CanonicalSchedule canonicalSchedule = new CanonicalSchedule();
                setCanonicalScheduleValues(edifactSchedule, canonicalSchedule);
                edifactCanonicalScheduleResolver.resolveEdifactCanonicalSchedule().accept(edifactSchedule, canonicalSchedule);
                canonicalSchedules.add(canonicalSchedule);
            }
            return canonicalSchedules;
        } catch (Exception e) {
            return null;
        }
    }

    private void setCanonicalScheduleValues(EdifactSchedule edifactSchedule, CanonicalSchedule canonicalSchedule) {
        canonicalSchedule.setInterchangeTimestamp(edifactSchedule.getInterchangeTimestamp());
        canonicalSchedule.setScacCode(edifactSchedule.getScacCode());
        canonicalSchedule.setConveyanceReferenceNumber(edifactSchedule.getConveyanceReferenceNumber());
        canonicalSchedule.setVesselOwner(edifactSchedule.getVesselOwner());
        canonicalSchedule.setLloydsNumber(edifactSchedule.getLloydsNumber());
        canonicalSchedule.setVesselName(edifactSchedule.getVesselName());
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
