package com.inttra.mercury.oceanschedules.controller;

import com.inttra.mercury.oceanschedules.config.ServiceDiscoveryConfig;
import com.inttra.mercury.oceanschedules.exception.MercuryOSServiceException;
import static com.inttra.mercury.oceanschedules.util.function.FunctionUtils.mapContainsKey;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URI;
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
 * rest client request filter for appending elastic-search authorization requirements
 *
 */
@Slf4j
@Provider
@Priority(10000)
public class ElasticSearchAuthorizationFilter implements ClientRequestFilter {

    private static final int ELASTIC_URL_PARTS_LENGTH = 5;
    private static final String ELASTIC_SEARCH_SERVICE_NAME = "es";
    private ServiceDiscoveryConfig inttraScheduleResource;
    private String inttraScheduleResourceDomain;

    @Override
    public void filter(ClientRequestContext crc) throws IOException {
        if (crc.getUri().getHost().equals(inttraScheduleResourceDomain) && inttraScheduleResource.
                isAuthorizationRequired()) {
            try {
                addSignedHeadersToRequest(crc);
            } catch (UnsupportedEncodingException | URISyntaxException ex) {
                log.error("Encountered error applying ElasticSearcchRequestSigner -> ", ex);
                throw new MercuryOSServiceException(
                        MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_FAILURE_TO_ADD_AUTHORIZATIONS);
            }
        }
    }

    private void addSignedHeadersToRequest(ClientRequestContext crc) throws
            UnsupportedEncodingException, URISyntaxException, MercuryOSServiceException {
        URI uri = crc.getUri();
        String host = uri.getHost();
        String serviceName = extractServiceName(host);
        String region = extractRegion(host);
        if (serviceName == null || region == null) {
            throw new MercuryOSServiceException(
                    MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_INVALID_ELASTIC_SEARCH_URL);
        }
        ElasticSearchRequestSigner signer = new ElasticSearchRequestSigner(serviceName, region);
        Map<String, Object> signedHeaders = signer.buildSignedHeaders(
                host,
                uri.getPath(),
                crc.getMethod(),
                getQueryParamMap(uri.getQuery()),
                getHeaderMap(crc.getHeaders()),
                getEntityByteArray(crc.getEntity()));
        signedHeaders.entrySet().forEach((Entry<String, Object> headerEntry) -> {
            if (mapContainsKey(crc.getHeaders(), headerEntry.getKey())) {
                crc.getHeaders().remove(headerEntry.getKey());
            }
            crc.getHeaders().add(headerEntry.getKey(), headerEntry.getValue());
        });
    }

    /**
     * This method extracts the region value from the elastic search host string which is always the
     * 2nd period separated part
     *
     * @param host is the elastic search host string
     * @return extracted region value from the host string
     */
    private String extractRegion(String host) {
        String regionName = null;
        if (host != null) {
            String[] regionParts = host.split(Pattern.quote("."));
            if (regionParts.length == ELASTIC_URL_PARTS_LENGTH) {
                regionName = regionParts[1];
            }
        }
        return regionName;
    }

    /**
     * This method extracts the service name, in this case elastic search = es, value from the
     * elastic search host string which is always the 3nd period separated part
     *
     * @param host is the elastic search host string
     * @return extracted region value from the host string
     */
    private String extractServiceName(String host) {
        String serviceName = null;
        if (host != null) {
            String[] hostParts = host.split(Pattern.quote("."));
            if (hostParts.length == ELASTIC_URL_PARTS_LENGTH &&
                    hostParts[2].equals(ELASTIC_SEARCH_SERVICE_NAME)) {
                serviceName = hostParts[2];
            }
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

    private byte[] getEntityByteArray(Object entity) {
        if (entity == null) {
            entity = "";
        }
        return entity.toString().getBytes();
    }

    public void setInttraScheduleResource(ServiceDiscoveryConfig inttraScheduleResource) {
        if (inttraScheduleResource != null) {
            this.inttraScheduleResource = inttraScheduleResource;
            this.inttraScheduleResourceDomain = inttraScheduleResource.getDomain();
        }
    }
}
