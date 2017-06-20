package com.inttra.mercury.txtracking.resources;

import com.inttra.mercury.txtracking.model.GetChildWorkflowsRequest;
import com.inttra.mercury.txtracking.model.GetRootWorkflowsRequest;
import com.inttra.mercury.txtracking.model.GetWorkflowDetailsRequest;
import com.inttra.mercury.txtracking.service.TxTrackingService;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import static org.mockito.ArgumentMatchers.any;

@RunWith(org.mockito.junit.MockitoJUnitRunner.class)
public class TxTrackingResourceTest {
    @Mock
    private TxTrackingService service;

    @Test
    public void shouldInvokeServiceOnGetRootWorkflow(){
        TxTrackingResource resource = new TxTrackingResource(service);
        resource.getRootWorkflowsByCriterion("inboundFileName",
                "integrationProfileName",
                "ediId",
                "interchangeControlNumber",
                "format",
                "context",
                "fromDateTime",
                "toDateTime"
                );
        Mockito.verify(service).getRootWorkflows(any(GetRootWorkflowsRequest.class));
    }

    @Test
    public void shouldInvokeServiceOnGetChildWorkflow(){
        TxTrackingResource resource = new TxTrackingResource(service);
        resource.getChildWorkflows("test");
        Mockito.verify(service).getChildWorkflows(any(GetChildWorkflowsRequest.class));
    }

    @Test
    public void shouldInvokeServiceOnGetWorkflowDetails(){
        TxTrackingResource resource = new TxTrackingResource(service);
        resource.getWorkflowDetails("test");
        Mockito.verify(service).getWorkflowDetails(any(GetWorkflowDetailsRequest.class));
    }

}

