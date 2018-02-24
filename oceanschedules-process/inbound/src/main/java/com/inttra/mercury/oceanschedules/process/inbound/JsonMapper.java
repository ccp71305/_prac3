package com.inttra.mercury.oceanschedules.process.inbound;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.inttra.mercury.oceanschedules.process.inbound.models.CanonicalSchedule;
import com.inttra.mercury.oceanschedules.process.inbound.models.CanonicalScheduleWrapper;
import com.inttra.mercury.oceanschedules.process.inbound.models.Port;
import com.inttra.mercury.oceanschedules.process.inbound.models.Dates;
import com.inttra.mercury.oceanschedules.process.inbound.models.DocumentDate;
import com.inttra.mercury.oceanschedules.process.inbound.models.VoyageNumbers;
import com.inttra.mercury.oceanschedules.process.inbound.util.DateResolver;
import com.inttra.mercury.oceanschedules.process.inbound.util.DateType;
import com.inttra.mercury.oceanschedules.process.inbound.util.EnrichmentProperties;
import com.inttra.mercury.oceanschedules.process.inbound.util.VoyageType;

import static com.inttra.mercury.oceanschedules.process.inbound.Predicates.CanonicalPredicates.buildCanonicalScheduleValidator;
import static com.inttra.mercury.oceanschedules.process.inbound.Predicates.PortPredicates.buildPortValidator;
import static com.inttra.mercury.oceanschedules.process.inbound.Predicates.filterSchedules.filterCanonicalSchedules;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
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

    private static Consumer<CanonicalSchedule> resolveCanonicalSchedules() {
        return (canonicalSchedule) -> {
            resolveVoyageNumber().accept(canonicalSchedule);
            resolveDocumentDate().accept(canonicalSchedule);
            resolvePortsObject().accept(canonicalSchedule);
        };
    }

    private static Consumer<CanonicalSchedule> resolveVoyageNumber() {
        return (canonicalSchedule) -> {
            List<VoyageNumbers> voyageNumbers = canonicalSchedule.getVoyageNumbers();
            for (VoyageNumbers voyageNumber : voyageNumbers) {
                if (voyageNumber.getVoyageType().equalsIgnoreCase(VoyageType.VOYAGE_NUMBER_TYPE.getAttribute())) {
                    canonicalSchedule.setVoyageNumber(voyageNumber.getVoyageValue());
                } else if (voyageNumber.getVoyageType().equalsIgnoreCase(VoyageType.ALTERNATE_VOYAGE_NUMBER_TYPE.getAttribute())) {
                    canonicalSchedule.setAlternateVoyageNumber(voyageNumber.getVoyageValue());
                }
            }
        };
    }

    private static Consumer<CanonicalSchedule> resolveDocumentDate() {
        return (canonicalSchedule) -> {
            DocumentDate documentDate = canonicalSchedule.getDocumentDate();
            canonicalSchedule.setDocumentTimestamp(resolveDate(documentDate.getDateValue()));
        };
    }

    private static Consumer<CanonicalSchedule> resolvePortsObject() {
        return (canonicalSchedule) -> {
            List<Port> ports = canonicalSchedule.getPorts();
            ports.forEach(resolvePorts());
        };
    }

    private static Consumer<Port> resolvePorts() {
        return (port) -> {
            List<Dates> dates = port.getDates();
            for (Dates date : dates) {
                if (date.getDateType().equalsIgnoreCase(DateType.ESTIMATED_ARRIVAL_DATE.getAttribute())) {
                    if (port.getActualArrivalIndicator() == null || !port.getActualArrivalIndicator()) {
                        port.setArrivalDate(resolveDate(date.getDateValue()));
                        port.setActualArrivalIndicator(false);
                    }
                } else if (date.getDateType().equalsIgnoreCase(DateType.ACTUAL_ARRIVAL_DATE.getAttribute())) {
                    port.setArrivalDate(resolveDate(date.getDateValue()));
                    port.setActualArrivalIndicator(true);
                } else if (date.getDateType().equalsIgnoreCase(DateType.ESTIMATED_DEPARTURE_DATE.getAttribute())) {
                    if (port.getActualDepartureIndicator() == null || !port.getActualDepartureIndicator()) {
                        port.setDepartureDate(resolveDate(date.getDateValue()));
                        port.setActualDepartureIndicator(false);
                    }
                } else if (date.getDateType().equalsIgnoreCase(DateType.ACTUAL_DEPARTURE_DATE.getAttribute())) {
                    port.setDepartureDate(resolveDate(date.getDateValue()));
                    port.setActualDepartureIndicator(true);
                }
            }
        };
    }

    private static LocalDateTime resolveDate(String input) {
        if (input.length() >= Integer.parseInt(DateResolver.DATE_LENGTH_UPPER_LIMIT.getAttribute())) {
            String date = input.substring(0, Integer.parseInt(DateResolver.DATE_LENGTH_UPPER_LIMIT.getAttribute()));
            return LocalDateTime.parse(date, DateTimeFormatter.ofPattern(DateResolver.DATE_TIME_PATTERN.getAttribute()));
        } else if (input.length() == Integer.parseInt(DateResolver.DATE_LENGTH_LOWER_LIMIT.getAttribute())) {
            String date = input.concat(DateResolver.APPEND_TIME.getAttribute());
            return LocalDateTime.parse(date, DateTimeFormatter.ofPattern(DateResolver.DATE_TIME_PATTERN.getAttribute()));
        } else {
            //TODO Log Error
        }
        return null;
    }
}

