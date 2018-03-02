package com.inttra.mercury.oceanschedules.process.inbound;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.inject.Inject;
import com.google.inject.Injector;
import com.google.inject.Singleton;
import com.inttra.mercury.oceanschedules.process.common.networkservices.participant.NetworkParticipantServiceImpl;
import com.inttra.mercury.oceanschedules.process.inbound.models.CanonicalSchedule;
import com.inttra.mercury.oceanschedules.process.inbound.models.CanonicalScheduleWrapper;
import com.inttra.mercury.oceanschedules.process.inbound.models.Port;
import static com.inttra.mercury.oceanschedules.process.inbound.CanonicalScheduleEnricher.enrichCanonicalSchedule;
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
@Singleton
public class JsonMapper {

    protected final static ObjectMapper OBJECT_MAPPER = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
            .configure(DeserializationFeature.ACCEPT_EMPTY_STRING_AS_NULL_OBJECT, true);

    private final EdifactCanonicalScheduleResolver edifactCanonicalScheduleResolver;

    @Inject
    public JsonMapper(EdifactCanonicalScheduleResolver edifactCanonicalScheduleResolver) {
        this.edifactCanonicalScheduleResolver = edifactCanonicalScheduleResolver;
    }

    public List<CanonicalSchedule> getCanonicalObject(String responseString) throws IOException {
//        String responseStringTest = "{\n" +
//                "\"schedule\": [{\n" +
//                "\"interchangeTimestamp\": \"1801110614\",\n" +
//                "\"actionType\": \"18\",\n" +
//                "\"documentDate\": {\n" +
//                "\"dateFormatId\": \"203\",\n" +
//                "\"dateValue\": \"201801110612\"\n" +
//                "},\n" +
//                "\"documentTimestamp\": \"\",\n" +
//                "\"scacCode\": \"SUDU\",\n" +
//                "\"networkParticipantId\": \"\",\n" +
//                "\"carrierId\": \"\",\n" +
//                "\"conveyanceReferenceNumber\": \"AEGIA748E\",\n" +
//                "\"vesselOwner\": \"SUDU\",\n" +
//                "\"lloydsNumber\": \"9260902\",\n" +
//                "\"vesselName\": \"AEGIALI\",\n" +
//                "\"voyageNumbers\": [{\n" +
//                "\"voyageType\": \"VON\",\n" +
//                "\"voyageValue\": \"748E\"\n" +
//                "}],\n" +
//                "\"voyageNumber\": \"\",\n" +
//                "\"alternateVoyageNumber\": \"\",\n" +
//                "\"serviceName\": \"MMGX\",\n" +
//                "\"ports\": [{\n" +
//                "\"portType\": \"88\",\n" +
//                "\"unLocCode\": \"USSEA\",\n" +
//                "\"locationId\": \"\",\n" +
//                "\"name\": \"SEATTLE WA US\",\n" +
//                "\"departureDate\": \"\",\n" +
//                "\"actualDepartureIndicator\": \"\",\n" +
//                "\"arrivalDate\": \"\",\n" +
//                "\"actualArrivalIndicator\": \"\",\n" +
//                "\"dates\": [{\n" +
//                "\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"132\",\n" +
//                "\"dateValue\": \"201712140000\"\n" +
//                "},\n" +
//                "{\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"133\",\n" +
//                "\"dateValue\": \"201712140000\"\n" +
//                "},\n" +
//                "{\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"180\",\n" +
//                "\"dateValue\": \"201712140000\"\n" +
//                "}]\n" +
//                "},\n" +
//                "{\"portType\": \"11\",\n" +
//                "\"unLocCode\": \"USDEN\",\n" +
//                "\"locationId\": \"\",\n" +
//                "\"name\": \"DENVER CO US\",\n" +
//                "\"departureDate\": \"\",\n" +
//                "\"actualDepartureIndicator\": \"\",\n" +
//                "\"arrivalDate\": \"\",\n" +
//                "\"actualArrivalIndicator\": \"\",\n" +
//                "\"dates\": [{\n" +
//                "\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"132\",\n" +
//                "\"dateValue\": \"201712150000\"\n" +
//                "},\n" +
//                "{\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"133\",\n" +
//                "\"dateValue\": \"201712150000\"\n" +
//                "},\n" +
//                "{\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"180\",\n" +
//                "\"dateValue\": \"201712150000\"\n" +
//                "}]\n" +
//                "}]\n" +
//                "}]\n" +
//                "}";
        if (responseString != null) {
            CanonicalScheduleWrapper canonicalScheduleWrapper = OBJECT_MAPPER.readValue(responseString, CanonicalScheduleWrapper.class);
            Predicate<CanonicalSchedule> canonicalSchedulePredicate = buildCanonicalScheduleValidator();
            Predicate<Port> portPredicate = buildPortValidator();
            List<CanonicalSchedule> canonicalSchedules = canonicalScheduleWrapper.getSchedule();
            canonicalSchedules.forEach(edifactCanonicalScheduleResolver.resolveCanonicalSchedule());
            canonicalSchedules = filterCanonicalSchedules(canonicalSchedules, canonicalSchedulePredicate, portPredicate);
            canonicalSchedules.forEach(enrichCanonicalSchedule());
            return canonicalSchedules;
        }
        return null;
    }
}


