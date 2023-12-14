package com.inttra.mercury.geography.services;

import com.codahale.metrics.MetricRegistry;
import com.inttra.mercury.geography.config.CustomLocationCacheConfig;
import com.inttra.mercury.geography.model.CustomLocation;
import com.inttra.mercury.geography.model.PartnerCustomLocation;
import com.inttra.mercury.geography.model.PartnerCustomLocationRequest;
import com.inttra.mercury.geography.persistence.PartnerCustomLocationDao;
import com.inttra.mercury.geography.utility.CustomLocationDataCreator;
import io.dropwizard.core.setup.Environment;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class PartnerCustomLocationServiceTest {
    private PartnerCustomLocationDao persistenceLayer;
    private CustomLocationService customLocationService;
    ServiceCache<PartnerCustomLocationCacheKey, List<CustomLocation>> pclCache;
    private PartnerCustomLocationCacheImpl cacheImpl;
    private PartnerCustomLocationService service;
    private Environment environment;
    private CustomLocationCacheConfig config;
    private PartnerCustomLocationLoader loader;
    private PartnerCustomLocationRequest request;
    private PartnerCustomLocation partnerCustomLocation;
    private static final String CREATED_BY = "NetworkAdmin";
    private static final String COMPANY_ID = "802030";
    
    @Before
    public void setup(){
        persistenceLayer = mock(PartnerCustomLocationDao.class);
        customLocationService = mock(CustomLocationService.class);
        environment = mock(Environment.class);
        when(environment.metrics()).thenReturn(Mockito.mock(MetricRegistry.class));
        config = mock(CustomLocationCacheConfig.class);
        loader = mock(PartnerCustomLocationLoader.class);
        pclCache = new LocalCacheModule(config, environment).provideCustomLocationCache(loader);
        cacheImpl = new PartnerCustomLocationCacheImpl(this.pclCache);
        request = createPartnerCustomLocationRequest();
        partnerCustomLocation = createPartnerCustomLocation();
        service = new PartnerCustomLocationService(persistenceLayer, customLocationService, cacheImpl);
        
        // stubbing
        when(customLocationService.getCustomLocationById(1))
            .thenReturn(CustomLocationDataCreator.getSingleCustomLocation());
        when(persistenceLayer.checkIfPartnerCustomLocationMappingExist(request)).thenReturn(false);
        when(persistenceLayer.addPartnerCustomLocation(request,CREATED_BY)).thenReturn(1);
        when(persistenceLayer.getPartnerLocationById(request.getId())).thenReturn(partnerCustomLocation);
        when(customLocationService.getCustomLocationById(partnerCustomLocation.getCustomLocationId()))
            .thenReturn(CustomLocationDataCreator.getSingleCustomLocation());
    }
    
    @Test
    public void addPartnerCustomLocation(){
        PartnerCustomLocationCacheKey key = PartnerCustomLocationCacheKey.builder()
            .companyKey(COMPANY_ID)
            .build();
        
        assertThat(cacheImpl.cacheSize(key)).isEqualTo(0);
        
        // add a PartnerCustomLocation using the service.
        // this should add to the PartnerCustomLocationCache
        service.addPartnerCustomLocation(request,CREATED_BY);
        
        // the newly created CustomLocation will be added to the cache against the Company Id
        assertThat(cacheImpl.cacheSize(key)).isEqualTo(1);
    }
    
    private PartnerCustomLocationRequest createPartnerCustomLocationRequest(){
        return PartnerCustomLocationRequest.builder()
            .id(1)
            .customLocationId(1)
            .inttraCompanyId(COMPANY_ID)
            .build();
    }
    
    private PartnerCustomLocation createPartnerCustomLocation(){
        return PartnerCustomLocation.builder()
            .customLocationId(1)
            .customLocation(CustomLocationDataCreator.getSingleCustomLocation())
            .inttraCompanyId(COMPANY_ID)
            .build();
    }


    @Test
    public void getCustomLocationWithOutParent() {
        List<String> companyIdList = Arrays.asList(CustomLocationDataCreator.CARRIER_COMPANY, CustomLocationDataCreator.BOOKER_COMPANY);
        when(persistenceLayer.getParentCompanyIds(anyList())).thenReturn(Collections.emptyList());
        String unlocCode = "INDG";
        when(loader.getCustomLocations(CustomLocationDataCreator.CARRIER_COMPANY)).thenReturn(Optional.of(Collections.singletonList(CustomLocationDataCreator.getSingleCustomLocation())));
        Optional<CustomLocation> result = service.getCustomLocation(companyIdList, unlocCode);
        Assert.assertNotNull(result);
        Assert.assertTrue(result.isPresent());
        Assert.assertNotNull(result.get());
        Assert.assertEquals(unlocCode, result.get().getUnlocCode());
    }

    @Test
    public void getCustomLocationWithParent() {
        List<String> companyIdList = Arrays.asList("1000", "2000");
        when(persistenceLayer.getParentCompanyIds(Arrays.asList("1000"))).thenReturn(Collections.singletonList("2000"));
        String unlocCode = "INDG";
        when(loader.getCustomLocations("2000")).thenReturn(Optional.of(Collections.singletonList(CustomLocationDataCreator.getSingleCustomLocation())));
        Optional<CustomLocation> result = service.getCustomLocation(Arrays.asList("1000"), unlocCode);
        Assert.assertNotNull(result);
        Assert.assertTrue(result.isPresent());
        Assert.assertNotNull(result.get());
        Assert.assertEquals(unlocCode, result.get().getUnlocCode());
    }
}
