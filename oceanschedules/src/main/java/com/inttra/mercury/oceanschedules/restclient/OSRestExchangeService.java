package com.inttra.mercury.oceanschedules.restclient;

import com.inttra.mercury.oceanschedules.config.ServiceDiscoveryConfig;
import com.inttra.mercury.resources.util.HttpHeaderEnum;
import java.util.List;
import javax.servlet.http.HttpServletRequest;
import javax.ws.rs.client.Invocation;
import javax.ws.rs.core.Context;

/**
 * Interface to be used for services requiring rest request exchanging
 *
 */
public interface OSRestExchangeService {

    public <T> List<T> doPerformRestRequest(ServiceDiscoveryConfig serviceDiscoveryRTO, Class<T> responseClass);

    default public Invocation.Builder applyDefaultGetHeaders(Invocation.Builder request) {
        if (null != request) {
            request = request.header(HttpHeaderEnum.ACCEPT.getAttribute(), HttpHeaderEnum.DATA_TYPE_VALUE_JSON.getAttribute());
        }
        return request;
    }

    default public Invocation.Builder applyDefaultPostHeaders(Invocation.Builder request) {
        if (null != request) {
            request = request.header(HttpHeaderEnum.ACCEPT.getAttribute(), HttpHeaderEnum.DATA_TYPE_VALUE_JSON.getAttribute());
            request = request.header(HttpHeaderEnum.CONTENT_TYPE.getAttribute(), HttpHeaderEnum.DATA_TYPE_VALUE_JSON.getAttribute());
        }
        return request;
    }

    default public Invocation.Builder applyDefaultPutHeaders(Invocation.Builder request) {
        if (null != request) {
            request = request.header(HttpHeaderEnum.ACCEPT.getAttribute(), HttpHeaderEnum.DATA_TYPE_VALUE_JSON.getAttribute());
            request = request.header(HttpHeaderEnum.CONTENT_TYPE.getAttribute(), HttpHeaderEnum.DATA_TYPE_VALUE_JSON.getAttribute());
        }
        return request;
    }

    default public Invocation.Builder applyDefaultPatchHeaders(Invocation.Builder request) {
        if (null != request) {
            request = request.header(HttpHeaderEnum.ACCEPT.getAttribute(), HttpHeaderEnum.DATA_TYPE_VALUE_JSON.getAttribute());
            request = request.header(HttpHeaderEnum.CONTENT_TYPE.getAttribute(), HttpHeaderEnum.DATA_TYPE_VALUE_JSON.getAttribute());
        }
        return request;
    }

    default public Invocation.Builder applyDefaultDeleteHeaders(Invocation.Builder request) {
        if (null != request) {
            request = request.header(HttpHeaderEnum.CONTENT_TYPE.getAttribute(), HttpHeaderEnum.DATA_TYPE_VALUE_JSON.getAttribute());
        }
        return request;
    }

}
