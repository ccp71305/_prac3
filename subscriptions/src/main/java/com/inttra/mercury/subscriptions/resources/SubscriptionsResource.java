package com.inttra.mercury.subscriptions.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.inttra.mercury.subscriptions.model.Action;
import com.inttra.mercury.subscriptions.model.SubscriptionQuery;
import com.inttra.mercury.subscriptions.persistence.mapper.SubscriptionsDao;
import lombok.extern.java.Log;

import javax.inject.Singleton;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import java.util.List;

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

    @GET
    @Path("/search")
    @Timed
    public List<Action> searchSubscriptions(@QueryParam("participantIds") List<Integer> participantIds, @QueryParam("contextEvent") String contextEvent) {
        return persistenceLayer.findSubscription(new SubscriptionQuery(participantIds, contextEvent));
    }
}
