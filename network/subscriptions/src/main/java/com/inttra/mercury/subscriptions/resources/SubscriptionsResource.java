package com.inttra.mercury.subscriptions.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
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
import javax.validation.constraints.NotNull;
import javax.ws.rs.Consumes;
import javax.ws.rs.DELETE;
import javax.ws.rs.GET;
import javax.ws.rs.PUT;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.MediaType;
import java.util.stream.Collectors;

@Singleton
@Path("/subscription")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Log
public class SubscriptionsResource {

    private SubscriptionsDao subscriptionsDao;

    @Inject
    public SubscriptionsResource(SubscriptionsDao subscriptionsDao) {
        this.subscriptionsDao = subscriptionsDao;
    }

    @PUT
    @Timed
    @Path("/{inttraCompanyId}")
    public Subscription createOrUpdate(
        @PathParam("inttraCompanyId") @NotNull Integer inttraCompanyId,
        @QueryParam("contextCode") @NotNull ContextCode contextCode) {

        final Subscription subscription = Subscription
            .builder()
            .subscriptionId(
                new SubscriptionId(inttraCompanyId, ModuleType.Booking, contextCode)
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
        @PathParam("inttraCompanyId") @NotNull Integer inttraCompanyId,
        @QueryParam("contextCode") @NotNull ContextCode contextCode) {

        final SubscriptionId id = new SubscriptionId(inttraCompanyId, ModuleType.Booking, ContextCode.BK_REQUEST);
        subscriptionsDao.deleteById(id);
    }

    @GET
    @Timed
    @Path("/{inttraCompanyId}")
    public Subscription getSubscription(
        @PathParam("inttraCompanyId") @NotNull Integer inttraCompanyId,
        @QueryParam("contextCode") @NotNull ContextCode contextCode) {

        final SubscriptionId id = new SubscriptionId(inttraCompanyId, ModuleType.Booking, ContextCode.BK_REQUEST);
        return subscriptionsDao.findOne(id).orElse(null);
    }

    @GET
    @Timed
    @Path("/{inttraCompanyId}")
    public Subscription getSubscription(
        @PathParam("inttraCompanyId") @NotNull Integer inttraCompanyId,
        @QueryParam("contextCode") @NotNull ContextCode contextCode,
        @QueryParam("targetType") @NotNull TargetType targetType) {

        final SubscriptionId id = new SubscriptionId(inttraCompanyId, ModuleType.Booking, ContextCode.BK_REQUEST);
        return subscriptionsDao.findOne(id)
            .map(s -> {
                s.setActions(s.getActions()
                    .stream()
                    .filter(a -> a.getTargetType().equals(targetType))
                    .collect(Collectors.toList()));
                return s;
            }).orElse(null);
    }

}
