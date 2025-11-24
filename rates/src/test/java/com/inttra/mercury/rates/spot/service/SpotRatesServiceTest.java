package com.inttra.mercury.rates.spot.service;

import static com.inttra.mercury.rates.SharedTestUtil.createGeography;
import static com.inttra.mercury.rates.SharedTestUtil.createNetworkParticipant;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatchers;
import org.mockito.Mockito;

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

import jakarta.ws.rs.WebApplicationException;

public class SpotRatesServiceTest {
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private GeographyClient geographyClient;

    private SpotRatesClientFactory spotRatesClientFactory;

    private MaerskSpotRatesClient spotRatesClient;

    private SpotRatesDao spotRatesDao;

    private SpotRatesService spotRatesService;
    
    private InttraPrincipal actor;

    @BeforeEach
    public void setUp() throws Exception {
        geographyClient = mock(GeographyClient.class);

        spotRatesClientFactory = mock(SpotRatesClientFactory.class);

        spotRatesClient = mock(MaerskSpotRatesClient.class);

        spotRatesDao = mock(SpotRatesDao.class);

        actor = mock(InttraPrincipal.class);
        spotRatesService = new SpotRatesService(geographyClient, spotRatesClientFactory, spotRatesDao);
    }

    @Test
    public void getSpotRateOffersByScacWithEmptyScacList() {
        NetworkParticipant carrier = createNetworkParticipant("SCAC");
        Geography origin = createGeography("USNYC");
        Geography dest = createGeography("AUMEL");
        SpotRates expectedResult = new SpotRates();
        String date = LocalDate.now().plusDays(10).format(DATE_FORMATTER);
        String containerQtyType = "1x45PC";

            when(spotRatesClientFactory.getNetworkParticipantsWithSpotRates()).thenReturn( Collections.singleton(carrier));
            when(geographyClient.getLocationByUncode(ArgumentMatchers.eq(origin.getUnLocode()))).thenReturn(origin);
            when(geographyClient.getLocationByUncode(ArgumentMatchers.eq(dest.getUnLocode()))).thenReturn(dest);
            when(spotRatesClientFactory.getSpotRatesClientFromScac(ArgumentMatchers.eq(carrier.getScacCode()))).thenReturn(spotRatesClient);
            when(spotRatesClient.getSpotRates(ArgumentMatchers.eq(carrier), Mockito.any(Audit.class), Mockito.anyString(), 
                    Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any())).thenReturn(expectedResult);
        List<SpotRates> actualSpotRates = spotRatesService.getSpotRateOffersByScac(actor, "", origin.getUnLocode(), dest.getUnLocode(), date, containerQtyType);
        for (SpotRates actualSpotRate : actualSpotRates) {
            assertEquals(expectedResult, actualSpotRate);
        }

    }

    @Test
    public void getSpotRateOffersByScacWithNullScacList() {
        NetworkParticipant carrier = createNetworkParticipant("SCAC");
        Geography origin = createGeography("USNYC");
        Geography dest = createGeography("AUMEL");
        SpotRates expectedResult = new SpotRates();
        String date = LocalDate.now().plusDays(10).format(DATE_FORMATTER);
        String containerQtyType = "1x45PC";

        when(spotRatesClientFactory.getNetworkParticipantsWithSpotRates()).thenReturn( Collections.singleton(carrier));
        when(geographyClient.getLocationByUncode(ArgumentMatchers.eq(origin.getUnLocode()))).thenReturn(origin);
        when(geographyClient.getLocationByUncode(ArgumentMatchers.eq(dest.getUnLocode()))).thenReturn(dest);
        when(spotRatesClientFactory.getSpotRatesClientFromScac(ArgumentMatchers.eq(carrier.getScacCode()))).thenReturn(spotRatesClient);
        when(spotRatesClient.getSpotRates(ArgumentMatchers.eq(carrier), Mockito.any(Audit.class), Mockito.anyString(),
                Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any())).thenReturn(expectedResult);
        List<SpotRates> actualSpotRates = spotRatesService.getSpotRateOffersByScac(actor, null, origin.getUnLocode(), dest.getUnLocode(), date, containerQtyType);
        for (SpotRates actualSpotRate : actualSpotRates) {
            assertEquals(expectedResult, actualSpotRate);
        }
    }

    @Test
    public void getSpotRateOffersByScacWithInvalidScacList() {
        NetworkParticipant carrier = createNetworkParticipant("SCAC");
        Geography origin = createGeography("USNYC");
        Geography dest = createGeography("AUMEL");
        String date = LocalDate.now().plusDays(10).format(DATE_FORMATTER);
        String containerQtyType = "1x45PC";
            when(spotRatesClientFactory.getNetworkParticipantsWithSpotRatesByScac(ArgumentMatchers.eq(carrier.getScacCode())))
                    .thenReturn(null);
            when(geographyClient.getLocationByUncode(ArgumentMatchers.eq(origin.getUnLocode()))).thenReturn(origin);
            when(geographyClient.getLocationByUncode(ArgumentMatchers.eq(dest.getUnLocode()))).thenReturn(dest);
            /*when(spotRatesClientFactory.getSpotRatesClientFromScac(ArgumentMatchers.eq(carrier.getScacCode()))).thenReturn(spotRatesClient);
            when(spotRatesClient.getSpotRates(ArgumentMatchers.eq(carrier), Mockito.any(Audit.class), Mockito.anyString(),
                    Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any())).thenReturn(expectedResult);*/
        List<SpotRates> actualSpotRates = spotRatesService.getSpotRateOffersByScac(actor, carrier.getScacCode(), origin.getUnLocode(), dest.getUnLocode(), date, containerQtyType);
        assertTrue(actualSpotRates.isEmpty());
    }

    @Test
    public void getSpotRateOffersByScacWithValidScac() {
        NetworkParticipant carrier = createNetworkParticipant("SCAC");
        Geography origin = createGeography("USNYC");
        Geography dest = createGeography("AUMEL");
        SpotRates expectedResult = new SpotRates();
        String date = LocalDate.now().plusDays(10).format(DATE_FORMATTER);
        String containerQtyType = "1x45PC";

        when(spotRatesClientFactory.getNetworkParticipantsWithSpotRatesByScac(ArgumentMatchers.eq("SCAC")))
                .thenReturn(carrier);
        when(geographyClient.getLocationByUncode(ArgumentMatchers.eq(origin.getUnLocode()))).thenReturn(origin);
        when(geographyClient.getLocationByUncode(ArgumentMatchers.eq(dest.getUnLocode()))).thenReturn(dest);
        when(spotRatesClientFactory.getSpotRatesClientFromScac(ArgumentMatchers.eq(carrier.getScacCode()))).thenReturn(spotRatesClient);
        when(spotRatesClient.getSpotRates(ArgumentMatchers.eq(carrier), Mockito.any(Audit.class), Mockito.anyString(),
                Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any())).thenReturn(expectedResult);
        List<SpotRates> actualSpotRates = spotRatesService.getSpotRateOffersByScac(actor, carrier.getScacCode(), origin.getUnLocode(), dest.getUnLocode(), date, containerQtyType);
        for (SpotRates actualSpotRate : actualSpotRates) {
            assertEquals(expectedResult, actualSpotRate);
        }
    }

    @Test
    public void getSpotRateOffersByScacWithValidScacList() {
        NetworkParticipant carrier1 = createNetworkParticipant("SCAC1");
        NetworkParticipant carrier2 = createNetworkParticipant("SCAC2");
        Geography origin = createGeography("USNYC");
        Geography dest = createGeography("AUMEL");
        SpotRates expectedResult = new SpotRates();
        String date = LocalDate.now().plusDays(10).format(DATE_FORMATTER);
        String containerQtyType = "1x45PC";
        String scacs = carrier1.getScacCode() + "," +carrier2.getScacCode();
       
        when(spotRatesClientFactory.getNetworkParticipantsWithSpotRatesByScac(ArgumentMatchers.eq(carrier1.getScacCode())))
                .thenReturn(carrier1);
        when(spotRatesClientFactory.getNetworkParticipantsWithSpotRatesByScac(ArgumentMatchers.eq(carrier2.getScacCode())))
                .thenReturn(carrier2);
        when(geographyClient.getLocationByUncode(ArgumentMatchers.eq(origin.getUnLocode()))).thenReturn(origin);
        when(geographyClient.getLocationByUncode(ArgumentMatchers.eq(dest.getUnLocode()))).thenReturn(dest);
        when(spotRatesClientFactory.getSpotRatesClientFromScac(ArgumentMatchers.anyString())).thenReturn(spotRatesClient);
        when(spotRatesClient.getSpotRates(ArgumentMatchers.any(), Mockito.any(Audit.class), Mockito.anyString(),
                Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any())).thenReturn(expectedResult);
        
        List<SpotRates> actualSpotRates = spotRatesService.getSpotRateOffersByScac(actor, scacs, origin.getUnLocode(), dest.getUnLocode(), date, containerQtyType);
        assertEquals(2, actualSpotRates.size());
        for (SpotRates actualSpotRate : actualSpotRates) {
            assertEquals(expectedResult, actualSpotRate);
        }
    }

    @Test
    public void getSpotRateOffersByScacWithValidLowercaseScacList() {
        NetworkParticipant carrier1 = createNetworkParticipant("SCAC1");
        NetworkParticipant carrier2 = createNetworkParticipant("SCAC2");
        Geography origin = createGeography("USNYC");
        Geography dest = createGeography("AUMEL");
        SpotRates expectedResult = new SpotRates();
        String date = LocalDate.now().plusDays(10).format(DATE_FORMATTER);
        String containerQtyType = "1x45PC";
        String scacs = carrier1.getScacCode() + "," +carrier2.getScacCode();
       
        when(spotRatesClientFactory.getNetworkParticipantsWithSpotRatesByScac(ArgumentMatchers.eq(carrier1.getScacCode())))
                .thenReturn(carrier1);
        when(spotRatesClientFactory.getNetworkParticipantsWithSpotRatesByScac(ArgumentMatchers.eq(carrier2.getScacCode())))
                .thenReturn(carrier2);
        when(geographyClient.getLocationByUncode(ArgumentMatchers.eq(origin.getUnLocode()))).thenReturn(origin);
        when(geographyClient.getLocationByUncode(ArgumentMatchers.eq(dest.getUnLocode()))).thenReturn(dest);
        when(spotRatesClientFactory.getSpotRatesClientFromScac(ArgumentMatchers.anyString())).thenReturn(spotRatesClient);
        when(spotRatesClient.getSpotRates(ArgumentMatchers.any(), Mockito.any(Audit.class), Mockito.anyString(),
                Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any())).thenReturn(expectedResult);
        List<SpotRates> actualSpotRates = spotRatesService.getSpotRateOffersByScac(actor, scacs.toLowerCase(), origin.getUnLocode(), dest.getUnLocode(), date, containerQtyType);
        assertEquals(2, actualSpotRates.size());
        for (SpotRates actualSpotRate : actualSpotRates) {
            assertEquals(expectedResult, actualSpotRate);
        }
    }

    @Test
    public void getSpotRateOffersByScacWithInvalidOring() {
        NetworkParticipant carrier1 = createNetworkParticipant("SCAC1");
        Geography origin = createGeography("USNYC");
        Geography dest = createGeography("AUMEL");
        String date = LocalDate.now().plusDays(10).format(DATE_FORMATTER);
        String containerQtyType = "1x45PC";
       
        when(spotRatesClientFactory.getNetworkParticipantsWithSpotRatesByScac(ArgumentMatchers.eq(carrier1.getScacCode())))
                .thenReturn(carrier1);
        when(geographyClient.getLocationByUncode(ArgumentMatchers.eq(origin.getUnLocode()))).thenReturn(null);
        assertThrows(WebApplicationException.class, () -> 
            spotRatesService.getSpotRateOffersByScac(actor, carrier1.getScacCode(), origin.getUnLocode(), dest.getUnLocode(), date, containerQtyType));
    }

    @Test
    public void getSpotRateOffersByScacWithInvalidDestination() {
        NetworkParticipant carrier1 = createNetworkParticipant("SCAC1");
        Geography origin = createGeography("USNYC");
        Geography dest = createGeography("AUMEL");
        String date = LocalDate.now().plusDays(10).format(DATE_FORMATTER);
        String containerQtyType = "1x45PC";
        when(spotRatesClientFactory.getNetworkParticipantsWithSpotRatesByScac(ArgumentMatchers.eq(carrier1.getScacCode())))
                .thenReturn(carrier1);
        when(geographyClient.getLocationByUncode(ArgumentMatchers.eq(origin.getUnLocode()))).thenReturn(origin);
        when(geographyClient.getLocationByUncode(ArgumentMatchers.eq(dest.getUnLocode()))).thenReturn(null);
        assertThrows(WebApplicationException.class, () -> 
            spotRatesService.getSpotRateOffersByScac(actor, carrier1.getScacCode(), origin.getUnLocode(), dest.getUnLocode(), date, containerQtyType));
    }

    @Test
    public void getSpotRateOffersByScacWithInvalidDepartureDateFormat() {
        NetworkParticipant carrier1 = createNetworkParticipant("SCAC1");
        Geography origin = createGeography("USNYC");
        Geography dest = createGeography("AUMEL");
        String date = "2020-0301";
        String containerQtyType = "1x45PC";

        when(spotRatesClientFactory.getNetworkParticipantsWithSpotRatesByScac(ArgumentMatchers.eq(carrier1.getScacCode())))
                .thenReturn(carrier1);
        when(geographyClient.getLocationByUncode(ArgumentMatchers.eq(origin.getUnLocode()))).thenReturn(origin);
        when(geographyClient.getLocationByUncode(ArgumentMatchers.eq(dest.getUnLocode()))).thenReturn(dest);
        assertThrows(WebApplicationException.class, () -> 
            spotRatesService.getSpotRateOffersByScac(actor, carrier1.getScacCode(), origin.getUnLocode(), dest.getUnLocode(), date, containerQtyType));
    }
    @Test
    public void getSpotRateOffersByScacWithInvalidDepartureDateValue() {
        NetworkParticipant carrier1 = createNetworkParticipant("SCAC1");
        Geography origin = createGeography("USNYC");
        Geography dest = createGeography("AUMEL");
        String date = LocalDate.now().plusDays(-10).format(DATE_FORMATTER);
        String containerQtyType = "1x45PC";
        when(spotRatesClientFactory.getNetworkParticipantsWithSpotRatesByScac(ArgumentMatchers.eq(carrier1.getScacCode())))
                .thenReturn(carrier1);
        when(geographyClient.getLocationByUncode(ArgumentMatchers.eq(origin.getUnLocode()))).thenReturn(origin);
        when(geographyClient.getLocationByUncode(ArgumentMatchers.eq(dest.getUnLocode()))).thenReturn(dest);
        assertThrows(WebApplicationException.class, () -> 
            spotRatesService.getSpotRateOffersByScac(actor, carrier1.getScacCode(), origin.getUnLocode(), dest.getUnLocode(), date, containerQtyType));
    }
    @Test
    public void getSpotRateOffersByScacWithInvalidContainerQuantity() {
        NetworkParticipant carrier1 = createNetworkParticipant("SCAC1");
        Geography origin = createGeography("USNYC");
        Geography dest = createGeography("AUMEL");
        String date = LocalDate.now().plusDays(10).format(DATE_FORMATTER);
        String containerQtyType = "ax45PC";
       

        when(spotRatesClientFactory.getNetworkParticipantsWithSpotRatesByScac(ArgumentMatchers.eq(carrier1.getScacCode())))
                .thenReturn(carrier1);
        when(geographyClient.getLocationByUncode(ArgumentMatchers.eq(origin.getUnLocode()))).thenReturn(origin);
        when(geographyClient.getLocationByUncode(ArgumentMatchers.eq(dest.getUnLocode()))).thenReturn(dest);
        assertThrows(WebApplicationException.class, () -> 
            spotRatesService.getSpotRateOffersByScac(actor, carrier1.getScacCode(), origin.getUnLocode(), dest.getUnLocode(), date, containerQtyType));
    }
    @Test
    public void getSpotRateOffersByScacWithZeroContainerQuantity() {
        NetworkParticipant carrier1 = createNetworkParticipant("SCAC1");
        Geography origin = createGeography("USNYC");
        Geography dest = createGeography("AUMEL");
        String date = LocalDate.now().plusDays(10).format(DATE_FORMATTER);
        String containerQtyType = "0x45PC";
        

        when(spotRatesClientFactory.getNetworkParticipantsWithSpotRatesByScac(ArgumentMatchers.eq(carrier1.getScacCode())))
                .thenReturn(carrier1);
        when(geographyClient.getLocationByUncode(ArgumentMatchers.eq(origin.getUnLocode()))).thenReturn(origin);
        when(geographyClient.getLocationByUncode(ArgumentMatchers.eq(dest.getUnLocode()))).thenReturn(dest);
        assertThrows(WebApplicationException.class, () -> 
            spotRatesService.getSpotRateOffersByScac(actor, carrier1.getScacCode(), origin.getUnLocode(), dest.getUnLocode(), date, containerQtyType));
    }
    @Test
    public void getSpotRateOffersByScacWithNegativeContainerQuantity() {
        NetworkParticipant carrier1 = createNetworkParticipant("SCAC1");
        Geography origin = createGeography("USNYC");
        Geography dest = createGeography("AUMEL");
        String date = LocalDate.now().plusDays(10).format(DATE_FORMATTER);
        String containerQtyType = "-1x45PC";
        
        when(spotRatesClientFactory.getNetworkParticipantsWithSpotRatesByScac(ArgumentMatchers.eq(carrier1.getScacCode())))
                .thenReturn(carrier1);
        when(geographyClient.getLocationByUncode(ArgumentMatchers.eq(origin.getUnLocode()))).thenReturn(origin);
        when(geographyClient.getLocationByUncode(ArgumentMatchers.eq(dest.getUnLocode()))).thenReturn(dest);
        assertThrows(WebApplicationException.class, () -> 
            spotRatesService.getSpotRateOffersByScac(actor, carrier1.getScacCode(), origin.getUnLocode(), dest.getUnLocode(), date, containerQtyType));
    }
    @Test
    public void getSpotRateOffersByScacWithInvalidContainerQtyType() {
        NetworkParticipant carrier1 = createNetworkParticipant("SCAC1");
        Geography origin = createGeography("USNYC");
        Geography dest = createGeography("AUMEL");
        String date = LocalDate.now().plusDays(10).format(DATE_FORMATTER);
        String containerQtyType = "145PC";
        
        when(spotRatesClientFactory.getNetworkParticipantsWithSpotRatesByScac(ArgumentMatchers.eq(carrier1.getScacCode())))
                .thenReturn(carrier1);
        when(geographyClient.getLocationByUncode(ArgumentMatchers.eq(origin.getUnLocode()))).thenReturn(origin);
        when(geographyClient.getLocationByUncode(ArgumentMatchers.eq(dest.getUnLocode()))).thenReturn(dest);
        assertThrows(WebApplicationException.class, () -> 
            spotRatesService.getSpotRateOffersByScac(actor, carrier1.getScacCode(), origin.getUnLocode(), dest.getUnLocode(), date, containerQtyType));
    }
    @Test
    public void getSpotRateOffersByScacWithInvalidContainerQtyTypeList() {
        NetworkParticipant carrier1 = createNetworkParticipant("SCAC1");
        Geography origin = createGeography("USNYC");
        Geography dest = createGeography("AUMEL");
        String date = LocalDate.now().plusDays(10).format(DATE_FORMATTER);
        String containerQtyType = "1x45PC,11";
       
        when(spotRatesClientFactory.getNetworkParticipantsWithSpotRatesByScac(ArgumentMatchers.eq(carrier1.getScacCode())))
                .thenReturn(carrier1);
        when(geographyClient.getLocationByUncode(ArgumentMatchers.eq(origin.getUnLocode()))).thenReturn(origin);
        when(geographyClient.getLocationByUncode(ArgumentMatchers.eq(dest.getUnLocode()))).thenReturn(dest);
        assertThrows(WebApplicationException.class, () -> 
            spotRatesService.getSpotRateOffersByScac(actor, carrier1.getScacCode(), origin.getUnLocode(), dest.getUnLocode(), date, containerQtyType));
    }
    @Test
    public void getSpotRateOffersByScacWithClientFailure() {
        NetworkParticipant carrier1 = createNetworkParticipant("SCAC1");
        Geography origin = createGeography("USNYC");
        Geography dest = createGeography("AUMEL");
        String date = LocalDate.now().plusDays(10).format(DATE_FORMATTER);
        String containerQtyType = "1x45PC";
        
        when(spotRatesClientFactory.getNetworkParticipantsWithSpotRatesByScac(ArgumentMatchers.eq(carrier1.getScacCode())))
                .thenReturn(carrier1);
        when(geographyClient.getLocationByUncode(ArgumentMatchers.eq(origin.getUnLocode()))).thenReturn(origin);
        when(geographyClient.getLocationByUncode(ArgumentMatchers.eq(dest.getUnLocode()))).thenReturn(dest);
        when(spotRatesClientFactory.getSpotRatesClientFromScac(ArgumentMatchers.anyString())).thenReturn(spotRatesClient);
        when(spotRatesClient.getSpotRates(ArgumentMatchers.any(), Mockito.any(Audit.class), Mockito.anyString(),
                Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any())).thenThrow(new WebApplicationException("Mocked error"));
        assertThrows(WebApplicationException.class, () -> 
            spotRatesService.getSpotRateOffersByScac(actor, carrier1.getScacCode(), origin.getUnLocode(), dest.getUnLocode(), date, containerQtyType));
    }
       

    @Test
    public void getSpotRateOffersByInttraCompanyIdWithValidId() {
        NetworkParticipant carrier1 = createNetworkParticipant("SCAC1");
        Geography origin = createGeography("USNYC");
        Geography dest = createGeography("AUMEL");
        String date = LocalDate.now().plusDays(10).format(DATE_FORMATTER);
        String containerQtyType = "1x45PC";
        SpotRates expectedResult = new SpotRates();
        
        when(spotRatesClientFactory.getNetworkParticipantsWithSpotRatesByScac(ArgumentMatchers.eq(carrier1.getScacCode())))
                .thenReturn(carrier1);
        when(geographyClient.getLocationByUncode(ArgumentMatchers.eq(origin.getUnLocode()))).thenReturn(origin);
        when(geographyClient.getLocationByUncode(ArgumentMatchers.eq(dest.getUnLocode()))).thenReturn(dest);
        when(spotRatesClientFactory.getSpotRatesClientFromScac(ArgumentMatchers.anyString())).thenReturn(spotRatesClient);
        when(spotRatesClient.getSpotRates(ArgumentMatchers.any(), Mockito.any(Audit.class), Mockito.anyString(),
                Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any())).thenReturn(expectedResult);
        List<SpotRates> actualSpotRates = spotRatesService.getSpotRateOffersByInttraCompanyId(actor, carrier1.getInttraCompanyId().toString(), origin.getUnLocode(), dest.getUnLocode(), date, containerQtyType);
        for (SpotRates actualSpotRate : actualSpotRates) {
            assertEquals(expectedResult, actualSpotRate);
        }
    }

    @Test
    public void getSpotRateOffersByInttraCompanyIdWithInvalidId() {
        NetworkParticipant carrier1 = createNetworkParticipant("SCAC1");
        Geography origin = createGeography("USNYC");
        Geography dest = createGeography("AUMEL");
        String date = LocalDate.now().plusDays(10).format(DATE_FORMATTER);
        String containerQtyType = "1x45PC";
        
        when(spotRatesClientFactory.getNetworkParticipantsWithSpotRatesByInttraCompanyId(ArgumentMatchers.eq(carrier1.getInttraCompanyId())))
                .thenReturn(null);
        when(geographyClient.getLocationByUncode(ArgumentMatchers.eq(origin.getUnLocode()))).thenReturn(origin);
        when(geographyClient.getLocationByUncode(ArgumentMatchers.eq(dest.getUnLocode()))).thenReturn(dest);
        List<SpotRates> actualSpotRates = spotRatesService.getSpotRateOffersByInttraCompanyId(actor, carrier1.getInttraCompanyId().toString(), origin.getUnLocode(), dest.getUnLocode(), date, containerQtyType);
        assertTrue(actualSpotRates.isEmpty());
    }

    @Test
    public void getSpotRateByIdWithNullResults() {
            when(spotRatesDao.findBySpotRateId(Mockito.any())).thenReturn(null);
        List<SpotRates> actualSpotRates = spotRatesService.getSpotRateById("test");
        assertTrue(actualSpotRates.isEmpty());
    }

    @Test
    public void getSpotRateByIdWithEmptyResults() {
        when(spotRatesDao.findBySpotRateId(Mockito.any())).thenReturn(Collections.emptyList());
        List<SpotRates> actualSpotRates = spotRatesService.getSpotRateById("test");
        assertTrue(actualSpotRates.isEmpty());
    }

    @Test
    public void getSpotRateByIdWithResults() {
        SpotRates spotRates = new SpotRates();
        SpotRatesDetail spotRatesDetail = new SpotRatesDetail();
        spotRatesDetail.setSpotRates(spotRates);
        List<SpotRatesDetail> spotRateList = Arrays.asList(spotRatesDetail);
        when(spotRatesDao.findBySpotRateId(Mockito.any())).thenReturn(spotRateList);
        List<SpotRates> actualSpotRates = spotRatesService.getSpotRateById("test");
        assertEquals(spotRates , actualSpotRates.get(0));
    }
}