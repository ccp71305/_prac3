package com.inttra.mercury.vas.mappers;

import com.inttra.mercury.vas.model.inttra.ValueAddedServiceResponse;

public interface CarrierToInttraValueAddedServiceResponseMapper<R> {
    ValueAddedServiceResponse mapResponse(String scacCode, R carrierValueAddedServiceResponse);
}
