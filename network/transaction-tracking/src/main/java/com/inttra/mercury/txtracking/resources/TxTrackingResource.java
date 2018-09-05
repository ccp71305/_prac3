package com.inttra.mercury.txtracking.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.txtracking.exception.TxTrackingException;
import com.inttra.mercury.txtracking.model.GetWorkflowDetailsRequest;
import com.inttra.mercury.txtracking.model.GetWorkflowDetailsResult;
import com.inttra.mercury.txtracking.model.GetWorkflowsRequest;
import com.inttra.mercury.txtracking.model.GetWorkflowsResult;
import com.inttra.mercury.txtracking.model.GetWorkflowsTextSearchRequest;
import com.inttra.mercury.txtracking.service.TxTrackingService;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.Consumes;
import javax.ws.rs.DefaultValue;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.MultivaluedMap;
import javax.ws.rs.core.UriInfo;
import java.util.Map;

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
    @Path("/workflow")
    public GetWorkflowsResult getWorkflows(@Context UriInfo uriInfo) {
        MultivaluedMap<String, String> queryParams = uriInfo.getQueryParameters();
        GetWorkflowsRequest getWorkflowsRequest = new GetWorkflowsRequest(queryParams);
        GetWorkflowsResult response;
        try {
            response = service.getWorkflows(getWorkflowsRequest);
        } catch (Exception e) {
            throw new TxTrackingException(e);
        }
        return response;
    }

    @GET
    @Timed
    @Path("/workflow/search")
    public GetWorkflowsResult getWorkflowsByText(@QueryParam("q") String search,
                                                 @DefaultValue("10")
                                                 @QueryParam("size") int size,
                                                 @DefaultValue("0")
                                                 @QueryParam("from") int from) {
        GetWorkflowsResult response;
        try {
            response = service.getWorkflowsByFullText(new GetWorkflowsTextSearchRequest(search, from, size));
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

    @GET
    @Timed
    @Path("/event/{id}")
    public Map getEventDetails(@PathParam("id") String id) {
        Map response;
        try {
            response = service.getEventDetails(id);
        } catch (Exception e) {
            throw new TxTrackingException(e);
        }
        return response;
    }
}