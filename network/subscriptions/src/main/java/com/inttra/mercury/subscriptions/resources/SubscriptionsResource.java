package com.inttra.mercury.subscriptions.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.dynamo.respository.exception.DBRecordNotFoundException;
import com.inttra.mercury.subscriptions.model.ModuleType;
import com.inttra.mercury.subscriptions.model.Subscription;
import com.inttra.mercury.subscriptions.service.SubscriptionsService;
import lombok.extern.java.Log;

import javax.annotation.security.RolesAllowed;
import javax.inject.Singleton;
import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import javax.ws.rs.Consumes;
import javax.ws.rs.DELETE;
import javax.ws.rs.GET;
import javax.ws.rs.NotFoundException;
import javax.ws.rs.POST;
import javax.ws.rs.PUT;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.SecurityContext;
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
    public Subscription createOrUpdate(@Context SecurityContext secContxt, @Valid Subscription subscription) {
        InttraPrincipal actor = (InttraPrincipal) secContxt.getUserPrincipal();
        return subscriptionsService.inSecureCreateOrUpdate(actor, subscription);
    }

    @POST
    @Timed
    @Path("/updateStatus/{hashKey}/{activeFlag}")
    public Subscription updateStatus(@Context SecurityContext securityContext, @PathParam("hashKey") String hashKey,
                                     @PathParam("activeFlag") String activeFlag) {
        InttraPrincipal actor = (InttraPrincipal) securityContext.getUserPrincipal();
        try {
            return subscriptionsService.removeSecureActions(
                    subscriptionsService.updateActiveFlag(actor, hashKey, Boolean.parseBoolean(activeFlag))
            );
        }
        catch (DBRecordNotFoundException ex) {
            throw new NotFoundException(ex);
        }
    }

    @GET
    @Timed
    @Path("/{moduleType}")
    public List<Subscription> getModuleSubscriptions(@PathParam("moduleType") @NotNull String module) {
        ModuleType moduleType = ModuleType.fromCode(module);
        return subscriptionsService.removeSecureActions(
                subscriptionsService.findAllSubscriptions(moduleType)
        );
    }

    @GET
    @Timed
    @Path("/{moduleType}/{inttraCompanyId}")
    public List<Subscription> getSubscription(@PathParam("moduleType") @NotNull String module, 
                                              @PathParam("inttraCompanyId") Integer inttraCompanyId,
                                              @QueryParam("includeInactive") Boolean includeInactive) {
        ModuleType moduleType = ModuleType.fromCode(module);
        return subscriptionsService.removeSecureActions(
                subscriptionsService.findSubscription(inttraCompanyId, moduleType,
                        includeInactive != null && includeInactive)
        );
    }

    @DELETE
    @Timed
    @Path("/{hashKey}")
    @RolesAllowed({"NETWORK_ADMIN"})
    public void deleteSubscription(
        @PathParam("hashKey") @NotNull String hashKey) {
        try {
            subscriptionsService.deleteSubscriptionById(hashKey);
        } catch (DBRecordNotFoundException e) {
            throw new NotFoundException(e);
        }
    }

    @GET
    @Timed
    @Path("/subscription/{hashKey}")
    public Subscription findByHashKey(@PathParam("hashKey") @NotNull String hashKey) {
	    Optional<Subscription> subscription =  subscriptionsService.findByHashKey(hashKey);
	    if (subscription.isPresent()) {
	        return subscriptionsService.removeSecureActions(subscription.get());
        }
	    throw new NotFoundException(hashKey);
    }

    @PUT
    @Timed
    @Path("/secure")
    @RolesAllowed({"NETWORK_ADMIN"})
    public Subscription secureSave(@Context SecurityContext secContxt,
                                         Subscription subscription) {
        InttraPrincipal actor = (InttraPrincipal) secContxt.getUserPrincipal();
        return subscriptionsService.secureCreateOrUpdate(actor, subscription);
    }

    @GET
    @Timed
    @Path("/secure/subscription/{hashKey}")
    @RolesAllowed({"NETWORK_ADMIN"})
    public Subscription secureGetByHash(@PathParam("hashKey") @NotNull String hashKey) {
        return subscriptionsService.secureGet(hashKey);
    }

    @GET
    @Timed
    @Path("/secure/{moduleType}")
    public List<Subscription> secureGetModuleSubscriptions(@PathParam("moduleType") @NotNull String module) {
        ModuleType moduleType = ModuleType.fromCode(module);
        return subscriptionsService.findAllSubscriptions(moduleType);
    }

    @GET
    @Timed
    @Path("/secure/{moduleType}/{inttraCompanyId}")
    public List<Subscription> secureGetSubscription(@PathParam("moduleType") @NotNull String module,
                                                    @PathParam("inttraCompanyId") Integer inttraCompanyId,
                                                    @QueryParam("includeInactive") Boolean includeInactive) {
        ModuleType moduleType = ModuleType.fromCode(module);
        return subscriptionsService.findSubscription(inttraCompanyId, moduleType,
                        includeInactive != null && includeInactive);
    }
}
