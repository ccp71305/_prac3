package com.inttra.mercury.subscriptions.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.common.base.Strings;
import com.google.gson.Gson;
import com.google.inject.Inject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.dynamo.respository.exception.DBRecordNotFoundException;
import com.inttra.mercury.subscriptions.model.*;
import com.inttra.mercury.subscriptions.service.SubscriptionsService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Singleton;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;
import jakarta.ws.rs.core.StreamingOutput;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static com.inttra.mercury.subscriptions.model.Constant.MODULE_PAYLOAD_FIELD_INCLUSION_MAP;

@Slf4j
@Singleton
@Path("/subscription")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class SubscriptionsResource {

    private static final String EITHER_INTTRA_COMPANY_ID_OR_EDI_FTP_ID_ID_IS_MANDATORY = "Either InttraCompanyId or EDI ID or FTP ID is mandatory";
    private static final String APPLICATION_EXCEL = "application/vnd.ms-excel";
    public static final String SUBSCRIPTION_DATA_FILE_NAME = "SubscriptionExport-";
    public static final String SUBSCRIPTION_DATA_FILE_EXTENSION = ".xlsx";

    private SubscriptionsService subscriptionsService;

    @Inject
    public SubscriptionsResource(SubscriptionsService subscriptionsService) {
        this.subscriptionsService = subscriptionsService;
    }

    @PUT
    @Timed
    public Subscription createOrUpdate(@Context SecurityContext secContxt, @Valid @NotNull Subscription subscription) {

        if ((subscription.getInttraCompanyId() == null
                || subscription.getInttraCompanyId() == 0)
                && ((StringUtils.isBlank(subscription.getEdiId()) && StringUtils.isBlank(subscription.getFtpId())))) {
            throw new WebApplicationException(EITHER_INTTRA_COMPANY_ID_OR_EDI_FTP_ID_ID_IS_MANDATORY, Response.Status.BAD_REQUEST);
        }

        InttraPrincipal actor = (InttraPrincipal) secContxt.getUserPrincipal();
        return subscriptionsService.createOrUpdate(actor, subscription);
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
    public List<CustomizationConfiguration> getSubscriptionCustomizationConfiguration(@QueryParam("subscriptionType") String subscriptionType,
                                                                                      @QueryParam("moduleType") String module,
                                                                                      @QueryParam("context") String context) {
        ModuleType moduleType = ModuleType.fromCode(module);
        return subscriptionsService.findCustomizations(subscriptionType, moduleType.name(), context);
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


    /**
     * To get list of Subscription based on search param.
     *
     * @param module
     * @param inttraCompanyId
     * @param isChildIncluded
     * @param globalId
     * @param ftpId
     * @param ediId
     * @param limit
     * @return List of Subscription
     * */
    @GET
    @Timed
    @Path("/search")
    public Subscriptions searchSubscriptions(@QueryParam("moduleType") ModuleType module,
                                             @QueryParam("inttraCompanyId") Integer inttraCompanyId,
                                             @QueryParam("isChildIncluded") boolean isChildIncluded,
                                             @QueryParam("globalId") Integer globalId,
                                             @QueryParam("ftpId") String ftpId,
                                             @QueryParam("ediId") String ediId,
                                             @DefaultValue("10000") @QueryParam("limit") int limit,
                                             @DefaultValue("0") @QueryParam("offset") int offset,
                                             @QueryParam("sortField") String sortField,
                                             @QueryParam("sortOrder") String sortOrder) {


        if ( !(null != inttraCompanyId && inttraCompanyId > 0)
                && !(null != globalId && globalId > 0)
                && (Strings.isNullOrEmpty(ftpId))
                && (Strings.isNullOrEmpty(ediId)) ) {
            throw new WebApplicationException(Response.Status.BAD_REQUEST);
        } else {
            SubscriptionSearchAttributes searchAttribute = SubscriptionSearchAttributes.builder()
                                                                                    .module(module)
                                                                                    .inttraCompanyId(inttraCompanyId)
                                                                                    .isChildIncluded(isChildIncluded)
                                                                                    .globalId(globalId)
                                                                                    .ediId(ediId)
                                                                                    .ftpId(ftpId)
                                                                                    .limit(limit)
                                                                                    .offset(offset)
                                                                                    .sortField(sortField)
                                                                                    .sortOrder(sortOrder).build();
            return subscriptionsService.searchSubscriptions(searchAttribute);
        }
    }


    /**
     * To get list of Subscription based on search param.
     *
     * @param module
     * @param inttraCompanyId
     * @param isChildIncluded
     * @param globalId
     * @param ftpId
     * @param ediId
     * @return Response
     * */
    @GET
    @Timed
    @Path("/export")
    @Produces(APPLICATION_EXCEL)
    public Response exportSubscription(@QueryParam("moduleType") ModuleType module,
                                       @QueryParam("inttraCompanyId") Integer inttraCompanyId,
                                       @QueryParam("isChildIncluded") boolean isChildIncluded,
                                       @QueryParam("globalId") Integer globalId,
                                       @QueryParam("ftpId") String ftpId,
                                       @QueryParam("ediId") String ediId) {
        /*
         * 1. throw exception if mandatory query param is null.
         * 2. prepare SubscriptionSearchAttributes from query param.
         * 3. call exportFile method from service and get StreamingOutput object
         * 4. create fileName with current timestamp
         * 5. return response with file name and StreamingOutput object
         * */

        if ( !(null != inttraCompanyId && inttraCompanyId > 0)
                && !(null != globalId && globalId > 0)
                && (Strings.isNullOrEmpty(ftpId))
                && (Strings.isNullOrEmpty(ediId)) ) {
            throw new WebApplicationException(Response.Status.BAD_REQUEST);
        } else {
            try {
                SubscriptionSearchAttributes searchAttribute = SubscriptionSearchAttributes.builder()
                        .module(module)
                        .inttraCompanyId(inttraCompanyId)
                        .isChildIncluded(isChildIncluded)
                        .globalId(globalId)
                        .ediId(ediId)
                        .ftpId(ftpId).build();
                StreamingOutput streamingOutput = subscriptionsService.exportFile(searchAttribute);
                String fileName = SUBSCRIPTION_DATA_FILE_NAME +
                        LocalDateTime.now(ZoneOffset.UTC).format(DateTimeFormatter.ofPattern("YYYYMMddHHmmss")) +
                        SUBSCRIPTION_DATA_FILE_EXTENSION;
                return Response.ok(streamingOutput)
                        .header("Content-Type", APPLICATION_EXCEL)
                        .header("Content-Disposition", "attachment; filename=" + fileName)
                        .build();
            } catch (Exception ex) {
                log.error(ex.getMessage());
                Map<String, String> data = new HashMap<>();
                data.put("error", ex.getMessage());
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity(new Gson().toJson(data))
                        .build();
            }
        }
    }

    @GET
    @Timed
    @Path("/{moduleType}/preferenceoptions/includefields")
    public List<PayloadField> getPreferenceValuesForFieldInclusion(@PathParam("moduleType") @NotNull String module) {
        ModuleType moduleType = ModuleType.fromCode(module);
        return MODULE_PAYLOAD_FIELD_INCLUSION_MAP.getOrDefault(moduleType, Collections.emptyList());
    }
}
