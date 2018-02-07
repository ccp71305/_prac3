package com.inttra.mercury.booking.outbound.services;

import com.inttra.mercury.booking.model.CancelMessage;
import com.inttra.mercury.booking.networkservices.alias.AliasService;
import com.inttra.mercury.booking.networkservices.geography.GeographyService;
import com.inttra.mercury.booking.outbound.model.ResolvedAttributes;
import com.inttra.mercury.booking.service.PlatformService;
import javax.inject.Inject;
import javax.inject.Singleton;
import lombok.extern.slf4j.Slf4j;

@Singleton
@Slf4j
public class CancelService {

    private PlatformService platformService;
    private GeographyService geographyService;
    private AliasService aliasService;


    @Inject
    public CancelService(PlatformService platformService,GeographyService geographyService, AliasService aliasService ){
        this.platformService = platformService;
        this.geographyService = geographyService;
        this.aliasService = aliasService;
    }

    public  void processBookingOutbound(CancelMessage cancelMessage, ResolvedAttributes resolvedAttributes){

    }
}
