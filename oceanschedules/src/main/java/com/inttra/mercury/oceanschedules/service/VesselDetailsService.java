package com.inttra.mercury.oceanschedules.service;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.oceanschedules.persistence.vesselDetails.model.ScheduleVesselDetails;
import com.inttra.mercury.oceanschedules.persistence.vesselDetails.ScheduleVesselDetailsDao;
import com.inttra.mercury.oceanschedules.model.VesselDetails;
import lombok.extern.slf4j.Slf4j;


import java.io.IOException;

import java.util.Optional;


@Singleton
@Slf4j
public class VesselDetailsService {
    private final ScheduleVesselDetailsDao vesselDetailsDao;

    @Inject
    public VesselDetailsService(ScheduleVesselDetailsDao vesselDetailsDao) {
        this.vesselDetailsDao = vesselDetailsDao;
    }

    public Optional<VesselDetails> getVesselDetails(String imoNumber) throws IOException {
        if ((imoNumber != null) && (imoNumber.trim().length() > 0)) {
            Optional<ScheduleVesselDetails> scheduleVesselDetails = vesselDetailsDao.selectVessel(imoNumber.trim());
            if (scheduleVesselDetails.isPresent()) {
                return Optional.ofNullable(scheduleVesselDetailsTOvesselDetails(scheduleVesselDetails.get()));
            }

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
