package com.inttra.mercury.oceanschedules.client.external;

import javax.ws.rs.core.GenericType;
import javax.ws.rs.core.MultivaluedMap;

/**
 * This interface is intended to be used with CommonClient class
 * The function with represent a call to the port() or get() methods
 *
 * @param <U> Entity payload class type to be used in a POST request
 * @param <T> Class type to be returned from either a POST or GET request
 */
@FunctionalInterface
public interface ExternalApi <U, T>  {
    /**
     * Function to be used with CommonClient class
     * @param url - Endpoint to be called
     * @param params - Map of REST query parameters
     * @param payload - Payload object to be used in a POST request
     * @param retries - Number of times to retry the request
     * @param headers - Headers to be used in the request
     * @param response - Response type
     * @return Returns a class of the given response type
     */
    public T apply(String url, MultivaluedMap<String, Object> params, U payload, int retries, MultivaluedMap<String, Object> headers, GenericType<T> response);
}
