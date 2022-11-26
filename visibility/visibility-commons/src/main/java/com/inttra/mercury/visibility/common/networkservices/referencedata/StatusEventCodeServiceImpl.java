package com.inttra.mercury.visibility.common.networkservices.referencedata;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.inttra.mercury.cache.local.WithLocalCache;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.visibility.common.networkservices.NetworkServiceClient;
import com.inttra.mercury.visibility.common.networkservices.referencedata.model.StatusEventCode;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import javax.ws.rs.core.GenericType;
import javax.ws.rs.core.MultivaluedHashMap;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Singleton
public class StatusEventCodeServiceImpl implements StatusEventCodeService {

    private static final String SERVICE_KEY = "statusEventCode";
    private final NetworkServiceClient client;
    private final ServiceDefinition statusEventCodeDefinition;

    @Inject
    public StatusEventCodeServiceImpl(
            @Named(SERVICE_KEY) final ServiceDefinition statusEventCodeDefinition,
            final NetworkServiceClient client) {
        this.client = client;
        this.statusEventCodeDefinition = statusEventCodeDefinition;
    }

    @Override
    @WithLocalCache(cacheName = "STATUS_EVENT_CODE_LIST_CACHE", maximumSize = 1500, expireAfterWriteInMinutes = 360, enableMetrics = true)
    public Set<String> getAllStatusEventCodes(){
        log.info("CACHE: {} - all: {}, none: none", "STATUS_EVENT_CODE_CACHE", "all");
        Optional<List<StatusEventCode>> statusEventCodeList = client.get(statusEventCodeDefinition.getUri(), null, new GenericType<List<StatusEventCode>>(){});
        return statusEventCodeList.orElse(Collections.emptyList()).stream().map(StatusEventCode::getEventCode).collect(Collectors.toSet());
    }

    @Override
    @WithLocalCache(cacheName = "STATUS_EVENT_CODE_CACHE", maximumSize = 1500, expireAfterWriteInMinutes = 360, enableMetrics = true)
    public Optional<StatusEventCode> getStatusEventCode(String eventCode){
        log.info("CACHE: {} - eventCode: {}, none: none", "STATUS_EVENT_CODE_CACHE", eventCode);
        if (StringUtils.isBlank(eventCode)) {
            return Optional.empty();
        }
        final MultivaluedHashMap<String, String> params = new MultivaluedHashMap<>();
        params.add("eventCode", eventCode);
        Optional<List<StatusEventCode>> statusEventCodeList = client.get(statusEventCodeDefinition.getUri(), params, new GenericType<List<StatusEventCode>>(){});
        return statusEventCodeList.flatMap(statusEventCode -> (statusEventCode.isEmpty() || statusEventCode.get(0) == null) ? Optional.empty() : Optional.of(statusEventCode.get(0)));
    }

    @Override
    public boolean isStatusEventCodeFound(String eventCode) {
        return getStatusEventCode(eventCode).isPresent();
    }

}
