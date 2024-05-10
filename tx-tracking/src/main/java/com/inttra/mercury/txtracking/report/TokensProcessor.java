package com.inttra.mercury.txtracking.report;

import com.google.inject.Inject;

import jakarta.ws.rs.core.MultivaluedMap;
import java.util.List;

public class TokensProcessor {

    private final List<TokenResolver> tokenResolvers;

    @Inject
    public TokensProcessor(final List<TokenResolver> tokenResolvers) {
        this.tokenResolvers = tokenResolvers;
    }

    public void apply(final MultivaluedMap<String, String> params) {
        for (TokenResolver tokenResolver : tokenResolvers) {
            tokenResolver.resolveToken(params);
        }
    }
}
