package com.inttra.mercury.booking.enrichment;


import com.inttra.mercury.booking.model.Common.Artifacts.NetworkParticipant;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationIdentifierType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationType;
import com.inttra.mercury.booking.networkservices.geography.GeographyService;
import com.inttra.mercury.booking.networkservices.participant.NetworkParticipantService;
import org.junit.Before;

import java.util.Optional;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class LocationEnrichmentTest {

    private NetworkParticipantService networkParticipantService;
    private GeographyService geographyService;
    private LocationEnrichment locationEnrichment;

    private static final String carrierId = "10001";
    private static final String bookerId = "10002";

    private Location headerLocationWithUnloc;
    private Location headerLocationWithCustomLocation;
    private Location LegLocation;
    private Location ChargeLocation;

    @Before
    public void setUp() {
        this.networkParticipantService = mock(NetworkParticipantService.class);
        this.geographyService = mock(GeographyService.class);
        this.locationEnrichment = new LocationEnrichment(geographyService, networkParticipantService);

        headerLocationWithUnloc = Location.builder().locationType(LocationType.PlaceOfReceipt)
                .identifierValue("USNYC")
                .identifierType(LocationIdentifierType.UNLOC)
                .build();

        headerLocationWithCustomLocation = Location.builder().locationType(LocationType.PlaceOfDelivery)
                .identifierValue("USCUS1")
                .identifierType(LocationIdentifierType.UNLOC)
                .build();

        LegLocation = Location.builder().locationType(LocationType.PlaceOfDelivery)
                .identifierValue("ALIAS1")
                .identifierType(LocationIdentifierType.PartnerAlias)
                .build();

        ChargeLocation = Location.builder().locationType(LocationType.PlaceOfPayment)
                .identifierValue("USNYC")
                .identifierType(LocationIdentifierType.UNLOC)
                .build();

        when(networkParticipantService.getByInttraCompanyId(anyString())).thenReturn(Optional.ofNullable(NetworkParticipant.builder().id(100).build()));

    }

    public void testLocationEnrichment_Unloc(){

        when(geographyService.getByLocationCode("USNYC"))



    }
  
}
