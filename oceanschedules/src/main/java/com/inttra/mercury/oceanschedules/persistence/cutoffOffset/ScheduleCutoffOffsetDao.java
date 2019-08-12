package com.inttra.mercury.oceanschedules.persistence.cutoffOffset;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.oceanschedules.persistence.cutoffOffset.model.ScheduleCutoffOffset;
import lombok.extern.slf4j.Slf4j;

import java.util.List;


/**
 * {@inheritDoc}
 */
@Singleton
@Slf4j
public class ScheduleCutoffOffsetDao {

    private ScheduleCutoffOffsetMapper cutoffOffsetMapper;

    @Inject
    public ScheduleCutoffOffsetDao(ScheduleCutoffOffsetMapper cutoffOffsetMapper) {
        this.cutoffOffsetMapper = cutoffOffsetMapper;
    }


    public List<ScheduleCutoffOffset> getAll() {
        return cutoffOffsetMapper.selectAll();
    }

    public List<ScheduleCutoffOffset> getByScac(String scac)  {
        if (scac == null || scac.isEmpty()) {
            return null;
        }
        return cutoffOffsetMapper.selectByScac(scac);
    }

    public ScheduleCutoffOffset getByScacAndLocation(String scac, String unloc)  {
        if (scac == null || scac.isEmpty() || unloc == null || unloc.isEmpty()) {
            return null;
        }
        return cutoffOffsetMapper.selectByScacAndLoc(scac,unloc);
    }
}


