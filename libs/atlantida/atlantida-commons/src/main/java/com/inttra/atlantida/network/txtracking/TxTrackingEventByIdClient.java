package com.inttra.atlantida.network.txtracking;

public interface TxTrackingEventByIdClient {
    TxTrackingEvent eventById(String eventId) throws TxTrackingEventNotFoundException;
}
