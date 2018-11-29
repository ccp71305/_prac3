package com.inttra.atlantida.network.auth;

public interface AuthClient {

    AccessToken requestToken();

    void invalidateToken();
}
