package com.inttra.mercury.geography.services;


import com.google.inject.Inject;
import com.inttra.mercury.geography.model.CustomLocation;
import com.inttra.mercury.geography.persistence.CustomLocationDao;

import jakarta.ws.rs.WebApplicationException;
import java.util.List;
import java.util.Optional;

public class CustomLocationService {

    private final CustomLocationDao persistenceLayer;

    @Inject
    public CustomLocationService(CustomLocationDao persistenceLayer) {
        this.persistenceLayer = persistenceLayer;
    }

    public CustomLocation addCustomLocation(CustomLocation customLocation) {
        customLocation.setUnlocCode(customLocation.getUnlocCode().trim());
        customLocation.setStandardName(customLocation.getStandardName().trim());
        validateCustomLocation(customLocation);
        persistenceLayer.addCustomLocation(customLocation);
        return persistenceLayer.getCustomLocationById(customLocation.getId());
    }

    public CustomLocation updateCustomLocation(CustomLocation customLocation, int id) {
        if (id == 0 || getCustomLocationById(id) == null) {
            throw new IllegalArgumentException ("Custom location not found for id: " + id);
        }
        Optional<CustomLocation> existingCustomLocation = getCustomLocationIgnoreStatus(customLocation.getUnlocCode());
        if(existingCustomLocation.isPresent() && existingCustomLocation.get().getId() != id ) {
            throw new IllegalArgumentException ("UnlocCode is mapped to a different id.");
        }
        customLocation.setId(id);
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

    private Optional<CustomLocation> getCustomLocationIgnoreStatus(String unlocCode) {
        return Optional.ofNullable(persistenceLayer.getCustomLocationIgnoreStatus(unlocCode));
    }

    public List<CustomLocation> getAllCustomLocations() {
        return persistenceLayer.selectAllCustomLocations();
    }

    public List<CustomLocation> getCustomLocationsByName(String standardName) {
        return persistenceLayer.selectCustomLocationsByName(standardName);
    }

    private boolean validateCustomLocation(CustomLocation customLocation) throws WebApplicationException {

        if (persistenceLayer.getLocIdentifierCount(customLocation.getUnlocCode()) > 0) {
            throw new IllegalArgumentException("UnlocCode exists in LocationIdentifier");
        }
        if (persistenceLayer.getCustomLocationCount(customLocation.getUnlocCode()) > 0) {
            throw new IllegalArgumentException("UnlocCode exists in CustomLocation");
        }

        return true;
    }


}
