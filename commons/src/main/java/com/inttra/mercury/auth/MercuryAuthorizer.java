package com.inttra.mercury.auth;

import com.google.inject.Singleton;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;

import java.nio.file.attribute.UserPrincipal;

@Singleton
public class MercuryAuthorizer {

    public boolean authorize(InttraPrincipal inttraPrincipal, String role) {
        System.out.println("All Roles: " + inttraPrincipal.getRoles());
        System.out.println("Incoming Roles: " + role    );

        if (inttraPrincipal.getRoles() != null) {
            return inttraPrincipal.getRoles().stream().anyMatch(
                    x -> x.equals(role)
            );
        }
        return false;
    }

}
