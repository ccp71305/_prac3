package com.inttra.mercury.auth.providers.ptui;

import com.google.inject.Singleton;
import com.inttra.mercury.authentication.User;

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
