package com.inttra.mercury.oceanschedules.process.inbound;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.oceanschedules.process.common.networkservices.geography.GeographyService;
import com.inttra.mercury.oceanschedules.process.common.networkservices.geography.model.Geography;
import com.inttra.mercury.oceanschedules.process.common.networkservices.participant.NetworkParticipantServiceImpl;
import com.inttra.mercury.oceanschedules.process.common.networkservices.participant.model.Identifier;
import com.inttra.mercury.oceanschedules.process.common.networkservices.participant.model.NetworkParticipant;
import com.inttra.mercury.oceanschedules.process.inbound.models.CanonicalSchedule;
import com.inttra.mercury.oceanschedules.process.inbound.models.Port;
import com.inttra.mercury.oceanschedules.process.inbound.models.Dates;
import com.inttra.mercury.oceanschedules.process.inbound.models.DocumentDate;
import com.inttra.mercury.oceanschedules.process.inbound.models.VoyageNumbers;
import com.inttra.mercury.oceanschedules.process.inbound.util.DateResolver;
import com.inttra.mercury.oceanschedules.process.inbound.util.EdifactDateType;
import com.inttra.mercury.oceanschedules.process.inbound.util.EdifactVoyageType;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

/**
 * Resolves Json from Contivo into fields needed for Canonical Schedule Object
 */
@Singleton
public class EdifactCanonicalScheduleResolver {

    private final NetworkParticipantServiceImpl networkParticipantServiceImpl;
    private final GeographyService geographyService;
    private static final String CARRIER_ID = "carrierId";

    @Inject
    public EdifactCanonicalScheduleResolver(NetworkParticipantServiceImpl networkParticipantServiceImpl, GeographyService geographyService) {
        this.networkParticipantServiceImpl = networkParticipantServiceImpl;
        this.geographyService = geographyService;
    }

    public Consumer<CanonicalSchedule> resolveCanonicalSchedule() {
        return (canonicalSchedule) -> {
            resolveScacCode().accept(canonicalSchedule);
            resolveVoyageNumber().accept(canonicalSchedule);
            resolveDocumentDate().accept(canonicalSchedule);
            resolvePortsObject().accept(canonicalSchedule);
        };
    }

    private Consumer<CanonicalSchedule> resolveScacCode() {
        return (canonicalSchedule) -> {
            Optional<NetworkParticipant> networkParticipantOptional = networkParticipantServiceImpl.getByScacCode(canonicalSchedule.getScacCode());
            networkParticipantOptional.ifPresent((NetworkParticipant networkParticipant) -> {
                resolveNetworkParticipantId().accept(canonicalSchedule, networkParticipant);
                resolveCarrierId().accept(canonicalSchedule, networkParticipant);
            });
        };
    }

    private BiConsumer<CanonicalSchedule, NetworkParticipant> resolveNetworkParticipantId() {
        return ((canonicalSchedule, networkParticipant) -> {
           canonicalSchedule.setNetworkParticipantId(networkParticipant.getId());
        });
    }

    private BiConsumer<CanonicalSchedule, NetworkParticipant> resolveCarrierId() {
        return ((canonicalSchedule, networkParticipant) -> {
           networkParticipant.getIdentifier().forEach((Identifier identifier) -> {
               if (identifier.getType().equalsIgnoreCase(CARRIER_ID)) {
                   canonicalSchedule.setCarrierId(Integer.parseInt(identifier.getValue()));
               }
           });
        });
    }

    private Consumer<CanonicalSchedule> resolveVoyageNumber() {
        return (canonicalSchedule) -> {
            List<VoyageNumbers> voyageNumbers = canonicalSchedule.getVoyageNumbers();
            for (VoyageNumbers voyageNumber : voyageNumbers) {
                if (EdifactVoyageType.VOYAGE_NUMBER_TYPE.getAttribute().equalsIgnoreCase(voyageNumber.getVoyageType())) {
                    canonicalSchedule.setVoyageNumber(voyageNumber.getVoyageValue());
                } else if (EdifactVoyageType.ALTERNATE_VOYAGE_NUMBER_TYPE.getAttribute().equalsIgnoreCase(voyageNumber.getVoyageType())) {
                    canonicalSchedule.setAlternateVoyageNumber(voyageNumber.getVoyageValue());
                }
            }
        };
    }

    private Consumer<CanonicalSchedule> resolveDocumentDate() {
        return (canonicalSchedule) -> {
            DocumentDate documentDate = canonicalSchedule.getDocumentDate();
            canonicalSchedule.setDocumentTimestamp(resolveDate(documentDate.getDateValue()));
        };
    }

    private Consumer<CanonicalSchedule> resolvePortsObject() {
        return (canonicalSchedule) -> {
            List<Port> ports = canonicalSchedule.getPorts();
            ports.forEach(resolvePorts());
            ports.forEach(resolveUnLocCodes());
        };
    }

    private Consumer<Port> resolvePorts() {
        return (port) -> {
            List<Dates> dates = port.getDates();
            for (Dates date : dates) {
                if (EdifactDateType.ESTIMATED_ARRIVAL_DATE.getAttribute().equalsIgnoreCase(date.getDateType())) {
                    if (port.getActualArrivalIndicator() == null || !port.getActualArrivalIndicator()) {
                        port.setArrivalDate(resolveDate(date.getDateValue()));
                        port.setActualArrivalIndicator(false);
                    }
                } else if (EdifactDateType.ACTUAL_ARRIVAL_DATE.getAttribute().equalsIgnoreCase(date.getDateType())) {
                    port.setArrivalDate(resolveDate(date.getDateValue()));
                    port.setActualArrivalIndicator(true);
                } else if (EdifactDateType.ESTIMATED_DEPARTURE_DATE.getAttribute().equalsIgnoreCase(date.getDateType())) {
                    if (port.getActualDepartureIndicator() == null || !port.getActualDepartureIndicator()) {
                        port.setDepartureDate(resolveDate(date.getDateValue()));
                        port.setActualDepartureIndicator(false);
                    }
                } else if (EdifactDateType.ACTUAL_DEPARTURE_DATE.getAttribute().equalsIgnoreCase(date.getDateType())) {
                    port.setDepartureDate(resolveDate(date.getDateValue()));
                    port.setActualDepartureIndicator(true);
                }
            }
        };
    }

    private Consumer<Port> resolveUnLocCodes() {
        return (port) -> {
            Optional<Geography> geographyOptional = geographyService.getByLocationCode(port.getUnLocCode());
            geographyOptional.ifPresent((Geography geography) -> {
                port.setLocationId(geography.getLocationId());
            });
        };
    }

    private LocalDateTime resolveDate(String input) {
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
