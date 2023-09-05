package com.inttra.mercury.geography.persistence;

import com.google.inject.Inject;
import com.inttra.mercury.geography.model.GeographyIdentifier;
import com.inttra.mercury.geography.model.Subdivision;
import com.inttra.mercury.geography.model.SubdivisionIdentifierType;
import com.inttra.mercury.geography.persistence.mapper.aurora.SubdivisionMapper;
import com.inttra.mercury.model.Aka;
import com.inttra.mercury.model.Identifier;
import org.mybatis.guice.transactional.Transactional;

import java.io.IOException;
import java.util.Date;
import java.util.List;

/**
 * {@inheritDoc}
 */
public class SubdivisionDao {

    @Inject
    private SubdivisionMapper mapper;

    /**
     * {@inheritDoc}
     */
    @Transactional
    public Subdivision addNewSubdivision(Subdivision subdivision) throws IOException {
        mapper.insert(subdivision);

        if (subdivision.getIdentifiers() != null) {
            for (GeographyIdentifier<SubdivisionIdentifierType> identifier : subdivision.getIdentifiers()) {
                identifier.setParentId(subdivision.getId());
                mapper.insertIdentifiers(identifier);
            }
        }

        if (subdivision.getAka() != null) {
            for (Aka aka : subdivision.getAka()) {
                aka.setParentId(subdivision.getId());
                mapper.insertAka(aka);
            }
        }

        return getSubdivisionById(subdivision.getId());
    }

    @Transactional
    public Subdivision updateSubdivision(Subdivision subdivision) throws IOException {
        subdivision.setLastModifiedDateUtc(new Date());
        mapper.update(subdivision);

        if (subdivision.getIdentifiers() != null) {
            mapper.deleteIdentifiers(subdivision.getId());
            for (GeographyIdentifier<SubdivisionIdentifierType> identifier : subdivision.getIdentifiers()) {
                identifier.setParentId(subdivision.getId());
                mapper.insertIdentifiers(identifier);
            }
        }

        if (subdivision.getAka() != null) {
            mapper.deleteAka(subdivision.getId());
            for (Aka aka : subdivision.getAka()) {
                aka.setParentId(subdivision.getId());
                mapper.insertAka(aka);
            }
        }

        return getSubdivisionById(subdivision.getId());
    }

    @Transactional
    public Subdivision upsertSubdivision(Subdivision subdivision) throws IOException {
        subdivision.setLastModifiedDateUtc(new Date());
        mapper.update(subdivision);

        if (subdivision.getIdentifiers() != null) {
            for (GeographyIdentifier<SubdivisionIdentifierType> identifier : subdivision.getIdentifiers()) {
                identifier.setParentId(subdivision.getId());
                if (identifier.getId() == 0) {
                    mapper.insertIdentifiers(identifier);
                } else {
                    identifier.setLastModifiedDateUtc(new Date());
                    mapper.updateIdentifiers(identifier);
                }
            }
        }

        if (subdivision.getAka() != null) {
            for (Aka aka : subdivision.getAka()) {
                aka.setParentId(subdivision.getId());
                if (aka.getId() == 0) {
                    mapper.insertAka(aka);
                } else {
                    aka.setLastModifiedDateUtc(new Date());
                    mapper.updateAka(aka);
                }
            }
        }

        return getSubdivisionById(subdivision.getId());
    }

    /**
     * {@inheritDoc}
     */
    public Subdivision getSubdivisionById(int id) throws IOException {
        return mapper.selectById(id);
    }

    public List<Subdivision> getAllSubdivision() throws IOException {
        return mapper.selectAll();
    }

    @Transactional
    public int deleteSubdivision(int id){
        mapper.deleteIdentifiers(id);
        mapper.deleteAka(id);
        return mapper.delete(id);
    }

    /**
     * {@inheritDoc}
     */
    public List<Subdivision> getSubdivision(Subdivision subdivision) throws IOException {
        System.out.println("Before: " + subdivision.getCountryReference() );
        return mapper.select(subdivision);
    }

    @Transactional
    public int deleteAllSubdivision(){
        mapper.deleteAllIdentifiers();
        mapper.deleteAllAka();
        return mapper.deleteAll();
    }
}
