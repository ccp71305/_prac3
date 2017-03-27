package com.inttra.mercury.persistence.impl;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.connectors.db.ITransact;
import com.inttra.mercury.connectors.db.aurora.transact.TransactXMLImpl;
import com.inttra.mercury.model.location.Location;
import com.inttra.mercury.persistence.ILocationDao;

import java.io.IOException;
import java.text.ParseException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * {@inheritDoc}
 */
@Singleton
public class LocationDaoImpl implements ILocationDao {

    private ITransact<Location> transact = null;

    /**
     * {@inheritDoc}
     */
    @Inject
    public LocationDaoImpl(@TransactXMLImpl ITransact<Location> transact) {
        this.transact = transact;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Location addNewLocation(Location location) throws IOException {
        transact.insert(location);
        return transact.select(location);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Location updateExistingLocation(String id, Location location) throws IOException {
        // TODO: Implement this
        return null;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Location getLocationById(String id) throws IOException {
        final Location location = new Location().setId(id);
        return transact.select(location);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<Location> getLocation(String standardName, String countryReference, String subdivisionReference, Integer perPage, String sort) throws IOException {
        final Location location = new Location().setStandardName(standardName).setCountryReference(countryReference).setSubdivisionReference(subdivisionReference);

        return transact.select(location, null, null, "standardName-index");
    }

}