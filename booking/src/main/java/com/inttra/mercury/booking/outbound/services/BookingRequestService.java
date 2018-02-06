package com.inttra.mercury.booking.outbound.services;

import com.inttra.mercury.booking.dao.BookingDetailDao;
import com.inttra.mercury.booking.enrichment.LocationEnrichment;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.networkservices.geography.GeographyService;
import com.inttra.mercury.booking.outbound.model.ResolvedAttributes;
import com.inttra.mercury.booking.service.BookingAuthorizer;
import com.inttra.mercury.booking.service.BookingEventRelay;
import com.inttra.mercury.booking.service.BookingLocator;
import com.inttra.mercury.booking.service.PartyLocator;
import com.inttra.mercury.booking.service.PlatformService;
import com.inttra.mercury.booking.util.MessageSupport;
import com.inttra.mercury.booking.validation.ValidationPlanFactory;
import javax.inject.Inject;
import javax.inject.Singleton;
import lombok.extern.slf4j.Slf4j;

@Singleton
@Slf4j
public class BookingRequestService {

    private LocationEnrichment locationEnrichment;
    private PlatformService platformService;
    private GeographyService geographyService;


    @Inject
    public BookingRequestService(
        PlatformService platformService,
        GeographyService geographyService) {
        this.platformService = platformService;
        this.geographyService = geographyService;
        this.locationEnrichment = new LocationEnrichment(this.geographyService, this.platformService);
    }


    public void processBookingOutbound(BookingRequestContract inputContract, ResolvedAttributes resolvedAttributes){

    }
}
