package com.inttra.mercury.oceanschedules.client.external.hamburgsud;

import com.google.inject.name.Named;
import com.inttra.mercury.oceanschedules.client.CommonClient;
import com.inttra.mercury.oceanschedules.config.ExternalServiceDefinition;
import com.inttra.mercury.oceanschedules.rto.Schedule;

import javax.ws.rs.HttpMethod;
import javax.ws.rs.core.GenericType;
import javax.ws.rs.core.MultivaluedHashMap;
import javax.ws.rs.core.MultivaluedMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

public class HamburgSudClient {
    private static final String HS_KEY = "hamburgSud";
    private static final GenericType<List<Map<String, String>>> LIST_OF_MAP_TYPE = new GenericType<List<Map<String, String>>>() {};
    private final ExternalServiceDefinition hsServiceDefinition;
    private final CommonClient client;
    private Function<?, List<Map<String, String>>> postCall;
    private Function<?, List<Map<String, String>>> getCall;
    MultivaluedMap<String, Object> headers = null;

    public HamburgSudClient(@Named(HS_KEY) final ExternalServiceDefinition hsServiceDefinition,
                            final CommonClient client) {
        this.hsServiceDefinition = hsServiceDefinition;
        this.client = client;
        apiCall = buildRequestApi();
    }

    public List<Schedule> gerSchedules() {
        List<Schedule> response = getCarrierResponse();
        if (response == null) {
            response = esResponse();
        }
        return response;
    }

    private List<Schedule> getCarrierResponse() {
        List<Map<String, String>> carrierResponse = null;
        try {
            if (hsServiceDefinition.getMethod() )
            carrierResponse = client.get()
        }
    }

    private Function<?, List<Map<String, String>>>  buildRequestApi() {
        if (hsServiceDefinition.getHeaders() != null && hsServiceDefinition.getHeaders().size() > 0) {
            headers = new MultivaluedHashMap<>();
            for (Map.Entry<String, String> entry : hsServiceDefinition.getHeaders().entrySet()) {
                headers.add(entry.getKey(), entry.getValue());
            }
        }
        if (HttpMethod.POST.equalsIgnoreCase(hsServiceDefinition.getMethod())) {
            return (client.post(hsServiceDefinition.getUri(), null, hsServiceDefinition.getRetry(), headers, LIST_OF_MAP_TYPE));
        }

    }
}
