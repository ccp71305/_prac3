package com.inttra.mercury.oceanschedules.process.inbound.resolver;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.oceanschedules.process.common.networkservices.geography.GeographyService;
import com.inttra.mercury.oceanschedules.process.common.networkservices.geography.model.Geography;
import com.inttra.mercury.oceanschedules.process.common.networkservices.participant.NetworkParticipantServiceImpl;
import com.inttra.mercury.oceanschedules.process.common.networkservices.participant.model.Identifier;
import com.inttra.mercury.oceanschedules.process.common.networkservices.participant.model.NetworkParticipant;
import com.inttra.mercury.oceanschedules.process.inbound.models.CanonicalSchedule;
import com.inttra.mercury.oceanschedules.process.inbound.models.Port;

import java.util.List;
import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

/**
 * Resolves Json from Contivo into fields needed for Canonical Schedule Object
 */
@Singleton
public class CanonicalScheduleResolver {

    private final NetworkParticipantServiceImpl networkParticipantServiceImpl;
    private final GeographyService geographyService;
    private static final String CARRIER_ID = "carrierId";

    @Inject
    public CanonicalScheduleResolver(NetworkParticipantServiceImpl networkParticipantServiceImpl, GeographyService geographyService) {
        this.networkParticipantServiceImpl = networkParticipantServiceImpl;
        this.geographyService = geographyService;
    }

    public Consumer<CanonicalSchedule> resolveCanonicalSchedule() {
        return (canonicalSchedule) -> {
            resolveScacCode().accept(canonicalSchedule);
            resolvePortsObject().accept(canonicalSchedule);
        };
    }

    private Consumer<CanonicalSchedule> resolveScacCode() {
        return (canonicalSchedule) -> {
            if (canonicalSchedule.getScacCode() != null) {
                Optional<NetworkParticipant> networkParticipantOptional = networkParticipantServiceImpl.getByScacCode(canonicalSchedule.getScacCode());
                networkParticipantOptional.ifPresent((NetworkParticipant networkParticipant) -> {
                    canonicalSchedule.setNetworkParticipantId(networkParticipant.getId());
                    networkParticipant.getIdentifier().forEach((Identifier identifier) -> {
                        if (identifier.getType().equalsIgnoreCase(CARRIER_ID)) {
                            canonicalSchedule.setCarrierId(Integer.parseInt(identifier.getValue()));
                        }
                    });
                });
            }
        };
    }

    private Consumer<CanonicalSchedule> resolvePortsObject() {
        return (canonicalSchedule) -> {
            if (canonicalSchedule.getPorts() != null) {
                List<Port> ports = canonicalSchedule.getPorts();
                ports.forEach(resolveUnLocCodes());
            }
        };
    }

    private Consumer<Port> resolveUnLocCodes() {
        return (port) -> {
            if (port.getUnLocCode() != null) {
                Optional<Geography> geographyOptional = geographyService.getByLocationCode(port.getUnLocCode());
                geographyOptional.ifPresent((Geography geography) -> {
                    port.setLocationId(geography.getLocationId());
                });
            }
        };
    }
}
