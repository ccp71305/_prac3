package com.inttra.mercury.rates.api.application.persistence;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.rates.api.domain.model.CanonicalRate;
import com.inttra.mercury.rates.api.infrastructure.RateRepository;

@Singleton
public class SavingCommandHandler implements QueueCommandHandler {
    private final RateRepository rateRepository;

    @Inject
    public SavingCommandHandler(RateRepository rateRepository) {
        this.rateRepository = rateRepository;
    }

    @Override
    public void onCanonicalRateSaveCommand(QueueCommand.CanonicalRateSaveCommand command) {
        CanonicalRate canonicalRate = command.getCanonicalRate();
        rateRepository.save(canonicalRate);
    }
}
