package com.inttra.mercury.vas.client;

import com.inttra.mercury.vas.model.inttra.VasResponse;

public interface CarrierToInttraVasResponseMapper<R> {
    VasResponse mapCarrierVasResponseToInttraVasResponse(String scacCode, R carrierVasResponse);
}
