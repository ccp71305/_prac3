package com.inttra.mercury.oceanschedules.process.common.networkservices.osprocessmaintenance;

import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.oceanschedules.process.common.listener.model.MetaData;
import com.inttra.mercury.oceanschedules.process.common.networkservices.NetworkServiceClient;
import mockit.Expectations;
import mockit.Mocked;
import org.junit.Before;
import org.junit.Test;

import javax.ws.rs.core.GenericType;
import javax.ws.rs.core.MultivaluedHashMap;
import java.time.LocalDateTime;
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

    private MetaData metaData;

    private OSMaintenanceService osMaintenanceService;

    @Before
    public void setUp() throws Exception {
        Map<String, String> projections = new HashMap<>();
        projections.put("scac",SCAC);
        LocalDateTime localDateTime = LocalDateTime.of(2022, 7, 18, 11, 22, 34);

        metaData = new MetaData("messageId",
                "workflowId",
                "rootWorkflowId",
                "parentWorkflowId",
                "bucket",
                "fileName",
                "component",
                localDateTime,
                "exitStatus",
                projections
        );
        osLoaderProcessDefinition = new ServiceDefinition();
        osLoaderProcessDefinition.setUri("osLoader");

        osOutboundProcessDefinition = new ServiceDefinition();
        osOutboundProcessDefinition.setUri("osOutbound");

        osMaintenanceService = new OSMaintenanceService(osLoaderProcessDefinition, osOutboundProcessDefinition, client);
    }

    /**
     * Valid invocation of OS Loader
     */
    @Test
    public void testValidStartOceanScheduleLoaderProcess() {
        List<Map> apiResult = createResponse(SCAC, OS_PROCESS_API_SUCCESS);

        new Expectations() {{
            client.post(anyString, (MultivaluedHashMap<String, MetaData>)any, new GenericType<List<Map<String, Map<String, String>>>>(){});
            result = apiResult;
        }};

        osMaintenanceService.startOceanScheduleLoaderProcess(metaData);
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

        osMaintenanceService.startOceanScheduleLoaderProcess(metaData);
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

        osMaintenanceService.startOceanScheduleLoaderProcess(metaData);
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

        osMaintenanceService.startOceanScheduleOutboundProcess(metaData);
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

        osMaintenanceService.startOceanScheduleOutboundProcess(metaData);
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