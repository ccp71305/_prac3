package com.inttra.mercury.txtracking.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.inject.Inject;
import com.inttra.mercury.txtracking.model.Component;
import com.inttra.mercury.txtracking.model.GetWorkflowDetailsRequest;
import com.inttra.mercury.txtracking.model.GetWorkflowDetailsResult;
import com.inttra.mercury.txtracking.model.GetWorkflowsRequest;
import com.inttra.mercury.txtracking.model.GetWorkflowsResult;
import com.inttra.mercury.txtracking.model.GetWorkflowsTextSearchRequest;
import com.inttra.mercury.txtracking.model.VisibilityOutbound;
import com.inttra.mercury.txtracking.model.WorkflowForBooking;
import com.inttra.mercury.txtracking.model.WorkflowForContainerEvent;
import com.inttra.mercury.txtracking.service.elasticsearch.ModuleSearch;
import io.searchbox.client.JestClient;
import io.searchbox.core.Search;
import io.searchbox.core.SearchResult;
import lombok.extern.slf4j.Slf4j;
import org.elasticsearch.search.builder.SearchSourceBuilder;

import javax.ws.rs.core.MultivaluedHashMap;
import javax.ws.rs.core.MultivaluedMap;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Slf4j
public class TxTrackingService {
    private static final String EVENT_STORE_TYPE = "event";
    private static final String SEARCH_ATTRIBUTE_TYPE = "aggregate";
    private final JestClient client;
    private final GetWorkflowsResolver workflowResolver;
    private final GetWorkflowDetailsResolver workflowDetailsResolver;
    private final GetEventDetailsResolver eventDetailsResolver;
    private final IndexPatternBuilder indexPatternBuilder;
    private final Map<ModuleType, ModuleSearch> moduleSearchMap;

    @Inject
    public TxTrackingService(JestClient client,
                             GetWorkflowsResolver workflowResolver,
                             GetWorkflowDetailsResolver workflowDetailsResolver,
                             GetEventDetailsResolver eventDetailsResolver,
                             IndexPatternBuilder indexPatternBuilder,
                             Map<ModuleType, ModuleSearch> moduleSearchMap
    ) {
        this.client = client;
        this.workflowResolver = workflowResolver;
        this.workflowDetailsResolver = workflowDetailsResolver;
        this.eventDetailsResolver = eventDetailsResolver;
        this.indexPatternBuilder = indexPatternBuilder;
        this.moduleSearchMap = moduleSearchMap;
    }

    public GetWorkflowsResult getWorkflows(GetWorkflowsRequest getWorkflowsRequest) {
        SearchSourceBuilder searchSourceBuilder = workflowResolver.buildESRequestToGetWorkflowList(getWorkflowsRequest);
        SearchResult results = invoke(searchSourceBuilder, indexPatternBuilder.getAggIndexNamePattern(), SEARCH_ATTRIBUTE_TYPE);
        return workflowResolver.buildResponse(results);
    }

    public GetWorkflowsResult getWorkflowsByFullText(GetWorkflowsTextSearchRequest getWorkflowsTextSearchRequest) {
        SearchSourceBuilder searchSourceBuilder = workflowResolver.buildESRequestToGetWorkflowListFullTextSearch(getWorkflowsTextSearchRequest);
        SearchResult results = invoke(searchSourceBuilder, indexPatternBuilder.getAggIndexNamePattern(), SEARCH_ATTRIBUTE_TYPE);
        return workflowResolver.buildResponse(results);
    }

    public GetWorkflowDetailsResult getWorkflowDetails(GetWorkflowDetailsRequest request) {
        long st1 = System.currentTimeMillis();
        GetWorkflowDetailsResult workflowDetailsResult = new GetWorkflowDetailsResult();

        GetWorkflowsResult workflowSummaryResult = getWorkflowSummary(request);

        if (workflowSummaryResult.getWorkflows() == null || workflowSummaryResult.getWorkflows().size() == 0) {
            return workflowDetailsResult;
        }
        log.info("GetWorkflowDetails- Time taken for Workflow Summary call :" + (System.currentTimeMillis() - st1));
        Map workflowSummaryMap = (Map) workflowSummaryResult.getWorkflows().get(0);
        long st2 = System.currentTimeMillis();
        SearchSourceBuilder searchSourceBuilder = workflowDetailsResolver.buildESRequestToGetWorkflowDetails(request);
        log.info("GetWorkflowDetails- Time taken for Workflow Detail Request Build :" + (System.currentTimeMillis() - st2));
        long st3 = System.currentTimeMillis();
        SearchResult results = invoke(searchSourceBuilder, indexPatternBuilder.getEventIndexNamePattern((String) workflowSummaryMap.get("startTimestamp")), EVENT_STORE_TYPE);
        log.info("GetWorkflowDetails- Time taken for Workflow Detail Call :" + (System.currentTimeMillis() - st3));
        long st4 = System.currentTimeMillis();
        List<Component> res = workflowDetailsResolver.buildGetWorkflowDetails(results);

        LinkedHashMap orderedMap = new LinkedHashMap();
        orderedMap.putAll(workflowSummaryMap);
        orderedMap.put("components", res);
        workflowDetailsResult.setWorkflow(orderedMap);
        log.info("GetWorkflowDetails- Time taken for Workflow Detail Response Builder :" + (System.currentTimeMillis() - st4));
        return workflowDetailsResult;
    }

    private GetWorkflowsResult getWorkflowSummary(GetWorkflowDetailsRequest request) {
        final MultivaluedMap<String, String> multiMap = new MultivaluedHashMap<>();
        multiMap.add("workflowId", request.getWorkflowId());
        GetWorkflowsRequest getWorkflowsRequest = new GetWorkflowsRequest(multiMap);
        return getWorkflows(getWorkflowsRequest);
    }

    public Map getEventDetails(String id) {
        SearchSourceBuilder searchSourceBuilder = eventDetailsResolver.buildESRequestToGetEventDetails(id);
        SearchResult results = invoke(searchSourceBuilder, indexPatternBuilder.getEventIndexNamePattern(), EVENT_STORE_TYPE);
        return eventDetailsResolver.buildResponse(results);
    }

    private SearchResult invoke(SearchSourceBuilder searchSourceBuilder, String index, String type) {
        Search search = new Search.Builder(searchSourceBuilder.toString())
                .addIndex(index)
                .addType(type)
                .build();
        try {
            return client.execute(search);
        } catch (IOException e) {
            throw new RuntimeException("Error while invoking Elastic Search", e);
        }
    }

    public List<WorkflowForBooking> mapWorkflowDetailsForBooking(GetWorkflowsResult workflowResponse) {
        List<WorkflowForBooking> workflowList = new ArrayList<>();

        if (workflowResponse.getWorkflows() != null && !workflowResponse.getWorkflows().isEmpty()) {
            List<Map<String, String>> workflowMapList = workflowResponse.getWorkflows();
            workflowMapList.forEach(workflow -> {
                WorkflowForBooking workflowObject = new WorkflowForBooking();

                workflowObject.setWorkflowId(workflow.get("workflowId"));
                workflowObject.setXlogId(workflow.get("xlogId"));
                workflowObject.setEdiId(workflow.get("ediId"));
                workflowObject.setMftId(workflow.get("mftId"));
                workflowObject.setInttraReferenceNumber(workflow.get("inttraReferenceNumber"));
                workflowObject.setBookerId(workflow.get("bookerId"));
                workflowObject.setBookerName(workflow.get("bookerName"));
                workflowObject.setCarrierId(workflow.get("carrierId"));
                workflowObject.setCarrierName(workflow.get("carrierName"));
                workflowObject.setCarrierReferenceNumber(workflow.get("carrierReferenceNumber"));
                workflowObject.setChannel(workflow.get("channel"));
                workflowObject.setState(workflow.get("state"));
                workflowObject.setUser(workflow.get("user"));
                workflowObject.setShipmentId(workflow.get("shipmentId"));
                workflowObject.setShipperReferenceNumber(workflow.get("shipperReferenceNumber"));
                workflowObject.setForwardersReferenceNumber(workflow.get("forwardersReferenceNumber"));
                workflowObject.setStartTimestamp(workflow.get("startTimestamp"));
                workflowObject.setInboundS3FileName(workflow.get("inboundS3FileName"));
                workflowObject.setInftpfilepickuptime(workflow.get("inftpfilepickuptime"));
                workflowObject.setFormat(workflow.get("format"));
                workflowObject.setFtpCarrierDeliveryFileName(workflow.get("ftpCarrierDeliveryFileName"));
                workflowObject.setFtpCarrierArchiveFileName(workflow.get("ftpCarrierArchiveFileName"));
                workflowObject.setFtpCarrierDeliveryDropOff(workflow.get("ftpCarrierDeliveryDropOff"));
                workflowObject.setFtpCustomerDeliveryFileName(workflow.get("ftpCustomerDeliveryFileName"));
                workflowObject.setFtpCustomerArchiveFileName(workflow.get("ftpCustomerArchiveFileName"));
                workflowObject.setFtpCustomerDeliveryDropOff(workflow.get("ftpCustomerDeliveryDropOff"));
                workflowObject.setEndTimestamp(workflow.get("endTimestamp"));
                workflowObject.setNotifyMeEmails(workflow.get("notifyMeEmails"));
                workflowObject.setSubscription(workflow.get("subscription"));
                workflowObject.setSubscriptionEmails(workflow.get("subscriptionEmails"));
                workflowObject.setPushNotificationEmails(workflow.get("pushNotificationEmails"));
                workflowObject.setTokenErrors(workflow.get("tokenErrors"));
                workflowObject.setBusinessErrorEmails(workflow.get("businessErrorEmails"));

                workflowList.add(workflowObject);
            });
        }
        return workflowList;
    }

    public List<WorkflowForContainerEvent> mapWorkflowDetailsForContainerEvent(GetWorkflowsResult workflowResponse) {
        List<WorkflowForContainerEvent> workflowList = new ArrayList<>();
        if (workflowResponse.getWorkflows() != null && !workflowResponse.getWorkflows().isEmpty()) {
            List<Map<String, String>> workflowMapList = workflowResponse.getWorkflows();
      workflowMapList.forEach(
          workflow -> {
            WorkflowForContainerEvent workflowObject = new WorkflowForContainerEvent();

            workflowObject.setWorkflowId(workflow.get("workflowId"));
            workflowObject.setXlogId(workflow.get("xlogId"));
            workflowObject.setEdiId(workflow.get("ediId"));
            workflowObject.setMftId(workflow.get("mftId"));
            workflowObject.setScac(workflow.get("scac"));
            workflowObject.setStatusEventCode(workflow.get("statusEventCode"));
            workflowObject.setStatusEventDate(workflow.get("statusEventDate"));
            workflowObject.setStatusEventLocation(workflow.get("statusEventLocation"));
            workflowObject.setEquipmentIdentifier(workflow.get("equipmentIdentifier"));
            workflowObject.setCarrierBookingReference(workflow.get("carrierBookingReference"));
            workflowObject.setBillOfLadingReferences(workflow.get("billOfLadingReferences"));
            workflowObject.setInftpfilepickuptime(workflow.get("inftpfilepickuptime"));
            workflowObject.setOriginalFileName(workflow.get("originalFileName"));
            workflowObject.setIntegrationProfileId(workflow.get("integrationProfileId"));
            workflowObject.setInterchangeControlReferenceNumber(
                workflow.get("interchangeControlReferenceNumber"));
            workflowObject.setDocumentControlNumber(workflow.get("documentControlNumber"));
            workflowObject.setContainerEventId(workflow.get("containerEventId"));
            workflowObject.setRecipients(workflow.get("recipients"));
            workflowObject.setMatchedSI(workflow.get("matchedSI"));
            workflowObject.setMatchedBL(workflow.get("matchedBL"));
            workflowObject.setMatchedBK(workflow.get("matchedBK"));
            workflowObject.setFoundMatchingTransactions("foundMatchingTransactions");
            workflowObject.setCeSplitter(workflow.get("ce-splitter"));
            workflowObject.setCeTransformer(workflow.get("ce-transformer"));
            workflowObject.setVisibilityInbound(workflow.get("visibility-inbound"));
            workflowObject.setVisibilityMatcher(workflow.get("visibility-matcher"));

            ObjectMapper mapper = new ObjectMapper();
            List<VisibilityOutbound> outboundList = mapper.convertValue(
                    workflow.get("visibility-outbound"),
                    new TypeReference<List<VisibilityOutbound>>() {});
            workflowObject.setVisibilityOutbound(outboundList);

            workflowList.add(workflowObject);
          });
        }
        return workflowList;
    }

    public GetWorkflowsResult performModuleSearch(ModuleType moduleType, MultivaluedMap<String, String> queryParameters) {
        return (moduleSearchMap.containsKey(moduleType))
                ? moduleSearchMap.get(moduleType).getSearchResults(queryParameters)
                : new GetWorkflowsResult();
    }
}
