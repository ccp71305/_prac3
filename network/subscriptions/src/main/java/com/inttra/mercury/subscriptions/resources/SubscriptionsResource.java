package com.inttra.mercury.subscriptions.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.inttra.mercury.subscriptions.model.ActionType;
import com.inttra.mercury.subscriptions.model.ContextCode;
import com.inttra.mercury.subscriptions.model.ModuleType;
import com.inttra.mercury.subscriptions.model.Subscription;
import com.inttra.mercury.subscriptions.model.TargetType;
import com.inttra.mercury.subscriptions.service.SubscriptionsService;
import lombok.extern.java.Log;
import org.hibernate.validator.constraints.NotEmpty;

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
import java.util.List;
import java.util.Optional;

@Singleton
@Path("/subscription")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Log
public class SubscriptionsResource {

    private SubscriptionsService subscriptionsService;

    @Inject
    public SubscriptionsResource(SubscriptionsService subscriptionsService) {
        this.subscriptionsService = subscriptionsService;
    }

    @PUT
    @Timed
    @Path("/{moduleType}/{inttraCompanyId}")
    public Subscription createOrUpdate(
        @PathParam("moduleType") @NotNull ModuleType moduleType,
        @PathParam("inttraCompanyId") @NotNull Integer inttraCompanyId,
        @QueryParam("contextCode") @NotNull ContextCode contextCode,
        @QueryParam("targetType") @NotNull TargetType targetType,
        @QueryParam("actionType") @NotNull ActionType actionType) {

        return subscriptionsService.createOrUpdate(inttraCompanyId, moduleType, contextCode, targetType, actionType);

    }

    @DELETE
    @Timed
    @Path("/{moduleType}/{inttraCompanyId}")
    public void delete(
        @PathParam("moduleType") @NotNull ModuleType moduleType,
        @PathParam("inttraCompanyId") @NotNull Integer inttraCompanyId,
        @QueryParam("contextCode") @NotNull ContextCode contextCode) {

        subscriptionsService.deleteById(inttraCompanyId, moduleType, contextCode);
    }

    @GET
    @Timed
    @Path("/{moduleType}/{inttraCompanyId}")
    public Subscription getSubscription(
        @PathParam("moduleType") @NotNull ModuleType moduleType,
        @PathParam("inttraCompanyId") @NotNull Integer inttraCompanyId,
        @QueryParam("contextCode") @NotNull ContextCode contextCode,
        @QueryParam("targetType") Optional<TargetType> targetType) {

        if (targetType.isPresent()) {
            return subscriptionsService.getFilteredSubscriptionByTargetType(inttraCompanyId, moduleType, contextCode, targetType.get())
                .orElse(null);
        } else {
            return subscriptionsService.getFilteredSubscriptionByTargetType(inttraCompanyId, moduleType, contextCode)
                .orElse(null);
        }

    }

    @GET
    @Timed
    @Path("/{moduleType}")
    public List<Subscription> getSubscription(
        @PathParam("moduleType") @NotNull ModuleType moduleType,
        @QueryParam("inttraCompanyIds") @NotNull @NotEmpty List<Integer> inttraCompanyIds,
        @QueryParam("contextCode") @NotNull ContextCode contextCode) {

        return subscriptionsService.findAllSubscriptions(inttraCompanyIds, moduleType, contextCode);
    }

}
