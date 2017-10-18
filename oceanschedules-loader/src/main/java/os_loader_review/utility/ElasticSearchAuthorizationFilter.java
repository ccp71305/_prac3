package os_loader_review.utility;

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
     * @throws IOException
     * @throws URISyntaxException
     * @throws InvalidKeyException
     * @throws NoSuchAlgorithmException
     */
    public Header[] getHeaders(String elasticUrl, String method, byte[] payload)
          throws IOException, URISyntaxException, InvalidKeyException, NoSuchAlgorithmException {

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

            Header[] headers = new Header[signedHeaders.size()];

            int i=0;
            for (Map.Entry<String, Object> headerEntry : signedHeaders.entrySet()) {
                System.out.println(headerEntry.getKey() + " : " + headerEntry.getValue().toString());
                headers[i++] = new BasicHeader(headerEntry.getKey(), headerEntry.getValue().toString());
            }

            return headers;
        } catch (UnsupportedEncodingException | URISyntaxException | NoSuchAlgorithmException| InvalidKeyException ex) {
            log.error("Encountered error applying ElasticSearcchRequestSigner -> ", ex);
            throw ex;
        }
    }

    private String extractRegion(String host) {
        String regionName = null;
        String[] hostParts = host.split(Pattern.quote("."));
        if(hostParts.length > 1) {
            regionName = hostParts[1];
        }
        return regionName;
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
