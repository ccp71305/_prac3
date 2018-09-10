package com.inttra.mercury.oceanschedules.service;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.oceanschedules.config.OceanSchedulesConfig;
import com.inttra.mercury.oceanschedules.util.sns.SNSClient;
import lombok.extern.slf4j.Slf4j;

import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Singleton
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

    /**
     * If scacCodes list is not null or empty, then ensure each scac code in list is valid
     * If scacCodes list is null or empty, then return all scac codes providing EDI data
     * @param scacCodes - List of scac codes
     * @return Validated list of scac codes or list of scac codes who provide EDI data
     */
    public List<String> validateOrGetScacCodes(List<String> scacCodes) {
        if (scacCodes == null || scacCodes.isEmpty()) {
            return new ArrayList<>(ediDataScacCodes);
        }
        return scacCodes
                .stream()
                .filter(scac -> {
                    if (Strings.isNullOrEmpty(scac) || !ediDataScacCodes.contains(scac)) {
                        log.info("Invalid SCAC code {} was provided", scac);
                        return false;
                    }
                    return true;
                })
                .collect(Collectors.toList());
    }

    /**
     * Submit message to Start Staging Process for given scac
     * @param scac - SCAC code to be included in SNS message
     */
    public void startStagingProcess(String scac) {
        String snsTopic = oceanSchedulesConfig.getSNSConfig().getOceanSchedulesStagingArn();
        String snsContent = buildStagingMessage(scac);
        snsClient.sendMessage(snsTopic, snsContent);
    }

    private String buildStagingMessage(String scac) {
        return "";
    }
}
