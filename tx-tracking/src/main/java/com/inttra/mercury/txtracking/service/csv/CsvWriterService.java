package com.inttra.mercury.txtracking.service.csv;

import com.google.inject.Inject;
import com.inttra.mercury.txtracking.exception.TxTrackingException;
import com.inttra.mercury.txtracking.model.ContextForDownload;
import com.inttra.mercury.txtracking.model.GetWorkflowsRequest;
import com.inttra.mercury.txtracking.model.GetWorkflowsResult;
import com.inttra.mercury.txtracking.model.WorkflowForBooking;
import com.inttra.mercury.txtracking.model.WorkflowForContainerEvent;
import com.inttra.mercury.txtracking.service.ModuleType;
import com.inttra.mercury.txtracking.service.TxTrackingService;
import org.supercsv.cellprocessor.ift.CellProcessor;
import org.supercsv.io.CsvBeanWriter;
import org.supercsv.io.ICsvBeanWriter;
import org.supercsv.io.dozer.CsvDozerBeanWriter;
import org.supercsv.prefs.CsvPreference;

import javax.servlet.http.HttpServletResponse;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MultivaluedMap;
import java.io.IOException;
import java.util.List;

public class CsvWriterService {
    private final TxTrackingService service;

    @Inject
    public CsvWriterService(TxTrackingService service) {
        this.service = service;
    }


    public void csvWriterForBooking(@Context HttpServletResponse response, String context, GetWorkflowsRequest getWorkflowsRequest) {
        GetWorkflowsResult workflowResponse;
        List<WorkflowForBooking> workflowList;

        try(ICsvBeanWriter csvWriter = new CsvBeanWriter(response.getWriter(), CsvPreference.STANDARD_PREFERENCE)) {
            workflowResponse = service.getWorkflows(getWorkflowsRequest);
            workflowList = service.mapWorkflowDetailsForBooking(workflowResponse);
            csvContentWrite(context, workflowList, csvWriter);
            csvWriter.flush();
        } catch (Exception e) {
            throw new TxTrackingException(e);
        }
    }


    public void csvWriterForContainerEvents(@Context HttpServletResponse response, MultivaluedMap<String, String> queryParams) {
        GetWorkflowsResult workflowResponse;
        List<WorkflowForContainerEvent> workflowListForContainerEvent;

        try(var csvWriter = new CsvDozerBeanWriter(response.getWriter(), CsvPreference.STANDARD_PREFERENCE)) {
            workflowResponse = service.performModuleSearch(ModuleType.ContainerEvent, queryParams);
            workflowListForContainerEvent = service.mapWorkflowDetailsForContainerEvent(workflowResponse);
            csvContentWriteForContainerEvent(workflowListForContainerEvent, csvWriter);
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


    private void csvContentWriteForContainerEvent(List<WorkflowForContainerEvent> workflowList, CsvDozerBeanWriter csvWriter) throws IOException {
        csvWriter.writeHeader(WorkflowForContainerEvent.CSV_CONTAINER_EVENT);
        csvWriter.configureBeanMapping(WorkflowForContainerEvent.class, WorkflowForContainerEvent.NAME_MAPPING_FOR_CONTAINER_EVENT);

        if (workflowList != null && !workflowList.isEmpty()) {
            for (WorkflowForContainerEvent workflow : workflowList) {
                if (workflow.getVisibilityOutbound() != null) {
                    for (int i = 0; i < workflow.getVisibilityOutbound().size(); i++) {
                        CellProcessor[] processors = new CellProcessor[] { null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null,
                                null, null, null, null, null, null, null, null, null, null,
                                new ElementAt(i, new ParseContainerEventOutboundEdiId()),
                                new ElementAt(i, new ParseContainerEventOutboundCustomer()),
                                new ElementAt(i, new ParseContainerEventSubscription()),
                                new ElementAt(i, new ParseContainerEventOutboundFilename()),
                                new ElementAt(i, new ParseContainerEventCreationDatetime()),
                                new ElementAt(i, new ParseContainerEventStatus()) };
                        csvWriter.write(workflow, processors);
                    }
                } else {
                    csvWriter.write(workflow);
                }
            }
        }
    }

}
