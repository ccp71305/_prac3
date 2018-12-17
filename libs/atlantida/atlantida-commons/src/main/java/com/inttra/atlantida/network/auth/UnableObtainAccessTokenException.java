package com.inttra.atlantida.network.auth;

public class UnableObtainAccessTokenException extends RuntimeException {
    public UnableObtainAccessTokenException(Exception ex) {
        super(ex);
    }
}
