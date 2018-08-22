package com.inttra.mercury.rates.application.search;

import com.inttra.mercury.rates.domain.model.CanonicalRate;
import com.inttra.mercury.rates.infrastructure.RateOwnerContext;
import com.inttra.mercury.rates.infrastructure.RateRepository;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Singleton
public class RateSearchService {
    private final RateRepository rateRepository;
    private final RateOutboundEnricher outboundEnricher;

    @Inject
    public RateSearchService(RateRepository rateRepository, RateOutboundEnricher outboundEnricher) {
        this.rateRepository = rateRepository;
        this.outboundEnricher = outboundEnricher;
    }

    public List<CanonicalRate> search(RateOwnerContext context,
                                      String originUnloc,
                                      String destinationUnloc,
                                      LocalDate dateFrom,
                                      LocalDate dateTo) {

        List<CanonicalRate> unexpired = rateRepository.findUnexpired(context, originUnloc, destinationUnloc, dateFrom);
        Comparator<CanonicalRate> sortingByPriceAsc = Comparator.comparingDouble(rate -> rate.getTotalRate().getAmount());
        return unexpired.stream()
                .filter(new DateRangePredicate(dateFrom, dateTo))
                .sorted(sortingByPriceAsc)
                .peek(outboundEnricher::enrich)
                .collect(Collectors.toList());
    }
}