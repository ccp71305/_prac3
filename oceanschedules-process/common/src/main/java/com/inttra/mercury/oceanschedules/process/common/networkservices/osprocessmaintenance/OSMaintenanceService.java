package com.inttra.mercury.oceanschedules.process.common.networkservices.osprocessmaintenance;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.oceanschedules.process.common.listener.model.MetaData;
import com.inttra.mercury.oceanschedules.process.common.networkservices.NetworkServiceClient;
import lombok.extern.slf4j.Slf4j;

import jakarta.ws.rs.core.GenericType;
import java.util.List;
import java.util.Map;

@Slf4j
@Singleton
public class OSMaintenanceService {
    private static final String OS_PROCESS_API_SUCCESS = "Successfully submitted message to SNS";
    private static final String OS_LOADER_KEY = "os-loader-process";
    private static final String OS_OUTBOUND_KEY = "os-outbound-process";
    private static final String OS_AGGREGATOR_KEY = "os-aggregator-process";

    private final NetworkServiceClient networkServiceClient;
    private final ServiceDefinition osLoaderProcessDefinition;
    private final ServiceDefinition osOutboundProcessDefinition;
    private final ServiceDefinition osAggregatorProcessDefinition;

    @Inject
    public OSMaintenanceService(@Named(OS_LOADER_KEY) final ServiceDefinition osLoaderProcessDefinition,
                                @Named(OS_OUTBOUND_KEY) final ServiceDefinition osOutboundProcessDefinition,
                                @Named(OS_AGGREGATOR_KEY) final ServiceDefinition osAggregatorProcessDefinition,
                                final NetworkServiceClient networkServiceClient) {
        this.networkServiceClient = networkServiceClient;
        this.osLoaderProcessDefinition = osLoaderProcessDefinition;
        this.osOutboundProcessDefinition = osOutboundProcessDefinition;
        this.osAggregatorProcessDefinition =osAggregatorProcessDefinition;
    }

    /**
     * Start OS Loader Process by invoking OS API with the given parent metadata (as parent workflow)
     * Throws OSMaintenanceServiceException if result of call to OS API is not successful
     * @param parentMetaData - Metadata containing the root and parent workflow IDs, typically starting from staging process
     */
    public void startOceanScheduleLoaderProcess(MetaData parentMetaData) {
        validateOsProcessResult(networkServiceClient.post(osLoaderProcessDefinition.getUri(), parentMetaData, new GenericType<List<Map<String, Map<String, String>>>>(){}), "OS Loader Process");
    }

    /**
     * Start OS Outbound Process by invoking OS API with the given parent metadata (as parent workflow)
     * Throws OSMaintenanceServiceException if result of call to OS API is not successful
     * @param parentMetaData - Metadata containing the root and parent workflow IDs, typically starting from staging process
     */
    public void startOceanScheduleOutboundProcess(MetaData parentMetaData) {
        validateOsProcessResult(networkServiceClient.post(osOutboundProcessDefinition.getUri(), parentMetaData, new GenericType<List<Map<String, Map<String, String>>>>(){}), "OS Outbound Process");
    }

    public void startOceanScheduleAggregatorProcess(MetaData parentMetaData) {
        validateOsProcessResult(networkServiceClient.post(osAggregatorProcessDefinition.getUri(), parentMetaData, new GenericType<List<Map<String, Map<String, String>>>>(){}), "OS Aggregator Process");
    }

    private void validateOsProcessResult(List<Map<String, Map<String, String>>> results, String message) {
        log.info("Submission result = {}", results);
        if (results != null && !results.isEmpty()) {
            Map<String, Map<String,String>> resultMap = results.get(0);
            Map.Entry<String, Map<String,String>> resultEntry = resultMap.entrySet().stream().findFirst().orElse(null);
            if (resultEntry != null) {
                Map<String, String> submissionResult = resultEntry.getValue();
                if (submissionResult != null
                        && OS_PROCESS_API_SUCCESS.equalsIgnoreCase(submissionResult.getOrDefault("status", null))) {
                    return;
                }
            }
        }
        throw new OSMaintenanceServiceException(String.format("Did not submit message to %s", message));
    }

}
