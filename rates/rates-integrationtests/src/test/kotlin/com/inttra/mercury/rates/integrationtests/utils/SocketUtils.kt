package com.inttra.mercury.rates.integrationtests.utils

import java.net.ServerSocket

object SocketUtils {
    fun findFreePort(): Int {
        try {
            ServerSocket(0)
                    .use {
                        socket -> return socket.localPort
                    }
        } catch (e: Exception) {
            throw RuntimeException(e)
        }
    }
}
