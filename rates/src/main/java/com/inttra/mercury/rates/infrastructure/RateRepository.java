package com.inttra.mercury.rates.infrastructure;

import com.inttra.mercury.rates.domain.model.CanonicalRate;

import java.util.List;
import java.util.Optional;

public interface RateRepository {
    CanonicalRate save(CanonicalRate rate);

    List<CanonicalRate> saveAll(List<CanonicalRate> rates);

    Optional<CanonicalRate> rateOfId(String rateId);

    List<CanonicalRate> ratesByPortPair(String pol, String pod);
}
