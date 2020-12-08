package com.inttra.mercury.visibility.networkservices.geography;

import com.inttra.mercury.visibility.networkservices.geography.model.Geography;

import java.util.Optional;

public interface GeographyService {
    Optional<Geography> getByLocationCode(String code);
    Optional<Geography> getById(String code);
    Optional<Geography> getByAlias(String code, Integer ownerId);
}
