package com.inttra.mercury.visibility.common.networkservices.geography;

import com.inttra.mercury.booking.networkservices.geography.model.CustomLocation;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.visibility.common.networkservices.NetworkServiceClient;
import com.inttra.mercury.visibility.common.networkservices.geography.model.Alias;
import com.inttra.mercury.visibility.common.networkservices.geography.model.Geography;
import jakarta.ws.rs.core.GenericType;
import org.apache.poi.ss.formula.functions.T;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class GeographyServiceImplTest {
    @Mock
    private NetworkServiceClient client;

    @Mock
    private GeographyAliasServiceImpl geographyAliasService;

    private GeographyServiceImpl geographyService;

    @BeforeEach
    public void setup() {
        ServiceDefinition geoServiceDef = new ServiceDefinition();
        geoServiceDef.setName("geography");
        geoServiceDef.setUri("some url");
        ServiceDefinition partnerLocationDef = new ServiceDefinition();
        partnerLocationDef.setName("partner-location");
        partnerLocationDef.setUri("some url");
        geographyService = new  GeographyServiceImpl(geoServiceDef,partnerLocationDef, client, geographyAliasService);
    }

    @Test
    public void codeNotFound() {
        when(client.get(anyString(), any(), (GenericType<T>) any())).thenReturn(Optional.empty());
        Optional<Geography> result = geographyService.getByLocationCode("code");
        assertTrue(result.isEmpty());
    }

    @Test
    public void idNotFound() {
        when(client.get(anyString(), eq(null), (GenericType<T>) any())).thenReturn(Optional.empty());
        Optional<Geography> result = geographyService.getById(1);
        assertTrue(result.isEmpty());
    }

    @Test
    public void customLocNotfound() {

        when(client.get(anyString(), any(), eq(CustomLocation.class))).thenReturn(Optional.empty());
        Optional<Geography> result = geographyService.getPartnerCustomGeography("1000", "ZYZ");
        assertTrue(result.isEmpty());
    }

    @Test
    public void customLocfound() {
        CustomLocation customLocation = new CustomLocation();
        customLocation.setId(89);
        customLocation.setUnlocCode("XYZ");
        customLocation.setStandardName("CustomTest1");
        customLocation.setCountryName("BRITISH INDIAN OCEAN TERRITORY");
        customLocation.setSubdivisionName(null);
        when(client.get(anyString(), any(), eq(CustomLocation.class))).thenReturn(Optional.of(customLocation));
        Optional<Geography> result = geographyService.getPartnerCustomGeography("1000", "ZYZ");
        assertTrue(result.isPresent());
    }

}
