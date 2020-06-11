package com.inttra.mercury.geography.resources;

import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.base.GuiceDatabaseRule;
import com.inttra.mercury.base.IntegrationTest;
import com.inttra.mercury.db.migration.ServiceName;
import com.inttra.mercury.geography.model.CustomLocation;
import com.inttra.mercury.geography.model.PartnerCustomLocation;
import com.inttra.mercury.geography.model.PartnerCustomLocationRequest;
import com.inttra.mercury.geography.persistence.CustomLocationDao;
import com.inttra.mercury.geography.persistence.PartnerCustomLocationDao;
import com.inttra.mercury.geography.persistence.mapper.aurora.CustomLocationMapper;
import com.inttra.mercury.geography.services.CustomLocationService;
import com.inttra.mercury.geography.services.PartnerCustomLocationService;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Test;
import org.junit.experimental.categories.Category;

import javax.ws.rs.core.SecurityContext;
import java.io.IOException;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.HashSet;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Test Class for Location Resource
 * Created by rnd001 on 2/23/2017.
 */
@Category(IntegrationTest.class)
public class PartnerCustomLocationResourceTest {

    @ClassRule
    public static GuiceDatabaseRule databaseRule = new GuiceDatabaseRule(
            Collections.singleton(CustomLocationMapper.class),
            Collections.emptyList(),
            ServiceName.GEOGRAPHY
    );
    protected static PartnerCustomLocationDao mockPartnerCustomLocationDao;
    protected static SecurityContext securityContext;
    private static PartnerCustomLocationResource instance;
    private static CustomLocation expectedCustomLocationResult = null;
    private static List<CustomLocation> expectedCustomLocationResultList = null;
    private static PartnerCustomLocation expectedPartnerCustomLocationResult = null;
    private static List<PartnerCustomLocation> expectedPartnerCustomLocationResultList = null;

    @BeforeClass
    public static void before() throws IOException {

        PartnerCustomLocationService partnerCustomLocationService = new PartnerCustomLocationService(mockPartnerCustomLocationDao);
        instance = new PartnerCustomLocationResource(partnerCustomLocationService);
        securityContext = mock(SecurityContext.class);
        when(securityContext.getUserPrincipal()).thenReturn(User.builder().userId(123).companyId(1000).companyName("Inttra")
                .firstName("Test").surName("User")
                .entitlements(new HashSet<>(Arrays.asList("ContainerAllocationManagement", "Network", "Booking")))
                .roles(new HashSet<>(Arrays.asList("NETWORK_ADMIN")))
                .build());

        mockPartnerCustomLocationDao = mock(PartnerCustomLocationDao.class);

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

        expectedPartnerCustomLocationResult = PartnerCustomLocation.builder().id(1)
                .inttraCompanyId("1000")
                .customLocations(expectedCustomLocationResultList)
                .createdBy("admin")
                .lastModifiedBy("admin")
                .createdDateUtc(new Date())
                .lastModifiedDateUtc(new Date())
                .build();


    }

    @Test
    public void addPartnerCustomLocation() throws Exception {

        when(mockPartnerCustomLocationDao.addPartnerCustomLocation(any(), securityContext.getUserPrincipal().getName())).thenReturn(1);
        when(mockPartnerCustomLocationDao.getPartnerCustomLocationById(any())).thenReturn(expectedPartnerCustomLocationResult);

        PartnerCustomLocation partnerLocation = instance.addPartnerCustomLocation(securityContext, PartnerCustomLocationRequest.builder().customLocationId(1).inttraCompanyId("1000").build());
        assertEquals(partnerLocation.getInttraCompanyId(), "1000");

    }

    @Test
    public void updateCustomLocation() {

        when(mockPartnerCustomLocationDao.updatePartnerCustomLocation(any(), securityContext.getUserPrincipal().getName())).thenReturn(1);
        when(mockPartnerCustomLocationDao.getPartnerCustomLocationById(any())).thenReturn(expectedPartnerCustomLocationResult);

        PartnerCustomLocation partnerLocation = instance.updatePartnerCustomLocation(securityContext, PartnerCustomLocationRequest.builder().customLocationId(1).inttraCompanyId("1000").build(), 1);
        assertEquals(partnerLocation.getInttraCompanyId(), "1000");

    }

    @Test
    public void deletePartnerCustomLocation() {

        when(mockPartnerCustomLocationDao.deletePartnerCustomLocation(1, securityContext.getUserPrincipal().getName())).thenReturn(1);
        instance.deletePartnerCustomLocation(securityContext, 1);

    }

    @Test
    public void getAllCustomLocationsByInttraCompanyId() {
        when(mockPartnerCustomLocationDao.getAllCustomLocationsByInttraCompanyId("1000")).thenReturn(expectedCustomLocationResultList);
        List<CustomLocation> locationList = instance.getAllCustomLocationsByInttraCompanyId("1000");
        assertEquals(locationList.get(0).getStandardName(), "Elizabeth Port");
    }

    @Test
    public void getCustomLocation() {
        when(mockPartnerCustomLocationDao.getCustomLocations(any(), any())).thenReturn(expectedCustomLocationResult);
        CustomLocation location = instance.getCustomLocation("1000", "ZAZBK");
        assertEquals(location.getStandardName(), "Elizabeth Port");
    }
}