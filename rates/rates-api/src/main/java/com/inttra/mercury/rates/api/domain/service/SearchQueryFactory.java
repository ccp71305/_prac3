package com.inttra.mercury.rates.api.domain.service;

import com.google.inject.Inject;
import com.google.inject.Provider;
import com.google.inject.Singleton;
import com.inttra.atlantida.network.country.Country;
import com.inttra.atlantida.network.country.CountryClient;
import com.inttra.atlantida.network.country.CountryNotFoundException;
import com.inttra.atlantida.network.geography.Geography;
import com.inttra.atlantida.network.geography.GeographyClient;
import com.inttra.atlantida.network.geography.GeographyNotFoundException;
import com.inttra.atlantida.network.geography.SimpleGeography;
import com.inttra.mercury.rates.api.domain.model.SearchQuery;
import com.inttra.mercury.rates.api.infrastructure.utils.DateTimeUtils;
import com.inttra.mercury.rates.commons.domain.model.CanonicalLocation;
import lombok.extern.slf4j.Slf4j;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

@Singleton
@Slf4j
public class SearchQueryFactory {
    private final GeographyClient geographyClient;
    private final CountryClient countryClient;
    private final Provider<Clock> clockProvider;

    @Inject
    public SearchQueryFactory(GeographyClient geographyClient, CountryClient countryClient, Provider<Clock> clockProvider) {
        this.geographyClient = geographyClient;
        this.countryClient = countryClient;
        this.clockProvider = clockProvider;
    }

    public Optional<SearchQuery> createSearchQuery(String originUnLoCode, String destinationUnLoCode,
                                                   LocalDate effectiveFrom, LocalDate effectiveUntil) {
        Optional<CanonicalLocation> originOrEmpty = canonicalLocation(originUnLoCode);
        if (!originOrEmpty.isPresent()) {
            return Optional.empty();
        }

        Optional<CanonicalLocation> destinationOrEmpty = canonicalLocation(destinationUnLoCode);
        if (!destinationOrEmpty.isPresent()) {
            return Optional.empty();
        }

        return Optional.of(new SearchQuery(originOrEmpty.get(), destinationOrEmpty.get(),
                effectiveFrom, effectiveUntil, LocalDateTime.now(clockProvider.get()),
                DateTimeUtils.amountOfWeeksBetween(effectiveFrom, effectiveUntil)));
    }

    private Optional<CanonicalLocation> canonicalLocation(String unLoCode) {
        try {
            Geography geography = geographyClient.getByUnloCode(unLoCode);
            Country country = countryClient.getByCountryId(geography.getCountryId());

            SimpleGeography simpleGeography = SimpleGeography.builder()
                    .locationId(geography.getLocationId())
                    .locationName(geography.getLocationName())
                    .unLocode(geography.getUnLocode())
                    .subdivisionName(geography.getSubdivisionName())
                    .countryName(geography.getCountryName())
                    .countryId(geography.getCountryId())
                    .countryCode(country.getAlphaCode().orElse(null))
                    .build();
            return Optional.of(CanonicalLocation.fromGeography(simpleGeography));
        } catch (GeographyNotFoundException | CountryNotFoundException ex) {
            log.error("SearchQueryFactory", ex);
            return Optional.empty();
        }
    }
}
