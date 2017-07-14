package com.inttra.mercury.oceanschedules.config;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serializable;

import java.util.Map;
import lombok.ToString;

/**
 * rest contract object holding rest api details. These details are used to
 * build a restful api request by the OceanSchedulesRestExchangeService. It is
 * then exchanged for a Response object
 *
 */
@ToString
public class ServiceDiscoveryConfig implements Serializable {

    private String type;
    private String owner;
    private String method;
    private String protocol;
    private String domain;
    private String port;
    private String baseUri;
    private String path;
    private Map<String, Object> queryParams;
    private Map<String, String> headers;
    private boolean authorizationRequired;
    private Object payload;
    private Map<String, String> scacCodeMapping;

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getOwner() {
        return owner;
    }

    public void setOwner(String owner) {
        this.owner = owner;
    }

    public String getMethod() {
        return method;
    }

    public void setMethod(String method) {
        this.method = method;
    }

    public String getProtocol() {
        return protocol;
    }

    public void setProtocol(String protocol) {
        this.protocol = protocol;
    }

    public String getDomain() {
        return domain;
    }

    public void setDomain(String domain) {
        this.domain = domain;
    }

    public String getPort() {
        return port;
    }

    public void setPort(String port) {
        this.port = port;
    }

    public String getBaseUri() {
        return baseUri;
    }

    public void setBaseUri(String baseUri) {
        this.baseUri = baseUri;
    }

    public String getPath() {
        return path;
    }

    public void setPath(String path) {
        this.path = path;
    }

    public Map<String, Object> getQueryParams() {
        return queryParams;
    }

    public void setQueryParams(Map<String, Object> queryParams) {
        this.queryParams = queryParams;
    }

    public Map<String, String> getHeaders() {
        return headers;
    }

    public void setHeaders(Map<String, String> headers) {
        this.headers = headers;
    }

    @JsonProperty("authorizationRequired")
    public boolean isAuthorizationRequired() {
        return authorizationRequired;
    }

    @JsonProperty("authorizationRequired")
    public void setAuthorizationRequired(boolean authorizationRequired) {
        this.authorizationRequired = authorizationRequired;
    }

    public Object getPayload() {
        return payload;
    }

    public void setPayload(Object payload) {
        this.payload = payload;
    }

    public Map<String, String> getScacCodeMapping() {
        return scacCodeMapping;
    }

    public void setScacCodeMapping(Map<String, String> scacCodeMapping) {
        this.scacCodeMapping = scacCodeMapping;
    }

}
