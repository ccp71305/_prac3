package com.inttra.mercury.subdivision.persistence;

import com.google.inject.Inject;
import com.inttra.mercury.base.GuiceDatabaseRule;
import com.inttra.mercury.connectors.db.ITransact;
import com.inttra.mercury.connectors.db.aurora.transact.TransactXMLImpl;
import com.inttra.mercury.subdivision.model.Subdivision;
import com.inttra.mercury.subdivision.model.SubdivisionIdentifierType;
import com.inttra.mercury.subdivision.persistence.SubdivisionDao;
import com.inttra.mercury.subdivision.persistence.mapper.aurora.SubdivisionMapper;
import com.inttra.mercury.model.Aka;
import com.inttra.mercury.model.Identifier;
import com.inttra.mercury.subdivision.model.Subdivision;
import com.inttra.mercury.subdivision.persistence.mapper.aurora.SubdivisionMapper;
import org.mybatis.guice.transactional.Transactional;

import java.io.IOException;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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
            for (Identifier<SubdivisionIdentifierType> identifier : subdivision.getIdentifiers()) {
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

        return subdivision;
    }

    @Transactional
    public Subdivision upsertSubdivision(Subdivision subdivision) throws IOException {
        mapper.update(subdivision);

        if (subdivision.getIdentifiers() != null) {
            for (Identifier<SubdivisionIdentifierType> identifier : subdivision.getIdentifiers()) {
                if (identifier.getId() == 0) {
                    mapper.insertIdentifiers(identifier);
                } else {
                    mapper.updateIdentifiers(identifier);
                }
            }
        }

        if (subdivision.getAka() != null) {
            for (Aka aka : subdivision.getAka()) {
                if (aka.getId() == 0) {
                    mapper.insertAka(aka);
                } else {
                    mapper.updateAka(aka);
                }
            }
        }

        return subdivision;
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
        return mapper.select(subdivision);
    }
}
