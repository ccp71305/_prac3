package com.inttra.mercury.oceanschedules.service;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.oceanschedules.domain.VesselDetails;
import lombok.extern.slf4j.Slf4j;


import java.io.IOException;
import java.util.ArrayList;

import java.util.List;


@Singleton
@Slf4j
public class VesselDetailsService {

    @Inject
    public VesselDetailsService() {

    }

    public List<VesselDetails> getVesselDetails(String imo) throws IOException {
        ArrayList<VesselDetails> list = new ArrayList<>();
        VesselDetails vessel = new VesselDetails();
        if (imo != null) {
            vessel.setImo(imo);
        }
        list.add(vessel);
        return list;
    }

}
