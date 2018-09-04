package com.inttra.mercury.oceanschedules.client.inttraNetworkServices;

import com.google.inject.Inject;
import com.google.inject.name.Named;
import com.inttra.mercury.oceanschedules.client.NetworkClientInterface;
import com.inttra.mercury.oceanschedules.config.ServiceDiscoveryConfig;
import com.inttra.mercury.oceanschedules.domain.inttraNetworkServices.Format;
import com.inttra.mercury.oceanschedules.domain.inttraNetworkServices.FormatList;
import lombok.extern.slf4j.Slf4j;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
public class FormatClient implements NetworkClientInterface {
    private static final String FORMAT = "format";
    private static final String SCHEDULE_CONTEXT = "publishSchedule";
    private static final String DIRECTION = "inbound";

    private final NetworkServiceClient client;
    private final String url;

    @Inject
    public FormatClient(NetworkServiceClient client, @Named(FORMAT) ServiceDiscoveryConfig serviceDiscoveryConfig) {
        this.client = client;
        this.url = getUrlFromServiceDiscoveryConfig(serviceDiscoveryConfig);
    }

    public List<Format> getFormatList() {
        FormatList formatList = client.get(url, null, FormatList.class);
        if (formatList != null &&  formatList.getFormats() != null) {
            return formatList.getFormats();
        }
        return Collections.emptyList();
    }

    public List<Format> getInboundScheduleFormats() {
        FormatList formatList = client.get(url, null, FormatList.class);
        if (formatList != null &&  formatList.getFormats() != null) {
            return formatList.getFormats()
                    .stream()
                    .filter(format -> (DIRECTION.equalsIgnoreCase(format.getDirectionCode())
                            && SCHEDULE_CONTEXT.equalsIgnoreCase(format.getContextCode())))
                    .collect(Collectors.toList());
        }
        return Collections.emptyList();
    }

}
