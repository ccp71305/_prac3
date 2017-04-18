package com.inttra.mercury.location.persistence;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.connectors.db.ITransact;
import com.inttra.mercury.connectors.db.aurora.transact.TransactXMLImpl;
import com.inttra.mercury.location.model.Location;
import com.inttra.mercury.location.model.LocationFunction;
import com.inttra.mercury.model.Aka;
import com.inttra.mercury.model.Identifier;
import com.inttra.mercury.location.model.Location;
import com.inttra.mercury.location.model.LocationIdentifierType;
import com.inttra.mercury.location.persistence.mapper.aurora.LocationMapper;
import org.mybatis.guice.transactional.Transactional;

import java.io.IOException;
import java.util.List;

/**
 * {@inheritDoc}
 */
@Singleton
public class LocationDao {

    @Inject
    private LocationMapper mapper;

    /**
     * {@inheritDoc}
     */
    @Transactional
    public Location addNewLocation(Location location) throws IOException {
        mapper.insert(location);

        if (location.getIdentifiers() != null) {
            for (Identifier<LocationIdentifierType> identifier : location.getIdentifiers()) {
                identifier.setParentId(location.getId());
                mapper.insertIdentifiers(identifier);
            }
        }

        if (location.getAka() != null) {
            for (Aka aka : location.getAka()) {
                aka.setParentId(location.getId());
                mapper.insertAka(aka);
            }
        }

        if (location.getFunctions() != null) {
            for (LocationFunction locationFunction : location.getFunctions()) {
                locationFunction.setLocationReferenceId(location.getId());
                mapper.insertLocationFunction(locationFunction);
            }
        }

        return location;
    }

    @Transactional
    public Location upsertLocation(Location location) throws IOException {
        mapper.update(location);

        if (location.getIdentifiers() != null) {
            for (Identifier<LocationIdentifierType> identifier : location.getIdentifiers()) {
                if (identifier.getId() == 0) {
                    mapper.insertIdentifiers(identifier);
                } else {
                    mapper.updateIdentifiers(identifier);
                }
            }
        }

        if (location.getAka() != null) {
            for (Aka aka : location.getAka()) {
                if (aka.getId() == 0) {
                    mapper.insertAka(aka);
                } else {
                    mapper.updateAka(aka);
                }
            }
        }

        if (location.getFunctions() != null) {
            for (LocationFunction locationFunction : location.getFunctions()) {
                if (locationFunction.getId() == 0) {
                    mapper.insertLocationFunction(locationFunction);
                } else {
                    mapper.updateLocationFunction(locationFunction);
                }
            }
        }

        return location;
    }

    /**
     * {@inheritDoc}
     */
    public Location getLocationById(int id) throws IOException {
        return mapper.selectById(id);
    }

    public List<Location> getAllLocation() throws IOException {
        return mapper.selectAll();
    }

    @Transactional
    public int deleteLocation(int id){
        mapper.deleteIdentifiers(id);
        mapper.deleteAka(id);
        return mapper.delete(id);
    }

    /**
     * {@inheritDoc}
     */
    public List<Location> getLocation(Location location) throws IOException {
        return mapper.select(location);
    }
}