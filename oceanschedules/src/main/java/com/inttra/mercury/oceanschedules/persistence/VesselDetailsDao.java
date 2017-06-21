package com.inttra.mercury.oceanschedules.persistence;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.oceanschedules.persistence.mapper.aurora.VesselDetailsMapper;
import com.inttra.mercury.oceanschedules.domain.ScheduleVesselDetails;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.util.*;

@Singleton
@Slf4j
public class VesselDetailsDao {

    private VesselDetailsMapper vesselDetailsMapper;

    @Inject
    public VesselDetailsDao(VesselDetailsMapper vesselDetailsMapper) {
        this.vesselDetailsMapper = vesselDetailsMapper;
    }

    public Optional<ScheduleVesselDetails> selectVessel(String imoNumber) throws IOException {
        if (imoNumber != null && imoNumber.trim().length() > 0) {
            ScheduleVesselDetails vesselDetails = vesselDetailsMapper.select(imoNumber);
            if (vesselDetails != null) {
                return Optional.of(vesselDetails);
            }
        }
        return Optional.empty();
    }

}


