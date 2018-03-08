package com.inttra.mercury.subscriptions.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.inttra.mercury.dynamo.respository.id.DynamoDBId;
import com.inttra.mercury.subscriptions.model.Action;
import com.inttra.mercury.subscriptions.model.ActionType;
import com.inttra.mercury.subscriptions.model.ContextCode;
import com.inttra.mercury.subscriptions.model.ModuleType;
import com.inttra.mercury.subscriptions.model.Subscription;
import com.inttra.mercury.subscriptions.model.SubscriptionId;
import com.inttra.mercury.subscriptions.model.TargetType;
import com.inttra.mercury.subscriptions.persistence.SubscriptionsDao;
import com.inttra.mercury.util.CollectionSupport;
import lombok.extern.java.Log;

import javax.inject.Singleton;
import javax.ws.rs.Consumes;
import javax.ws.rs.DELETE;
import javax.ws.rs.GET;
import javax.ws.rs.PUT;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.MediaType;
import java.util.List;

@Singleton
@Path("/subscription")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Log
public class SubscriptionsResource {
    private final SubscriptionsDao subscriptionsDao;

    @Inject
    public SubscriptionsResource(SubscriptionsDao subscriptionsDao) {
        this.subscriptionsDao = subscriptionsDao;
    }

    @PUT
    @Timed
    @Path("/{inttraCompanyId}")
    public Subscription createOrUpdate(
        @PathParam("inttraCompanyId") int inttraCompanyId,
        @QueryParam("contextCode") ContextCode contextCode) {

        final Subscription subscription = Subscription
            .builder()
            .subscriptionId(
                new SubscriptionId(inttraCompanyId, ModuleType.Booking, contextCode, TargetType.CARGO_TYPE)
            ).actions(
                CollectionSupport.list(
                    new Action(TargetType.CARGO_TYPE, ActionType.EMAIL)
                )
            ).build();

        return subscriptionsDao.save(subscription);
    }

    @DELETE
    @Timed
    @Path("/{inttraCompanyId}")
    public void delete(
        @PathParam("inttraCompanyId") int inttraCompanyId,
        @QueryParam("contextCode") ContextCode contextCode) {

        subscriptionsDao.deleteSubscription(inttraCompanyId, ModuleType.Booking, contextCode);
    }

    @GET
    @Timed
    @Path("/{inttraCompanyId}")
    public Subscription getSubscription(
        @PathParam("inttraCompanyId") int inttraCompanyId,
        @QueryParam("contextCode") ContextCode contextCode) {

        final DynamoDBId id = new SubscriptionId(inttraCompanyId, ModuleType.Booking, ContextCode.BK_REQUEST, TargetType.CARGO_TYPE);

        List<Subscription> l1 = subscriptionsDao.findSubscription(inttraCompanyId, ModuleType.Booking, ContextCode.BK_REQUEST);
        log.info(l1.toString());

        List<Subscription> l2 = subscriptionsDao.findSubscription(inttraCompanyId, ModuleType.Booking);
        log.info(l2.toString());

        subscriptionsDao.deleteSubscription(inttraCompanyId, ModuleType.Booking, ContextCode.BK_REQUEST);

        Subscription s = subscriptionsDao.findOne(id);
        return s;
    }

}
