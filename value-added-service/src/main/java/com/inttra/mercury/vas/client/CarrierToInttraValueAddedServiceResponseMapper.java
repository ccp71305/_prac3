package com.inttra.mercury.vas.client;

import com.inttra.mercury.vas.model.inttra.ValueAddedServiceResponse;

public interface CarrierToInttraValueAddedServiceResponseMapper<R> {
    ValueAddedServiceResponse mapCarrierVasResponseToInttraVasResponse(String scacCode, R carrierVasResponse);
}
