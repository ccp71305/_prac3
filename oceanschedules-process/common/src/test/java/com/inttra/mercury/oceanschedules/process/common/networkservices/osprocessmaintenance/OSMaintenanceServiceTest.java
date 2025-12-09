package com.inttra.mercury.oceanschedules.process.common.networkservices.osprocessmaintenance;

import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.oceanschedules.process.common.listener.model.MetaData;
import com.inttra.mercury.oceanschedules.process.common.networkservices.NetworkServiceClient;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.MultivaluedHashMap;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class OSMaintenanceServiceTest {
    private static final String SCAC = "scac";
    private static final String OS_PROCESS_API_SUCCESS = "Successfully submitted message to SNS";
    private static final String OS_PROCESS_API_FAILURE = "FAILED submitted message to SNS";

    @Mock
    private NetworkServiceClient client;

    @Mock
    private ServiceDefinition osLoaderProcessDefinition;

    @Mock
    private ServiceDefinition osOutboundProcessDefinition;

    @Mock
    private ServiceDefinition osAggregatorProcessDefinition;
    private MetaData metaData;

    private OSMaintenanceService osMaintenanceService;

    @Before
    public void setUp() throws Exception {
        Map<String, String> projections = new HashMap<>();
        projections.put("scac",SCAC);

        metaData = MetaData.builder()
                .messageId("messageId")
                .workflowId("workflowId")
                .rootWorkflowId("rootWorkflowId")
                .parentWorkflowId("parentWorkflowId")
                .bucket("bucket")
                .fileName("fileName")
                .exitStatus("exitStatus")
                .projections(projections)
                .build();
        
        lenient().when(osLoaderProcessDefinition.getUri()).thenReturn("http://test-os-loader-url");
        when(osOutboundProcessDefinition.getUri()).thenReturn("http://test-os-outbound-url");
        when(osAggregatorProcessDefinition.getUri()).thenReturn("http://test-os-aggregator-url");

        osMaintenanceService = new OSMaintenanceService(osLoaderProcessDefinition, osOutboundProcessDefinition, osAggregatorProcessDefinition,client);
    }

    /**
     * Valid invocation of OS Loader
     */
    @Test
    public void testValidStartOceanScheduleAggregatorProcess() {
        List<Map> apiResult = createResponse(SCAC, OS_PROCESS_API_SUCCESS);

        when(client.post(anyString(), any(MetaData.class), any(GenericType.class)))
                .thenReturn(apiResult);

        osMaintenanceService.startOceanScheduleAggregatorProcess(metaData);
    }

    /**
     * Failed invocation of OS Loader
     */
    @Test(expected = Exception.class)
    public void testSystemFailureStartOceanScheduleLoaderProcess() {
        when(client.post(anyString(), any(MetaData.class), any(GenericType.class)))
                .thenThrow(new Exception("Mocked error"));

        osMaintenanceService.startOceanScheduleAggregatorProcess(metaData);
    }

    /**
     * Failed invocation of OS Loader
     */
    @Test(expected = OSMaintenanceServiceException.class)
    public void testOSApiFailureStartOceanScheduleLoaderProcess() {
        List<Map> apiResult = createResponse(SCAC, OS_PROCESS_API_FAILURE);

        when(client.post(anyString(), any(MetaData.class), any(GenericType.class)))
                .thenReturn(apiResult);

        osMaintenanceService.startOceanScheduleAggregatorProcess(metaData);
    }

    /**
     * Valid invocation of OS Outbound
     */
    @Test
    public void testValidStartOceanScheduleOutboundProcess() {
        List<Map> apiResult = createResponse(SCAC, OS_PROCESS_API_SUCCESS);

        when(client.post(anyString(), any(MetaData.class), any(GenericType.class)))
                .thenReturn(apiResult);

        osMaintenanceService.startOceanScheduleOutboundProcess(metaData);
    }

    /**
     * Failed invocation of OS Loader
     */
    @Test(expected = Exception.class)
    public void testSystemFailureStartOceanScheduleOutboundProcess() {
        when(client.post(anyString(), any(MetaData.class), any(GenericType.class)))
                .thenThrow(new Exception("Mocked error"));

        osMaintenanceService.startOceanScheduleOutboundProcess(metaData);
    }

    /**
     * Failed invocation of OS Outbound
     */
    @Test(expected = OSMaintenanceServiceException.class)
    public void testOSApiFailureStartOceanScheduleOutboundProcess() {
        List<Map> apiResult = createResponse(SCAC, OS_PROCESS_API_FAILURE);

        when(client.post(anyString(), any(MetaData.class), any(GenericType.class)))
                .thenReturn(apiResult);

        osMaintenanceService.startOceanScheduleOutboundProcess(metaData);
    }

    private List<Map> createResponse(String scac, String status) {
        Map<String, String> osProcessStatus = new HashMap<>();
        osProcessStatus.put("status", status);
        osProcessStatus.put("submissionTimestamp", ZonedDateTime.now(ZoneId.of("UTC")).toString());
        Map<String, Map<String, String>> submitResult = new HashMap<>();
        submitResult.put(scac, osProcessStatus);
        List<Map> result = new ArrayList<>();
        result.add(submitResult);
        return result;
    }
}