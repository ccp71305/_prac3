package com.inttra.mercury.subdivision.persistence;

import com.google.inject.Inject;
import com.inttra.mercury.connectors.db.ITransact;
import com.inttra.mercury.connectors.db.aurora.transact.TransactXMLImpl;
import com.inttra.mercury.subdivision.model.Subdivision;
import org.mybatis.guice.transactional.Transactional;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * {@inheritDoc}
 */
public class SubdivisionDao {

    private ITransact<Subdivision> transact = null;

    @Inject
    public SubdivisionDao(@TransactXMLImpl ITransact<Subdivision> transact) {
        this.transact = transact;
    }

    /**
     * {@inheritDoc}
     */
    @Transactional
    public Subdivision addNewSubdivision(Subdivision subdivision) throws IOException {
        transact.insert(subdivision);
        return transact.select(subdivision);
    }

    /**
     * {@inheritDoc}
     */
    public Subdivision getSubdivisionById(int id) throws IOException {
        final Subdivision subdivision = Subdivision.builder().id(id).build();
        return transact.select(subdivision);
    }

    /**
     * {@inheritDoc}
     */
    public List<Subdivision> getSubdivision(String standardName) throws IOException {
        final Subdivision subdivision = Subdivision.builder().standardName(standardName).build();

        Map<String, String> keyConditionMap = new HashMap<String, String>();
        keyConditionMap.put("standardName", standardName);

        Map<String, String> filterConditionMap = new HashMap<String, String>();
        keyConditionMap.put("standardName", standardName);

        return transact.select(subdivision, keyConditionMap, filterConditionMap, "standardName-index");
    }
}
