package com.inttra.mercury.authentication;

import com.google.inject.Singleton;

@Singleton
public class PtuiAuthorizer {

    public boolean authorize(User user, String role) {
        if (user.getRoles() != null) {
            return user.getRoles().stream().anyMatch(
                    x -> x.equals(role)
            );
        }
        return false;
    }
}
