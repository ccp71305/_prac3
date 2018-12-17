package com.inttra.mercury.cam.contract.exceptions;

public class CarrierIsNotConnectedException extends RuntimeException {
    public CarrierIsNotConnectedException(Integer carrierParticipantId) {
        super(String.format("Carrier %d is not connected to user's company", carrierParticipantId));
    }
}
