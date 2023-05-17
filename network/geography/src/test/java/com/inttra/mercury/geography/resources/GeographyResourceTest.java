package com.inttra.mercury.geography.resources;

import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.geography.model.CustomLocation;
import com.inttra.mercury.geography.model.Geography;
import com.inttra.mercury.geography.persistence.GeographyDao;
import com.inttra.mercury.geography.persistence.PartnerCustomLocationDao;
import com.inttra.mercury.geography.services.CustomLocationSearchService;
import com.inttra.mercury.geography.services.GeographySearchService;
import com.inttra.mercury.geography.services.PartnerCustomLocationCacheImpl;
import com.inttra.mercury.geography.utility.CustomLocationDataCreator;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

import javax.ws.rs.BadRequestException;
import javax.ws.rs.core.SecurityContext;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class GeographyResourceTest {
    public GeographyDao persistenceLayer = mock(GeographyDao.class);
    private GeographySearchService geographySearchService;
    private CustomLocationSearchService customLocationSearchService;
    private GeographyResource instance;
    private PartnerCustomLocationCacheImpl cache;
    private PartnerCustomLocationDao dao;
    private SecurityContext context;
    private List<CustomLocation> customLocations;
    private static String CARRIED_ID = "802030";
    private static String BOOKER_ID = "802031";
    private static String SEARCH_BY = "";
    private static final String INTTRA_COMPANY_ID = "1000";
    private SecurityContext securityContext;
    
    @Before
    public void before(){

        securityContext = mock(SecurityContext.class);
        when(securityContext.getUserPrincipal()).thenReturn(User.builder().userId(123).companyId(1000).companyName("Inttra")
                .firstName("Test").surName("User")
                .entitlements(new HashSet<>(Arrays.asList("ContainerAllocationManagement", "Network", "Booking")))
                .roles(new HashSet<>(Arrays.asList("NETWORK_ADMIN")))
                .build());

        geographySearchService = mock(GeographySearchService.class);
        cache = mock(PartnerCustomLocationCacheImpl.class);
        dao = mock(PartnerCustomLocationDao.class);
        customLocationSearchService = new CustomLocationSearchService(cache,dao);
        instance = new GeographyResource(persistenceLayer, geographySearchService, customLocationSearchService, null);
        context = mock(SecurityContext.class);

        // stubbing
        when(context.getUserPrincipal()).thenReturn(User.builder().userId(123).companyId(1000).companyName("Inttra")
            .firstName("Test").surName("User")
            .entitlements(new HashSet<>(Arrays.asList("ContainerAllocationManagement", "Network", "Booking")))
            .roles(new HashSet<>(Arrays.asList("NETWORK_ADMIN")))
            .build());
        
        customLocations = CustomLocationDataCreator.getCustomLocations();
    
        when(geographySearchService.search(SEARCH_BY, false, null)).thenReturn(Collections.emptyList());
        when(cache.getCustomLocations(eq(Arrays.asList(INTTRA_COMPANY_ID, CARRIED_ID, BOOKER_ID))))
                .thenReturn(customLocations);
    }
    
    @Test
    public void searchCustomLocations_by_custom_location_name(){

        // test with Custom location name
        SEARCH_BY = "Spain CL";
        List<Geography> searchResult = instance.search(securityContext, SEARCH_BY, false, null, CARRIED_ID, BOOKER_ID);
        
        assertThat(searchResult).isNotNull();
        assertThat(searchResult.size()).isEqualTo(2);
        assertThat(searchResult.get(0).getCountryName()).isEqualToIgnoringCase("SPAIN");
        verify(cache, times(1)).getCustomLocations(Arrays.asList(INTTRA_COMPANY_ID, CARRIED_ID, BOOKER_ID));
    }
    
    @Test
    public void searchCustomLocations_by_country_name(){
        // test with country name
        SEARCH_BY = "INDIA";
        List<Geography> searchResult = instance.search(securityContext, SEARCH_BY, false, null, CARRIED_ID, BOOKER_ID);
        
        assertThat(searchResult).isNotNull();
        assertThat(searchResult.size()).isEqualTo(3);
        assertThat(searchResult.get(0).getCountryName()).isEqualToIgnoringCase("INDIA");
        verify(cache, times(1)).getCustomLocations(Arrays.asList(INTTRA_COMPANY_ID, CARRIED_ID, BOOKER_ID));
    }
    
    @Test
    public void searchCustomLocations_by_unloc_code() {
        // test with UNLOC code
        SEARCH_BY = "INDBL";
        List<Geography> searchResult = instance.search(securityContext, SEARCH_BY, false, null, CARRIED_ID, BOOKER_ID);
        
        assertThat(searchResult).isNotNull();
        assertThat(searchResult.size()).isEqualTo(1);
        assertThat(searchResult.get(0).getCountryName()).isEqualToIgnoringCase("INDONESIA");
        assertThat(searchResult.get(0).getUnLocode()).isEqualToIgnoringCase("INDBL");
        verify(cache, times(1)).getCustomLocations(Arrays.asList(INTTRA_COMPANY_ID, CARRIED_ID, BOOKER_ID));
    }
    
    @Test
    public void searchCustomLocations_by_subsdivision_name(){
        // test with SubDivision Name
        SEARCH_BY = "Bali";
        List<Geography>searchResult = instance.search(securityContext, SEARCH_BY, false, null, CARRIED_ID, BOOKER_ID);
        assertThat(searchResult).isNotNull();
        assertThat(searchResult.size()).isEqualTo(1);
        assertThat(searchResult.get(0).getCountryName()).isEqualToIgnoringCase("INDONESIA");
        assertThat(searchResult.get(0).getSubdivisionName()).isEqualToIgnoringCase("Bali");
        verify(cache, times(1)).getCustomLocations(Arrays.asList(INTTRA_COMPANY_ID, CARRIED_ID, BOOKER_ID));
    }

   @Test
   public void getByCountryAndSubdivision() {
        when(persistenceLayer.getByCountryAndSubdivision(2075, null))
                .thenReturn(Collections.singletonList(Geography.builder().locationId(1000).build()));
        when(persistenceLayer.getByCountryAndSubdivision(2075, 1000))
                .thenReturn(Collections.singletonList(Geography.builder().locationId(2000).build()));

        List<Geography> result = instance.getByCountryAndSubdivision(2075, null);
        Assert.assertNotNull(result);
        Assert.assertEquals(1, result.size());
        Assert.assertEquals(1000, result.get(0).getLocationId());

       result = instance.getByCountryAndSubdivision(2075, 1000);
       Assert.assertNotNull(result);
       Assert.assertEquals(1, result.size());
       Assert.assertEquals(2000, result.get(0).getLocationId());
   }

   @Test
   public void getByCountryAndSubdivision_Ex() {
        handle_GetByCountryAndSubdivisionException(null, null);
        handle_GetByCountryAndSubdivisionException(0, null);
        handle_GetByCountryAndSubdivisionException(-1, null);
        handle_GetByCountryAndSubdivisionException(2075, 0);
        handle_GetByCountryAndSubdivisionException(2075, -1);
   }


   private void handle_GetByCountryAndSubdivisionException(Integer countryReferencId, Integer subdivisionReferenceId) {
        try {
            instance.getByCountryAndSubdivision(countryReferencId, subdivisionReferenceId);
            Assert.fail();
        }
        catch (BadRequestException bre) {

        }
   }
}
