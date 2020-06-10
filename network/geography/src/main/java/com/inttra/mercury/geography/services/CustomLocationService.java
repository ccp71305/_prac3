package com.inttra.mercury.geography.services;


import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.geography.model.CustomLocation;
import com.inttra.mercury.geography.persistence.CustomLocationDao;
import org.apache.ibatis.exceptions.PersistenceException;

import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Response;
import java.io.IOException;
import java.util.List;

@Singleton
public class CustomLocationService {

    private final CustomLocationDao persistenceLayer;

    @Inject
    public CustomLocationService(CustomLocationDao persistenceLayer) {
        this.persistenceLayer = persistenceLayer;
    }

    public CustomLocation addCustomLocation(CustomLocation customLocation) {
        validateCustomLocation(customLocation);
        int id = persistenceLayer.addCustomLocation(customLocation);
        return persistenceLayer.getCustomLocationById(customLocation.getId());
    }

    public CustomLocation updateCustomLocation(CustomLocation customLocation) {
        validateCustomLocation(customLocation);
        persistenceLayer.updateCustomLocation(customLocation);
        return persistenceLayer.getCustomLocationById(customLocation.getId());
    }

    public int deleteCustomLocation(int id, String lastModifiedBy) {
        return persistenceLayer.deleteCustomLocation(id, lastModifiedBy);
    }

    public CustomLocation getCustomLocation(String unlocCode) {
        return persistenceLayer.selectCustomLocation(unlocCode);
    }

    public List<CustomLocation> getAllCustomLocations() {
        return persistenceLayer.selectAllCustomLocations();
    }

    private CustomLocation buildCustomLocation(int id, String unlocCode) {
        return CustomLocation.builder().id(id).unlocCode(unlocCode).build();
    }

    private boolean validateCustomLocation(CustomLocation customLocation) throws WebApplicationException {

        if (persistenceLayer.chkIfUnlocCodeExistsInLocIdentifier(customLocation.getUnlocCode()) > 0) {
            throw new WebApplicationException("UnlocCode exists in LocationIdentifier", Response.Status.BAD_REQUEST);
        }
        if (persistenceLayer.chkIfUnlocCodeExistsInLocIdentifier(customLocation.getUnlocCode()) > 0) {
            throw new WebApplicationException("UnlocCode exists in CustomLocation", Response.Status.BAD_REQUEST);
        }

        return true;
    }


}
