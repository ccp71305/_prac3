package com.inttra.mercury.oceanschedules.process.common.networkservices.osprocessmaintenance;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.oceanschedules.process.common.externalwrapper.guice.annotation.ExternalCall;
import com.inttra.mercury.oceanschedules.process.common.listener.model.MetaData;
import com.inttra.mercury.oceanschedules.process.common.networkservices.NetworkServiceClient;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.core.MultivaluedHashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Singleton
public class OSMaintenanceService {
    private static final String OS_PROCESS_API_SUCCESS = "Successfully submitted message to SNS";
    private static final String OS_LOADER_KEY = "os-loader=process";
    private static final String OS_OUTBOUND_KEY = "os-outbound-process";

    private final NetworkServiceClient client;
    private final ServiceDefinition osLoaderProcessDefinition;
    private final ServiceDefinition osOutboundProcessDefinition;

    @Inject
    public OSMaintenanceService(@Named(OS_LOADER_KEY) final ServiceDefinition osLoaderProcessDefinition,
                                @Named(OS_OUTBOUND_KEY) final ServiceDefinition osOutboundProcessDefinition,
                                final NetworkServiceClient client) {
        this.client = client;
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
        final MultivaluedHashMap<String, MetaData> params = new MultivaluedHashMap<>();
        params.putSingle("metaData", parentMetaData);
        validateOsProcessResult(client.post(osLoaderProcessDefinition.getUri(), params, List.class), "OS Loader Process");
    }

    /**
     * Start OS Outbound Process by invoking OS API with the given parent metadata (as parent workflow)
     * Throws OSMaintenanceServiceException if result of call to OS API is not successful
     * @param parentMetaData - Metadata containing the root and parent workflow IDs, typically starting from staging process
     */
    @ExternalCall
    public void startOceanScheduleOutboundProcess(MetaData parentMetaData) {
        final MultivaluedHashMap<String, MetaData> params = new MultivaluedHashMap<>();
        params.putSingle("metaData", parentMetaData);
        validateOsProcessResult(client.post(osOutboundProcessDefinition.getUri(), params, List.class), "OS Outbound Process");
    }

    private void validateOsProcessResult(List results, String message) {
        if (results != null && !results.isEmpty()) {
            Map resultMap = (Map)results.get(0);
            Map.Entry resultEntry = (Map.Entry)resultMap.entrySet().stream().findFirst().orElse(null);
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
