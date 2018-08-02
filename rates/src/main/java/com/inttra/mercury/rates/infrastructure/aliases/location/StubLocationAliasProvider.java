package com.inttra.mercury.rates.infrastructure.aliases.location;

import com.inttra.mercury.rates.infrastructure.LocationAliasProvider;

import javax.inject.Singleton;

@Singleton
public class StubLocationAliasProvider implements LocationAliasProvider {

    @Override
    public String getLocationByAlias(Integer ownerId, String alias) {
        return alias;
    }
}
