package com.inttra.mercury.subscriptions.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.dynamo.respository.exception.DBRecordNotFoundException;
import com.inttra.mercury.subscriptions.model.Customization;
import com.inttra.mercury.subscriptions.model.SubscriptionCustomizationConfiguration;
import com.inttra.mercury.subscriptions.model.ModuleType;
import com.inttra.mercury.subscriptions.model.Subscription;
import com.inttra.mercury.subscriptions.service.SubscriptionCustomizationConfigurationService;
import com.inttra.mercury.subscriptions.service.SubscriptionsService;
import lombok.extern.java.Log;
import org.apache.commons.lang3.StringUtils;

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
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.SecurityContext;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Singleton
@Path("/subscription")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Log
public class SubscriptionsResource {

    private static final String EITHER_INTTRA_COMPANY_ID_OR_EDI_FTP_ID_ID_IS_MANDATORY = "Either InttraCompanyId or EDI ID or FTP ID is mandatory";
    private static final String CUSTOMIZATIONS_ARE_NOT_AVAILABLE = " customizations are not available";
    private static final String CUSTOMIZATION_IS_NOT_AVAILABLE = " customization is not available";
    private SubscriptionsService subscriptionsService;
    private SubscriptionCustomizationConfigurationService subscriptionCustomizationConfigurationService;

    @Inject
    public SubscriptionsResource(SubscriptionsService subscriptionsService, SubscriptionCustomizationConfigurationService customizationService) {
        this.subscriptionsService = subscriptionsService;
        this.subscriptionCustomizationConfigurationService = customizationService;
    }

    @PUT
    @Timed
    public Subscription createOrUpdate(@Context SecurityContext secContxt, @Valid @NotNull Subscription subscription) {

        if ((subscription.getInttraCompanyId() == null
                || subscription.getInttraCompanyId() == 0)
                && ((StringUtils.isBlank(subscription.getEdiId()) && StringUtils.isBlank(subscription.getFtpId())))) {
            throw new WebApplicationException(EITHER_INTTRA_COMPANY_ID_OR_EDI_FTP_ID_ID_IS_MANDATORY, Response.Status.BAD_REQUEST);
        }

        validateCustomization(subscription.getCustomizations());

        InttraPrincipal actor = (InttraPrincipal) secContxt.getUserPrincipal();
        return subscriptionsService.createOrUpdate(actor, subscription);
    }

    private void validateCustomization(List<Customization> customizations) {
        if (customizations.size() > 0) {
            List<String> unValidCustomizationList = new ArrayList<>();
            customizations.forEach(customization -> {
              if (!subscriptionCustomizationConfigurationService.isCustomizationExist(customization.getName())) {
                  unValidCustomizationList.add(customization.getName());
              }
            });
            if (unValidCustomizationList.size() > 0 ) {
                throw new WebApplicationException(unValidCustomizationList.stream()
                      .collect(Collectors.joining(",")) +
                      (unValidCustomizationList.size() == 1 ? CUSTOMIZATION_IS_NOT_AVAILABLE : CUSTOMIZATIONS_ARE_NOT_AVAILABLE),
                      Response.Status.BAD_REQUEST);
            }
        }
    }

    @POST
    @Timed
    @Path("/updateStatus/{hashKey}/{activeFlag}")
    public Subscription updateStatus(@Context SecurityContext securityContext, @PathParam("hashKey") String hashKey,
                                     @PathParam("activeFlag") String activeFlag) {
        InttraPrincipal actor = (InttraPrincipal) securityContext.getUserPrincipal();
        try {
            return subscriptionsService.updateActiveFlag(actor, hashKey, Boolean.valueOf(activeFlag));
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
        return subscriptionsService.findAllSubscriptions(moduleType);
    }

    @GET
    @Timed
    @Path("/subscriptioncustomizationconfigs")
    public List<SubscriptionCustomizationConfiguration> getSubscriptionCustomizationConfiguration(@QueryParam("subscriptionType") String subscriptionType,
                                                                                                  @QueryParam("moduleType") String module,
                                                                                                  @QueryParam("context") String context) {
        ModuleType moduleType = ModuleType.fromCode(module);
        return subscriptionCustomizationConfigurationService.findCustomizationsByTypeModuleContext(subscriptionType, moduleType.name(), context);
    }

    @GET
    @Timed
    @Path("/{moduleType}/{inttraCompanyId}")
    public List<Subscription> getSubscription(@PathParam("moduleType") @NotNull String module,
                                              @PathParam("inttraCompanyId") Integer inttraCompanyId,
                                              @QueryParam("includeInactive") Boolean includeInactive) {
        ModuleType moduleType = ModuleType.fromCode(module);
        return subscriptionsService.findSubscription(inttraCompanyId, moduleType,
                includeInactive == null ? false : includeInactive.booleanValue());
    }

    @GET
    @Timed
    @Path("/{moduleType}/ediid/{ediId}")
    public List<Subscription> getSubscriptionByEdiId(@PathParam("moduleType") @NotNull String module,
                                              @PathParam("ediId") String ediId,
                                              @QueryParam("includeInactive") Boolean includeInactive) {
        ModuleType moduleType = ModuleType.fromCode(module);
        return subscriptionsService.findSubscription(ediId, moduleType,
                includeInactive == null ? false : includeInactive);
    }

    @GET
    @Timed
    @Path("/{moduleType}/ftpid/{ftpId}")
    public List<Subscription> getSubscriptionByFtpId(@PathParam("moduleType") @NotNull String module,
                                                     @PathParam("ftpId") String ftpId,
                                                     @QueryParam("includeInactive") Boolean includeInactive) {
        ModuleType moduleType = ModuleType.fromCode(module);
        return subscriptionsService.findSubscriptionbyFtpId(ftpId, moduleType,
                includeInactive == null ? false : includeInactive);
    }

    @DELETE
    @Timed
    @Path("/{hashKey}")
    @RolesAllowed({"SUPER_ADMIN"})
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
        return subscription.orElseThrow(() -> new NotFoundException(hashKey));
    }

}
