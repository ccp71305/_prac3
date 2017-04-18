package com.inttra.mercury.location.persistence;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.connectors.db.ITransact;
import com.inttra.mercury.connectors.db.aurora.transact.TransactXMLImpl;
import com.inttra.mercury.location.model.Location;
import org.mybatis.guice.transactional.Transactional;

import java.io.IOException;
import java.util.List;

/**
 * {@inheritDoc}
 */
@Singleton
public class LocationDao {

    private ITransact<Location> transact = null;

    /**
     * {@inheritDoc}
     */
    @Inject
    public LocationDao(@TransactXMLImpl ITransact<Location> transact) {
        this.transact = transact;
    }

    /**
     * {@inheritDoc}
     */
    @Transactional
    public Location addNewLocation(Location location) throws IOException {
        transact.insert(location);
        return transact.select(location);
    }

    /**
     * {@inheritDoc}
     */
    @Transactional
    public Location updateExistingLocation(String id, Location location) throws IOException {
        // TODO: Implement this
        return null;
    }

    /**
     * {@inheritDoc}
     */
    public Location getLocationById(int id) throws IOException {
        final Location location = Location.builder().id(id).build();
        return transact.select(location);
    }

    /**
     * {@inheritDoc}
     */
    public List<Location> getLocation(String standardName, int countryReference, int subdivisionReference, Integer perPage, String sort) throws IOException {
        final Location location = Location.builder().standardName(standardName).countryReference(countryReference).subdivisionReference(subdivisionReference).build();

        return transact.select(location, null, null, "standardName-index");
    }

}