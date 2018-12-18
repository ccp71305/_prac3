package com.inttra.mercury.rates.api.application;

import com.inttra.mercury.rates.commons.application.DateRangeOverlapPredicate;
import com.inttra.mercury.rates.commons.domain.model.CanonicalRate;
import com.inttra.mercury.rates.commons.infrastructure.RateOwnerContext;
import com.inttra.mercury.rates.commons.infrastructure.RateRepository;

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
    private final EvergreenSearchComponent evergreenSearchComponent;

    @Inject
    public RateSearchService(RateRepository rateRepository, RateOutboundEnricher outboundEnricher,
                             EvergreenSearchComponent evergreenSearchComponent) {
        this.rateRepository = rateRepository;
        this.outboundEnricher = outboundEnricher;
        this.evergreenSearchComponent = evergreenSearchComponent;
    }

    public List<CanonicalRate> search(RateOwnerContext context,
                                      String originUnloc,
                                      String destinationUnloc,
                                      LocalDate dateFrom,
                                      LocalDate dateTo) {

        List<CanonicalRate> unexpired = rateRepository.findUnexpired(context, originUnloc, destinationUnloc, dateFrom);
        Comparator<CanonicalRate> sortingByPriceAsc = Comparator.comparingDouble(rate -> rate.getTotalRate().getAmount());
        List<CanonicalRate> rates = unexpired.stream()
                .filter(CanonicalRate::isValid)
                .filter(new DateRangeOverlapPredicate(dateFrom, dateTo))
                .peek(outboundEnricher::enrich)
                .sorted(sortingByPriceAsc)
                .collect(Collectors.toList());

        rates.addAll(evergreenSearchComponent.findEvergreenRates(context, originUnloc, destinationUnloc, dateFrom));

        return rates;
    }
}