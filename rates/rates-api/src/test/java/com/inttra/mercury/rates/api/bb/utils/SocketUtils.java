package com.inttra.mercury.rates.api.bb.utils;

import java.net.ServerSocket;

public class SocketUtils {

    public static int findFreePort() {
        try (ServerSocket socket = new ServerSocket(0)) {
            return socket.getLocalPort();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
