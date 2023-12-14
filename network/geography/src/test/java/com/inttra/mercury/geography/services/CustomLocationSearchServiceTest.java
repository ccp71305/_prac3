package com.inttra.mercury.geography.services;

import com.codahale.metrics.MetricRegistry;
import com.inttra.mercury.geography.config.CustomLocationCacheConfig;
import com.inttra.mercury.geography.model.CustomLocation;
import com.inttra.mercury.geography.persistence.PartnerCustomLocationDao;
import com.inttra.mercury.geography.utility.CustomLocationDataCreator;
import io.dropwizard.core.setup.Environment;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static com.inttra.mercury.geography.utility.CustomLocationDataCreator.BOOKER_COMPANY;
import static com.inttra.mercury.geography.utility.CustomLocationDataCreator.CARRIER_AND_BOOKER_OWNED;
import static com.inttra.mercury.geography.utility.CustomLocationDataCreator.CARRIER_COMPANY;
import static com.inttra.mercury.geography.utility.CustomLocationDataCreator.INTTRA_OWNED;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class CustomLocationSearchServiceTest {
    private PartnerCustomLocationDao persistenceLayer;
    ServiceCache<PartnerCustomLocationCacheKey, List<CustomLocation>> pclCache;
    private PartnerCustomLocationCacheImpl cacheImpl;
    private CustomLocationSearchService service;
    private Environment environment;
    private CustomLocationCacheConfig config;
    private PartnerCustomLocationLoader loader;
    
    @Before
    public void setup(){
        persistenceLayer = mock(PartnerCustomLocationDao.class);
        environment = mock(Environment.class);
        when(environment.metrics()).thenReturn(Mockito.mock(MetricRegistry.class));
        config = mock(CustomLocationCacheConfig.class);
        loader = mock(PartnerCustomLocationLoader.class);
        pclCache = new LocalCacheModule(config, environment).provideCustomLocationCache(loader);
        cacheImpl = new PartnerCustomLocationCacheImpl(this.pclCache);
        service = new CustomLocationSearchService(cacheImpl,persistenceLayer);
    }
    
    @Test
    public void primeCache(){
        when(persistenceLayer.getDistinctCompanies())
            .thenReturn(Arrays.asList(CARRIER_COMPANY, BOOKER_COMPANY, INTTRA_OWNED));
    
        when(persistenceLayer.getAllCustomLocationsByInttraCompanyId(CARRIER_COMPANY))
            .thenReturn(CustomLocationDataCreator.getCustomLocations(CARRIER_COMPANY));
    
        when(persistenceLayer.getAllCustomLocationsByInttraCompanyId(BOOKER_COMPANY))
            .thenReturn(CustomLocationDataCreator.getCustomLocations(BOOKER_COMPANY));
    
        when(persistenceLayer.getAllCustomLocationsByInttraCompanyId(INTTRA_OWNED))
            .thenReturn(CustomLocationDataCreator.getCustomLocations(INTTRA_OWNED));
    
        PartnerCustomLocationCacheKey carrierKey = getPartnerCustomLocationCacheKey(CARRIER_COMPANY);
        PartnerCustomLocationCacheKey bookerKey = getPartnerCustomLocationCacheKey(BOOKER_COMPANY);
        PartnerCustomLocationCacheKey inttraKey = getPartnerCustomLocationCacheKey(INTTRA_OWNED);
    
        // cache is empty before priming cache
        assertThat(cacheImpl.cacheSize(carrierKey)).isEqualTo(0);
        assertThat(cacheImpl.cacheSize(bookerKey)).isEqualTo(0);
        assertThat(cacheImpl.cacheSize(inttraKey)).isEqualTo(0);
    
        // now prime the cache by calling the service
        service.primeCache();
    
        assertThat(cacheImpl.cacheSize(carrierKey)).isEqualTo(2);
        assertThat(cacheImpl.cacheSize(bookerKey)).isEqualTo(2);
        assertThat(cacheImpl.cacheSize(inttraKey)).isEqualTo(1);
    }
    
    @Test
    public void search_by_unloc_code_booker_only(){
        search_data_setup();
        String searchString = "BERLN";
        List<CustomLocation> searchResult = service.search(searchString, Collections.singletonList(BOOKER_COMPANY));
        assertThat(searchResult).isNotNull();
        assertThat(searchResult.size()).isEqualTo(1);
        assertThat(searchResult.get(0).getUnlocCode()).isEqualToIgnoringCase("BERLN");
        assertThat(searchResult.get(0).getStandardName()).isEqualToIgnoringCase("Berlin CL");
    }
    
    @Test
    public void search_by_country_name_booker_is_Inntra(){
        search_data_setup();
        String searchString = "USA";
        List<CustomLocation> searchResult = service.search(searchString,Collections.singletonList(INTTRA_OWNED));
        assertThat(searchResult).isNotNull();
        assertThat(searchResult.size()).isEqualTo(1);
        assertThat(searchResult.get(0).getUnlocCode()).isEqualToIgnoringCase("USNYC");
        assertThat(searchResult.get(0).getStandardName()).isEqualToIgnoringCase("New York CL");
    }
    
    @Test
    public void search_by_standard_name_carrier_and_booker(){
        search_data_setup();
        String searchString = "India Goa CL";
        List<CustomLocation> searchResult = service.search(searchString, Arrays.asList(CARRIER_COMPANY, BOOKER_COMPANY));
        assertThat(searchResult).isNotNull();
        assertThat(searchResult.size()).isEqualTo(1);
        assertThat(searchResult.get(0).getUnlocCode()).isEqualToIgnoringCase("INDG");
        assertThat(searchResult.get(0).getStandardName()).isEqualToIgnoringCase("India Goa CL");
    }
    
    private void search_data_setup(){
        // INNTRA OWNED companies always get returned. Test data setup returns 1 custom location
        when(loader.getCustomLocations(eq(INTTRA_OWNED)))
            .thenReturn(CustomLocationDataCreator.getOptionalWrappedCustomLocations(INTTRA_OWNED)); // 1000
        /**
         * returns
         * database.put(8, createCustomLocation(8, Integer.valueOf(1908),"USNYC", "USA", "New York CL", "NYC"));
         */
    
        // test data setup returns 2 custom locations for the booker owned company
        when(loader.getCustomLocations(eq(BOOKER_COMPANY)))
            .thenReturn(CustomLocationDataCreator.getOptionalWrappedCustomLocations(BOOKER_COMPANY)); // 804050
        /**
         * returns
         * database.put(9, createCustomLocation(9, Integer.valueOf(1909), "ZAFSH", "SA", "Foreshore CL", "Foreshore"));
         * database.put(10,createCustomLocation(10, Integer.valueOf(1910), "BERLN", "GERMANY", "Berlin CL", "Brandenburg"));
         */
    
        // test data setup returns 2 custom locations for the carrier owned company
        when(loader.getCustomLocations(eq(CARRIER_COMPANY)))
            .thenReturn(CustomLocationDataCreator.getOptionalWrappedCustomLocations(CARRIER_COMPANY)); //802030
        /**
         * returns
         * database.put(1, createCustomLocation(1, Integer.valueOf(1901),"INDG", "INDIA", "India Goa CL", "Goa"));
         * database.put(10,createCustomLocation(10, Integer.valueOf(1910), "BERLN", "GERMANY", "Berlin CL", "Brandenburg")
         */
    
        // test data setup returns 4 custom locations for carrier and booker owned company.
        when(loader.getCustomLocations(eq(CARRIER_AND_BOOKER_OWNED)))
            .thenReturn(CustomLocationDataCreator.getOptionalWrappedCustomLocations(CARRIER_AND_BOOKER_OWNED)); // 802030_804050
    
        /**
         * returns
         * database.put(9, createCustomLocation(9, Integer.valueOf(1909), "ZAFSH", "SA", "Foreshore CL", "Foreshore"));
         * database.put(10,createCustomLocation(10, Integer.valueOf(1910), "BERLN", "GERMANY", "Berlin CL", "Brandenburg"));
         * database.put(1, createCustomLocation(1, Integer.valueOf(1901),"INDG", "INDIA", "India Goa CL", "Goa"));
         * database.put(10,createCustomLocation(10, Integer.valueOf(1910), "BERLN", "GERMANY", "Berlin CL", "Brandenburg")
         */
    }
    
    private PartnerCustomLocationCacheKey getPartnerCustomLocationCacheKey(String companyId){
        return PartnerCustomLocationCacheKey.builder()
            .companyKey(companyId)
            .build();
    }
}
