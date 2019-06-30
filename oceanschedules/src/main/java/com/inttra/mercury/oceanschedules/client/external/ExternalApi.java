package com.inttra.mercury.oceanschedules.client.external;

import javax.ws.rs.core.GenericType;
import javax.ws.rs.core.MultivaluedMap;

@FunctionalInterface
public interface ExternalApi <U, T>  {
    public T apply(String url, MultivaluedMap<String, String> params, U payload, int retries, MultivaluedMap<String, Object> headers, GenericType<T> response);
}
