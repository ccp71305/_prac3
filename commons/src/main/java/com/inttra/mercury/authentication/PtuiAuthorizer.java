package com.inttra.mercury.authentication;

import com.google.inject.Singleton;

@Singleton
public class PtuiAuthorizer {

    // TODO : role based authorization
    public boolean authorize(User user, String role) {
        return true;
    }
}
