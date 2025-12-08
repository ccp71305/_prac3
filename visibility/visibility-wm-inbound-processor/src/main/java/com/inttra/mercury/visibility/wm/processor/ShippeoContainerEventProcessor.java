package com.inttra.mercury.visibility.wm.processor;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.inject.Inject;
import com.inttra.mercury.messaging.model.MetaData;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEvent;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventSubmission;
import com.inttra.mercury.visibility.common.networkservices.participant.ParticipantService;
import com.inttra.mercury.visibility.common.networkservices.participant.model.NetworkParticipant;
import com.inttra.mercury.visibility.common.persistence.ContainerEventDao;
import com.inttra.mercury.visibility.common.processor.ProcessingConstants;
import com.inttra.mercury.visibility.inbound.processor.validator.ContainerEventValidator;
import com.inttra.mercury.visibility.wm.config.PremiumEventProvider;
import com.inttra.mercury.visibility.wm.config.VisibilityWMEventApplicationConfig;
import com.inttra.mercury.visibility.wm.model.WatermillMessageType;
import lombok.extern.slf4j.Slf4j;

import java.util.Collections;
import java.util.Map;
import java.util.Optional;

@Slf4j
public class ShippeoContainerEventProcessor implements MessageTypeProcessor {

    private static final String SHIPPEO = "SHIPPEO";
    private final ContainerEventValidator containerEventValidator;
    private final ContainerEventDao containerEventDao;
    private final ObjectMapper objectMapper;
    private final ParticipantService participantService;
    private final VisibilityWMEventApplicationConfig visibilityWMEventApplicationConfig;

    @Inject
    public ShippeoContainerEventProcessor(ContainerEventValidator containerEventValidator,
                                          ContainerEventDao containerEventDao,
                                          ObjectMapper objectMapper,
                                          ParticipantService participantService,
                                          VisibilityWMEventApplicationConfig visibilityWMEventApplicationConfig) {
        this.containerEventValidator = containerEventValidator;
        this.containerEventDao = containerEventDao;
        this.objectMapper = objectMapper;
        this.participantService = participantService;
        this.visibilityWMEventApplicationConfig = visibilityWMEventApplicationConfig;
    }

    @Override
    public Map<String, String> transformAndProcess(String payload, MetaData metaData) throws Exception {

        log.info("Processing ShippeoContainerEvent message");
        ContainerEventSubmission containerEventSubmission = objectMapper.readValue(payload, ContainerEventSubmission.class);
        // Handle Shippeo-specific recipient resolution
        if (SHIPPEO.equals(containerEventSubmission.getProvider())
                && containerEventSubmission.getRecipients() != null
                && !containerEventSubmission.getRecipients().isEmpty()) {

            Optional<String> agencyId = containerEventSubmission.getRecipients().stream().findFirst();
            Optional<PremiumEventProvider> premiumEventProvider = visibilityWMEventApplicationConfig
                    .getPremiumEventProviders()
                    .stream()
                    .filter(provider -> SHIPPEO.equals(provider.getName()))
                    .findFirst();

            if (premiumEventProvider.isPresent()) {
                Optional<NetworkParticipant> participant = participantService.resolveInboundAliasByOwnerId(
                        Integer.parseInt(premiumEventProvider.get().getOwnerNetworkParticipateId()),
                        agencyId.orElse(""));
                participant.ifPresent(value ->
                        containerEventSubmission.setRecipients(Collections.singleton(value.getInttraCompanyId())));
            }
        }

        // Validate and save container event
        ContainerEvent containerEvent = containerEventValidator.validate(containerEventSubmission);
        Map<String, String> tokens = ProcessingConstants.buildContainerEventTokens(containerEvent);
        containerEvent.setMetaData(metaData);
        containerEvent = containerEventDao.save(containerEvent);
        tokens.putIfAbsent("containerEventId", containerEvent.getHashKey());

        log.info("Successfully processed ShippeoContainerEvent with containerEventId: {}", containerEvent.getHashKey());
        return tokens;
    }

    @Override
    public WatermillMessageType getMessageType() {
        return WatermillMessageType.SHIPPEO_CONTAINER_EVENT;
    }
}

