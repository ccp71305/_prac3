package com.inttra.mercury.txtracking.resources;

import com.inttra.mercury.txtracking.model.GetChildWorkflowsRequest;
import com.inttra.mercury.txtracking.model.GetWorkflowDetailsRequest;
import com.inttra.mercury.txtracking.service.TxTrackingService;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;

import static org.mockito.ArgumentMatchers.any;

@RunWith(org.mockito.junit.MockitoJUnitRunner.class)
public class TxTrackingResourceTest {
    @Mock
    private TxTrackingService service;
    @InjectMocks
    private TxTrackingResource resource;

    @Test
    public void shouldInvokeServiceOnGetRootWorkflow(){
        resource.getRootWorkflowsByBatchCriterion("inboundFileName",
                "integrationProfileName",
                "ediId",
                "interchangeControlNumber",
                "fromDateTime",
                "toDateTime",
                "status"
                );
        Mockito.verify(service).getRootWorkflows(any(), any());
    }
    @Test
    public void shouldInvokeServiceOnGetChildWorkflow() {
        resource.getChildWorkflows("test");
        Mockito.verify(service).getChildWorkflows(any(GetChildWorkflowsRequest.class));
    }

    @Test
    public void shouldInvokeServiceOnGetWorkflowDetails() {
        resource.getWorkflowDetails("test");
        Mockito.verify(service).getWorkflowDetails(any(GetWorkflowDetailsRequest.class));
    }
}

