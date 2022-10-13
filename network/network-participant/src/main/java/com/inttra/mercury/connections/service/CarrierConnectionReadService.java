package com.inttra.mercury.connections.service;

import com.inttra.mercury.connections.model.carrierconnections.CarrierConnectionRequest;

public interface CarrierConnectionReadService {

    CarrierConnectionRequest getCarrierConnectionRequestById(int carrierConnectionRequestId);
}
