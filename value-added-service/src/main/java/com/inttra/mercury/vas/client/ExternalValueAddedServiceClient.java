package com.inttra.mercury.vas.client;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.vas.model.inttra.ValueAddedServiceRequest;
import com.inttra.mercury.vas.model.inttra.ValueAddedServiceResponse;

import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.MultivaluedMap;
import java.util.Set;

/**
 * Interface for processing VAS requests
 * Validates INTTRA Value Added Request
 * Maps INTTRA VAS Request to Carrier Specific VAS Request
 * Makes request to Carrier's VAS API
 * Maps Carrier Specific Response to INTTRA VAS Response
 */
public interface ExternalValueAddedServiceClient<P, R> {
    /**
     * Process INTTRA's VAS request submitted by INTTRA user
     * @param inttraValueAddedServiceRequest INTTRA VAS Request
     * @param actor INTTRA entity submitting request
     * @return INTTRA's VAS response
     */
    ValueAddedServiceResponse process(ValueAddedServiceRequest inttraValueAddedServiceRequest, InttraPrincipal actor);

    /**
     * Ensure requested values are valid.
     * @param inttraValueAddedServiceRequest INTTRA VAS Request
     * @param actor INTTRA entity submitting request
     */
    void validateInttraVasRequest(ValueAddedServiceRequest inttraValueAddedServiceRequest, InttraPrincipal actor);

    /**
     * Map the inbound INTTRA VAS Request to a carrier specific request
     * Uses implementation of InttraToCarrierVasRequestMapper to perform mapping.
     * @param inttraValueAddedServiceRequest Validated inbound INTTRA Request.
     *                         Assumes request is validated.
     * @return Carrier request of the specified generic type
     */
    P mapToCarrierRequest(ValueAddedServiceRequest inttraValueAddedServiceRequest);

    /**
     * Map the carrier VAS response to INTTRA VAS response
     * Uses implementation of CarrierToInttraVasResponseMapper to perform mapping.
     * @param scacCode Scac code from request.
     * @param carrierResponse Carrier response object of the specified generic type
     * @return INTTRA VAS response
     */
    ValueAddedServiceResponse mapToInttraResponse(String scacCode, R carrierResponse);

    /**
     * Get set of scac codes to be used with this client
     * @return Set of scac codes
     */
    Set<String> getScacs();

    /**
     * Get the URI to for the request
     * @return Defaults to the URI defined in the service configuration
     */
    String getExternalUrl();

    /**
     * Get the number of retry attempts for retryable failures.
     * Non-retryable failures will raise an exception
     * @return Defaults to the retries defined in the service configuration
     */
    int getRetires();

    /**
     * Get the headers to be sent in the request
     * @return Defaults to the header values defined in the service configuration.
     */
    MultivaluedMap<String, Object> getHeaders();

    /**
     * Get the query parameters to be sent in each request.
     * @return Defaults to the parameter values defined in the service configuration.
     */
    MultivaluedMap<String, String> getQueryParameters();

    /**
     * Send carrier VAS request
     * @param method HTTP method
     * @param externalUrl URI identifying the resource
     * @param retries Number of attempts for retryable failures
     * @param headers Request headers
     * @param queryParams Request parameters (typically used for GET requests)
     * @param responseType Carrier API response Type of type R (typically used for non GET requests)
     * @return Carrier response of specified type R
     * @throws WebApplicationException Exception submitting request
     */
    R sendCarrierRequest(final String method,
                         final String externalUrl,
                         final int retries,
                         final MultivaluedMap<String, Object> headers,
                         final MultivaluedMap<String, String> queryParams,
                         final Class<R> responseType) throws WebApplicationException;


}
