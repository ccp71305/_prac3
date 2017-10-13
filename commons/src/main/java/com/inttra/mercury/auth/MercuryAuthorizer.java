package com.inttra.mercury.auth;

import com.google.inject.Singleton;
import com.inttra.mercury.auth.model.User;

@Singleton
public class MercuryAuthorizer {

    public boolean authorize(User user, String role) {
        if (user.getRoles() != null) {
            return user.getRoles().stream().anyMatch(
                    x -> x.equals(role)
            );
        }
        return false;
    }

}
