package com.inttra.mercury.rates.spot.clients;

import javax.ws.rs.core.GenericType;
import javax.ws.rs.core.MultivaluedMap;

/**
 * This interface is intended to be used with CommonClient class
 * The function with represent a call to the port() or get() methods
 *
 * @param <T> Class type to be returned from either a POST or GET request
 */
@FunctionalInterface
public interface ExternalRequest  <T> {
    /**
     * Function to be used with ExternalClient class
     * @param url - Endpoint to be called
     * @param params - Map of REST query parameters (GET or POST)
     * @param headers - Headers to be used in the request
     * @param retries - Number of times to retry the request
     * @param response - Response type
     * @return Returns a class of the given response type
     */
    public T apply(String url, MultivaluedMap<String, String> params, MultivaluedMap<String, Object> headers, int retries, GenericType<T> response);
}
