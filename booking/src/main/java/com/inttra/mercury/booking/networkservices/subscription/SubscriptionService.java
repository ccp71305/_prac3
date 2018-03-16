package com.inttra.mercury.booking.networkservices.subscription;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.inttra.mercury.booking.externalwrapper.guice.annotation.ExternalCall;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.networkservices.NetworkServiceClient;
import com.inttra.mercury.booking.networkservices.subscription.model.ContextCode;
import com.inttra.mercury.booking.networkservices.subscription.model.ModuleType;
import com.inttra.mercury.booking.networkservices.subscription.model.Subscription;
import com.inttra.mercury.config.ServiceDefinition;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import javax.ws.rs.core.GenericType;
import javax.ws.rs.core.MultivaluedHashMap;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Singleton
public class SubscriptionService{

    private final NetworkServiceClient client;
    private final ServiceDefinition serviceDefinition;
    private final String NETWORK_SERVICE_KEY = "subscription";

    @Inject
    public SubscriptionService(@Named(NETWORK_SERVICE_KEY) final ServiceDefinition serviceDefinition,
                               final NetworkServiceClient client) {
        this.client = client;
        this.serviceDefinition = serviceDefinition;
    }

    @ExternalCall
    public Optional<Subscription> getSubscription(Integer inttraCompanyId, BookingState bookingState) {

        ContextCode contextCode = ContextCode.getContextCodeFromBookingState(bookingState);
        final MultivaluedHashMap<String, ContextCode> params = new MultivaluedHashMap<>();
        params.add("contextCode",contextCode);

        String serviceUri = serviceDefinition.getUri() + "/" + ModuleType.Booking.toString() + "/" + inttraCompanyId.toString();

        Subscription subscription = client.get(serviceUri,params,Subscription.class);
        return  Optional.ofNullable(subscription);

    }

    @ExternalCall
    public List<Subscription> getSubscriptions(List<Integer> inttraCompanyIds, BookingState bookingState) {

        ContextCode contextCode = ContextCode.getContextCodeFromBookingState(bookingState);
        final MultivaluedHashMap<String, Object> params = new MultivaluedHashMap<>();
        inttraCompanyIds.forEach(inttraCompanyId -> params.add("inttraCompanyIds",inttraCompanyId));

        params.add("contextCode",contextCode);

        String serviceUri = serviceDefinition.getUri() + "/" + ModuleType.Booking.toString();
        List<Subscription> subscriptionList = client.get(serviceUri,params,new GenericType<List<Subscription>>() {});

        return Optional.ofNullable(subscriptionList).orElse(Collections.emptyList());
    }


}
