package com.inttra.mercury.oceanschedules.persistence;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.oceanschedules.persistence.mapper.aurora.VesselDetailsMapper;
import com.inttra.mercury.oceanschedules.domain.VesselDetails;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Singleton
@Slf4j
public class VesselDetailsDao {

    private VesselDetailsMapper vesselDetailsMapper;

    @Inject
    public VesselDetailsDao(VesselDetailsMapper vesselDetailsMapper) {
        this.vesselDetailsMapper = vesselDetailsMapper;
    }

    public List<VesselDetails> selectVessel(String imo) throws IOException {
        ArrayList<VesselDetails> vesselDetailsList = new ArrayList<>();
        VesselDetails vesselDetails = vesselDetailsMapper.select(imo);
        if (vesselDetails != null) {
            vesselDetailsList.add(vesselDetails);
        }
        return Collections.emptyList();
    }

}


