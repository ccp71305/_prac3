package com.inttra.mercury.rates.api.infrastructure;

import java.security.Principal;

/**
 * Creates {@link RateOwnerContext} from inttra principal, which is analogue of tenant context.
 */
public interface RateOwnerContextFactory {

    RateOwnerContext createContext(Principal userPrincipal);
}
