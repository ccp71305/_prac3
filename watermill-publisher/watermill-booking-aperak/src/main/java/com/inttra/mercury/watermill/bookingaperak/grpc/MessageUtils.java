package com.inttra.mercury.watermill.bookingaperak.grpc;

import java.util.HashMap;
import java.util.Map;

public class MessageUtils {


    public static Map<String, String> getPublisherTokens(MessageKeys keys) {
        HashMap<String,String> tokens=new HashMap<String,String>();
        tokens.put("inttraReferenceNumber", keys.getInttraReferenceNumber());
        tokens.put("bookingState", keys.getBookingState());
        tokens.put("protobuf", keys.getProtoName());
        return tokens;
    }
}
