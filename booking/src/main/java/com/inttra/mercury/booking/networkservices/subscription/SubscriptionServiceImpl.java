package com.inttra.mercury.booking.networkservices.subscription;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.inttra.mercury.booking.externalwrapper.guice.annotation.ExternalCall;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.networkservices.NetworkServiceClient;
import com.inttra.mercury.booking.networkservices.subscription.model.Subscription;
import com.inttra.mercury.config.ServiceDefinition;
import java.util.List;
import java.util.Optional;
import javax.ws.rs.core.GenericType;
import javax.ws.rs.core.MultivaluedHashMap;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Singleton
public class SubscriptionServiceImpl {

    private final NetworkServiceClient client;
    private final ServiceDefinition serviceDefinition;
    private final String NETWORK_SERVICE_KEY = "subscription";

    private final String MODULE_TYPE = "Booking";

    @Inject
    public SubscriptionServiceImpl(@Named(NETWORK_SERVICE_KEY) final ServiceDefinition serviceDefinition,
                                   final NetworkServiceClient client) {
        this.client = client;
        this.serviceDefinition = serviceDefinition;
    }

    @ExternalCall
    public Optional<Subscription> getSubscription(Integer inttraCompanyId, BookingState bookingState) throws  Exception {

        final MultivaluedHashMap<String, String> params = new MultivaluedHashMap<>();
        params.add("contextCode",bookingState.getContextCode());

        String serviceUri = serviceDefinition.getUri() + "/" + MODULE_TYPE + "/" + inttraCompanyId.toString();

        Subscription subscription = client.get(serviceUri,params,Subscription.class);
        return  Optional.ofNullable(subscription);

    }

    @ExternalCall
    public List<Subscription> getSubscriptions(List<Integer> inttraCompanyIds, BookingState bookingState) throws Exception {

        final MultivaluedHashMap<String, String> params = new MultivaluedHashMap<>();
        inttraCompanyIds.forEach(inttraCompanyId -> params.add("inttraCompanyIds",inttraCompanyId.toString()));
        params.add("contextCode",bookingState.getContextCode());
        String serviceUri = serviceDefinition.getUri() + "/" + MODULE_TYPE;
        return client.get(serviceUri,params,new GenericType<List<Subscription>>() {});
    }
}
