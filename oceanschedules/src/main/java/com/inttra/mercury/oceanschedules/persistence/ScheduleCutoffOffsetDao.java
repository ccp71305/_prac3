package com.inttra.mercury.oceanschedules.persistence;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.oceanschedules.domain.ScheduleCutoffOffset;
import com.inttra.mercury.oceanschedules.domain.ScheduleVesselDetails;
import com.inttra.mercury.oceanschedules.persistence.mapper.aurora.ScheduleCutoffOffsetMapper;
import com.inttra.mercury.oceanschedules.persistence.mapper.aurora.ScheduleVesselDetailsMapper;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;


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


    public List<ScheduleCutoffOffset> getAll() throws IOException {
        return cutoffOffsetMapper.selectAll();
    }

    public List<ScheduleCutoffOffset> getByScac(String scac) throws IOException {
        if (scac == null || scac.isEmpty()) {
            return null;
        }
        return cutoffOffsetMapper.selectByScac(scac);
    }

    public ScheduleCutoffOffset getByScacAndLocation(String scac, String unloc) throws IOException {
        if (scac == null || scac.isEmpty() || unloc == null || unloc.isEmpty()) {
            return null;
        }
        return cutoffOffsetMapper.selectByScacAndLoc(scac,unloc);
    }
}


