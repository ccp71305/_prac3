package com.inttra.mercury.oceanschedules.process.common.networkservices.osprocessmaintenance;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.oceanschedules.process.common.externalwrapper.guice.annotation.ExternalCall;
import com.inttra.mercury.oceanschedules.process.common.listener.model.MetaData;
import com.inttra.mercury.oceanschedules.process.common.networkservices.NetworkServiceClient;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.core.GenericType;
import javax.ws.rs.core.MultivaluedHashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Singleton
public class OSMaintenanceService {
    private static final String OS_PROCESS_API_SUCCESS = "Successfully submitted message to SNS";
    private static final String OS_LOADER_KEY = "os-loader-process";
    private static final String OS_OUTBOUND_KEY = "os-outbound-process";

    private final NetworkServiceClient networkServiceClient;
    private final ServiceDefinition osLoaderProcessDefinition;
    private final ServiceDefinition osOutboundProcessDefinition;

    @Inject
    public OSMaintenanceService(@Named(OS_LOADER_KEY) final ServiceDefinition osLoaderProcessDefinition,
                                @Named(OS_OUTBOUND_KEY) final ServiceDefinition osOutboundProcessDefinition,
                                final NetworkServiceClient networkServiceClient) {
        this.networkServiceClient = networkServiceClient;
        this.osLoaderProcessDefinition = osLoaderProcessDefinition;
        this.osOutboundProcessDefinition = osOutboundProcessDefinition;
    }

    /**
     * Start OS Loader Process by invoking OS API with the given parent metadata (as parent workflow)
     * Throws OSMaintenanceServiceException if result of call to OS API is not successful
     * @param parentMetaData - Metadata containing the root and parent workflow IDs, typically starting from staging process
     */
    @ExternalCall
    public void startOceanScheduleLoaderProcess(MetaData parentMetaData) {
        final MultivaluedHashMap<String, MetaData> payload = new MultivaluedHashMap<>();
        payload.putSingle("metaData", parentMetaData);
        validateOsProcessResult(networkServiceClient.post(osLoaderProcessDefinition.getUri(), payload, new GenericType<List<Map>>(){}), "OS Loader Process");
    }

    /**
     * Start OS Outbound Process by invoking OS API with the given parent metadata (as parent workflow)
     * Throws OSMaintenanceServiceException if result of call to OS API is not successful
     * @param parentMetaData - Metadata containing the root and parent workflow IDs, typically starting from staging process
     */
    @ExternalCall
    public void startOceanScheduleOutboundProcess(MetaData parentMetaData) {
        final MultivaluedHashMap<String, MetaData> payload = new MultivaluedHashMap<>();
        payload.putSingle("metaData", parentMetaData);
        validateOsProcessResult(networkServiceClient.post(osOutboundProcessDefinition.getUri(), payload, new GenericType<List<Map>>(){}), "OS Outbound Process");
    }

    private void validateOsProcessResult(List<Map> results, String message) {
        if (results != null && !results.isEmpty()) {
            Map<String, String> resultMap = results.get(0);
            Map.Entry resultEntry = resultMap.entrySet().stream().findFirst().orElse(null);
            if (resultEntry != null) {
                String submissionResult = (String) resultEntry.getValue();
                if (OS_PROCESS_API_SUCCESS.equalsIgnoreCase(submissionResult)) {
                    return;
                }
            }
        }
        throw new OSMaintenanceServiceException(String.format("Did not submit message to %s", message));
    }

}
