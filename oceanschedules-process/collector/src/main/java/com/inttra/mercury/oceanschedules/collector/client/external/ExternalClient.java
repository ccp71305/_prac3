package com.inttra.mercury.oceanschedules.collector.client.external;

import com.google.inject.Inject;
import com.inttra.mercury.oceanschedules.collector.client.APIClient;
import com.inttra.mercury.oceanschedules.collector.client.APIRequest;
import com.inttra.mercury.oceanschedules.collector.config.ExternalServiceDefinition;
import com.inttra.mercury.oceanschedules.process.common.model.InttraSchedule;
import com.inttra.mercury.oceanschedules.process.common.model.PortPair;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.HttpMethod;
import javax.ws.rs.core.MultivaluedHashMap;
import javax.ws.rs.core.MultivaluedMap;
import java.util.Set;
@Slf4j
public abstract class ExternalClient<T> implements OceanSchedulesMapper {
    protected final ExternalServiceDefinition externalServiceDefinition;
    protected final APIClient client;
    protected final APIRequest<T> externalRequest;
    protected final MultivaluedMap<String, Object> headers;
    @Inject
    public ExternalClient(ExternalServiceDefinition externalServiceDefinition,
                          APIClient client) {
        this.externalServiceDefinition = externalServiceDefinition;
        this.client = client;

        if (externalServiceDefinition.getHeaders() == null || externalServiceDefinition.getHeaders().isEmpty()) {
            headers = null;
        } else {
            headers = new MultivaluedHashMap<>(externalServiceDefinition.getHeaders());
        }

        String method = externalServiceDefinition.getMethod();
        if (HttpMethod.GET.equalsIgnoreCase(method)) {
            externalRequest = this.client::get;
        } else if (HttpMethod.POST.equalsIgnoreCase(method)) {
            externalRequest = this.client::post;
        } else {
            throw new IllegalArgumentException(String.format("Invalid method type %s was given for External Service Config %s", method, externalServiceDefinition.getName()));
        }
    }

    protected abstract MultivaluedMap<String, Object> createRequest(PortPair portPair);
    protected abstract Set<InttraSchedule> processRequest(MultivaluedMap<String, Object> requestPayload);
}
