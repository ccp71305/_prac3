package com.inttra.mercury.txtracking.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.txtracking.exception.TxTrackingException;
import com.inttra.mercury.txtracking.model.GetChildWorkflowsRequest;
import com.inttra.mercury.txtracking.model.GetRootWorkflowsRequest;
import com.inttra.mercury.txtracking.model.GetRootWorkflowsResult;
import com.inttra.mercury.txtracking.model.GetWorkflowDetailsRequest;
import com.inttra.mercury.txtracking.model.GetWorkflowDetailsResult;
import com.inttra.mercury.txtracking.model.GetWorkflowsRequest;
import com.inttra.mercury.txtracking.model.GetWorkflowsResult;
import com.inttra.mercury.txtracking.service.TxTrackingService;
import lombok.extern.slf4j.Slf4j;

import javax.annotation.security.RolesAllowed;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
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
    @Timed
    @Path("/rootworkflow")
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
            response = service.getRootWorkflows(request);
        } catch (Exception e) {
            throw new TxTrackingException(e);
        }
        return response;
    }


    @GET
    @Timed
    @Path("/workflow")
    public GetWorkflowsResult getWorkflowsByTransactionCriterion(
            @QueryParam("format") String format,
            @QueryParam("context") String context,
            @QueryParam("carrierScac") String carrierScac,
            @QueryParam("bookingNumber") String bookingNumber,
            @QueryParam("blNumber") String blNumber,
            @QueryParam("fromDateTime") String fromDateTime,
            @QueryParam("toDateTime") String toDateTime,
            @QueryParam("status") String status,
            @QueryParam("rootWorkflowId") String rootWorkflowId
    ) {

        GetWorkflowsResult response;
        try {

            if (rootWorkflowId != null) {
                return getChildWorkflows(rootWorkflowId);
            }
            GetWorkflowsRequest request = GetWorkflowsRequest.builder()
                    .format(format)
                    .context(context)
                    .carrierScac(carrierScac)
                    .bookingNumber(bookingNumber)
                    .blNumber(blNumber)
                    .fromDateTime(fromDateTime)
                    .toDateTime(toDateTime)
                    .status(status)
                    .build();
            response = service.getWorkflows(request);
        } catch (Exception e) {
            throw new TxTrackingException(e);
        }
        return response;
    }

    public GetWorkflowsResult getChildWorkflows(String rootWorkflowid) {
        GetWorkflowsResult response = null;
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
    @Timed
    @Path("/workflow/{id}")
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