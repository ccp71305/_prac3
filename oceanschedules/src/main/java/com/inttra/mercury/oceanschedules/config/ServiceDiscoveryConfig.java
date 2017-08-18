package com.inttra.mercury.oceanschedules.config;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serializable;

import java.util.Map;
import java.util.Objects;

import com.inttra.mercury.config.ParameterStore;
import com.inttra.mercury.oceanschedules.rto.CarrierData;
import lombok.ToString;

/**
 * rest contract object holding rest api details. These details are used to
 * build a restful api request by the OceanSchedulesRestExchangeService. It is
 * then exchanged for a Response object
 *
 */
@ToString
public class ServiceDiscoveryConfig implements Serializable {

    private static final long serialVersionUID = 1943L;
    public static final String CLIENT_ID = "client_id";
    public static final String CLIENT_SECRET = "client_secret";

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
    private Map<String, CarrierData> carrierDataMapping;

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
        // Temporary revert until Envs are ready.
//        setUpCredentials(headers);
        this.headers = headers;
    }

    private void setUpCredentials(Map<String, String> headers) {
        if (headers != null && headers.containsKey(CLIENT_ID) &&  headers.containsKey(CLIENT_SECRET)) {
            final String clientIdKey = headers.get(CLIENT_ID);
            final String clientSecretKey = headers.get(CLIENT_SECRET);
            final ParameterStore parameterStore = new ParameterStore(clientIdKey, clientSecretKey);
            final String clientId = parameterStore.getValue(clientIdKey);
            final String clientSecret = parameterStore.getValue(clientSecretKey);
            headers.put(CLIENT_ID, clientId);
            headers.put(CLIENT_SECRET, clientSecret);
        }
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

    public Map<String, CarrierData> getCarrierDataMapping() {
        return carrierDataMapping;
    }

    public void setCarrierDataMapping(Map<String, CarrierData> carrierDataMapping) {
        this.carrierDataMapping = carrierDataMapping;
    }

    @Override
    public int hashCode() {
        int hash = 3;
        hash = 37 * hash + Objects.hashCode(this.type);
        hash = 37 * hash + Objects.hashCode(this.owner);
        hash = 37 * hash + Objects.hashCode(this.method);
        hash = 37 * hash + Objects.hashCode(this.protocol);
        hash = 37 * hash + Objects.hashCode(this.domain);
        hash = 37 * hash + Objects.hashCode(this.port);
        hash = 37 * hash + Objects.hashCode(this.baseUri);
        hash = 37 * hash + Objects.hashCode(this.path);
        hash = 37 * hash + Objects.hashCode(this.queryParams);
        hash = 37 * hash + Objects.hashCode(this.headers);
        hash = 37 * hash + (this.authorizationRequired ? 1 : 0);
        hash = 37 * hash + Objects.hashCode(this.payload);
        hash = 37 * hash + Objects.hashCode(this.carrierDataMapping);
        return hash;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null) {
            return false;
        }
        if (getClass() != obj.getClass()) {
            return false;
        }
        final ServiceDiscoveryConfig other = (ServiceDiscoveryConfig) obj;
        if (this.authorizationRequired != other.authorizationRequired) {
            return false;
        }
        if (!Objects.equals(this.type, other.type)) {
            return false;
        }
        if (!Objects.equals(this.owner, other.owner)) {
            return false;
        }
        if (!Objects.equals(this.method, other.method)) {
            return false;
        }
        if (!Objects.equals(this.protocol, other.protocol)) {
            return false;
        }
        if (!Objects.equals(this.domain, other.domain)) {
            return false;
        }
        if (!Objects.equals(this.port, other.port)) {
            return false;
        }
        if (!Objects.equals(this.baseUri, other.baseUri)) {
            return false;
        }
        if (!Objects.equals(this.path, other.path)) {
            return false;
        }
        if (!Objects.equals(this.queryParams, other.queryParams)) {
            return false;
        }
        if (!Objects.equals(this.headers, other.headers)) {
            return false;
        }
        if (!Objects.equals(this.payload, other.payload)) {
            return false;
        }
        if (!Objects.equals(this.carrierDataMapping, other.carrierDataMapping)) {
            return false;
        }
        return true;
    }

}
