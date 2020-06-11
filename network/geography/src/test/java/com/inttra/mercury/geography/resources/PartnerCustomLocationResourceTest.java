package com.inttra.mercury.geography.resources;

import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.base.IntegrationTest;
import com.inttra.mercury.geography.model.CustomLocation;
import com.inttra.mercury.geography.model.PartnerCustomLocation;
import com.inttra.mercury.geography.persistence.PartnerCustomLocationDao;
import com.inttra.mercury.geography.services.PartnerCustomLocationService;
import org.junit.Before;
import org.junit.Test;
import org.junit.experimental.categories.Category;

import javax.ws.rs.core.SecurityContext;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashSet;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Test Class for PartnerCustomLocationResource Resource
 */
@Category(IntegrationTest.class)
public class PartnerCustomLocationResourceTest {

    private PartnerCustomLocationDao mockPartnerCustomLocationDao;
    private SecurityContext securityContext;
    private PartnerCustomLocationResource instance;
    private CustomLocation expectedCustomLocationResult = null;
    private List<CustomLocation> expectedCustomLocationResultList = null;
    private PartnerCustomLocation expectedPartnerCustomLocationResult = null;
    private List<PartnerCustomLocation> expectedPartnerCustomLocationResultList = new ArrayList<>();

    @Before
    public void before() throws IOException {

        mockPartnerCustomLocationDao = mock(PartnerCustomLocationDao.class);
        PartnerCustomLocationService partnerCustomLocationService = new PartnerCustomLocationService(mockPartnerCustomLocationDao);
        instance = new PartnerCustomLocationResource(partnerCustomLocationService);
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
        expectedCustomLocationResultList = Arrays.asList(expectedCustomLocationResult);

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
    public void getAllCustomLocationsByInttraCompanyId() {
        when(mockPartnerCustomLocationDao.getAllCustomLocationsByInttraCompanyId("1000")).thenReturn(expectedCustomLocationResultList);
        List<CustomLocation> locationList = instance.getAllCustomLocationsByInttraCompanyId("1000");
        assertEquals(locationList.get(0).getStandardName(), "East End");
    }

    @Test
    public void getCustomLocation() {
        when(mockPartnerCustomLocationDao.getCustomLocations(any(), any())).thenReturn(expectedCustomLocationResult);
        CustomLocation location = instance.getCustomLocation("1000", "ZAZBK");
        assertEquals(location.getStandardName(), "East End");
    }
}
