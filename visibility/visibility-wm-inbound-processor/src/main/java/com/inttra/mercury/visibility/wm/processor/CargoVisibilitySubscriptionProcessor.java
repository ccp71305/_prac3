package com.inttra.mercury.visibility.wm.processor;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.inject.Inject;
import com.inttra.mercury.cargo.visibility.model.CargoVisibilitySubscription;
import com.inttra.mercury.cargo.visibility.model.SubscriptionState;
import com.inttra.mercury.messaging.model.MetaData;
import com.inttra.mercury.visibility.common.processor.ProcessingConstants;
import com.inttra.mercury.visibility.wm.dao.CargoVisibilitySubscriptionDao;
import com.inttra.mercury.visibility.wm.model.CargoVisibilityReference;
import com.inttra.mercury.visibility.wm.model.CargoVisibilitySubscriptionResponse;
import com.inttra.mercury.visibility.wm.model.WatermillMessageType;
import lombok.extern.slf4j.Slf4j;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Slf4j
public class CargoVisibilitySubscriptionProcessor implements MessageTypeProcessor {

    public static final String ACKNOWLEDGED = "MESSAGE_TYPE_SUBSCRIPTION_RESPONSE_ACKNOWLEDGED";
    public static final String REJECTED = "MESSAGE_TYPE_SUBSCRIPTION_RESPONSE_REJECTED";
    private final ObjectMapper objectMapper;
    private final CargoVisibilitySubscriptionDao subscriptionDao;

    @Inject
    public CargoVisibilitySubscriptionProcessor(ObjectMapper objectMapper, CargoVisibilitySubscriptionDao subscriptionDao) {
        this.objectMapper = objectMapper;
        this.subscriptionDao = subscriptionDao;
    }

    @Override
    public Map<String, String> transformAndProcess(String payload, MetaData metaData) throws Exception {
        log.info("Processing CargoVisibilitySubscription message");
        Map<String, String> tokens = new HashMap<>();
        CargoVisibilitySubscriptionResponse cargoVisibilitySubscription = objectMapper.readValue(payload, CargoVisibilitySubscriptionResponse.class);
        if (cargoVisibilitySubscription != null && cargoVisibilitySubscription.getClientReference() != null) {
            Optional<CargoVisibilitySubscription> subscription = subscriptionDao.findById(cargoVisibilitySubscription.getClientReference());
            subscription.ifPresent(visibilitySubscription -> {
                visibilitySubscription.setSubscriptionReference(visibilitySubscription.getSubscriptionReference());
                if (ACKNOWLEDGED.equalsIgnoreCase(cargoVisibilitySubscription.getType())) {
                    visibilitySubscription.setState(SubscriptionState.APPROVED);
                } else if (REJECTED.equalsIgnoreCase(cargoVisibilitySubscription.getType())) {
                    visibilitySubscription.setState(SubscriptionState.REJECTED);
                }

                if (cargoVisibilitySubscription.getResponseReason() != null && !cargoVisibilitySubscription.getResponseReason().isEmpty()) {
                    visibilitySubscription.setResponseReason(cargoVisibilitySubscription.getResponseReason());
                    visibilitySubscription.setState(SubscriptionState.REJECTED);
                }
                visibilitySubscription.setSubscriptionReference(cargoVisibilitySubscription.getSubscriptionReference());
                visibilitySubscription.setModifiedOn(new Date());
                subscriptionDao.save(visibilitySubscription);
            });
            tokens.put("messageType", WatermillMessageType.CARGO_VISIBILITY_SUBSCRIPTION.getDescription());
            tokens.put("clientReference", cargoVisibilitySubscription.getClientReference());
            tokens.put("subscriptionReference", cargoVisibilitySubscription.getSubscriptionReference());
            Optional<CargoVisibilityReference> reference = cargoVisibilitySubscription.getReferences()
                    .stream()
                    .filter(cargoVisibilityReference -> "REFERENCE_TYPE_CARRIER_BOOKING_NUMBER".equalsIgnoreCase(cargoVisibilityReference.getReferenceType())
                            && cargoVisibilityReference.getReferenceValue() != null)
                    .findFirst();
            reference.ifPresent(value -> tokens.put(ProcessingConstants.CARRIER_BK_REF, value.getReferenceValue()));
        }

        return tokens;
    }

    @Override
    public WatermillMessageType getMessageType() {
        return WatermillMessageType.CARGO_VISIBILITY_SUBSCRIPTION;
    }
}

