package com.inttra.mercury.subscriptions.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.inttra.mercury.subscriptions.model.ContextCode;
import com.inttra.mercury.subscriptions.model.Subscription;
import com.inttra.mercury.subscriptions.persistence.SubscriptionsDao;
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
    public Subscription create(
        @PathParam("inttraCompanyId") int inttraCompanyId,
        @QueryParam("contextCode") ContextCode contextCode) {

        return null;
    }

    @DELETE
    @Timed
    @Path("/{inttraCompanyId}")
    public void delete(
        @PathParam("inttraCompanyId") int inttraCompanyId,
        @QueryParam("contextCode") ContextCode contextCode) {

        subscriptionsDao.deleteSubscription(inttraCompanyId, contextCode);
    }

    @GET
    @Timed
    @Path("/{inttraCompanyId}")
    public Subscription getSubscription(
        @PathParam("inttraCompanyId") int inttraCompanyId,
        @QueryParam("contextCode") ContextCode contextCode) {

        return subscriptionsDao.getSubscription(inttraCompanyId, contextCode);
    }

}
