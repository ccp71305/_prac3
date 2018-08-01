package com.inttra.mercury.rates.infrastructure;

import com.inttra.mercury.rates.domain.model.Rate;

import java.util.List;
import java.util.Optional;

public interface RateRepository {
    Rate save(Rate rate);

    List<Rate> saveAll(List<Rate> rates);

    Optional<Rate> rateOfId(String rateId);

    List<Rate> ratesByPortPair(String pol, String pod);
}
