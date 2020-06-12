package com.inttra.mercury.geography.services;


import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.geography.model.CustomLocation;
import com.inttra.mercury.geography.persistence.CustomLocationDao;

import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Response;
import java.util.List;
import java.util.Optional;

@Singleton
public class CustomLocationService {

    private final CustomLocationDao persistenceLayer;

    @Inject
    public CustomLocationService(CustomLocationDao persistenceLayer) {
        this.persistenceLayer = persistenceLayer;
    }

    public CustomLocation addCustomLocation(CustomLocation customLocation) {
        validateCustomLocation(customLocation);
        persistenceLayer.addCustomLocation(customLocation);
        return persistenceLayer.getCustomLocationById(customLocation.getId());
    }

    public CustomLocation updateCustomLocation(CustomLocation customLocation) {

        if (customLocation.getId() == 0 || getCustomLocationById(customLocation.getId()) == null) {
            throw new WebApplicationException("Custom location not found for id: " + customLocation.getId());
        }

        persistenceLayer.updateCustomLocation(customLocation);
        return persistenceLayer.getCustomLocationById(customLocation.getId());
    }

    public CustomLocation getCustomLocationById(int customLocationId) {
        return persistenceLayer.getCustomLocationById(customLocationId);
    }

    public int deleteCustomLocation(int id, String lastModifiedBy) {
        return persistenceLayer.deleteCustomLocation(id, lastModifiedBy);
    }

    public Optional<CustomLocation> getCustomLocation(String unlocCode) {
        return Optional.ofNullable(persistenceLayer.selectCustomLocation(unlocCode));
    }

    public List<CustomLocation> getAllCustomLocations() {
        return persistenceLayer.selectAllCustomLocations();
    }

    private boolean validateCustomLocation(CustomLocation customLocation) throws WebApplicationException {

        if (persistenceLayer.getLocIdentifierCount(customLocation.getUnlocCode()) > 0) {
            throw new WebApplicationException("UnlocCode exists in LocationIdentifier", Response.Status.BAD_REQUEST);
        }
        if (persistenceLayer.getCustomLocationCount(customLocation.getUnlocCode()) > 0) {
            throw new WebApplicationException("UnlocCode exists in CustomLocation", Response.Status.BAD_REQUEST);
        }

        return true;
    }


}
