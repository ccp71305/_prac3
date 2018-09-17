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
    private final String OS_LOADER_KEY = "os-loader=process";
    private final String OS_OUTBOUND_KEY = "os-outbound-process";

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
     * @param parentMetaData - Metadata containing the root and parent workflow IDs, typically starting from staging process
     */
    @ExternalCall
    public List<Map> startOceanScheduleLoaderProcess(MetaData parentMetaData) {
        final MultivaluedHashMap<String, MetaData> params = new MultivaluedHashMap<>();
        params.putSingle("metaData", parentMetaData);
        return client.post(osLoaderProcessDefinition.getUri(), params, List.class);
    }

    /**
     * Start OS Outbound Process by invoking OS API with the given parent metadata (as parent workflow)
     * @param parentMetaData - Metadata containing the root and parent workflow IDs, typically starting from staging process
     */
    @ExternalCall
    public List<Map> startOceanScheduleOutboundProcess(MetaData parentMetaData) {
        final MultivaluedHashMap<String, MetaData> params = new MultivaluedHashMap<>();
        params.putSingle("metaData", parentMetaData);
        return client.post(osOutboundProcessDefinition.getUri(), params, List.class);
    }
}
