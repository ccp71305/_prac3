package com.inttra.mercury.booking.enrichment;

import com.inttra.mercury.booking.AbstractIntegrationTest;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.Common.Types.CountryCodeType;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.LocationAdditionalInfo;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationIdentifierType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationType;
import com.inttra.mercury.booking.networkservices.geography.GeographyService;
import com.inttra.mercury.booking.networkservices.participant.NetworkParticipantServiceImpl;
import org.junit.Assert;
import org.testng.annotations.Test;

import java.util.List;

public class LocationEnrichmentIntegrationTest extends AbstractIntegrationTest {

    @Test(groups = { "integration" })
    public void testEnrichLocationUnloc() {

        LocationEnrichment enrichment = new LocationEnrichment(getInstance(GeographyService.class), getInstance(NetworkParticipantServiceImpl.class));
        Location location = new Location();
        location.setLocationType(LocationType.PlaceOfReceipt);
        location.setIdentifierType(LocationIdentifierType.UNLOC);
        location.setIdentifierValue("CNSHA");
        location.setCountry(new com.inttra.mercury.booking.model.Common.Artifacts.Country(CountryCodeType.ISO,"NL",""));
        BookingRequestContract contract = new BookingRequestContract();
        contract.addTransactionLocation(location);
        List<LocationAdditionalInfo> additional = enrichment.enrichTransactionLocation(contract, "888999", null, null);

        Assert.assertNotNull(additional);
        Assert.assertTrue(additional.size() == 1);
        Assert.assertNotNull(additional.get(0).getGeography());
        Assert.assertNotNull(additional.get(0).getCountry());

    }
}
