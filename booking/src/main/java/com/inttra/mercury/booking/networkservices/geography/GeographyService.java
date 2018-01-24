package com.inttra.mercury.booking.networkservices.geography;


import com.inttra.mercury.booking.networkservices.alias.model.Alias;
import com.inttra.mercury.booking.networkservices.geography.model.Geography;

import java.util.List;
import java.util.Optional;

public interface GeographyService {
    String PATH_KEY = "geographyServicePath";

    Optional<Geography> getByLocationCode(String code);

    Optional<Alias> getByAlias(String alias, int ownerId);

    List<Geography> getByLocationCodes(List<String> codes);

}
