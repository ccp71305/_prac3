package com.inttra.mercury.oceanschedules.controller;

import com.inttra.mercury.oceanschedules.exception.MercuryOSServiceException;
import com.inttra.mercury.oceanschedules.util.function.FunctionUtils;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URISyntaxException;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.regex.Pattern;
import javax.annotation.Priority;
import javax.ws.rs.client.ClientRequestContext;
import javax.ws.rs.client.ClientRequestFilter;
import javax.ws.rs.core.MultivaluedMap;
import javax.ws.rs.ext.Provider;
import lombok.extern.slf4j.Slf4j;

/**
 * rest client request filter for appending elastic-search authorization
 * requirements
 *
 */
@Slf4j
@Provider
@Priority(10000)
public class ElasticSearchAuthorizationFilter implements ClientRequestFilter {
    
    @Override
    public void filter(ClientRequestContext crc) throws IOException {
        
        try {
            String host = crc.getUri().getHost();
            String serviceName = extractServiceName(host);
            String region = extractRegion(host);
            ElasticSearchRequestSigner signer = new ElasticSearchRequestSigner(serviceName, region);
            Map<String, Object> signedHeaders = signer.buildSignedHeaders(
                    host,
                    crc.getUri().getPath(),
                    crc.getMethod(),
                    getQueryParamMap(crc.getUri().getQuery()),
                    getHeaderMap(crc.getHeaders()),
                    crc.getEntity().toString().getBytes());
            signedHeaders.entrySet().forEach((Entry<String, Object> headerEntry) -> {
                if (FunctionUtils.mapContainsKey(crc.getHeaders(), headerEntry.getKey())) {
                    crc.getHeaders().remove(headerEntry.getKey());
                }
                crc.getHeaders().add(headerEntry.getKey(), headerEntry.getValue());
            });
        } catch (UnsupportedEncodingException | URISyntaxException ex) {
            log.error("Encountered error applying ElasticSearcchRequestSigner -> ", ex);
            throw new MercuryOSServiceException(MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_FAILURE_TO_ADD_AUTHORIZATIONS);
        }
    }

    private String extractRegion(String host) {
        String serviceName = null;
        String[] hostParts = host.split(Pattern.quote("."));
        if(hostParts.length > 1) {
            serviceName = hostParts[1];
        }
        return serviceName;
    }
    
    private String extractServiceName(String host) {
        String serviceName = null;
        String[] hostParts = host.split(Pattern.quote("."));
        if(hostParts.length > 2) {
            serviceName = hostParts[2];
        }
        return serviceName;
    }

    private Map<String, String> getQueryParamMap(String queryParams) {
        Map<String, String> map = new HashMap<>();
        if (null != queryParams) {
            String[] splitParams = queryParams.split(Pattern.quote("&"));
            for (String param : splitParams) {
                String[] paramKeyValue = param.split(Pattern.quote("="));
                map.put(paramKeyValue[0], paramKeyValue[1]);
            }
        }
        return map;
    }

    private Map<String, Object> getHeaderMap(MultivaluedMap<String, Object> headers) {
        if (null != headers) {
            Map<String, Object> map = new HashMap<>();
            headers.entrySet().forEach((entry) -> {
                map.put(entry.getKey(), entry.getValue().get(0));
            });
            return map;
        }
        return null;
    }
}
