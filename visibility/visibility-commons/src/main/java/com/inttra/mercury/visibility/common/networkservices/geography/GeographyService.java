package com.inttra.mercury.visibility.common.networkservices.geography;

import com.google.inject.ImplementedBy;
import com.inttra.mercury.visibility.common.networkservices.geography.model.Geography;

import java.util.Optional;

@ImplementedBy(GeographyServiceImpl.class)
public interface GeographyService {
    Optional<Geography> getByLocationCode(String code);
    Optional<Geography> getById(Integer id);
    Optional<Geography> getByAliasAndOwnerId(String alias, Integer ownerId);
}
