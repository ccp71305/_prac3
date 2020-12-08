package com.inttra.mercury.visibility.networkservices.geography;

import org.apache.ibatis.type.Alias;

import java.util.Optional;

public interface GeographyAliasService {
    public Optional<Alias> getByAliasAndOwnerId(String alias, Integer ownerId);
}
