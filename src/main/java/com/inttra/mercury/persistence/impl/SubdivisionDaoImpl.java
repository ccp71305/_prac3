package com.inttra.mercury.persistence.impl;

import com.google.inject.Inject;
import com.inttra.mercury.connectors.db.ITransact;
import com.inttra.mercury.model.subdivision.Subdivision;
import com.inttra.mercury.persistence.ISubdivisionDao;

import java.io.IOException;
import java.text.ParseException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * {@inheritDoc}
 */
public class SubdivisionDaoImpl implements ISubdivisionDao {

    private ITransact<Subdivision> transact = null;

    @Inject
    public SubdivisionDaoImpl(ITransact<Subdivision> transact) {
        this.transact = transact;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Subdivision addNewSubdivision(Subdivision subdivision) throws IOException, ParseException {
        transact.insert(subdivision);
        return (Subdivision) transact.select(subdivision);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Subdivision getSubdivisionById(String id) throws IOException, ParseException {
        final Subdivision subdivision = new Subdivision().setId(id);
        return transact.select(subdivision);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Subdivision getSubdivision(String standardName) throws IOException, ParseException {
        final Subdivision subdivision = new Subdivision().setStandardName(standardName);

        Map<String, String> keyConditionMap = new HashMap<String, String>();
        keyConditionMap.put("standardName", standardName);

        Map<String, String> filterConditionMap = new HashMap<String, String>();
        keyConditionMap.put("standardName", standardName);

        List<Subdivision> subdivisionArray = transact.select(subdivision, keyConditionMap, filterConditionMap, "standardName-index");
        return subdivisionArray.get(0);
    }
}
