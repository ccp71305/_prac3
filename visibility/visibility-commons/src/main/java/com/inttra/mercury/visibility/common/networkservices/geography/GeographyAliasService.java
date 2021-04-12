package com.inttra.mercury.visibility.common.networkservices.geography;


import com.inttra.mercury.visibility.common.networkservices.geography.model.Alias;

import java.util.Optional;

public interface GeographyAliasService {
    public Optional<Alias> getByAliasAndOwnerId(String alias, Integer ownerId);
}
