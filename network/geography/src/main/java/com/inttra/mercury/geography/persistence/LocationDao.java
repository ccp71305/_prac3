package com.inttra.mercury.geography.persistence;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.geography.model.GeographyIdentifier;
import com.inttra.mercury.geography.model.Location;
import com.inttra.mercury.geography.model.LocationFunction;
import com.inttra.mercury.geography.model.LocationIdentifierType;
import com.inttra.mercury.geography.persistence.mapper.aurora.LocationMapper;
import com.inttra.mercury.model.Aka;
import org.mybatis.guice.transactional.Transactional;

import java.io.IOException;
import java.util.Date;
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
            for (GeographyIdentifier<LocationIdentifierType> identifier : location.getIdentifiers()) {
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

        return getLocationById(location.getId());
    }

    @Transactional
    public Location updateLocation(Location location) throws IOException {
        location.setLastModifiedDateUtc(new Date());
        mapper.update(location);

        if (location.getIdentifiers() != null) {
            mapper.deleteIdentifiers(location.getId());
            for (GeographyIdentifier<LocationIdentifierType> identifier : location.getIdentifiers()) {
                identifier.setParentId(location.getId());
                mapper.insertIdentifiers(identifier);
            }
        }

        if (location.getAka() != null) {
            mapper.deleteAka(location.getId());
            for (Aka aka : location.getAka()) {
                aka.setParentId(location.getId());
                mapper.insertAka(aka);
            }
        }

        if (location.getFunctions() != null) {
            mapper.deleteLocationFunction(location.getId());
            for (LocationFunction locationFunction : location.getFunctions()) {
                mapper.insertLocationFunction(locationFunction);
            }
        }

        return getLocationById(location.getId());
    }


    @Transactional
    public Location upsertLocation(Location location) throws IOException {
        location.setLastModifiedDateUtc(new Date());
        mapper.update(location);

        if (location.getIdentifiers() != null) {
            for (GeographyIdentifier<LocationIdentifierType> identifier : location.getIdentifiers()) {
                identifier.setParentId(location.getId());
                if (identifier.getId() == 0) {
                    mapper.insertIdentifiers(identifier);
                } else {
                    identifier.setLastModifiedDateUtc(new Date());
                    mapper.updateIdentifiers(identifier);
                }
            }
        }

        if (location.getAka() != null) {
            for (Aka aka : location.getAka()) {
                aka.setParentId(location.getId());
                if (aka.getId() == 0) {
                    mapper.insertAka(aka);
                } else {
                    aka.setLastModifiedDateUtc(new Date());
                    mapper.updateAka(aka);
                }
            }
        }

        if (location.getFunctions() != null) {
            for (LocationFunction locationFunction : location.getFunctions()) {
                if (locationFunction.getId() == 0) {
                    mapper.insertLocationFunction(locationFunction);
                } else {
                    locationFunction.setLastModifiedDateUtc(new Date());
                    mapper.updateLocationFunction(locationFunction);
                }
            }
        }

        return getLocationById(location.getId());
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
        mapper.deleteLocationFunction(id);
        return mapper.delete(id);
    }

    /**
     * {@inheritDoc}
     */
    public List<Location> getLocation(Location location) throws IOException {
        return mapper.select(location);
    }

    @Transactional
    public int deleteAllLocation(){
        mapper.deleteAllIdentifiers();
        mapper.deleteAllAka();
        mapper.deleteAllLocationFunction();
        return mapper.deleteAll();
    }
}