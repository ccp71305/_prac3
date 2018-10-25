package com.inttra.mercury.rates.api.application;

import com.inttra.mercury.rates.commons.application.AddonDateRangeOverlapPredicate;
import com.inttra.mercury.rates.commons.domain.model.CanonicalAddon;
import com.inttra.mercury.rates.commons.infrastructure.AddonRepository;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Singleton
public class AddonSearchService {
    private final AddonRepository addonRepository;
    private final AddonOutboundEnricher outboundEnricher;

    @Inject
    public AddonSearchService(AddonRepository addonRepository, AddonOutboundEnricher outboundEnricher) {
        this.addonRepository = addonRepository;
        this.outboundEnricher = outboundEnricher;
    }

    public List<CanonicalAddon> search(String originUnloc,
                                       String destinationUnloc,
                                       LocalDate dateFrom,
                                       LocalDate dateTo) {

        List<CanonicalAddon> unexpired = addonRepository.findUnexpired(originUnloc, destinationUnloc, dateFrom);
        Comparator<CanonicalAddon> sortingByPriceAsc = Comparator.comparingDouble(addon -> addon.getTotalRate().getAmount());
        return unexpired.stream()
                .filter(CanonicalAddon::isValid)
                .filter(new AddonDateRangeOverlapPredicate(dateFrom, dateTo))
                .peek(outboundEnricher::enrich)
                .sorted(sortingByPriceAsc)
                .collect(Collectors.toList());
    }
}