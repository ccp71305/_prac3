package com.inttra.mercury.geography.services;

import com.codahale.metrics.MetricRegistry;
import com.inttra.mercury.geography.config.CustomLocationCacheConfig;
import com.inttra.mercury.geography.model.CustomLocation;
import com.inttra.mercury.geography.utility.CustomLocationDataCreator;
import io.dropwizard.setup.Environment;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.List;

import static com.inttra.mercury.geography.utility.CustomLocationDataCreator.BOOKER_COMPANY;
import static com.inttra.mercury.geography.utility.CustomLocationDataCreator.CARRIER_AND_BOOKER_OWNED;
import static com.inttra.mercury.geography.utility.CustomLocationDataCreator.CARRIER_COMPANY;
import static com.inttra.mercury.geography.utility.CustomLocationDataCreator.INTTRA_OWNED;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;
import static org.assertj.core.api.Assertions.assertThat;

public class PartnerCustomLocationCacheImplTest {
    private Environment environment;
    private CustomLocationCacheConfig config;
    private PartnerCustomLocationLoader loader;
    ServiceCache<PartnerCustomLocationCacheKey, List<CustomLocation>> pclCache;
    PartnerCustomLocationCacheImpl cacheImpl;
    
    @Before
    public void setup(){
        environment = mock(Environment.class);
        when(environment.metrics()).thenReturn(Mockito.mock(MetricRegistry.class));
        config = mock(CustomLocationCacheConfig.class);
        loader = mock(PartnerCustomLocationLoader.class);
        pclCache = new LocalCacheModule(config, environment).provideCustomLocationCache(loader);
        cacheImpl = new PartnerCustomLocationCacheImpl(this.pclCache);
    
        // INNTRA OWNED companies always get returned. Test data setup returns 1 custom location
        when(loader.getCustomLocations(eq(INTTRA_OWNED)))
            .thenReturn(CustomLocationDataCreator.getOptionalWrappedCustomLocations(INTTRA_OWNED)); // 1000
    
        // test data setup returns 2 custom locations for the booker owned company
        when(loader.getCustomLocations(eq(BOOKER_COMPANY)))
            .thenReturn(CustomLocationDataCreator.getOptionalWrappedCustomLocations(BOOKER_COMPANY)); // 804050
    
        // test data setup returns 2 custom locations for the carrier owned company
        when(loader.getCustomLocations(eq(CARRIER_COMPANY)))
            .thenReturn(CustomLocationDataCreator.getOptionalWrappedCustomLocations(CARRIER_COMPANY)); //802030
    
        // test data setup returns 4 custom locations for carrier and booker owned company.
        when(loader.getCustomLocations(eq(CARRIER_AND_BOOKER_OWNED)))
            .thenReturn(CustomLocationDataCreator.getOptionalWrappedCustomLocations(CARRIER_AND_BOOKER_OWNED)); // 802030_804050
    }
    
    @Test
    public void getCustomLocations_booker(){
        // Cache implementation called with only booker company
        List<CustomLocation> result = cacheImpl.getCustomLocations(null, BOOKER_COMPANY);
        assertThat(result).isNotNull();
        assertThat(result.size()).isEqualTo(3); // 1 INTTRA_OWNED CL plus 2 Booker Owned CL
        verify(loader, times(1)).getCustomLocations(eq(INTTRA_OWNED));
        verify(loader, times(1)).getCustomLocations(eq(BOOKER_COMPANY));
        
        // call again with same company input, this time Custom Locations returned directly from cache and no loader interaction
        result = cacheImpl.getCustomLocations(null, BOOKER_COMPANY);
        assertThat(result).isNotNull();
        assertThat(result.size()).isEqualTo(3);
        verifyNoMoreInteractions(loader);
    }
    
    @Test
    public void getCustomLocations_booker_and_carrier(){
        // Cache implementation called with both carrier and booker
        List<CustomLocation> result = cacheImpl.getCustomLocations(CARRIER_COMPANY, BOOKER_COMPANY);
        assertThat(result).isNotNull();
        assertThat(result.size()).isEqualTo(4);
        // 1 INTTRA_OWNED CL plus
        // 3 distinct CL owned by carrier and booker. 1 CL is common to both carrier and booker.
        // @See CustomLocationDataCreator#getCustomLocations(String companyId)
        verify(loader, times(1)).getCustomLocations(eq(INTTRA_OWNED));
        verify(loader, times(1)).getCustomLocations(eq(CARRIER_AND_BOOKER_OWNED));
        
        // call again with same company input, this time Custom Locations returned directly from cache and no loader interaction
        result = cacheImpl.getCustomLocations(CARRIER_COMPANY, BOOKER_COMPANY);
        assertThat(result).isNotNull();
        assertThat(result.size()).isEqualTo(4);
        verifyNoMoreInteractions(loader);
    }
    
    @Test
    public void getCustomLocations_booker_is_inttra(){
        // Cache implementation called when booker is INTTRA
        List<CustomLocation> result = cacheImpl.getCustomLocations(null, INTTRA_OWNED); // 1000
        assertThat(result).isNotNull();
        assertThat(result.size()).isEqualTo(1);
        verify(loader, times(1)).getCustomLocations(eq(INTTRA_OWNED));
    
        // call again with same company input, this time Custom Locations returned directly from cache and no loader interaction
        result = cacheImpl.getCustomLocations(null, INTTRA_OWNED); // 1000
        assertThat(result).isNotNull();
        assertThat(result.size()).isEqualTo(1);
        verifyNoMoreInteractions(loader);
    }
    
    @Test
    public void checkIfEntryExists(){
        PartnerCustomLocationCacheKey key = PartnerCustomLocationCacheKey.builder()
            .companyKey(BOOKER_COMPANY)
            .build();
        // cache is not loaded and is empty
        assertThat(cacheImpl.entryExists(key)).isFalse();
        
        // load cache by making a call
        List<CustomLocation> result = cacheImpl.getCustomLocations(null, BOOKER_COMPANY);
        assertThat(cacheImpl.entryExists(key)).isTrue();
        assertThat(result).isNotNull();
        assertThat(result.size()).isEqualTo(3); // 1 CL INTTRA_OWNED + 2 CL Booker Owned
    }
    
    @Test
    public void getExistingCustomLocationsInCache(){
        PartnerCustomLocationCacheKey key = PartnerCustomLocationCacheKey.builder()
            .companyKey(CARRIER_AND_BOOKER_OWNED)
            .build();
        // cache is not loaded and is empty
        assertThat(cacheImpl.getExistingCustomLocationsInCache(key).isEmpty()).isTrue();
        
        // Load cache by calling
        cacheImpl.getCustomLocations(null, CARRIER_AND_BOOKER_OWNED);
        assertThat(cacheImpl.getExistingCustomLocationsInCache(key).isEmpty()).isFalse();
    }
    
    @Test
    public void insertNewRecordToCache(){
        PartnerCustomLocationCacheKey key = PartnerCustomLocationCacheKey.builder()
            .companyKey(BOOKER_COMPANY) // 804050
            .build();
        // no records in cache for the given booker company
        assertThat(cacheImpl.entryExists(key)).isFalse();
        
        // load cache
        cacheImpl.getCustomLocations(null, BOOKER_COMPANY);
        assertThat(cacheImpl.entryExists(key)).isTrue();
        
        // check size
        assertThat(cacheImpl.cacheSize(key)).isEqualTo(2);
        
        // now add 7 more CL for the same Booker company
        List<CustomLocation> addToCache = CustomLocationDataCreator.getCustomLocations();
        assertThat(addToCache.size()).isEqualTo(7);
        cacheImpl.insertNewRecordToCache(key, addToCache);
        
        // cache should now have total 9 records for the booker company
        assertThat(cacheImpl.cacheSize(key)).isEqualTo(9);
    }
    
    @Test
    public void cacheSize(){
        PartnerCustomLocationCacheKey key = PartnerCustomLocationCacheKey.builder()
            .companyKey(INTTRA_OWNED) // 1000
            .build();
        assertThat(cacheImpl.cacheSize(key)).isEqualTo(0); // empty cache
        
        // load cache
        cacheImpl.getCustomLocations(null, INTTRA_OWNED);
        assertThat(cacheImpl.cacheSize(key)).isEqualTo(1);
    }
}
