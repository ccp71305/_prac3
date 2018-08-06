package com.inttra.mercury.rates.infrastructure;

import com.inttra.mercury.rates.domain.model.CanonicalRate;
import com.inttra.mercury.rates.infrastructure.repository.RangeKeyStartFrom;

import java.util.List;
import java.util.Optional;

public interface RateRepository {
    CanonicalRate save(CanonicalRate rate);

    List<CanonicalRate> saveAll(List<CanonicalRate> rates);

    Optional<CanonicalRate> findOne(String hashKey, String rangeKey);

    List<CanonicalRate> findUpperRange(String hashKey, RangeKeyStartFrom rangeKeyStart);
}
