package com.inttra.mercury.oceanschedules.process.inbound.resolver;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.oceanschedules.process.common.networkservices.geography.GeographyService;
import com.inttra.mercury.oceanschedules.process.common.networkservices.geography.model.Geography;
import com.inttra.mercury.oceanschedules.process.common.networkservices.participant.NetworkParticipantServiceImpl;
import com.inttra.mercury.oceanschedules.process.common.networkservices.participant.model.Identifier;
import com.inttra.mercury.oceanschedules.process.common.networkservices.participant.model.NetworkParticipant;
import com.inttra.mercury.oceanschedules.process.inbound.models.CanonicalPort;
import com.inttra.mercury.oceanschedules.process.inbound.models.CanonicalSchedule;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

/**
 * Resolves Json from Contivo into fields needed for Canonical Schedule Object
 */
@Singleton
@Slf4j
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
            if (!Strings.isNullOrEmpty(canonicalSchedule.getScacCode())) {
                try {
                    Optional<NetworkParticipant> networkParticipantOptional = networkParticipantServiceImpl.getByScacCode(canonicalSchedule.getScacCode());
                    networkParticipantOptional.ifPresent((NetworkParticipant networkParticipant) -> {
                        canonicalSchedule.setNetworkParticipantId(networkParticipant.getId());
                        canonicalSchedule.setCompanyName(networkParticipant.getName());
                        networkParticipant.getIdentifier().forEach((Identifier identifier) -> {
                            if (identifier.getType().equalsIgnoreCase(CARRIER_ID)) {
                                canonicalSchedule.setCarrierId(Integer.parseInt(identifier.getValue()));
                            }
                        });
                    });
                } catch (Exception e) {
                    log.error("Error retrieving Network Participant from network services", e);
                    throw e;
                }
            }
        };
    }

    private Consumer<CanonicalSchedule> resolvePortsObject() {
        return (canonicalSchedule) -> {
            if (canonicalSchedule.getPorts() != null) {
                List<CanonicalPort> ports = canonicalSchedule.getPorts();
                ports.forEach(resolveUnLocCodes());
            }
        };
    }

    private Consumer<CanonicalPort> resolveUnLocCodes() {
        return (port) -> {
            if (!Strings.isNullOrEmpty(port.getUnLocCode())) {
                try {
                    Optional<Geography> geographyOptional = geographyService.getByLocationCode(port.getUnLocCode());
                    geographyOptional.ifPresent((Geography geography) -> {
                        port.setLocationId(geography.getLocationId());
                        port.setName(geography.getLocationName());
                    });
                } catch (Exception e) {
                    log.error("Error retrieving Geography from network services", e);
                    throw e;
                }
            }
        };
    }
}
