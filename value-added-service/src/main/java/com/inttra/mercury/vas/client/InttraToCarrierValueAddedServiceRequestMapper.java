package com.inttra.mercury.vas.client;

import com.inttra.mercury.vas.model.inttra.ValueAddedServiceRequest;

/**
 * Interface for mapping am INTTRA Vas Request to a carrier specific request of type R
 * @param <R> Type of Carrier's VAS Request
 */
public interface InttraToCarrierValueAddedServiceRequestMapper<R> {
    R mapValidatedInttraVasRequestToCarrierRequest(ValueAddedServiceRequest inttraValueAddedServiceRequest);
}
