package com.inttra.mercury.cargo.visibility.grpc;

import java.util.HashMap;
import java.util.Map;

public class MessageUtils {


    public static Map<String, String> getPublisherTokens(MessageKeys keys) {
        HashMap<String, String> tokens = new HashMap<String, String>();
        tokens.put("protobuf", keys.getProtoName());
        return tokens;
    }
}
