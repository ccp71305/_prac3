package com.inttra.mercury.visibility.common.networkservices.geography;


import com.google.inject.ImplementedBy;
import com.inttra.mercury.visibility.common.networkservices.geography.model.Alias;

import java.util.Optional;

@ImplementedBy(GeographyAliasServiceImpl.class)
public interface GeographyAliasService {
    public Optional<Alias> getByAliasAndOwnerId(String alias, Integer ownerId);
    public Optional<Alias> getByLocationIdAndOwnerId(Integer locationId, Integer ownerId);
}
