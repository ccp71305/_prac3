package com.inttra.mercury.geography.resources;

import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.base.GuiceDatabaseRule;
import com.inttra.mercury.base.IntegrationTest;
import com.inttra.mercury.db.migration.ServiceName;
import com.inttra.mercury.geography.model.CustomLocation;
import com.inttra.mercury.geography.model.GeographyIdentifier;
import com.inttra.mercury.geography.model.Location;
import com.inttra.mercury.geography.model.LocationFunction;
import com.inttra.mercury.geography.model.LocationIdentifierType;
import com.inttra.mercury.geography.persistence.CustomLocationDao;
import com.inttra.mercury.geography.persistence.LocationDao;
import com.inttra.mercury.geography.persistence.mapper.aurora.CustomLocationMapper;
import com.inttra.mercury.geography.persistence.mapper.aurora.LocationMapper;
import com.inttra.mercury.geography.services.CustomLocationService;
import com.inttra.mercury.model.Aka;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Test;
import org.junit.experimental.categories.Category;

import javax.ws.rs.core.SecurityContext;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.HashSet;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Matchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Test Class for Location Resource
 * Created by rnd001 on 2/23/2017.
 */
@Category(IntegrationTest.class)
public class CustomLocationResourceTest {

    @ClassRule
    public static GuiceDatabaseRule databaseRule = new GuiceDatabaseRule(
            Collections.singleton(CustomLocationMapper.class),
            Collections.emptyList(),
            ServiceName.GEOGRAPHY
    );
    protected static CustomLocationDao mockCustomLocationDao;
    protected static SecurityContext securityContext;
    private static CustomLocationResource instance;
    private static CustomLocation expectedCustomLocationResult = null;
    private static List<CustomLocation> expectedCustomLocationResultList = null;

    @BeforeClass
    public static void before() throws IOException {

        CustomLocationService customLocationService = new CustomLocationService(mockCustomLocationDao);
        instance = new CustomLocationResource(customLocationService);
        securityContext = mock(SecurityContext.class);
        when(securityContext.getUserPrincipal()).thenReturn(User.builder().userId(123).companyId(1000).companyName("Inttra")
                .firstName("Test").surName("User")
                .entitlements(new HashSet<>(Arrays.asList("ContainerAllocationManagement", "Network", "Booking")))
                .roles(new HashSet<>(Arrays.asList("NETWORK_ADMIN")))
                .build());

        mockCustomLocationDao = mock(CustomLocationDao.class);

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
        when(mockCustomLocationDao.getCustomLocationById(any())).thenReturn(expectedCustomLocationResult);
        CustomLocation location = instance.addCustomLocation(securityContext, expectedCustomLocationResult);
        assertEquals(location.getStandardName(), "Elizabeth Port");

    }

    @Test
    public void updateCustomLocation() {

        when(mockCustomLocationDao.updateCustomLocation((any()))).thenReturn(1);
        when(mockCustomLocationDao.getCustomLocationById(any())).thenReturn(expectedCustomLocationResult);
        CustomLocation location = instance.updateCustomLocation(securityContext, expectedCustomLocationResult, 1);
        assertEquals(location.getStandardName(), "Elizabeth Port");

    }

    @Test
    public void deleteCustomLocation() {

        when(mockCustomLocationDao.deleteCustomLocation(1, securityContext.getUserPrincipal().getName())).thenReturn(1);
        instance.deleteCustomLocation(securityContext, 1);

    }

    @Test
    public void getCustomLocation() {
        when(mockCustomLocationDao.selectCustomLocation(any())).thenReturn(expectedCustomLocationResult);
        CustomLocation location = instance.getCustomLocation("ZAZBK");
        assertEquals(location.getStandardName(), "Elizabeth Port");
    }

    @Test
    public void getAllCustomLocations() {
        when(mockCustomLocationDao.selectAllCustomLocations()).thenReturn(expectedCustomLocationResultList);
        List<CustomLocation> locations = instance.getAllCustomLocations();
        assertEquals(locations.get(0).getStandardName(), "Elizabeth Port");
    }
}