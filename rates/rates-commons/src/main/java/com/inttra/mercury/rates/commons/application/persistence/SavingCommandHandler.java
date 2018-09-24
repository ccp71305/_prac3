package com.inttra.mercury.rates.commons.application.persistence;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.rates.commons.domain.model.CanonicalRate;
import com.inttra.mercury.rates.commons.domain.model.UpdateLogItem;
import com.inttra.mercury.rates.commons.infrastructure.RateOwnerContext;
import com.inttra.mercury.rates.commons.infrastructure.RateOwnerContextFactory;
import com.inttra.mercury.rates.commons.infrastructure.RateRepository;

import java.util.List;

import static java.util.stream.Collectors.toList;

@Singleton
public class SavingCommandHandler implements QueueCommandHandler {
    private final RateRepository rateRepository;
    private final RateOwnerContextFactory rateOwnerContextFactory;
    private final OverlapHandler overlapHandler;

    @Inject
    public SavingCommandHandler(RateRepository rateRepository, RateOwnerContextFactory rateOwnerContextFactory,
                                OverlapHandler overlapHandler) {
        this.rateRepository = rateRepository;
        this.rateOwnerContextFactory = rateOwnerContextFactory;
        this.overlapHandler = overlapHandler;
    }

    @Timed
    @Override
    public void onCanonicalRateSaveCommand(QueueCommand.CanonicalRateSaveCommand command) {
        CanonicalRate canonicalRate = command.getCanonicalRate();
        List<CanonicalRate> overlappingRates = findOverlappingRates(canonicalRate);
        if (overlappingRates.isEmpty()) {
            canonicalRate.updateAuditLog(UpdateLogItem.from(command));
            rateRepository.saveThrottled(canonicalRate);
        } else {
            List<CanonicalRate> ratesToSave = overlapHandler.handleOverlapping(canonicalRate, overlappingRates);
            ratesToSave.stream()
                    .peek(rate -> rate.updateAuditLog(UpdateLogItem.from(command)))
                    .forEach(rateRepository::saveThrottled);
        }
    }

    private List<CanonicalRate> findOverlappingRates(CanonicalRate canonicalRate) {
        RateOwnerContext context = rateOwnerContextFactory.createContext(canonicalRate.getRateOwner());
        List<CanonicalRate> unexpired = rateRepository.findUnexpired(context,
                canonicalRate.getOrigin().getUnloCode(),
                canonicalRate.getDestination().getUnloCode(),
                canonicalRate.getEffectiveFrom());
        return unexpired.stream()
                .filter(new EquivalentRatePredicate(canonicalRate))
                .collect(toList());
    }
}