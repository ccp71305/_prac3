package com.inttra.mercury.oceanschedules.service;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.oceanschedules.domain.ScheduleVesselDetails;
import com.inttra.mercury.oceanschedules.persistence.VesselDetailsDao;
import com.inttra.mercury.oceanschedules.rto.VesselDetails;
import lombok.extern.slf4j.Slf4j;


import java.io.IOException;

import java.sql.Date;
import java.util.Optional;


@Singleton
@Slf4j
public class VesselDetailsService {
    private final VesselDetailsDao vesselDetailsDao;

    @Inject
    public VesselDetailsService(VesselDetailsDao vesselDetailsDao) {
        this.vesselDetailsDao = vesselDetailsDao;
    }

    public Optional<VesselDetails> getVesselDetails(String imo) throws IOException {
        if ((imo != null) && (imo.trim().length() > 0)) {
            return Optional.ofNullable(scheduleVesselDetailsTOvesselDetails( vesselDetailsDao.selectVessel(imo.trim()).get()));
        }
        return Optional.empty();
    }

    public static VesselDetails scheduleVesselDetailsTOvesselDetails(ScheduleVesselDetails scheduleVesselDetails) {
        if (scheduleVesselDetails == null) {
            return null;
        }
        VesselDetails vesselDetails = new VesselDetails();
        vesselDetails.setVesselName(scheduleVesselDetails.getVesselName());
        vesselDetails.setImoNumber(scheduleVesselDetails.getImoNumber());
        vesselDetails.setOwner(scheduleVesselDetails.getRegisteredOwner());
        vesselDetails.setOperator(scheduleVesselDetails.getOperator());
        vesselDetails.setFlag(scheduleVesselDetails.getFlagName());
        vesselDetails.setCallSign(scheduleVesselDetails.getCallSign());
        vesselDetails.setYearBuilt(scheduleVesselDetails.getYearBuilt());
        vesselDetails.setTeuCount(scheduleVesselDetails.getTeuCount());
        vesselDetails.setGrossTonnage(scheduleVesselDetails.getGrossTonnage());
        vesselDetails.setLength(scheduleVesselDetails.getLength());
        vesselDetails.setWidth(scheduleVesselDetails.getBreadth());
        return vesselDetails;
    }
}
