package com.inttra.mercury.kibisis.api.services;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.kibisis.api.model.Thing;

import java.util.List;
import java.util.Optional;

@Singleton
public final class ThingsService {
    private final ThingsRepository thingsRepository;

    @Inject
    public ThingsService(ThingsRepository thingsRepository) {
        this.thingsRepository = thingsRepository;
    }

    public List<Thing> getAllThings() {
        return thingsRepository.fetchAll();
    }

    public Optional<Thing> getThing(String thingId) {
        return thingsRepository.getById(thingId);
    }

    public Optional<Thing> delete(String thingId) {
        return thingsRepository.deleteById(thingId);
    }
}
