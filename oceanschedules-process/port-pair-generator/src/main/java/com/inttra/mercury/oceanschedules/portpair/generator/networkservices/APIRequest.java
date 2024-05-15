package com.inttra.mercury.oceanschedules.portpair.generator.networkservices;


import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.MultivaluedMap;
import java.util.Optional;

public interface APIRequest<T>  {
    /**
     * Function to be used with CommonClient class
     * @param url - Endpoint to be called
     * @param headers - Headers to be used in the request
     * @param params - Map of REST query parameters (GET or POST)
     * @param response - Response type
     * @return Returns a class of the given response type
     */
    public Optional<T> apply(String url, MultivaluedMap<String, Object> headers, MultivaluedMap<String, Object> params, GenericType<T> response);
}