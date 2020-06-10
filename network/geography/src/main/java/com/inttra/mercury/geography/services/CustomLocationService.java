package com.inttra.mercury.geography.services;


import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.geography.model.CustomLocation;
import com.inttra.mercury.geography.persistence.CustomLocationDao;

import javax.ws.rs.QueryParam;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Response;
import java.io.IOException;

@Singleton
public class CustomLocationService {

    private final CustomLocationDao persistenceLayer;

    @Inject
    public CustomLocationService(CustomLocationDao persistenceLayer) {
        this.persistenceLayer = persistenceLayer;
    }

    public CustomLocation addCustomLocation(CustomLocation customLocation) throws Exception {
        if (validateCustomLocation(customLocation)) {
            throw new WebApplicationException(Response.Status.BAD_REQUEST);
        }
        int id = persistenceLayer.addCustomLocation(customLocation);
        return persistenceLayer.getCustomLocationById(customLocation.getId());
    }

    public CustomLocation updateCustomLocation(CustomLocation customLocation) throws Exception {
        if (validateCustomLocation(customLocation)) {
            throw new WebApplicationException(Response.Status.BAD_REQUEST);
        }
        persistenceLayer.updateCustomLocation(customLocation);
        return persistenceLayer.getCustomLocationById(customLocation.getId());
    }

    public int deleteCustomLocation(CustomLocation customLocation) throws IOException {
        return persistenceLayer.deleteCustomLocation(customLocation);
    }

    public CustomLocation getCustomLocation(int id, String unlocCode) throws IOException {
        return persistenceLayer.selectCustomLocation(buildCustomLocation(id, unlocCode));
    }

    private CustomLocation buildCustomLocation(int id, String unlocCode) {
        return CustomLocation.builder().id(id).unlocCode(unlocCode).build();
    }

    private boolean validateCustomLocation(CustomLocation customLocation) {

        if (persistenceLayer.selectUnlocCodeFromLocIdentifier(customLocation.getUnlocCode()) > 0) {
            return true;
        }
        if (persistenceLayer.selectUnlocCodeFromCustomLocation(customLocation.getUnlocCode()) > 0) {
            return true;
        }

        return false;
    }


}
