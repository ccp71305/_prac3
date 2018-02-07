package com.inttra.mercury.booking.outbound.services;

import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.networkservices.geography.GeographyService;
import com.inttra.mercury.booking.outbound.model.EnrichedAttributes;
import com.inttra.mercury.booking.service.PlatformService;
import javax.inject.Inject;
import javax.inject.Singleton;
import lombok.extern.slf4j.Slf4j;

@Singleton
@Slf4j
public class OutboundService {

    private PlatformService platformService;
    private GeographyService geographyService;


    @Inject
    public OutboundService(
        PlatformService platformService,
        GeographyService geographyService) {
        this.platformService = platformService;
        this.geographyService = geographyService;
    }


    public void processBookingOutbound(Contract inputContract, EnrichedAttributes enrichedAttributes){


    }

}
