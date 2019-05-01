package com.inttra.mercury.common.networkservices.geography;

import com.inttra.mercury.common.networkservices.geography.model.Country;
import com.inttra.mercury.common.networkservices.geography.model.Geography;

import java.util.List;
import java.util.Optional;

public interface GeographyService {
    Optional<Geography> getByLocationCode(String code);

    List<Geography> getByLocationCodes(List<String> codes);

    Optional<Country> getCountryById(Integer id);

    Optional<Geography> getGeographyById(Integer id);

    Optional<Country> getCountryByISOCode(String isoCodeValue);
}
