package com.inttra.mercury.rates.infrastructure;

import com.inttra.mercury.rates.domain.model.CanonicalRate;
import com.inttra.mercury.rates.infrastructure.repository.RangeKeyStartFrom;
import com.inttra.mercury.rates.infrastructure.repository.RateKeyFactory;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface RateRepository {
    CanonicalRate save(CanonicalRate rate);

    List<CanonicalRate> saveBatch(List<CanonicalRate> rates);

    Optional<CanonicalRate> loadOne(RateOwnerContext context, String hashKey, String rangeKey);

    List<CanonicalRate> findUnexpired(RateOwnerContext context,
                                      RateKeyFactory.ValidityMarker validityMarker,
                                      int originLocationId,
                                      int destinationLocationId,
                                      LocalDate sinceDate);
}
