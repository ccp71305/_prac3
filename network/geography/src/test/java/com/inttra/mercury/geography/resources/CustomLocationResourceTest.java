package com.inttra.mercury.geography.resources;

import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.base.IntegrationTest;
import com.inttra.mercury.geography.model.CustomLocation;
import com.inttra.mercury.geography.persistence.CustomLocationDao;
import com.inttra.mercury.geography.services.CustomLocationService;
import org.junit.Before;
import org.junit.Test;
import org.junit.experimental.categories.Category;

import jakarta.ws.rs.core.SecurityContext;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Test Class for Customlocation Resource
 */
@Category(IntegrationTest.class)
public class CustomLocationResourceTest {

    private CustomLocationDao mockCustomLocationDao;
    private SecurityContext securityContext;
    private CustomLocationResource instance;
    private CustomLocation expectedCustomLocationResult = null;
    private List<CustomLocation> expectedCustomLocationResultList = new ArrayList<>();

    @Before
    public void before() throws IOException {

        mockCustomLocationDao = mock(CustomLocationDao.class);
        CustomLocationService customLocationService = new CustomLocationService(mockCustomLocationDao);
        instance = new CustomLocationResource(customLocationService);
        securityContext = mock(SecurityContext.class);
        when(securityContext.getUserPrincipal()).thenReturn(User.builder().userId(123).companyId(1000).companyName("Inttra")
                .firstName("Test").surName("User")
                .entitlements(new HashSet<>(Arrays.asList("ContainerAllocationManagement", "Network", "Booking")))
                .roles(new HashSet<>(Arrays.asList("NETWORK_ADMIN")))
                .build());


        expectedCustomLocationResult = CustomLocation.builder().id(1)
                .standardName("East End")
                .unlocCode("ZAZBK")
                .countryReference(123)
                .subdivisionReference(456)
                .status("active")
                .createdBy("admin")
                .lastModifiedBy("admin")
                .createdDateUtc(new Date())
                .lastModifiedDateUtc(new Date())
                .build();
        expectedCustomLocationResultList.add(expectedCustomLocationResult);
        expectedCustomLocationResultList.add(expectedCustomLocationResult);


        when(mockCustomLocationDao.getLocIdentifierCount(any())).thenReturn(0);
        when(mockCustomLocationDao.getCustomLocationCount(any())).thenReturn(0);


    }

    @Test
    public void addCustomLocation() throws Exception {

        when(mockCustomLocationDao.addCustomLocation((any()))).thenReturn(1);
        when(mockCustomLocationDao.getCustomLocationById(eq(1))).thenReturn(expectedCustomLocationResult);
        CustomLocation location = instance.addCustomLocation(securityContext, expectedCustomLocationResult);
        assertNotNull(location);
        assertEquals(location.getStandardName(), "East End");

    }

    @Test
    public void updateCustomLocation() {

        when(mockCustomLocationDao.updateCustomLocation((any()))).thenReturn(1);
        when(mockCustomLocationDao.getCustomLocationById(eq(1))).thenReturn(expectedCustomLocationResult);
        CustomLocation location = instance.updateCustomLocation(securityContext, expectedCustomLocationResult, 1);
        assertNotNull(location);
        assertEquals(location.getStandardName(), "East End");

    }

    @Test
    public void deleteCustomLocation() {

        when(mockCustomLocationDao.deleteCustomLocation(1, securityContext.getUserPrincipal().getName())).thenReturn(1);
        instance.deleteCustomLocation(securityContext, 1);

    }

    @Test
    public void getCustomLocation() {
        when(mockCustomLocationDao.selectCustomLocation(eq("ZAZBK"))).thenReturn(expectedCustomLocationResult);
        Optional<CustomLocation> location = instance.getCustomLocation("ZAZBK");
        assertTrue(location.isPresent());
        assertEquals(location.get().getStandardName(), "East End");
    }

    @Test
    public void getAllCustomLocations() {
        when(mockCustomLocationDao.selectAllCustomLocations()).thenReturn(expectedCustomLocationResultList);
        List<CustomLocation> locations = instance.getAllCustomLocations();
        assertNotNull(locations);
        assertEquals(2, locations.size());
        assertEquals(locations.get(0).getStandardName(), "East End");
    }
}
