package com.inttra.mercury.subscriptions.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.inttra.mercury.dynamo.respository.id.DynamoHashKey;
import com.inttra.mercury.subscriptions.model.Action;
import com.inttra.mercury.subscriptions.model.ActionType;
import com.inttra.mercury.subscriptions.model.ContextCode;
import com.inttra.mercury.subscriptions.model.ModuleType;
import com.inttra.mercury.subscriptions.model.Subscription;
import com.inttra.mercury.subscriptions.model.SubscriptionId;
import com.inttra.mercury.subscriptions.model.TargetType;
import com.inttra.mercury.subscriptions.persistence.SubscriptionsDao;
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
    @Path("/{moduleType}/{inttraCompanyId}")
    public Subscription createOrUpdate(
        @PathParam("moduleType") @NotNull ModuleType moduleType,
        @PathParam("inttraCompanyId") @NotNull Integer inttraCompanyId,
        @QueryParam("contextCode") @NotNull ContextCode contextCode,
        @QueryParam("targetType") @NotNull TargetType targetType,
        @QueryParam("actionType") @NotNull ActionType actionType) {

        SubscriptionId subscriptionId = new SubscriptionId(inttraCompanyId, moduleType, contextCode);
        return subscriptionsDao.findOne(subscriptionId)
            .map(s -> {
                List<Action> actions = s.getActions();

                boolean found = false;
                for (Action a : actions) {
                    if (targetType.equals(a.getTargetType())) {
                        a.setActionType(actionType);
                        found = true;
                    }
                }
                if(!found) {
                    actions.add(new Action(targetType, actionType));
                }
                return s;
            })
            .map(subscriptionsDao::save)
            .get();
    }

    @DELETE
    @Timed
    @Path("/{moduleType}/{inttraCompanyId}")
    public void delete(
        @PathParam("moduleType") @NotNull ModuleType moduleType,
        @PathParam("inttraCompanyId") @NotNull Integer inttraCompanyId,
        @QueryParam("contextCode") @NotNull ContextCode contextCode) {

        final SubscriptionId id = new SubscriptionId(inttraCompanyId, moduleType, contextCode);
        subscriptionsDao.deleteById(id);
    }

    @GET
    @Timed
    @Path("/{moduleType}/{inttraCompanyId}")
    public Subscription getSubscription(
        @PathParam("moduleType") @NotNull ModuleType moduleType,
        @PathParam("inttraCompanyId") @NotNull Integer inttraCompanyId,
        @QueryParam("contextCode") @NotNull ContextCode contextCode,
        @QueryParam("targetType") Optional<TargetType> targetType) {

        final SubscriptionId id = new SubscriptionId(inttraCompanyId, moduleType, contextCode);
        return subscriptionsDao.findOne(id)
            .map(s -> {
                // return filtered actions if target present or else return original actions list
                return targetType.map(t -> {
                    List<Action> filtered = s.getActions().stream()
                        .filter(a -> t.equals(a.getTargetType()))
                        .collect(Collectors.toList());
                    s.setActions(filtered);
                    return s;
                }).orElse(s);
            }).orElse(null);
    }

    @GET
    @Timed
    @Path("/{moduleType}")
    public List<Subscription> getSubscription(
        @PathParam("moduleType") @NotNull ModuleType moduleType,
        @QueryParam("inttraCompanyIds") @NotNull @NotEmpty List<Integer> inttraCompanyIds,
        @QueryParam("contextCode") @NotNull ContextCode contextCode) {

        List<DynamoHashKey<String>> subscriptionIds = inttraCompanyIds
            .stream()
            .map(id -> new SubscriptionId(id, moduleType, contextCode))
            .collect(Collectors.toList());
        return subscriptionsDao.findAll(subscriptionIds);
    }

}
