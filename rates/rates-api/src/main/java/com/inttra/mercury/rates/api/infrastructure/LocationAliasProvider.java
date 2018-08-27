package com.inttra.mercury.rates.api.infrastructure;

public interface LocationAliasProvider {
    /**
     * @param ownerId - not null id of alias owner
     * @param alias   - not null alais for validators
     * @return validators for provided alias
     */
    String getLocationByAlias(Integer ownerId, String alias);
}
