package com.inttra.mercury.oceanschedules.service;

import com.google.inject.Inject;
import com.inttra.mercury.oceanschedules.config.OceanSchedulesConfig;
import com.inttra.mercury.oceanschedules.util.sns.SNSClient;
import lombok.extern.slf4j.Slf4j;

import java.time.ZonedDateTime;
import java.util.Set;

@Slf4j
public class OSProcessService {
    private static final long ELAPSE_MINUTES = 15;
    private final CarrierService carrierService;
    private final SNSClient snsClient;
    private final OceanSchedulesConfig oceanSchedulesConfig;

    private Set<String> ediDataScacCodes;
    private ZonedDateTime ediDataUpdateTime;

    @Inject
    public OSProcessService(CarrierService carrierService, SNSClient snsClient, OceanSchedulesConfig oceanSchedulesConfig){
        this.carrierService = carrierService;
        this.snsClient = snsClient;
        this.oceanSchedulesConfig = oceanSchedulesConfig;
        loadEdiDataScacCodes();
    }

    private void loadEdiDataScacCodes() {
        ZonedDateTime now = ZonedDateTime.now();
        if (ediDataUpdateTime == null || ediDataUpdateTime.plusMinutes(ELAPSE_MINUTES).isBefore(now)) {
            ediDataUpdateTime = now;
            ediDataScacCodes = carrierService.getCarrierScacCodesByEdiData();
        }
    }

}
