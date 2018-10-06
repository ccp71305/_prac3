package com.inttra.mercury.rates.commons.application.persistence;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.rates.commons.domain.model.CanonicalAddon;
import com.inttra.mercury.rates.commons.domain.model.CanonicalRate;
import com.inttra.mercury.rates.commons.domain.model.UpdateLogItem;
import com.inttra.mercury.rates.commons.infrastructure.AddonRepository;
import com.inttra.mercury.rates.commons.infrastructure.RateOwnerContext;
import com.inttra.mercury.rates.commons.infrastructure.RateOwnerContextFactory;
import com.inttra.mercury.rates.commons.infrastructure.RateRepository;

import java.util.List;

import static java.util.stream.Collectors.toList;

@Singleton
public class SavingCommandHandler implements QueueCommandHandler {
    private final RateRepository rateRepository;
    private final AddonRepository addonRepository;
    private final RateOwnerContextFactory rateOwnerContextFactory;
    private final RateOverlapHandler rateOverlapHandler;
    private final AddonOverlapHandler addonOverlapHandler;

    @Inject
    public SavingCommandHandler(RateRepository rateRepository, AddonRepository addonRepository,
                                RateOwnerContextFactory rateOwnerContextFactory, RateOverlapHandler rateOverlapHandler,
                                AddonOverlapHandler addonOverlapHandler) {
        this.rateRepository = rateRepository;
        this.addonRepository = addonRepository;
        this.rateOwnerContextFactory = rateOwnerContextFactory;
        this.rateOverlapHandler = rateOverlapHandler;
        this.addonOverlapHandler = addonOverlapHandler;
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
            List<CanonicalRate> ratesToSave = rateOverlapHandler.handleOverlapping(canonicalRate, overlappingRates);
            ratesToSave.stream()
                    .peek(rate -> rate.updateAuditLog(UpdateLogItem.from(command)))
                    .forEach(rateRepository::saveThrottled);
        }
    }

    @Override
    public void onCanonicalAddonSaveCommand(QueueCommand.CanonicalAddonSaveCommand command) {
        CanonicalAddon canonicalAddon = command.getCanonicalAddon();
        List<CanonicalAddon> overlappingAddons = findOverlappingAddons(canonicalAddon);
        if (overlappingAddons.isEmpty()) {
            canonicalAddon.updateAuditLog(UpdateLogItem.from(command));
            addonRepository.saveThrottled(canonicalAddon);
        } else {
            List<CanonicalAddon> addonsToSave = addonOverlapHandler.handleOverlapping(canonicalAddon, overlappingAddons);
            addonsToSave.stream()
                    .peek(addon -> addon.updateAuditLog(UpdateLogItem.from(command)))
                    .forEach(addonRepository::saveThrottled);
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

    private List<CanonicalAddon> findOverlappingAddons(CanonicalAddon canonicalAddon) {
        List<CanonicalAddon> unexpired = addonRepository.findUnexpired(canonicalAddon.getAddOnLocation().getUnloCode(),
                canonicalAddon.getPortLocation().getUnloCode(),
                canonicalAddon.getEffectiveFrom());
        return unexpired.stream()
                .filter(new EquivalentAddonPredicate(canonicalAddon))
                .collect(toList());
    }
}