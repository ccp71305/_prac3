package com.inttra.mercury.booking.outbound.services;

import com.inttra.mercury.booking.config.BookingConfig;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.networkservices.subscription.model.Subscription;
import com.inttra.mercury.booking.networkservices.subscription.model.SubscriptionAction;
import com.inttra.mercury.booking.outbound.model.EnrichedAttributes;
import com.inttra.mercury.booking.util.AWSSupport;
import com.inttra.mercury.booking.util.Json;
import com.inttra.mercury.booking.util.MetaData;
import java.awt.*;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;
import javax.inject.Inject;
import javax.inject.Singleton;
import lombok.extern.slf4j.Slf4j;

@Singleton
@Slf4j
public class OutboundService {

    private EnrichmentService enrichmentService;
    private SubscriptionService subscriptionService;
    private TransformerRouterService transformerRouterService;


    @Inject
    public OutboundService(EnrichmentService enrichmentService, SubscriptionService subscriptionService, TransformerRouterService transformerRouterService) {
        this.enrichmentService = enrichmentService;
        this.subscriptionService = subscriptionService;
        this.transformerRouterService = transformerRouterService;
    }

    public void processBookingOutbound(
        Contract inputContract, EnrichedAttributes enrichedAttributes) {
        CompletableFuture.runAsync(() -> {
            try {
                process(inputContract,enrichedAttributes);
            } catch (Exception e) {
                log.error(e.getMessage());
            }
        });
    }

    private void process(
        Contract inputContract, EnrichedAttributes enrichedAttributes) throws Exception {

        // enrich contract
        log.info("outbound enrichment");
        enrichmentService.contractEnrichment(inputContract,enrichedAttributes);


        // get subscriptions
        log.info("Fetch Subscriptions");
        List<Subscription> subscriptionList = subscriptionService.getSubscriptions(inputContract);
        List<SubscriptionAction> tranformerActions = subscriptionList.stream()
            .map(Subscription::getActions)
            .flatMap(Collection::stream)
            .filter(action -> action.getTargetType().equalsIgnoreCase("IntegrationProfileFormat"))
            .collect(Collectors.toList());

        // send to Transformer
        log.info("send to transformer");
         transformerRouterService.sendToTransformer(inputContract,tranformerActions);

    }


}
