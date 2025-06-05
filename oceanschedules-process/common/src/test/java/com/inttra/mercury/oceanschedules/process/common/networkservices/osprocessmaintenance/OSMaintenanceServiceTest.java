package com.inttra.mercury.oceanschedules.process.common.networkservices.osprocessmaintenance;

import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.oceanschedules.process.common.listener.model.MetaData;
import com.inttra.mercury.oceanschedules.process.common.networkservices.NetworkServiceClient;
import mockit.Expectations;
import mockit.Mocked;
import org.junit.Before;
import org.junit.Test;

import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.MultivaluedHashMap;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class OSMaintenanceServiceTest {
    private static final String SCAC = "scac";
    private static final String OS_PROCESS_API_SUCCESS = "Successfully submitted message to SNS";
    private static final String OS_PROCESS_API_FAILURE = "FAILED submitted message to SNS";

    @Mocked
    private NetworkServiceClient client;

    @Mocked
    private ServiceDefinition osLoaderProcessDefinition;

    @Mocked
    private ServiceDefinition osOutboundProcessDefinition;

    @Mocked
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
        osLoaderProcessDefinition = new ServiceDefinition();
        osLoaderProcessDefinition.setUri("osLoader");

        osOutboundProcessDefinition = new ServiceDefinition();
        osOutboundProcessDefinition.setUri("osOutbound");

        osAggregatorProcessDefinition = new ServiceDefinition();
        osAggregatorProcessDefinition.setUri("osAggregator");

        osMaintenanceService = new OSMaintenanceService(osLoaderProcessDefinition, osOutboundProcessDefinition, osAggregatorProcessDefinition,client);
    }

    /**
     * Valid invocation of OS Loader
     */
    @Test
    public void testValidStartOceanScheduleAggregatorProcess() {
        List<Map> apiResult = createResponse(SCAC, OS_PROCESS_API_SUCCESS);

        new Expectations() {{
            client.post(anyString, (MultivaluedHashMap<String, MetaData>)any, new GenericType<List<Map<String, Map<String, String>>>>(){});
            result = apiResult;
        }};

        osMaintenanceService.startOceanScheduleAggregatorProcess(metaData);
    }

    /**
     * Failed invocation of OS Loader
     */
    @Test(expected = Exception.class)
    public void testSystemFailureStartOceanScheduleLoaderProcess() {
        new Expectations() {{
            client.post(anyString, (MultivaluedHashMap<String, MetaData>)any, new GenericType<List<Map<String, Map<String, String>>>>(){});
            result = new Exception("Mocked error");
        }};

        osMaintenanceService.startOceanScheduleAggregatorProcess(metaData);
    }

    /**
     * Failed invocation of OS Loader
     */
    @Test(expected = OSMaintenanceServiceException.class)
    public void testOSApiFailureStartOceanScheduleLoaderProcess() {
        List<Map> apiResult = createResponse(SCAC, OS_PROCESS_API_FAILURE);

        new Expectations() {{
            client.post(anyString, (MultivaluedHashMap<String, MetaData>)any, new GenericType<List<Map<String, Map<String, String>>>>(){});
            result = apiResult;
        }};

        osMaintenanceService.startOceanScheduleAggregatorProcess(metaData);
    }

    /**
     * Valid invocation of OS Outbound
     */
    @Test
    public void testValidStartOceanScheduleOutboundProcess() {
        List<Map> apiResult = createResponse(SCAC, OS_PROCESS_API_SUCCESS);

        new Expectations() {{
            client.post(anyString, (MultivaluedHashMap<String, MetaData>)any, new GenericType<List<Map<String, Map<String, String>>>>(){});
            result = apiResult;
        }};

        osMaintenanceService.startOceanScheduleAggregatorProcess(metaData);
    }

    /**
     * Failed invocation of OS Loader
     */
    @Test(expected = Exception.class)
    public void testSystemFailureStartOceanScheduleOutboundProcess() {
        new Expectations() {{
            client.post(anyString, (MultivaluedHashMap<String, MetaData>)any, new GenericType<List<Map<String, Map<String, String>>>>(){});
            result = new Exception("Mocked error");
        }};

        osMaintenanceService.startOceanScheduleAggregatorProcess(metaData);
    }

    /**
     * Failed invocation of OS Outbound
     */
    @Test(expected = OSMaintenanceServiceException.class)
    public void testOSApiFailureStartOceanScheduleOutboundProcess() {
        List<Map> apiResult = createResponse(SCAC, OS_PROCESS_API_FAILURE);

        new Expectations() {{
            client.post(anyString, (MultivaluedHashMap<String, MetaData>)any, new GenericType<List<Map<String, Map<String, String>>>>(){});
            result = apiResult;
        }};

        osMaintenanceService.startOceanScheduleAggregatorProcess(metaData);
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