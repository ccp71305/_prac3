package com.inttra.mercury.visibility.common.networkservices.geography;

import com.inttra.mercury.visibility.common.networkservices.geography.model.Alias;
import com.inttra.mercury.visibility.common.networkservices.geography.model.Geography;
import com.inttra.mercury.visibility.common.networkservices.participant.model.NetworkParticipant;
import jakarta.ws.rs.WebApplicationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.times;

@ExtendWith(MockitoExtension.class)
public class GeographyResolutionServiceTest {
    @Mock
    private GeographyAliasServiceImpl geographyAliasService;

    @Mock
    private GeographyServiceImpl geographyService;

    private GeographyResolutionService geographyResolutionService;

    @BeforeEach
    public void setup() {
        geographyResolutionService = new GeographyResolutionService(geographyAliasService, geographyService);
    }

    @Test
    public void aliasNotFound() {
        when(geographyAliasService.getByAliasAndOwnerId(anyString(), anyInt())).thenReturn(Optional.empty());
        Optional<Geography> result = geographyResolutionService.getGeographyByAliasAndOwner("alias", 1);
        assertTrue(result.isEmpty());
    }

    @Test
    public void aliasToGeographyFound() {
        Alias alias = new Alias();
        alias.setRefId(2);
        alias.setActive(true);

        Geography geography = new Geography();
        when(geographyAliasService.getByAliasAndOwnerId(anyString(), anyInt())).thenReturn(Optional.of(alias));
        when(geographyService.getById(anyInt())).thenReturn(Optional.of(geography));
        Optional<Geography> result = geographyResolutionService.getGeographyByAliasAndOwner("alias", 1);
        assertEquals(geography, result.get());
        doThrow(new WebApplicationException()).when(geographyAliasService).getByAliasAndOwnerId(eq("alias"), eq(1));
        assertThat(geographyResolutionService.getGeographyByAliasAndOwner("alias", 1)).isNotNull().isEmpty();
    }

    @Test
    public void geographyToAliasNotFound() {
        Geography geography = new Geography();
        geography.setLocationId(1);
        when(geographyAliasService.getByLocationIdAndOwnerId(anyInt(), anyInt())).thenReturn(Optional.empty());
        when(geographyService.getByLocationCode(anyString())).thenReturn(Optional.of(geography));
        Optional<Alias> result = geographyResolutionService.getAliasByUnlocCodeAndOwner("unloc", 1);
        assertTrue(result.isEmpty());
    }

    @Test
    public void geographyToAliasFound() {
        Geography geography = new Geography();
        geography.setLocationId(1);

        Alias alias = new Alias();
        alias.setRefId(1);
        alias.setAlias("alias");
        when(geographyAliasService.getByLocationIdAndOwnerId(anyInt(), anyInt())).thenReturn(Optional.of(alias));
        when(geographyService.getByLocationCode(anyString())).thenReturn(Optional.of(geography));
        Optional<Alias> result = geographyResolutionService.getAliasByUnlocCodeAndOwner("unloc", 1);
        assertEquals(alias, result.get());
        doThrow(new WebApplicationException()).when(geographyService).getByLocationCode(anyString());
        assertThat(geographyResolutionService.getAliasByUnlocCodeAndOwner("unloc", 1)).isNotNull().isEmpty();
    }

    @Test
    public void testGetGeographyByAliasAndOwner(){
        final Alias alias = Alias.builder().refId(1).alias("Alias").active(true).build();
        Geography geography = Geography.builder().locationId(1).build();
        when(geographyAliasService.getByAliasAndOwnerId(anyString(), anyInt())).thenReturn(Optional.of(alias));
        when(geographyService.getById(anyInt())).thenReturn(Optional.of(geography));
        Optional<Geography> result = geographyResolutionService.getGeographyByAliasAndOwner("Alias",1);
        assertTrue(result.isPresent());

        alias.setActive(false);
        result = geographyResolutionService.getGeographyByAliasAndOwner("Alias",1);
        assertTrue(result.isEmpty());
    }

    @Test
    public void testGetGeographyByUnlocCode(){
        Geography geography = Geography.builder().locationId(1).build();
        doReturn(Optional.of(geography)).when(geographyService).getByLocationCode(anyString());
        assertThat(geographyResolutionService.getGeographyByUnlocCode("UNLOC")).isNotNull().isNotEmpty();
        doThrow(new WebApplicationException()).when(geographyService).getByLocationCode(anyString());
        assertThat(geographyResolutionService.getGeographyByUnlocCode("UNLOC")).isNotNull().isEmpty();
    }

    @Test
    public void testGetGeographyByCustomLocationCode() {
        Geography geography = Geography.builder().locationName("InttraLocation").locationId(1).build();
        NetworkParticipant carrier = NetworkParticipant.builder().id(123).inttraCompanyId("123").name("Carrier").build();
        //Case where geography is resolved for INTTRA
        doReturn(Optional.of(geography)).when(geographyService).getPartnerCustomGeography(eq("1000"), eq("XYZ"));
        Optional<Geography> resolvedGeography = geographyResolutionService.getCustomGeographyLocation(carrier, "XYZ");
        verify(geographyService).getPartnerCustomGeography(eq("1000"), eq("XYZ"));
        assertThat(resolvedGeography).isNotNull().isNotEmpty().get().extracting("locationName").isEqualTo("InttraLocation");

        //Case where geography is resolved for Carrier
        Geography carrierGeoGraphy = Geography.builder().locationName("CarrierLocation").locationId(1).build();
        doReturn(Optional.empty()).when(geographyService).getPartnerCustomGeography(eq("1000"), eq("XYZ"));
        doReturn(Optional.of(carrierGeoGraphy)).when(geographyService).getPartnerCustomGeography(eq("123"), eq("XYZ"));
        resolvedGeography = geographyResolutionService.getCustomGeographyLocation(carrier, "XYZ");
        verify(geographyService, times(2)).getPartnerCustomGeography(eq("1000"), eq("XYZ"));
        verify(geographyService).getPartnerCustomGeography(eq("123"), eq("XYZ"));
        assertThat(resolvedGeography).isNotNull().isNotEmpty().get().extracting("locationName").isEqualTo("CarrierLocation");
        //Case when custom location is not resolved
        doReturn(Optional.empty()).when(geographyService).getPartnerCustomGeography(eq("123"), eq("XYZ"));
        resolvedGeography = geographyResolutionService.getCustomGeographyLocation(carrier, "XYZ");
        verify(geographyService, times(3)).getPartnerCustomGeography(eq("1000"), eq("XYZ"));
        verify(geographyService, times(2)).getPartnerCustomGeography(eq("123"), eq("XYZ"));
        assertThat(resolvedGeography).isNotNull().isEmpty();
    }
}