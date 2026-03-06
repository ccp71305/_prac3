package com.inttra.mercury.subscriptions.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.common.base.Strings;
import com.google.gson.Gson;
import com.google.inject.Inject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.excel.impl.ExcelWriter;
import com.inttra.mercury.excel.impl.ResultSheet;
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

import java.io.IOException;
import java.io.OutputStream;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static com.inttra.mercury.subscriptions.model.Constant.MODULE_GROUPED_PREFERENCES;
import static com.inttra.mercury.subscriptions.model.Constant.MODULE_PREFERENCES;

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
    public Subscription createOrUpdate(@Context SecurityContext secContxt, @Valid @NotNull Subscription subscription) throws IllegalAccessException {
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
        } catch (IllegalArgumentException ex) {
            throw new NotFoundException(ex);
        } catch (IllegalAccessException e) {
            throw new RuntimeException(e);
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
    public void deleteSubscription(@Context SecurityContext securityContext,
            @PathParam("hashKey") @NotNull String hashKey) {
        InttraPrincipal actor = (InttraPrincipal) securityContext.getUserPrincipal();
        try {
            subscriptionsService.deleteSubscriptionById(actor,hashKey);
        } catch (IllegalArgumentException e) {
            throw new NotFoundException(e);
        } catch (IllegalAccessException e) {
            throw new RuntimeException(e);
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
                StreamingOutput streamingOutput = new StreamingOutput() {
                    @Override
                    public void write(OutputStream outputStream) throws IOException, WebApplicationException {
                        ExcelWriter excelWriter = null;
                        int emptySheet = 0;
                        try {
                            excelWriter = new ExcelWriter();
                            log.info("starting the export process...");
                            subscriptionsService.assignRelatedCompanyIds(searchAttribute);
                            List<ModuleType> modules = (searchAttribute.getModule() == null) ? ModuleType.getModulesWithSubscriptions()
                                    : new ArrayList<>(Collections.singleton(searchAttribute.getModule()));
                            for (ModuleType moduleType : modules) {
                                int counter = 1;
                                int BATCH_SIZE = 250;
                                searchAttribute.setModule(moduleType);
                                searchAttribute.setOffset(0);
                                searchAttribute.setLimit(BATCH_SIZE);

                                Set<Subscription> subscriptionHashKeys = subscriptionsService.getSubscriptionExportHashValues(searchAttribute);
                                if (subscriptionHashKeys != null && !subscriptionHashKeys.isEmpty()) {
                                    List<Subscription> subscriptionHashKeyValues = new ArrayList<>(subscriptionHashKeys);

                                    int batchCount = subscriptionHashKeyValues.size() > BATCH_SIZE ? Double.valueOf(Math.ceil((double) subscriptionHashKeyValues.size() / BATCH_SIZE)).intValue() : 1;
                                    while (counter <= batchCount) {
                                        int endIndex = subscriptionHashKeyValues.size() > (counter * BATCH_SIZE) ? (counter * BATCH_SIZE) : subscriptionHashKeyValues.size();
                                        List<Subscription> batchSubscriptionHashKeyValues = subscriptionHashKeyValues.subList(searchAttribute.getOffset(), endIndex);
                                        Subscriptions subscriptionDetails = subscriptionsService.getSubscriptionDetailsForExport(batchSubscriptionHashKeyValues, searchAttribute);

                                        if (subscriptionDetails == null || subscriptionDetails.getResults().isEmpty()) {
                                            emptySheet++;
                                            break;
                                        }
                                        counter++;

                                        ResultSheet subscriptionBatchedResults = subscriptionsService.getSubscriptionResultSheet(moduleType, searchAttribute, subscriptionDetails.getResults());
                                        excelWriter.writeToSheet(subscriptionBatchedResults);
                                        searchAttribute.setOffset(searchAttribute.getOffset() + BATCH_SIZE);
                                    }
                                } else {
                                    emptySheet++;
                                    if (emptySheet == modules.size()) {
                                        throw new WebApplicationException("No records found to export.", Response.Status.BAD_REQUEST);
                                    }
                                }
                            }
                            excelWriter.getWorkBookAsStreaming().write(outputStream);
                            outputStream.flush();
                        } catch (WebApplicationException webEx) {
                            log.error("WebApplicationException in exportSubscription", webEx);
                            excelWriter.writeToSheet(ResultSheet.builder().name(searchAttribute.getModule().name()).results(Collections.emptyList()).build());
                            excelWriter.getWorkBookAsStreaming().write(outputStream);
                            outputStream.flush();

                        } catch (Exception e) {
                            log.error("Exception in exportSubscription", e);
                            throw new WebApplicationException("error writing to excel", Response.Status.BAD_REQUEST);
                        }finally {
                            if (excelWriter != null) {
                                try {
                                    excelWriter.close();
                                } catch (Exception e) {
                                    log.error("Error while closing excel: {}", e.getMessage(), e);
                                }
                            }
                            outputStream.close();
                        }
                    }
                };
                String fileName = SUBSCRIPTION_DATA_FILE_NAME +
                        LocalDateTime.now(ZoneOffset.UTC).format(DateTimeFormatter.ofPattern("YYYYMMddHHmmss")) +
                        SUBSCRIPTION_DATA_FILE_EXTENSION;
                return Response.ok(streamingOutput)
                        .header("Content-Type", APPLICATION_EXCEL)
                        .header("Content-Disposition", "attachment; filename=" + fileName)
                        .build();
            } catch (Exception ex) {
                log.error("Exception in exportSubscription", ex);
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
    @Path("/{moduleType}/groupedpreferences")
    public List<GroupedPreference> getPreferenceValuesForFieldInclusion(@PathParam("moduleType") @NotNull String module) {
        ModuleType moduleType = ModuleType.fromCode(module);
        return MODULE_GROUPED_PREFERENCES.getOrDefault(moduleType, Collections.emptyList());
    }

    @GET
    @Timed
    @Path("/{moduleType}/preferences")
    public List<Preference> getPreferenceDefinitions(@PathParam("moduleType") @NotNull String module) {
        ModuleType moduleType = ModuleType.fromCode(module);
        return MODULE_PREFERENCES.getOrDefault(moduleType, Collections.emptyList());
    }
}
