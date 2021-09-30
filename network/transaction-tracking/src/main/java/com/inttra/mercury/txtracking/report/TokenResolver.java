package com.inttra.mercury.txtracking.report;

import javax.ws.rs.core.MultivaluedMap;

public interface TokenResolver {

    String getToken();

    void resolveToken(final MultivaluedMap<String, String> params);
}
