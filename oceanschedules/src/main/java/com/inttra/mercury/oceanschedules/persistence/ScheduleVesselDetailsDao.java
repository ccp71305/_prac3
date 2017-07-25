package com.inttra.mercury.oceanschedules.persistence;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.oceanschedules.persistence.mapper.aurora.ScheduleVesselDetailsMapper;
import com.inttra.mercury.oceanschedules.domain.ScheduleVesselDetails;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.util.*;

@Singleton
@Slf4j
public class ScheduleVesselDetailsDao {

    private ScheduleVesselDetailsMapper vesselDetailsMapper;

    @Inject
    public ScheduleVesselDetailsDao(ScheduleVesselDetailsMapper vesselDetailsMapper) {
        this.vesselDetailsMapper = vesselDetailsMapper;
    }

    public Optional<ScheduleVesselDetails> selectVessel(String imoNumber) throws IOException {
        if (imoNumber != null && imoNumber.trim().length() > 0) {
            ScheduleVesselDetails scheduleVesselDetails = vesselDetailsMapper.select(imoNumber.trim());
            if (scheduleVesselDetails != null) {
                return Optional.of(scheduleVesselDetails);
            }
        }
        return Optional.empty();
    }

}


