package com.inttra.mercury.rates.commons.infrastructure;

import com.inttra.mercury.rates.commons.domain.model.RateOwner;

import java.security.Principal;

/**
 * Creates {@link RateOwnerContext} from inttra principal, which is analogue of tenant context.
 */
public interface RateOwnerContextFactory {

    RateOwnerContext createContext(Principal userPrincipal);

    RateOwnerContext createContext(RateOwner rateOwner);
}
