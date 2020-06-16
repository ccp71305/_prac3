package com.inttra.mercury.booking.networkservices.geography;

import com.inttra.mercury.booking.networkservices.alias.model.Alias;
import com.inttra.mercury.booking.networkservices.geography.model.Country;
import com.inttra.mercury.booking.networkservices.geography.model.Geography;

import java.util.List;
import java.util.Optional;

public interface GeographyService {
    Optional<Geography> getByLocationCode(String code);

    Optional<Geography> getByAlias(String alias, int ownerId);

    Optional<Alias> findAlias(int locationId, int ownerId);

    List<Geography> getByLocationCodes(List<String> codes);

    Optional<Country> getCountryById(Integer id);

    Optional<Geography> getGeographyById(Integer id);

    Optional<Country> getCountryByISOCode(String isoCodeValue);

    Optional<Country> getCountryByName(String countryName);

    Optional<Geography> getPartnerCustomGeography(String inttraCompanyId, String unlocCode);
}
