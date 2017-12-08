package com.inttra.mercury.oceanschedules.restclient;

import com.inttra.mercury.oceanschedules.config.ServiceDiscoveryConfig;
import com.inttra.mercury.resources.util.HttpHeaderEnum;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import javax.ws.rs.client.Invocation;
import javax.ws.rs.client.WebTarget;

/**
 * Interface to be used for services requiring rest request exchanging
 *
 */
@FunctionalInterface
public interface RestExchangeService {

    /**
     * This method should make a rest call to the resource described by the serviceDiscoveryRTO and
     * return an object requested as an instance of responseClass
     *
     * @param <T>
     * @param serviceDiscoveryRTO described the rest call to be made
     * @param responseClass is a type of object instance to be returned
     * @return
     */
    public <T> List<T> exchange(ServiceDiscoveryConfig serviceDiscoveryRTO, Class<T> responseClass);

    default public Invocation.Builder applyDefaultGetHeaders(Invocation.Builder request) {
        if (null != request) {
            request = request.header(HttpHeaderEnum.ACCEPT.getAttribute(),
                    HttpHeaderEnum.DATA_TYPE_VALUE_JSON.getAttribute());
        }
        return request;
    }

    default public Invocation.Builder applyDefaultPostHeaders(Invocation.Builder request) {
        if (null != request) {
            request = request.header(HttpHeaderEnum.ACCEPT.getAttribute(),
                    HttpHeaderEnum.DATA_TYPE_VALUE_JSON.getAttribute());
            request = request.header(HttpHeaderEnum.CONTENT_TYPE.getAttribute(),
                    HttpHeaderEnum.DATA_TYPE_VALUE_JSON.getAttribute());
        }
        return request;
    }

    default public Invocation.Builder applyDefaultPutHeaders(Invocation.Builder request) {
        if (null != request) {
            request = request.header(HttpHeaderEnum.ACCEPT.getAttribute(),
                    HttpHeaderEnum.DATA_TYPE_VALUE_JSON.getAttribute());
            request = request.header(HttpHeaderEnum.CONTENT_TYPE.getAttribute(),
                    HttpHeaderEnum.DATA_TYPE_VALUE_JSON.getAttribute());
        }
        return request;
    }

    default public Invocation.Builder applyDefaultPatchHeaders(Invocation.Builder request) {
        if (null != request) {
            request = request.header(HttpHeaderEnum.ACCEPT.getAttribute(),
                    HttpHeaderEnum.DATA_TYPE_VALUE_JSON.getAttribute());
            request = request.header(HttpHeaderEnum.CONTENT_TYPE.getAttribute(),
                    HttpHeaderEnum.DATA_TYPE_VALUE_JSON.getAttribute());
        }
        return request;
    }

    default public Invocation.Builder applyDefaultDeleteHeaders(Invocation.Builder request) {
        if (null != request) {
            request = request.header(HttpHeaderEnum.CONTENT_TYPE.getAttribute(),
                    HttpHeaderEnum.DATA_TYPE_VALUE_JSON.getAttribute());
        }
        return request;
    }

    default public Invocation.Builder applyCustomHeaders(Invocation.Builder request,
            Map<String, String> headers) {
        if (null != headers) {
            for (Entry header : headers.entrySet()) {
                if (null != header.getKey()) {
                    request = request.header(header.getKey().toString(), header.getValue());
                }
            }
        }
        return request;
    }

    default public WebTarget addQueryParameters(Map<String, Object> queryParameters,
            WebTarget webTarget) {
        if (null != queryParameters) {
            for (Entry queryParam : queryParameters.entrySet()) {
                if (null != queryParam.getKey()) {
                    webTarget = webTarget.queryParam(queryParam.getKey().toString(), queryParam.
                            getValue());
                }
            }
        }
        return webTarget;
    }
}
