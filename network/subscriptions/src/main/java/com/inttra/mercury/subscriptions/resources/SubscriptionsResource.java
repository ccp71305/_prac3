package com.inttra.mercury.subscriptions.resources;

import com.codahale.metrics.annotation.Timed;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.google.inject.Inject;
import com.inttra.mercury.dynamo.respository.exception.DBRecordNotFoundException;
import com.inttra.mercury.subscriptions.model.ContextCode;
import com.inttra.mercury.subscriptions.model.ModuleType;
import com.inttra.mercury.subscriptions.model.Subscription;
import com.inttra.mercury.subscriptions.service.SubscriptionsService;
import lombok.extern.java.Log;
import org.hibernate.validator.constraints.NotEmpty;

import javax.annotation.security.RolesAllowed;
import javax.inject.Singleton;
import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import javax.ws.rs.Consumes;
import javax.ws.rs.DELETE;
import javax.ws.rs.GET;
import javax.ws.rs.NotFoundException;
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
    @RolesAllowed({"NETWORK_ADMIN"})
    public Subscription createOrUpdate(@Valid Subscription subscription) {
        return subscriptionsService.createOrUpdate(subscription);
    }

    @GET
    @Timed
    @Path("/{moduleType}/{inttraCompanyId}")
    public Optional<Subscription> getSubscription(
        @PathParam("moduleType") @NotNull String module,
        @PathParam("inttraCompanyId") @NotNull Integer inttraCompanyId,
        @QueryParam("contextCode") @NotNull ContextCode contextCode) {
        ModuleType moduleType = ModuleType.fromCode(module);
        return subscriptionsService.findSubscriptionById(inttraCompanyId, moduleType, contextCode);
    }

    @DELETE
    @Timed
    @Path("/{moduleType}/{inttraCompanyId}")
    @RolesAllowed({"NETWORK_ADMIN"})
    public void deleteSubscription(
        @PathParam("moduleType") @NotNull ModuleType moduleType,
        @PathParam("inttraCompanyId") @NotNull Integer inttraCompanyId,
        @QueryParam("contextCode") @NotNull ContextCode contextCode) {

        try {
            subscriptionsService.deleteSubscriptionById(inttraCompanyId, moduleType, contextCode);
        } catch (DBRecordNotFoundException e) {
            throw new NotFoundException(e);
        }
    }

    @GET
    @Timed
    @Path("/{moduleType}")
    public List<Subscription> getSubscription(
        @PathParam("moduleType") @NotNull String module,
        @QueryParam("inttraCompanyIds") List<Integer> inttraCompanyIds,
        @QueryParam("contextCode") ContextCode contextCode) {
        ModuleType moduleType = ModuleType.fromCode(module);

        if(inttraCompanyIds != null && !inttraCompanyIds.isEmpty() && contextCode != null) {
            return subscriptionsService.findAllSubscriptions(inttraCompanyIds, moduleType, contextCode);
        }
        return subscriptionsService.findAllSubscriptions(moduleType);
    }
}
