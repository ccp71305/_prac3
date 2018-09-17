package com.inttra.mercury.oceanschedules.process.common.networkservices.osprocessmaintenance;

import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.oceanschedules.process.common.listener.model.MetaData;
import com.inttra.mercury.oceanschedules.process.common.networkservices.NetworkServiceClient;
import mockit.Expectations;
import mockit.Mocked;
import mockit.integration.junit4.JMockit;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import javax.ws.rs.core.MultivaluedHashMap;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;

@RunWith(JMockit.class)
public class OSMaintenanceServiceTest {
    private static final String SCAC = "scac";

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

        metaData = new MetaData("messageId",
                "workflowId",
                "rootWorkflowId",
                "parentWorkflowId",
                "bucket",
                "fileName",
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
        Map<String, String> submitResult = new HashMap<>();
        submitResult.put(SCAC, "Start Loader Successful");
        List<Map> apiResult = Arrays.asList(submitResult);

        new Expectations() {{
            client.post(anyString, (MultivaluedHashMap<String, MetaData>)any, List.class);
            result = apiResult;
        }};

        List<Map> result = osMaintenanceService.startOceanScheduleLoaderProcess(metaData);
        assertEquals(apiResult, result);
    }

    /**
     * Failed invocation of OS Loader
     */
    @Test(expected = Exception.class)
    public void testFailedStartOceanScheduleLoaderProcess() {
        new Expectations() {{
            client.post(anyString, (MultivaluedHashMap<String, MetaData>)any, List.class);
            result = new Exception("Mocked error");
        }};

        List<Map> result = osMaintenanceService.startOceanScheduleLoaderProcess(metaData);
    }

    /**
     * Valid invocation of OS Outbound
     */
    @Test
    public void testValidStartOceanScheduleOutboundProcess() {
        Map<String, String> submitResult = new HashMap<>();
        submitResult.put(SCAC, "Start Outbound Successful");
        List<Map> apiResult = Arrays.asList(submitResult);

        new Expectations() {{
            client.post(anyString, (MultivaluedHashMap<String, MetaData>)any, List.class);
            result = apiResult;
        }};

        List<Map> result = osMaintenanceService.startOceanScheduleOutboundProcess(metaData);
        assertEquals(apiResult, result);
    }

    /**
     * Failed invocation of OS Loader
     */
    @Test(expected = Exception.class)
    public void testFailedStartOceanScheduleOutboundProcess() {
        new Expectations() {{
            client.post(anyString, (MultivaluedHashMap<String, MetaData>)any, List.class);
            result = new Exception("Mocked error");
        }};

        List<Map> result = osMaintenanceService.startOceanScheduleOutboundProcess(metaData);
    }
}