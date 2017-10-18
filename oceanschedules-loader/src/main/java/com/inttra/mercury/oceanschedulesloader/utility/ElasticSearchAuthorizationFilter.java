package com.inttra.mercury.oceanschedulesloader.utility;

import lombok.extern.slf4j.Slf4j;
import org.apache.http.Header;
import org.apache.http.message.BasicHeader;

import javax.ws.rs.core.MultivaluedHashMap;
import javax.ws.rs.core.MultivaluedMap;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URI;
import java.net.URISyntaxException;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * rest client request filter for appending elastic-search authorization
 * requirements
 *
 */
@Slf4j
public class ElasticSearchAuthorizationFilter {

    /**
     * Creates an array of signed HTTP headers used for ES authorization
     * @param elasticUrl - URL to Elasticsearch
     * @param method - HTTP Method type
     * @param payload - Payload included in the request
     * @return - Array of signed HTTP headers used for ES authorization
     */
    public Header[] getHeaders(String elasticUrl, String method, byte[] payload)
            throws InvalidKeyException, NoSuchAlgorithmException {

        URI uri = URI.create(elasticUrl);

        try {
            String host = uri.getHost();
            String serviceName = extractServiceName(host);
            String region = extractRegion(host);
            ElasticSearchRequestSigner signer = new ElasticSearchRequestSigner(serviceName, region);
            Map<String, Object> signedHeaders = signer.buildSignedHeaders(
                    host,
                    uri.getPath(),
                    method,
                    getQueryParamMap(uri.getQuery()),
                    getHeaderMap(new MultivaluedHashMap<>()),
                    payload);

            return buildHeaders(signedHeaders);
        } catch (NoSuchAlgorithmException| InvalidKeyException ex) {
            log.error("Encountered error applying ElasticSearcchRequestSigner -> ", ex);
            throw ex;
        }
    }

    private Header[] buildHeaders(Map<String, Object> signedHeaders) {
        Header[] headers = new Header[signedHeaders.size()];
        int i=0;
        for (Map.Entry<String, Object> headerEntry : signedHeaders.entrySet()) {
            System.out.println(headerEntry.getKey() + " : " + headerEntry.getValue().toString());
            headers[i++] = new BasicHeader(headerEntry.getKey(), headerEntry.getValue().toString());
        }
        return headers;
    }

    private String extractPartFromHost(String host, int part) {
        String partName = null;
        String[] hostParts = host.split(Pattern.quote("."));
        if(hostParts.length > part) {
            partName = hostParts[part];
        }
        return partName;
    }

    private String extractRegion(String host) {
        return extractPartFromHost(host,1);
    }

    private String extractServiceName(String host) {
        return extractPartFromHost(host,2);
    }

    private Map<String, String> getQueryParamMap(String queryParams) {
        Map<String, String> queryParamMap = new HashMap<>();
        if (queryParams != null) {
            String[] splitParams = queryParams.split(Pattern.quote("&"));
            for (String param : splitParams) {
                String[] paramKeyValue = param.split(Pattern.quote("="));
                queryParamMap.put(paramKeyValue[0], paramKeyValue[1]);
            }
        }
        return queryParamMap;
    }

    private Map<String, Object> getHeaderMap(MultivaluedMap<String, Object> headers) {
        if (null != headers) {
            Map<String, Object> headersMap = new HashMap<>();
            headers.forEach((key, value) -> headersMap.put(key, value.get(0)));
            return headersMap;
        }
        return null;
    }
}
