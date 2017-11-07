package com.inttra.mercury.subscriptions.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.inttra.mercury.subscriptions.model.Subscription;
import com.inttra.mercury.subscriptions.model.SubscriptionQuery;
import com.inttra.mercury.subscriptions.model.Subscriptions;
import com.inttra.mercury.subscriptions.persistence.SubscriptionsDao;
import lombok.extern.java.Log;

import javax.annotation.security.RolesAllowed;
import javax.inject.Singleton;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;

@Singleton
@Path("/subscriptions")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Log
public class SubscriptionsResource {
    private final SubscriptionsDao persistenceLayer;

    @Inject
    public SubscriptionsResource(SubscriptionsDao persistenceLayer) {
        this.persistenceLayer = persistenceLayer;
    }

    @POST
    @Timed
    @Path("/search")
    public Subscriptions searchSubscriptions(SubscriptionQuery query) {
        return new Subscriptions(persistenceLayer.find(query));
    }

    @GET
    @Timed
    @Path("/{subscriptionId}")
    public Subscription getSubscriptionById(@PathParam("subscriptionId") int subscriptionId) {
        return persistenceLayer.getSubscriptionById(subscriptionId);
    }
}
