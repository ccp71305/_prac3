package com.inttra.mercury.vas.mappers;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.vas.model.inttra.request.RoutingsRequest;

/**
 * Interface for mapping an INTTRA Routing Request to a carrier specific request of type R
 *
 * @param <R> Type of Carrier's Routing Request
 */
public interface InttraToCarrierRoutingRequestMapper<R> {

    R mapRequest(RoutingsRequest inttraRoutingRequest, InttraPrincipal actor);
}
