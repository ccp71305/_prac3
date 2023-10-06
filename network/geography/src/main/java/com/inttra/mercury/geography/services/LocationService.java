package com.inttra.mercury.geography.services;

import com.google.inject.Inject;
import com.inttra.mercury.geography.model.Location;
import com.inttra.mercury.geography.persistence.LocationDao;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;

@Slf4j
public class LocationService {
    private final LocationDao persistenceLayer;
    @Inject
    public LocationService(LocationDao persistenceLayer) {
        this.persistenceLayer = persistenceLayer;
    }

    public Location getLocationById(int id) throws IOException {
        return persistenceLayer.getLocationById(id);
    }
}
