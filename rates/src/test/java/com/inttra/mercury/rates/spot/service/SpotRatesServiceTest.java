package com.inttra.mercury.rates.spot.service;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.rates.networkservices.geography.GeographyClient;
import com.inttra.mercury.rates.networkservices.geography.model.Geography;
import com.inttra.mercury.rates.networkservices.participant.model.NetworkParticipant;
import com.inttra.mercury.rates.spot.clients.SpotRatesClientFactory;
import com.inttra.mercury.rates.spot.clients.maersk.MaerskSpotRatesClient;
import com.inttra.mercury.rates.spot.dynamodb.SpotRatesDao;
import com.inttra.mercury.rates.spot.model.Audit;
import com.inttra.mercury.rates.spot.model.canonical.SpotRates;
import com.inttra.mercury.rates.spot.model.canonical.SpotRatesDetail;
import jersey.repackaged.com.google.common.collect.Sets;
import mockit.Expectations;
import mockit.Mocked;
import org.junit.Before;
import org.junit.Test;

import javax.ws.rs.WebApplicationException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Set;

import static com.inttra.mercury.rates.SharedTestUtil.createGeography;
import static com.inttra.mercury.rates.SharedTestUtil.createNetworkParticipant;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class SpotRatesServiceTest {
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    @Mocked
    private GeographyClient geographyClient;

    @Mocked
    private SpotRatesClientFactory spotRatesClientFactory;

    @Mocked
    private MaerskSpotRatesClient spotRatesClient;

    @Mocked
    private SpotRatesDao spotRatesDao;

    private SpotRatesService spotRatesService;

    @Before
    public void setUp() throws Exception {
        spotRatesService = new SpotRatesService(geographyClient, spotRatesClientFactory, spotRatesDao);
    }

    @Test
    public void getSpotRateOffersByScacWithEmptyScacList(@Mocked InttraPrincipal actor) {
        NetworkParticipant carrier = createNetworkParticipant("SCAC");
        Geography origin = createGeography("USNYC");
        Geography dest = createGeography("AUMEL");
        SpotRates expectedResult = new SpotRates();
        String date = LocalDate.now().plusDays(10).format(DATE_FORMATTER);
        String containerQtyType = "1x45PC";

        new Expectations() {{
            spotRatesClientFactory.getNetworkParticipantsWithSpotRates(); result = Sets.newHashSet(carrier);
            geographyClient.getLocationByUncode(origin.getUnLocode()); result = origin;
            geographyClient.getLocationByUncode(dest.getUnLocode()); result = dest;
            spotRatesClientFactory.getSpotRatesClientFromScac(carrier.getScacCode()); result = spotRatesClient;
            spotRatesClient.getSpotRates(carrier, (Audit)any, anyString, (Set)any, anyString, anyString, anyString); result = expectedResult;
        }};
        List<SpotRates> actualSpotRates = spotRatesService.getSpotRateOffersByScac(actor, "", origin.getUnLocode(), dest.getUnLocode(), date, containerQtyType);
        for (SpotRates actualSpotRate : actualSpotRates) {
            assertEquals(expectedResult, actualSpotRate);
        }

    }

    @Test
    public void getSpotRateOffersByScacWithNullScacList(@Mocked InttraPrincipal actor) {
        NetworkParticipant carrier = createNetworkParticipant("SCAC");
        Geography origin = createGeography("USNYC");
        Geography dest = createGeography("AUMEL");
        SpotRates expectedResult = new SpotRates();
        String date = LocalDate.now().plusDays(10).format(DATE_FORMATTER);
        String containerQtyType = "1x45PC";

        new Expectations() {{
            spotRatesClientFactory.getNetworkParticipantsWithSpotRates(); result = Sets.newHashSet(carrier);
            geographyClient.getLocationByUncode(origin.getUnLocode()); result = origin;
            geographyClient.getLocationByUncode(dest.getUnLocode()); result = dest;
            spotRatesClientFactory.getSpotRatesClientFromScac(carrier.getScacCode()); result = spotRatesClient;
            spotRatesClient.getSpotRates(carrier, (Audit)any, anyString, (Set)any, anyString, anyString, anyString); result = expectedResult;
        }};
        List<SpotRates> actualSpotRates = spotRatesService.getSpotRateOffersByScac(actor, null, origin.getUnLocode(), dest.getUnLocode(), date, containerQtyType);
        for (SpotRates actualSpotRate : actualSpotRates) {
            assertEquals(expectedResult, actualSpotRate);
        }
    }

    @Test
    public void getSpotRateOffersByScacWithInvalidScacList(@Mocked InttraPrincipal actor) {
        NetworkParticipant carrier = createNetworkParticipant("SCAC");
        Geography origin = createGeography("USNYC");
        Geography dest = createGeography("AUMEL");
        String date = LocalDate.now().plusDays(10).format(DATE_FORMATTER);
        String containerQtyType = "1x45PC";
        new Expectations() {{
            spotRatesClientFactory.getNetworkParticipantsWithSpotRatesByScac(carrier.getScacCode()); result = null;
            geographyClient.getLocationByUncode(origin.getUnLocode()); result = origin;
            geographyClient.getLocationByUncode(dest.getUnLocode()); result = dest;
        }};
        List<SpotRates> actualSpotRates = spotRatesService.getSpotRateOffersByScac(actor, carrier.getScacCode(), origin.getUnLocode(), dest.getUnLocode(), date, containerQtyType);
        assertTrue(actualSpotRates.isEmpty());
    }

    @Test
    public void getSpotRateOffersByScacWithValidScac(@Mocked InttraPrincipal actor) {
        NetworkParticipant carrier = createNetworkParticipant("SCAC");
        Geography origin = createGeography("USNYC");
        Geography dest = createGeography("AUMEL");
        SpotRates expectedResult = new SpotRates();
        String date = LocalDate.now().plusDays(10).format(DATE_FORMATTER);
        String containerQtyType = "1x45PC";
        new Expectations() {{
            spotRatesClientFactory.getNetworkParticipantsWithSpotRatesByScac("SCAC"); result = carrier;
            geographyClient.getLocationByUncode(origin.getUnLocode()); result = origin;
            geographyClient.getLocationByUncode(dest.getUnLocode()); result = dest;
            spotRatesClientFactory.getSpotRatesClientFromScac(carrier.getScacCode()); result = spotRatesClient;
            spotRatesClient.getSpotRates(carrier, (Audit)any, anyString, (Set)any, anyString, anyString, anyString); result = expectedResult;
        }};
        List<SpotRates> actualSpotRates = spotRatesService.getSpotRateOffersByScac(actor, carrier.getScacCode(), origin.getUnLocode(), dest.getUnLocode(), date, containerQtyType);
        for (SpotRates actualSpotRate : actualSpotRates) {
            assertEquals(expectedResult, actualSpotRate);
        }
    }

    @Test
    public void getSpotRateOffersByScacWithValidScacList(@Mocked InttraPrincipal actor) {
        NetworkParticipant carrier1 = createNetworkParticipant("SCAC1");
        NetworkParticipant carrier2 = createNetworkParticipant("SCAC2");
        Geography origin = createGeography("USNYC");
        Geography dest = createGeography("AUMEL");
        SpotRates expectedResult = new SpotRates();
        String date = LocalDate.now().plusDays(10).format(DATE_FORMATTER);
        String containerQtyType = "1x45PC";
        String scacs = carrier1.getScacCode() + "," +carrier2.getScacCode();
        new Expectations() {{
            spotRatesClientFactory.getNetworkParticipantsWithSpotRatesByScac(carrier1.getScacCode()); result = carrier1;
            spotRatesClientFactory.getNetworkParticipantsWithSpotRatesByScac(carrier2.getScacCode()); result = carrier2;
            geographyClient.getLocationByUncode(origin.getUnLocode()); result = origin;
            geographyClient.getLocationByUncode(dest.getUnLocode()); result = dest;
            spotRatesClientFactory.getSpotRatesClientFromScac(anyString); result = spotRatesClient;
            spotRatesClient.getSpotRates(carrier1, (Audit)any, anyString, (Set)any, anyString, anyString, anyString); result = expectedResult;
            spotRatesClient.getSpotRates(carrier2, (Audit)any, anyString, (Set)any, anyString, anyString, anyString); result = expectedResult;
        }};
        List<SpotRates> actualSpotRates = spotRatesService.getSpotRateOffersByScac(actor, scacs, origin.getUnLocode(), dest.getUnLocode(), date, containerQtyType);
        assertEquals(2, actualSpotRates.size());
        for (SpotRates actualSpotRate : actualSpotRates) {
            assertEquals(expectedResult, actualSpotRate);
        }
    }

    @Test
    public void getSpotRateOffersByScacWithValidLowercaseScacList(@Mocked InttraPrincipal actor) {
        NetworkParticipant carrier1 = createNetworkParticipant("SCAC1");
        NetworkParticipant carrier2 = createNetworkParticipant("SCAC2");
        Geography origin = createGeography("USNYC");
        Geography dest = createGeography("AUMEL");
        SpotRates expectedResult = new SpotRates();
        String date = LocalDate.now().plusDays(10).format(DATE_FORMATTER);
        String containerQtyType = "1x45PC";
        String scacs = carrier1.getScacCode() + "," +carrier2.getScacCode();
        new Expectations() {{
            spotRatesClientFactory.getNetworkParticipantsWithSpotRatesByScac(carrier1.getScacCode()); result = carrier1;
            spotRatesClientFactory.getNetworkParticipantsWithSpotRatesByScac(carrier2.getScacCode()); result = carrier2;
            geographyClient.getLocationByUncode(origin.getUnLocode()); result = origin;
            geographyClient.getLocationByUncode(dest.getUnLocode()); result = dest;
            spotRatesClientFactory.getSpotRatesClientFromScac(anyString); result = spotRatesClient;
            spotRatesClient.getSpotRates(carrier1, (Audit)any, anyString, (Set)any, anyString, anyString, anyString); result = expectedResult;
            spotRatesClient.getSpotRates(carrier2, (Audit)any, anyString, (Set)any, anyString, anyString, anyString); result = expectedResult;
        }};
        List<SpotRates> actualSpotRates = spotRatesService.getSpotRateOffersByScac(actor, scacs.toLowerCase(), origin.getUnLocode(), dest.getUnLocode(), date, containerQtyType);
        assertEquals(2, actualSpotRates.size());
        for (SpotRates actualSpotRate : actualSpotRates) {
            assertEquals(expectedResult, actualSpotRate);
        }
    }

    @Test(expected = WebApplicationException.class)
    public void getSpotRateOffersByScacWithInvalidOring(@Mocked InttraPrincipal actor) {
        NetworkParticipant carrier1 = createNetworkParticipant("SCAC1");
        Geography origin = createGeography("USNYC");
        Geography dest = createGeography("AUMEL");
        String date = LocalDate.now().plusDays(10).format(DATE_FORMATTER);
        String containerQtyType = "1x45PC";
        new Expectations() {{
            spotRatesClientFactory.getNetworkParticipantsWithSpotRatesByScac(carrier1.getScacCode()); result = carrier1;
            geographyClient.getLocationByUncode(origin.getUnLocode()); result = null;
        }};
        spotRatesService.getSpotRateOffersByScac(actor, carrier1.getScacCode(), origin.getUnLocode(), dest.getUnLocode(), date, containerQtyType);
    }

    @Test(expected = WebApplicationException.class)
    public void getSpotRateOffersByScacWithInvalidDestination(@Mocked InttraPrincipal actor) {
        NetworkParticipant carrier1 = createNetworkParticipant("SCAC1");
        Geography origin = createGeography("USNYC");
        Geography dest = createGeography("AUMEL");
        String date = LocalDate.now().plusDays(10).format(DATE_FORMATTER);
        String containerQtyType = "1x45PC";
        new Expectations() {{
            spotRatesClientFactory.getNetworkParticipantsWithSpotRatesByScac(carrier1.getScacCode()); result = carrier1;
            geographyClient.getLocationByUncode(origin.getUnLocode()); result = origin;
            geographyClient.getLocationByUncode(dest.getUnLocode()); result = null;
        }};
        spotRatesService.getSpotRateOffersByScac(actor, carrier1.getScacCode(), origin.getUnLocode(), dest.getUnLocode(), date, containerQtyType);
    }

    @Test(expected = WebApplicationException.class)
    public void getSpotRateOffersByScacWithInvalidDepartureDateFormat(@Mocked InttraPrincipal actor) {
        NetworkParticipant carrier1 = createNetworkParticipant("SCAC1");
        Geography origin = createGeography("USNYC");
        Geography dest = createGeography("AUMEL");
        String date = "2020-0301";
        String containerQtyType = "1x45PC";
        new Expectations() {{
            spotRatesClientFactory.getNetworkParticipantsWithSpotRatesByScac(carrier1.getScacCode()); result = carrier1;
            geographyClient.getLocationByUncode(origin.getUnLocode()); result = origin;
            geographyClient.getLocationByUncode(dest.getUnLocode()); result = dest;
        }};
        spotRatesService.getSpotRateOffersByScac(actor, carrier1.getScacCode(), origin.getUnLocode(), dest.getUnLocode(), date, containerQtyType);
    }

    @Test(expected = WebApplicationException.class)
    public void getSpotRateOffersByScacWithInvalidDepartureDateValue(@Mocked InttraPrincipal actor) {
        NetworkParticipant carrier1 = createNetworkParticipant("SCAC1");
        Geography origin = createGeography("USNYC");
        Geography dest = createGeography("AUMEL");
        String date = LocalDate.now().plusDays(-10).format(DATE_FORMATTER);
        String containerQtyType = "1x45PC";
        new Expectations() {{
            spotRatesClientFactory.getNetworkParticipantsWithSpotRatesByScac(carrier1.getScacCode()); result = carrier1;
            geographyClient.getLocationByUncode(origin.getUnLocode()); result = origin;
            geographyClient.getLocationByUncode(dest.getUnLocode()); result = dest;
        }};
        spotRatesService.getSpotRateOffersByScac(actor, carrier1.getScacCode(), origin.getUnLocode(), dest.getUnLocode(), date, containerQtyType);
    }

    @Test(expected = WebApplicationException.class)
    public void getSpotRateOffersByScacWithInvalidContainerQuantity(@Mocked InttraPrincipal actor) {
        NetworkParticipant carrier1 = createNetworkParticipant("SCAC1");
        Geography origin = createGeography("USNYC");
        Geography dest = createGeography("AUMEL");
        String date = LocalDate.now().plusDays(10).format(DATE_FORMATTER);
        String containerQtyType = "ax45PC";
        new Expectations() {{
            spotRatesClientFactory.getNetworkParticipantsWithSpotRatesByScac(carrier1.getScacCode()); result = carrier1;
            geographyClient.getLocationByUncode(origin.getUnLocode()); result = origin;
            geographyClient.getLocationByUncode(dest.getUnLocode()); result = dest;
        }};
        spotRatesService.getSpotRateOffersByScac(actor, carrier1.getScacCode(), origin.getUnLocode(), dest.getUnLocode(), date, containerQtyType);
    }

    @Test(expected = WebApplicationException.class)
    public void getSpotRateOffersByScacWithZeroContainerQuantity(@Mocked InttraPrincipal actor) {
        NetworkParticipant carrier1 = createNetworkParticipant("SCAC1");
        Geography origin = createGeography("USNYC");
        Geography dest = createGeography("AUMEL");
        String date = LocalDate.now().plusDays(10).format(DATE_FORMATTER);
        String containerQtyType = "0x45PC";
        new Expectations() {{
            spotRatesClientFactory.getNetworkParticipantsWithSpotRatesByScac(carrier1.getScacCode()); result = carrier1;
            geographyClient.getLocationByUncode(origin.getUnLocode()); result = origin;
            geographyClient.getLocationByUncode(dest.getUnLocode()); result = dest;
        }};
        spotRatesService.getSpotRateOffersByScac(actor, carrier1.getScacCode(), origin.getUnLocode(), dest.getUnLocode(), date, containerQtyType);
    }

    @Test(expected = WebApplicationException.class)
    public void getSpotRateOffersByScacWithNegativeContainerQuantity(@Mocked InttraPrincipal actor) {
        NetworkParticipant carrier1 = createNetworkParticipant("SCAC1");
        Geography origin = createGeography("USNYC");
        Geography dest = createGeography("AUMEL");
        String date = LocalDate.now().plusDays(10).format(DATE_FORMATTER);
        String containerQtyType = "-1x45PC";
        new Expectations() {{
            spotRatesClientFactory.getNetworkParticipantsWithSpotRatesByScac(carrier1.getScacCode()); result = carrier1;
            geographyClient.getLocationByUncode(origin.getUnLocode()); result = origin;
            geographyClient.getLocationByUncode(dest.getUnLocode()); result = dest;
        }};
        spotRatesService.getSpotRateOffersByScac(actor, carrier1.getScacCode(), origin.getUnLocode(), dest.getUnLocode(), date, containerQtyType);
    }

    @Test(expected = WebApplicationException.class)
    public void getSpotRateOffersByScacWithInvalidContainerQtyType(@Mocked InttraPrincipal actor) {
        NetworkParticipant carrier1 = createNetworkParticipant("SCAC1");
        Geography origin = createGeography("USNYC");
        Geography dest = createGeography("AUMEL");
        String date = LocalDate.now().plusDays(10).format(DATE_FORMATTER);
        String containerQtyType = "145PC";
        new Expectations() {{
            spotRatesClientFactory.getNetworkParticipantsWithSpotRatesByScac(carrier1.getScacCode()); result = carrier1;
            geographyClient.getLocationByUncode(origin.getUnLocode()); result = origin;
            geographyClient.getLocationByUncode(dest.getUnLocode()); result = dest;
        }};
        spotRatesService.getSpotRateOffersByScac(actor, carrier1.getScacCode(), origin.getUnLocode(), dest.getUnLocode(), date, containerQtyType);
    }

    @Test(expected = WebApplicationException.class)
    public void getSpotRateOffersByScacWithInvalidContainerQtyTypeList(@Mocked InttraPrincipal actor) {
        NetworkParticipant carrier1 = createNetworkParticipant("SCAC1");
        Geography origin = createGeography("USNYC");
        Geography dest = createGeography("AUMEL");
        String date = LocalDate.now().plusDays(10).format(DATE_FORMATTER);
        String containerQtyType = "1x45PC,11";
        new Expectations() {{
            spotRatesClientFactory.getNetworkParticipantsWithSpotRatesByScac(carrier1.getScacCode()); result = carrier1;
            geographyClient.getLocationByUncode(origin.getUnLocode()); result = origin;
            geographyClient.getLocationByUncode(dest.getUnLocode()); result = dest;
        }};
        spotRatesService.getSpotRateOffersByScac(actor, carrier1.getScacCode(), origin.getUnLocode(), dest.getUnLocode(), date, containerQtyType);
    }

    @Test(expected = WebApplicationException.class)
    public void getSpotRateOffersByScacWithClientFailure(@Mocked InttraPrincipal actor) {
        NetworkParticipant carrier1 = createNetworkParticipant("SCAC1");
        Geography origin = createGeography("USNYC");
        Geography dest = createGeography("AUMEL");
        String date = LocalDate.now().plusDays(10).format(DATE_FORMATTER);
        String containerQtyType = "1x45PC";
        new Expectations() {{
            spotRatesClientFactory.getNetworkParticipantsWithSpotRatesByScac(carrier1.getScacCode()); result = carrier1;
            geographyClient.getLocationByUncode(origin.getUnLocode()); result = origin;
            geographyClient.getLocationByUncode(dest.getUnLocode()); result = dest;
            spotRatesClientFactory.getSpotRatesClientFromScac(anyString); result = spotRatesClient;
            spotRatesClient.getSpotRates(carrier1, (Audit)any, anyString, (Set)any, anyString, anyString, anyString); result = new WebApplicationException("Mocked error");
        }};
        spotRatesService.getSpotRateOffersByScac(actor, carrier1.getScacCode(), origin.getUnLocode(), dest.getUnLocode(), date, containerQtyType);
    }

    @Test
    public void getSpotRateOffersByInttraCompanyIdWithValidId(@Mocked InttraPrincipal actor) {
        NetworkParticipant carrier1 = createNetworkParticipant("SCAC1");
        Geography origin = createGeography("USNYC");
        Geography dest = createGeography("AUMEL");
        String date = LocalDate.now().plusDays(10).format(DATE_FORMATTER);
        String containerQtyType = "1x45PC";
        SpotRates expectedResult = new SpotRates();
        new Expectations() {{
            spotRatesClientFactory.getNetworkParticipantsWithSpotRatesByInttraCompanyId(carrier1.getInttraCompanyId()); result = carrier1;
            geographyClient.getLocationByUncode(origin.getUnLocode()); result = origin;
            geographyClient.getLocationByUncode(dest.getUnLocode()); result = dest;
            spotRatesClientFactory.getSpotRatesClientFromScac(anyString); result = spotRatesClient;
            spotRatesClient.getSpotRates(carrier1, (Audit)any, anyString, (Set)any, anyString, anyString, anyString); result = expectedResult;
        }};
        List<SpotRates> actualSpotRates = spotRatesService.getSpotRateOffersByInttraCompanyId(actor, carrier1.getInttraCompanyId().toString(), origin.getUnLocode(), dest.getUnLocode(), date, containerQtyType);
        for (SpotRates actualSpotRate : actualSpotRates) {
            assertEquals(expectedResult, actualSpotRate);
        }
    }

    @Test
    public void getSpotRateOffersByInttraCompanyIdWithInvalidId(@Mocked InttraPrincipal actor) {
        NetworkParticipant carrier1 = createNetworkParticipant("SCAC1");
        Geography origin = createGeography("USNYC");
        Geography dest = createGeography("AUMEL");
        String date = LocalDate.now().plusDays(10).format(DATE_FORMATTER);
        String containerQtyType = "1x45PC";
        new Expectations() {{
            spotRatesClientFactory.getNetworkParticipantsWithSpotRatesByInttraCompanyId(carrier1.getInttraCompanyId()); result = null;
            geographyClient.getLocationByUncode(origin.getUnLocode()); result = origin;
            geographyClient.getLocationByUncode(dest.getUnLocode()); result = dest;
        }};
        List<SpotRates> actualSpotRates = spotRatesService.getSpotRateOffersByInttraCompanyId(actor, carrier1.getInttraCompanyId().toString(), origin.getUnLocode(), dest.getUnLocode(), date, containerQtyType);
        assertTrue(actualSpotRates.isEmpty());
    }

    @Test
    public void getSpotRateByIdWithNullResults() {
        new Expectations() {{
            spotRatesDao.findBySpotRateId(anyString); result = null;
        }};
        List<SpotRates> actualSpotRates = spotRatesService.getSpotRateById("test");
        assertTrue(actualSpotRates.isEmpty());
    }

    @Test
    public void getSpotRateByIdWithEmptyResults() {
        new Expectations() {{
            spotRatesDao.findBySpotRateId(anyString); result = Collections.emptyList();
        }};
        List<SpotRates> actualSpotRates = spotRatesService.getSpotRateById("test");
        assertTrue(actualSpotRates.isEmpty());
    }

    @Test
    public void getSpotRateByIdWithResults() {
        SpotRates spotRates = new SpotRates();
        SpotRatesDetail spotRatesDetail = new SpotRatesDetail();
        spotRatesDetail.setSpotRates(spotRates);
        List<SpotRatesDetail> spotRateList = Arrays.asList(spotRatesDetail);
        new Expectations() {{
            spotRatesDao.findBySpotRateId(anyString); result = spotRateList;
        }};
        List<SpotRates> actualSpotRates = spotRatesService.getSpotRateById("test");
        assertEquals(spotRates , actualSpotRates.get(0));
    }
}