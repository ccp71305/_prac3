package com.inttra.mercury.booking.networkservices.geography;

import com.inttra.mercury.booking.networkservices.NetworkServiceClient;
import com.inttra.mercury.booking.networkservices.alias.model.Alias;
import com.inttra.mercury.booking.networkservices.geography.model.Geography;
import com.inttra.mercury.booking.networkservices.subscription.model.Subscription;
import com.inttra.mercury.config.ServiceDefinition;
import jakarta.ws.rs.core.GenericType;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class GeographyServiceImplTest {
    NetworkServiceClient client;
    ServiceDefinition geoDefinition;
    ServiceDefinition geoAliasDefinition;
    ServiceDefinition countryDefinition;
    ServiceDefinition partnerCustomLocationDefination;

    GeographyServiceImpl geographyService;

    @BeforeEach
    public void setUp() {
        client = mock(NetworkServiceClient.class);
        geoDefinition = mock(ServiceDefinition.class);
        when(geoDefinition.getUri()).thenReturn("testUrl");
        geoAliasDefinition = mock(ServiceDefinition.class);
        when(geoAliasDefinition.getUri()).thenReturn("testUrl");
        countryDefinition = mock(ServiceDefinition.class);
        when(countryDefinition.getUri()).thenReturn("testUrl");
        partnerCustomLocationDefination = mock(ServiceDefinition.class);
        when(partnerCustomLocationDefination.getUri()).thenReturn("testUrl");
        geographyService = new GeographyServiceImpl(geoDefinition,geoAliasDefinition,
                countryDefinition,partnerCustomLocationDefination,client);
    }

    @Test
    public void testByLocationCode(){
        List<Geography> geographyList = Collections.singletonList(Geography.builder()
                .locationId(1)
                .countryCode("US")
                .locationName("New York")
                .countryId(123)
                .unLocode("USNYC").build());

        doReturn(Optional.ofNullable(geographyList)).when(client).get(any(),any(),any(GenericType.class));

        Optional<Geography> optGeography = geographyService.getByLocationCode("USNYC");
        Assertions.assertTrue(optGeography!=null && optGeography.isPresent() && optGeography.get().getLocationId()==1);
    }


    @Test
    public void testByAlias(){

        doReturn(Optional.of(Alias.builder().alias("test").active(true).refId(1).build())).when(client).get(any(),any(),eq(Alias.class));
        doReturn(Optional.of(Geography.builder()
                .locationId(1)
                .countryCode("US")
                .locationName("New York")
                .countryId(123)
                .unLocode("USNYC").build())).when(client).get(any(),any(),eq(Geography.class));

        Optional<Geography> optGeography = geographyService.getByAlias("test",100);
        Assertions.assertTrue(optGeography!=null && optGeography.isPresent() && optGeography.get().getLocationId()==1);
    }

    @Test
    public void testFindAlias(){

        doReturn(Optional.of(Alias.builder().alias("test").active(true).refId(1).build())).when(client).get(any(),any(),eq(Alias.class));

        Optional<Alias> optAlias = geographyService.findAlias(123,100);
        Assertions.assertTrue(optAlias!=null && optAlias.isPresent() && optAlias.get().getRefId()==1);
    }

    @Test
    public void testGetByLocationCodes(){
        List<Geography> geographyList = Collections.singletonList(Geography.builder()
                .locationId(1)
                .countryCode("US")
                .locationName("New York")
                .countryId(123)
                .unLocode("USNYC").build());

        doReturn(Optional.ofNullable(geographyList)).when(client).get(any(),any(),any(GenericType.class));

        List<Geography> result  = geographyService.getByLocationCodes(Collections.singletonList("USNYC"));
        Assertions.assertTrue(result!=null && result.size()==1 && result.get(0).getLocationId()==1);
    }
}
