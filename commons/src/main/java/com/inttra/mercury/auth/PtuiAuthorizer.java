package com.inttra.mercury.auth;

import com.google.inject.Singleton;

@Singleton
public class PtuiAuthorizer {

    // TODO : role based authorization
    public boolean authorize(User user, String role) {
        return true;
    }
}
