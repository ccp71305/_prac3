package com.inttra.mercury.visibility.inbound.validator;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.messaging.model.MetaData;
import com.inttra.mercury.visibility.common.logging.EventLogHandler;
import com.inttra.mercury.visibility.common.networkservices.participant.ParticipantService;
import com.inttra.mercury.visibility.common.networkservices.participant.model.NetworkParticipant;
import com.inttra.mercury.visibility.inbound.exception.CargoVisibilityPermissionException;
import com.inttra.mercury.visibility.inbound.model.cargo.visibility.CargoVisibilityRequest;
import jakarta.inject.Inject;
import lombok.extern.slf4j.Slf4j;

import java.util.HashMap;
import java.util.Optional;

/**
 * Validator for cargo visibility requests
 */
@Slf4j
public class CargoVisibilityValidator {

    private static final int MAX_REFERENCE_LENGTH = 35;

    private final ParticipantService participantService;

    @Inject
    public CargoVisibilityValidator(ParticipantService participantService) {
        this.participantService = participantService;
    }

    /**
     * Validate that the user has cargo visibility permission
     */
    public void validatePermission(InttraPrincipal actor, MetaData metaData) {

    }
}

