package com.inttra.mercury.visibility.inbound.service;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.booking.util.Json;
import com.inttra.mercury.messaging.model.MetaData;
import com.inttra.mercury.messaging.sqs.SQSClient;
import com.inttra.mercury.visibility.common.logging.EventLogHandler;
import com.inttra.mercury.visibility.common.networkservices.participant.ParticipantService;
import com.inttra.mercury.visibility.common.networkservices.participant.model.NetworkParticipant;
import com.inttra.mercury.visibility.common.service.S3WorkspaceService;
import com.inttra.mercury.visibility.inbound.config.VisibilityInboundApplicationConfig;
import com.inttra.mercury.visibility.inbound.model.cargo.visibility.CargoVisibilityBatchResponse;
import com.inttra.mercury.visibility.inbound.model.cargo.visibility.CargoVisibilityReference;
import com.inttra.mercury.visibility.inbound.model.cargo.visibility.CargoVisibilityReferenceType;
import com.inttra.mercury.visibility.inbound.model.cargo.visibility.CargoVisibilityRequest;
import com.inttra.mercury.visibility.inbound.model.cargo.visibility.CargoVisibilityResponse;
import com.inttra.mercury.visibility.inbound.model.cargo.visibility.CargoVisibilitySubscription;
import com.inttra.mercury.visibility.inbound.model.cargo.visibility.SubscriptionState;
import com.inttra.mercury.visibility.inbound.util.CsvParserUtil;
import com.inttra.mercury.visibility.inbound.validator.CargoVisibilityValidator;
import jakarta.inject.Inject;
import lombok.extern.slf4j.Slf4j;

import java.io.InputStream;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Service for handling cargo visibility business logic
 */
@Slf4j
public class CargoVisibilityService {

    @Inject
    public CargoVisibilityService() {

    }

    /**
     * Process JSON bulk submission
     */
    public CargoVisibilityBatchResponse processJsonSubmission(List<CargoVisibilityRequest> requests,
                                                              InttraPrincipal actor) {
        return CargoVisibilityBatchResponse.builder().build();
    }

    /**
     * Process CSV submission
     */
    public CargoVisibilityBatchResponse processCsvSubmission(InputStream inputStream,
                                                        InttraPrincipal actor) throws Exception {

        return CargoVisibilityBatchResponse.builder().build();
    }
}

