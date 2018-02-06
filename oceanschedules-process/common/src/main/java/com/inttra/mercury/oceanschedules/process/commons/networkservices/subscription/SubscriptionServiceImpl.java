package com.inttra.mercury.oceanschedules.process.commons.networkservices.subscription;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.inttra.mercury.oceanschedules.process.commons.externalwrapper.guice.annotation.ExternalCall;
import com.inttra.mercury.oceanschedules.process.commons.networkservices.NetworkServiceClient;
import com.inttra.mercury.oceanschedules.process.commons.networkservices.subscription.model.Subscription;
import com.inttra.mercury.oceanschedules.process.commons.networkservices.subscription.model.SubscriptionRequest;
import com.inttra.mercury.oceanschedules.process.commons.networkservices.subscription.model.SubscriptionsResponse;
import lombok.extern.slf4j.Slf4j;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static java.util.Arrays.asList;

@Slf4j
@Singleton
public class SubscriptionServiceImpl implements SubscriptionService {

    private final NetworkServiceClient client;
    private final String path;

    @Inject
    public SubscriptionServiceImpl(@Named(PATH_KEY) final String path,
                                   final NetworkServiceClient client) {
        this.client = client;
        this.path = path;
    }

    @Override
    @ExternalCall
    public List<Subscription> findSubscriptions(final String contextCode, final Integer... participants) {
        final SubscriptionRequest request = SubscriptionRequest.builder()
                .participantIds(asList(participants))
                .contextCode(contextCode)
                .build();

        final SubscriptionsResponse response = client.post(path, request, SubscriptionsResponse.class);
        return Optional.ofNullable(response)
                .map(SubscriptionsResponse::getSubscriptions)
                .orElse(Collections.emptyList());
    }

}
