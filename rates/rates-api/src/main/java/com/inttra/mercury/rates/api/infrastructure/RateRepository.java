package com.inttra.mercury.rates.api.infrastructure;

import com.inttra.mercury.rates.api.domain.model.CanonicalRate;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface RateRepository {
    CanonicalRate save(CanonicalRate rate);

    List<CanonicalRate> saveBatch(List<CanonicalRate> rates);

    Optional<CanonicalRate> loadOne(RateOwnerContext context, String hashKey);

    List<CanonicalRate> findUnexpired(RateOwnerContext context,
                                      String originUnloc,
                                      String destinationUnloc,
                                      LocalDate sinceDate);
}
