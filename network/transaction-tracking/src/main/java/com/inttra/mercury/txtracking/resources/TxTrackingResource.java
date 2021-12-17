package com.inttra.mercury.txtracking.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.networkparticipant.model.ModuleType;
import com.inttra.mercury.txtracking.exception.TxTrackingException;
import com.inttra.mercury.txtracking.model.ContextForDownload;
import com.inttra.mercury.txtracking.model.GetWorkflowDetailsRequest;
import com.inttra.mercury.txtracking.model.GetWorkflowDetailsResult;
import com.inttra.mercury.txtracking.model.GetWorkflowsRequest;
import com.inttra.mercury.txtracking.model.GetWorkflowsResult;
import com.inttra.mercury.txtracking.model.GetWorkflowsTextSearchRequest;
import com.inttra.mercury.txtracking.model.ReprocessResponse;
import com.inttra.mercury.txtracking.model.WorkflowForBooking;
import com.inttra.mercury.txtracking.report.ReportScheduler;
import com.inttra.mercury.txtracking.report.ReportService;
import com.inttra.mercury.txtracking.service.ReprocessException;
import com.inttra.mercury.txtracking.service.ReprocessService;
import com.inttra.mercury.txtracking.service.TxTrackingService;
import lombok.extern.slf4j.Slf4j;
import org.glassfish.jersey.media.multipart.FormDataParam;
import org.supercsv.io.CsvBeanWriter;
import org.supercsv.io.ICsvBeanWriter;
import org.supercsv.prefs.CsvPreference;

import javax.servlet.http.HttpServletResponse;
import javax.ws.rs.Consumes;
import javax.ws.rs.DefaultValue;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.MultivaluedMap;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.UriInfo;
import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

@Singleton
@Path("/utility/tx-tracking")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Slf4j
public class TxTrackingResource {
    public static final DateTimeFormatter DOWNLOAD_DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss");
    private final TxTrackingService service;
    private final ReprocessService reprocessService;
    private final ReportService reportService;
    private final ReportScheduler scheduler;

    @Inject
    public TxTrackingResource(TxTrackingService service, ReprocessService reprocessService, ReportService reportService,
                              ReportScheduler scheduler) {
        this.service = service;
        this.reprocessService = reprocessService;
        this.reportService = reportService;
        this.scheduler = scheduler;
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

    @POST
    @Timed
    @Path("/reprocess/{workflowId}/{runId}")
    public Response reprocessWorkflow(@PathParam("workflowId") String workflowId, @PathParam("runId") String runId) {
        ReprocessResponse reprocessResponse;
        try {
            reprocessResponse = reprocessService.reprocessWorkflow(workflowId, runId);
        } catch (ReprocessException ex) {
            return Response.serverError().entity(ex.getReprocessResponse()).build();
        }
        return Response.ok(reprocessResponse).build();
    }

    @POST
    @Timed
    @Path("/reprocess/dlq/{id}")
    public Response reprocessDLQ(@PathParam("id") String queueName) {
        ReprocessResponse reprocessResponse;
        try {
            reprocessResponse = reprocessService.reprocessDLQ(queueName);
        } catch (ReprocessException ex) {
            return Response.serverError().entity(ex.getReprocessResponse()).build();
        }
        return Response.ok(reprocessResponse).build();
    }

    @POST
    @Timed
    @Path("/reprocess/dlq/all")
    public Response reprocessDLQ() {
        ReprocessResponse reprocessResponse;
        try {
            reprocessResponse = reprocessService.reprocessAllDLQ();
        } catch (ReprocessException ex) {
            return Response.serverError().entity(ex.getReprocessResponse()).build();
        }
        return Response.ok(reprocessResponse).build();
    }

    @POST
    @Timed
    @Path("/report")
    public Response processReport(@Context UriInfo uriInfo) {
        MultivaluedMap<String, String> queryParams = uriInfo.getQueryParameters();
        String reportName = getParamValue(queryParams, "report_name");
        String index = getParamValue(queryParams, "index");
        String type = getParamValue(queryParams, "type");
        String response = reportService.executeReport(reportName, index, type, queryParams, true);
        return Response.ok(response).build();
    }

    @POST
    @Path("/report/{id}")
    @Consumes({MediaType.MULTIPART_FORM_DATA})
    public Response createReport(@PathParam("id") String reportName,
                                 @FormDataParam("queryFile") InputStream queryFileInputStream,
                                 @FormDataParam("columnsFile") InputStream columnsFileInputStream
    ) {
        try {
            reportService.createOrUpdateQuery(reportName, queryFileInputStream, columnsFileInputStream);
        } catch (Exception ex) {
            return Response.serverError().entity(ex.getMessage()).build();
        }
        return Response.ok("Query uploaded successfully !").build();
    }

    private String getParamValue(MultivaluedMap<String, String> queryParams, String paramName) {
        List<String> list = queryParams.get(paramName);
        if (list != null && list.size() > 0) {
            return list.get(0);
        }
        return null;
    }


    @GET
    @Timed
    @Path("/export")
    @Produces("text/csv")
    public void exportToCsv(@Context HttpServletResponse response, @Context UriInfo uriInfo) {
        String currentDateTime = DOWNLOAD_DATE_FORMATTER.format(LocalDateTime.now());
        String context = uriInfo.getQueryParameters().get("context").get(0);

        String headerValue = "attachment; filename=transactions_" + context + "_" + currentDateTime + ".csv";
        response.setHeader("Content-Disposition", headerValue);
        response.setHeader("Access-Control-Allow-Origin", "*");
        MultivaluedMap<String, String> queryParams = uriInfo.getQueryParameters();
        GetWorkflowsRequest getWorkflowsRequest = new GetWorkflowsRequest(queryParams);
        GetWorkflowsResult workflowResponse;
        List<WorkflowForBooking> workflowList;

        try(ICsvBeanWriter csvWriter = new CsvBeanWriter(response.getWriter(), CsvPreference.STANDARD_PREFERENCE)) {
            workflowResponse = service.getWorkflows(getWorkflowsRequest);
            workflowList = service.mapWorkflowDetails(workflowResponse);

            csvContentWrite(context, workflowList, csvWriter);
            csvWriter.flush();
        } catch (Exception e) {
          throw new TxTrackingException(e);
        }
    }


    private void csvContentWrite(String context, List<WorkflowForBooking> workflowList, ICsvBeanWriter csvWriter) throws IOException {
        if (ContextForDownload.requestBooking.toString().equals(context)) {
            csvWriter.writeHeader(WorkflowForBooking.CSV_REQUEST_BOOKING_HEADER);
            if (workflowList != null && !workflowList.isEmpty()) {
                for (WorkflowForBooking workflow : workflowList) {
                    csvWriter.write(workflow, WorkflowForBooking.NAME_MAPPING_FOR_REQUEST_BOOKING);
                }
            }
    } else if (ContextForDownload.confirmBooking.toString().equals(context)) {
            csvWriter.writeHeader(WorkflowForBooking.CSV_CONFIRM_BOOKING_HEADER);
            if (workflowList != null && !workflowList.isEmpty()) {
                for (WorkflowForBooking workflow : workflowList) {
                    csvWriter.write(workflow, WorkflowForBooking.NAME_MAPPING_FOR_CONFIRM_BOOKING);
                }
            }
        }
    }

    @GET
    @Timed
    @Path("/module/{moduleType}")
    public GetWorkflowsResult searchByModuleType(@PathParam("moduleType") String moduleType, @Context UriInfo uriInfo) {
        GetWorkflowsResult response;
        try {
            ModuleType validatedModuleType = ModuleType.fromCode(moduleType);
            MultivaluedMap<String, String> queryParams = uriInfo.getQueryParameters();
            log.debug("Searching for {} with {}", validatedModuleType, queryParams);
            response = service.performModuleSearch(validatedModuleType, queryParams);
        } catch (Exception e) {
            throw new TxTrackingException(e);
        }
        return response;

    }
}
