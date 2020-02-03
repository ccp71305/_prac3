package com.inttra.mercury.rates.spot.service;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.rates.networkservices.geography.GeographyClient;
import com.inttra.mercury.rates.networkservices.geography.model.Geography;
import com.inttra.mercury.rates.networkservices.participant.NetworkParticipantClient;
import com.inttra.mercury.rates.networkservices.participant.model.NetworkParticipant;
import com.inttra.mercury.rates.networkservices.participant.model.ParticipantIdentifier;
import com.inttra.mercury.rates.spot.clients.SpotRatesClientFactory;
import com.inttra.mercury.rates.spot.clients.maersk.MaerskSpotRatesClient;
import com.inttra.mercury.rates.spot.model.canonical.SpotRates;
import jersey.repackaged.com.google.common.collect.Sets;
import mockit.Expectations;
import mockit.Mocked;
import org.junit.Before;
import org.junit.Test;

import javax.ws.rs.WebApplicationException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class SpotRatesServiceTest {
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    @Mocked
    private NetworkParticipantClient networkParticipantClient;

    @Mocked
    private GeographyClient geographyClient;

    @Mocked
    private SpotRatesClientFactory spotRatesClientFactory;

    @Mocked
    private MaerskSpotRatesClient spotRatesClient;

    private SpotRatesService spotRatesService;

    @Before
    public void setUp() throws Exception {
        spotRatesService = new SpotRatesService(networkParticipantClient, geographyClient, spotRatesClientFactory);
    }

    @Test
    public void getSpotRateOffersByScacWithEmptyScacList(@Mocked InttraPrincipal actor) {
        Geography origin = createGeography("USNYC");
        Geography dest = createGeography("AUMEL");
        String scac = "SCAC";
        SpotRates expectedResult = new SpotRates();

        String date = LocalDate.now().plusDays(10).format(DATE_FORMATTER);

        new Expectations() {{
            networkParticipantClient.getAllScacCodes(); result = Sets.newHashSet(scac);
            geographyClient.getLocationByUncode("USNYC"); result = origin;
            geographyClient.getLocationByUncode("AUMEL"); result = dest;
            spotRatesClientFactory.getSpotRatesClientFromScac(scac); result = spotRatesClient;
            spotRatesClient.getSpotRates(anyString, anyString, (Set)any, anyString, anyString); result = expectedResult;
        }};
        List<SpotRates> actualSpotRates = spotRatesService.getSpotRateOffersByScac(actor, "", "USNYC", "AUMEL", date, "1x45PC");
        for (SpotRates actualSpotRate : actualSpotRates) {
            assertEquals(expectedResult, actualSpotRate);
        }

    }

    @Test
    public void getSpotRateOffersByScacWithNullScacList(@Mocked InttraPrincipal actor) {
        Geography origin = createGeography("USNYC");
        Geography dest = createGeography("AUMEL");
        String scac = "SCAC";
        SpotRates expectedResult = new SpotRates();

        String date = LocalDate.now().plusDays(10).format(DATE_FORMATTER);

        new Expectations() {{
            networkParticipantClient.getAllScacCodes(); result = Sets.newHashSet(scac);
            geographyClient.getLocationByUncode("USNYC"); result = origin;
            geographyClient.getLocationByUncode("AUMEL"); result = dest;
            spotRatesClientFactory.getSpotRatesClientFromScac(scac); result = spotRatesClient;
            spotRatesClient.getSpotRates(anyString, anyString, (Set)any, anyString, anyString); result = expectedResult;
        }};
        List<SpotRates> actualSpotRates = spotRatesService.getSpotRateOffersByScac(actor, null, "USNYC", "AUMEL", date, "1x45PC");
        for (SpotRates actualSpotRate : actualSpotRates) {
            assertEquals(expectedResult, actualSpotRate);
        }
    }

    @Test
    public void getSpotRateOffersByScacWithInvalidScacList(@Mocked InttraPrincipal actor) {
        Geography origin = createGeography("USNYC");
        Geography dest = createGeography("AUMEL");
        String date = LocalDate.now().plusDays(10).format(DATE_FORMATTER);
        new Expectations() {{
            networkParticipantClient.isScacCodeValid("APPLE"); result = false;
            geographyClient.getLocationByUncode("USNYC"); result = origin;
            geographyClient.getLocationByUncode("AUMEL"); result = dest;
        }};
        List<SpotRates> actualSpotRates = spotRatesService.getSpotRateOffersByScac(actor, "APPLE", "USNYC", "AUMEL", date, "1x45PC");
        assertTrue(actualSpotRates.isEmpty());
    }

    @Test
    public void getSpotRateOffersByScacWithValidScac(@Mocked InttraPrincipal actor) {
        Geography origin = createGeography("USNYC");
        Geography dest = createGeography("AUMEL");
        String scac = "SCAC";
        SpotRates expectedResult = new SpotRates();

        String date = LocalDate.now().plusDays(10).format(DATE_FORMATTER);

        new Expectations() {{
            networkParticipantClient.isScacCodeValid(scac); result = true;
            geographyClient.getLocationByUncode("USNYC"); result = origin;
            geographyClient.getLocationByUncode("AUMEL"); result = dest;
            spotRatesClientFactory.getSpotRatesClientFromScac(scac); result = spotRatesClient;
            spotRatesClient.getSpotRates(anyString, anyString, (Set)any, anyString, anyString); result = expectedResult;
        }};
        List<SpotRates> actualSpotRates = spotRatesService.getSpotRateOffersByScac(actor, scac, "USNYC", "AUMEL", date, "1x45PC");
        for (SpotRates actualSpotRate : actualSpotRates) {
            assertEquals(expectedResult, actualSpotRate);
        }
    }

    @Test
    public void getSpotRateOffersByScacWithValidScacList(@Mocked InttraPrincipal actor) {
        Geography origin = createGeography("USNYC");
        Geography dest = createGeography("AUMEL");
        String scac = "SCAC, SCAC2";
        SpotRates expectedResult = new SpotRates();

        String date = LocalDate.now().plusDays(10).format(DATE_FORMATTER);

        new Expectations() {{
            networkParticipantClient.isScacCodeValid(anyString); result = true;
            geographyClient.getLocationByUncode("USNYC"); result = origin;
            geographyClient.getLocationByUncode("AUMEL"); result = dest;
            spotRatesClientFactory.getSpotRatesClientFromScac(anyString); result = spotRatesClient;
            spotRatesClient.getSpotRates(anyString, anyString, (Set)any, anyString, anyString); result = expectedResult;
        }};
        List<SpotRates> actualSpotRates = spotRatesService.getSpotRateOffersByScac(actor, scac, "USNYC", "AUMEL", date, "1x45PC");
        for (SpotRates actualSpotRate : actualSpotRates) {
            assertEquals(expectedResult, actualSpotRate);
        }
    }

    @Test
    public void getSpotRateOffersByScacWithValidLowercaseScacList(@Mocked InttraPrincipal actor) {
        Geography origin = createGeography("USNYC");
        Geography dest = createGeography("AUMEL");
        String scac = "scac, scac2";
        SpotRates expectedResult = new SpotRates();

        String date = LocalDate.now().plusDays(10).format(DATE_FORMATTER);

        new Expectations() {{
            networkParticipantClient.isScacCodeValid(anyString); result = true;
            geographyClient.getLocationByUncode("USNYC"); result = origin;
            geographyClient.getLocationByUncode("AUMEL"); result = dest;
            spotRatesClientFactory.getSpotRatesClientFromScac(anyString); result = spotRatesClient;
            spotRatesClient.getSpotRates(anyString, anyString, (Set)any, anyString, anyString); result = expectedResult;
        }};
        List<SpotRates> actualSpotRates = spotRatesService.getSpotRateOffersByScac(actor, scac, "USNYC", "AUMEL", date, "1x45PC");
        for (SpotRates actualSpotRate : actualSpotRates) {
            assertEquals(expectedResult, actualSpotRate);
        }
    }

    @Test(expected = WebApplicationException.class)
    public void getSpotRateOffersByScacWithInvalidOring(@Mocked InttraPrincipal actor) {
        String scac = "scac, scac2";
        String date = LocalDate.now().plusDays(10).format(DATE_FORMATTER);
        new Expectations() {{
            networkParticipantClient.isScacCodeValid(anyString); result = true;
            geographyClient.getLocationByUncode("USNYC"); result = null;
        }};
        spotRatesService.getSpotRateOffersByScac(actor, scac, "USNYC", "AUMEL", date, "1x45PC");
    }

    @Test(expected = WebApplicationException.class)
    public void getSpotRateOffersByScacWithInvalidDestination(@Mocked InttraPrincipal actor) {
        Geography origin = createGeography("USNYC");
        String scac = "scac, scac2";
        String date = LocalDate.now().plusDays(10).format(DATE_FORMATTER);
        new Expectations() {{
            networkParticipantClient.isScacCodeValid(anyString); result = true;
            geographyClient.getLocationByUncode("USNYC"); result = origin;
            geographyClient.getLocationByUncode("AUMEL"); result = null;
        }};
        spotRatesService.getSpotRateOffersByScac(actor, scac, "USNYC", "AUMEL", date, "1x45PC");
    }

    @Test(expected = WebApplicationException.class)
    public void getSpotRateOffersByScacWithInvalidDepartureDateFormat(@Mocked InttraPrincipal actor) {
        Geography origin = createGeography("USNYC");
        Geography dest = createGeography("AUMEL");
        String scac = "scac, scac2";
        new Expectations() {{
            networkParticipantClient.isScacCodeValid(anyString); result = true;
            geographyClient.getLocationByUncode("USNYC"); result = origin;
            geographyClient.getLocationByUncode("AUMEL"); result = dest;
        }};
        spotRatesService.getSpotRateOffersByScac(actor, scac, "USNYC", "AUMEL", "2020-0301", "1x45PC");
    }

    @Test(expected = WebApplicationException.class)
    public void getSpotRateOffersByScacWithInvalidDepartureDateValue(@Mocked InttraPrincipal actor) {
        Geography origin = createGeography("USNYC");
        Geography dest = createGeography("AUMEL");
        String scac = "scac, scac2";
        String date = LocalDate.now().plusDays(-10).format(DATE_FORMATTER);
        new Expectations() {{
            networkParticipantClient.isScacCodeValid(anyString); result = true;
            geographyClient.getLocationByUncode("USNYC"); result = origin;
            geographyClient.getLocationByUncode("AUMEL"); result = dest;
        }};
        spotRatesService.getSpotRateOffersByScac(actor, scac, "USNYC", "AUMEL", date, "1x45PC");
    }

    @Test(expected = WebApplicationException.class)
    public void getSpotRateOffersByScacWithInvalidContainerQuantity(@Mocked InttraPrincipal actor) {
        Geography origin = createGeography("USNYC");
        Geography dest = createGeography("AUMEL");
        String scac = "scac, scac2";
        String date = LocalDate.now().plusDays(10).format(DATE_FORMATTER);
        new Expectations() {{
            networkParticipantClient.isScacCodeValid(anyString); result = true;
            geographyClient.getLocationByUncode("USNYC"); result = origin;
            geographyClient.getLocationByUncode("AUMEL"); result = dest;
        }};
        spotRatesService.getSpotRateOffersByScac(actor, scac, "USNYC", "AUMEL", date, "ax45PC");
    }

    @Test(expected = WebApplicationException.class)
    public void getSpotRateOffersByScacWithZeroContainerQuantity(@Mocked InttraPrincipal actor) {
        Geography origin = createGeography("USNYC");
        Geography dest = createGeography("AUMEL");
        String scac = "scac, scac2";
        String date = LocalDate.now().plusDays(10).format(DATE_FORMATTER);
        new Expectations() {{
            networkParticipantClient.isScacCodeValid(anyString); result = true;
            geographyClient.getLocationByUncode("USNYC"); result = origin;
            geographyClient.getLocationByUncode("AUMEL"); result = dest;
        }};
        spotRatesService.getSpotRateOffersByScac(actor, scac, "USNYC", "AUMEL", date, "0x45PC");
    }

    @Test(expected = WebApplicationException.class)
    public void getSpotRateOffersByScacWithNegativeContainerQuantity(@Mocked InttraPrincipal actor) {
        Geography origin = createGeography("USNYC");
        Geography dest = createGeography("AUMEL");
        String scac = "scac, scac2";
        String date = LocalDate.now().plusDays(10).format(DATE_FORMATTER);
        new Expectations() {{
            networkParticipantClient.isScacCodeValid(anyString); result = true;
            geographyClient.getLocationByUncode("USNYC"); result = origin;
            geographyClient.getLocationByUncode("AUMEL"); result = dest;
        }};
        spotRatesService.getSpotRateOffersByScac(actor, scac, "USNYC", "AUMEL", date, "-1x45PC");
    }

    @Test(expected = WebApplicationException.class)
    public void getSpotRateOffersByScacWithInvalidContainerQtyType(@Mocked InttraPrincipal actor) {
        Geography origin = createGeography("USNYC");
        Geography dest = createGeography("AUMEL");
        String scac = "scac, scac2";
        String date = LocalDate.now().plusDays(10).format(DATE_FORMATTER);
        new Expectations() {{
            networkParticipantClient.isScacCodeValid(anyString); result = true;
            geographyClient.getLocationByUncode("USNYC"); result = origin;
            geographyClient.getLocationByUncode("AUMEL"); result = dest;
        }};
        spotRatesService.getSpotRateOffersByScac(actor, scac, "USNYC", "AUMEL", date, "145PC");
    }

    @Test(expected = WebApplicationException.class)
    public void getSpotRateOffersByScacWithInvalidContainerQtyTypeList(@Mocked InttraPrincipal actor) {
        Geography origin = createGeography("USNYC");
        Geography dest = createGeography("AUMEL");
        String scac = "scac, scac2";
        String date = LocalDate.now().plusDays(10).format(DATE_FORMATTER);
        new Expectations() {{
            networkParticipantClient.isScacCodeValid(anyString); result = true;
            geographyClient.getLocationByUncode("USNYC"); result = origin;
            geographyClient.getLocationByUncode("AUMEL"); result = dest;
        }};
        spotRatesService.getSpotRateOffersByScac(actor, scac, "USNYC", "AUMEL", date, "1x45PC,11");
    }

    @Test(expected = WebApplicationException.class)
    public void getSpotRateOffersByScacWithClientFailure(@Mocked InttraPrincipal actor) {
        Geography origin = createGeography("USNYC");
        Geography dest = createGeography("AUMEL");
        String scac = "SCAC";

        String date = LocalDate.now().plusDays(10).format(DATE_FORMATTER);

        new Expectations() {{
            networkParticipantClient.isScacCodeValid(scac); result = true;
            geographyClient.getLocationByUncode("USNYC"); result = origin;
            geographyClient.getLocationByUncode("AUMEL"); result = dest;
            spotRatesClientFactory.getSpotRatesClientFromScac(scac); result = spotRatesClient;
            spotRatesClient.getSpotRates(anyString, anyString, (Set)any, anyString, anyString); result = new WebApplicationException("Mocked error");
        }};
        spotRatesService.getSpotRateOffersByScac(actor, scac, "USNYC", "AUMEL", date, "1x45PC");
    }

    @Test
    public void getSpotRateOffersByInttraCompanyIdWithValidId(@Mocked InttraPrincipal actor) {
        Geography origin = createGeography("USNYC");
        Geography dest = createGeography("AUMEL");
        NetworkParticipant networkParticipant = createNetworkParticipant("SCAC");
        SpotRates expectedResult = new SpotRates();

        String date = LocalDate.now().plusDays(10).format(DATE_FORMATTER);

        new Expectations() {{
            networkParticipantClient.getByInttraCompanyId(networkParticipant.getInttraCompanyId()); result = networkParticipant;
            geographyClient.getLocationByUncode("USNYC"); result = origin;
            geographyClient.getLocationByUncode("AUMEL"); result = dest;
            spotRatesClientFactory.getSpotRatesClientFromScac(networkParticipant.getScacCode()); result = spotRatesClient;
            spotRatesClient.getSpotRates(anyString, anyString, (Set)any, anyString, anyString); result = expectedResult;
        }};
        List<SpotRates> actualSpotRates = spotRatesService.getSpotRateOffersByInttraCompanyId(actor, networkParticipant.getInttraCompanyId().toString(), "USNYC", "AUMEL", date, "1x45PC");
        for (SpotRates actualSpotRate : actualSpotRates) {
            assertEquals(expectedResult, actualSpotRate);
        }

    }

    @Test
    public void getSpotRateOffersByInttraCompanyIdWithInvalidId(@Mocked InttraPrincipal actor) {
        Geography origin = createGeography("USNYC");
        Geography dest = createGeography("AUMEL");
        NetworkParticipant networkParticipant = createNetworkParticipant("SCAC");
        String date = LocalDate.now().plusDays(10).format(DATE_FORMATTER);
        new Expectations() {{
            networkParticipantClient.getByInttraCompanyId(networkParticipant.getInttraCompanyId()); result = null;
            geographyClient.getLocationByUncode("USNYC"); result = origin;
            geographyClient.getLocationByUncode("AUMEL"); result = dest;
        }};
        List<SpotRates> actualSpotRates = spotRatesService.getSpotRateOffersByInttraCompanyId(actor, networkParticipant.getInttraCompanyId().toString(), "USNYC", "AUMEL", date, "1x45PC");
        assertTrue(actualSpotRates.isEmpty());
    }

    private Geography createGeography(String unloc) {
        Geography geography = new Geography();
        geography.setUnLocode(unloc);
        geography.setLocationName(unloc);
        geography.setCountryName(unloc);
        geography.setSubdivisionName(unloc);
        return geography;
    }

    private NetworkParticipant createNetworkParticipant(String scac) {
        NetworkParticipant networkParticipant = new NetworkParticipant();
        networkParticipant.setScacCode(scac);
        networkParticipant.setId(scac.hashCode());
        networkParticipant.setInttraCompanyId(scac.hashCode());
        networkParticipant.setName(scac);
        List<ParticipantIdentifier> identifiers = Arrays.asList(new ParticipantIdentifier(), new ParticipantIdentifier());
        identifiers.get(0).setType("scacCode");
        identifiers.get(0).setValue(scac);
        identifiers.get(1).setType("inttraCompanyId");
        identifiers.get(1).setValue(String.valueOf(scac.hashCode()));
        networkParticipant.setIdentifier(identifiers);
        return networkParticipant;
    }

}