package com.inttra.mercury.txtracking.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.txtracking.exception.TxTrackingException;
import com.inttra.mercury.txtracking.model.*;
import com.inttra.mercury.txtracking.service.TxTrackingService;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;


@Singleton
@Path("/utility/tx-tracking")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Slf4j
public class TxTrackingResource {
    private final TxTrackingService service;

    @Inject
    public TxTrackingResource(TxTrackingService service) {
        this.service = service;
    }

    @GET
    @Path("/rootworkflow/batch")
    @Timed
    public GetRootWorkflowsResult getRootWorkflowsByBatchCriterion(
            @QueryParam("inboundFileName") String inboundFilename,
            @QueryParam("integrationProfileName") String integrationProfileName,
            @QueryParam("ediId") String ediId,
            @QueryParam("interchangeControlNumber") String interchangeControlNumber,
            @QueryParam("fromDateTime") String fromDateTime,
            @QueryParam("toDateTime") String toDateTime,
            @QueryParam("status") String status) {

        GetRootWorkflowsResult response;
        try {
            GetRootWorkflowsRequest request = GetRootWorkflowsRequest.builder()
                    .inboundFilename(inboundFilename)
                    .interchangeControlNumber(interchangeControlNumber)
                    .ediId(ediId)
                    .fromDateTime(fromDateTime)
                    .toDateTime(toDateTime)
                    .integrationProfileName(integrationProfileName)
                    .status(status)
                    .build();
            response = service.getRootWorkflows(request, "batch");
        } catch (Exception e) {
            throw new TxTrackingException(e);
        }
        return response;
    }

    @GET
    @Path("/rootworkflow/transaction")
    @Timed
    public GetRootWorkflowsResult getRootWorkflowsByTransactionCriterion(
            @QueryParam("format") String format,
            @QueryParam("context") String context,
            @QueryParam("carrierScac") String carrierScac,
            @QueryParam("bookingNumber") String bookingNumber,
            @QueryParam("blNumber") String blNumber,
            @QueryParam("fromDateTime") String fromDateTime,
            @QueryParam("toDateTime") String toDateTime,
            @QueryParam("status") String status
    ) {

        GetRootWorkflowsResult response;
        try {
            GetRootWorkflowsRequest request = GetRootWorkflowsRequest.builder()
                    .format(format)
                    .context(context)
                    .carrierScac(carrierScac)
                    .bookingNumber(bookingNumber)
                    .blNumber(blNumber)
                    .fromDateTime(fromDateTime)
                    .toDateTime(toDateTime)
                    .status(status)
                    .build();
            response = service.getRootWorkflows(request, "inboundSplit");
        } catch (Exception e) {
            throw new TxTrackingException(e);
        }
        return response;
    }

    @GET
    @Path("/workflow")
    @Timed
    public GetChildWorkflowsResult getChildWorkflows(@QueryParam("rootWorkflowId") String rootWorkflowid) {
        GetChildWorkflowsResult response = null;
        try {
            if (Strings.isNullOrEmpty(rootWorkflowid)) {
                return response;
            }
            GetChildWorkflowsRequest request = new GetChildWorkflowsRequest(rootWorkflowid);
            response = service.getChildWorkflows(request);
        } catch (Exception e) {
            throw new TxTrackingException(e);
        }
        return response;
    }

    @GET
    @Path("/workflow/{id}")
    @Timed
    public GetWorkflowDetailsResult getWorkflowDetails(@PathParam("id") String id) {
        GetWorkflowDetailsResult response;
        try {
            GetWorkflowDetailsRequest request = new GetWorkflowDetailsRequest(id);
            response = service.getWorkflowDetails(request);
        } catch (Exception e) {
            throw new TxTrackingException(e);
        }
        return response;
    }
}