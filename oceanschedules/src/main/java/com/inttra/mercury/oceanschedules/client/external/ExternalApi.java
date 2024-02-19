package com.inttra.mercury.oceanschedules.client.external;

import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.MultivaluedMap;

/**
 * This interface is intended to be used with CommonClient class
 * The function with represent a call to the port() or get() methods
 *
 * @param <T> Class type to be returned from either a POST or GET request
 */
@FunctionalInterface
public interface ExternalApi <T>  {
    /**
     * Function to be used with CommonClient class
     * @param url - Endpoint to be called
     * @param params - Map of REST query parameters (GET or POST)
     * @param retries - Number of times to retry the request
     * @param headers - Headers to be used in the request
     * @param response - Response type
     * @return Returns a class of the given response type
     */
    public T apply(String url, MultivaluedMap<String, Object> params, int retries, MultivaluedMap<String, Object> headers, GenericType<T> response);
}
