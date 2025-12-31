package com.inttra.mercury.networkparticipant.resources;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.base.IntegrationTest;
import com.inttra.mercury.compliance.model.Request.NPComplianceRequest;
import com.inttra.mercury.compliance.model.Response.NPComplianceResponse;
import com.inttra.mercury.compliance.services.ComplianceScreeningService;
import com.inttra.mercury.audittrail.service.AuditTrailService;
import com.inttra.mercury.geography.model.Country;
import com.inttra.mercury.geography.services.GeographyService;
import com.inttra.mercury.networkparticipant.model.Address;
import com.inttra.mercury.networkparticipant.model.InttraAddress;
import com.inttra.mercury.networkparticipant.model.NetworkFunction;
import com.inttra.mercury.networkparticipant.model.NetworkFunctionCodeType;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.model.company.CompanyCreationConfig;
import com.inttra.mercury.networkparticipant.persistence.EntitlementsDao;
import com.inttra.mercury.networkparticipant.persistence.NetworkParticipantDao;
import com.inttra.mercury.networkparticipant.persistence.inttra.InttraCompanyDao;
import com.inttra.mercury.networkparticipant.service.CompanyService;
import com.inttra.mercury.networkparticipant.service.NetworkParticipantNotificationService;
import com.inttra.mercury.networkparticipant.service.provider.inttra.InttraCompanyService;
import com.inttra.mercury.networkparticipant.service.provider.mercury.MercuryCompanyService;
import com.inttra.mercury.rps.model.RpsStatus;
import com.inttra.mercury.user.service.UserService;
import com.inttra.mercury.util.JsonSupport;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.SecurityContext;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.experimental.categories.Category;
import org.mockito.Mock;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import static org.mockito.Mockito.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Test for Company Resource
 */
@Category(IntegrationTest.class)
public class CompanyResourceTest {

    private static CompanyResource instance;

    @Mock
    private static NetworkParticipantDao networkParticipantDao;

    private static List<Integer> npIds = null;

    private static SecurityContext securityContext = null;

    private static CompanyService companyService;

    private static MercuryCompanyService mercuryCompanyService;

    private static InttraCompanyService inttraCompanyService;

    private static ComplianceScreeningService complianceScreeningService;

    @Mock
    private static EntitlementsDao entitlementsDao;

    @Mock
    private static CompanyCreationConfig companyCreationConfig;

    private static InttraCompanyDao inttraCompanyDao;

    private static GeographyService geographyService;

    private static UserService userService;

    private static AuditTrailService auditTrailService;

    private static NetworkParticipantNotificationService notificationService;

    @BeforeClass
    public static void before() {
        networkParticipantDao = mock(NetworkParticipantDao.class);
        inttraCompanyDao = mock(InttraCompanyDao.class);
        geographyService = mock(GeographyService.class);
        userService = mock(UserService.class);
        mercuryCompanyService = new MercuryCompanyService(networkParticipantDao,entitlementsDao, geographyService);
        inttraCompanyService = new InttraCompanyService(companyCreationConfig,inttraCompanyDao);
        complianceScreeningService = mock(ComplianceScreeningService.class);
        auditTrailService = mock(AuditTrailService.class);
        notificationService = mock(NetworkParticipantNotificationService.class);

        companyService = new CompanyService(inttraCompanyService,mercuryCompanyService,complianceScreeningService,geographyService,userService,
                networkParticipantDao,auditTrailService, notificationService);
        instance = new CompanyResource(companyService);
        securityContext = mock(SecurityContext.class);
        when(securityContext.getUserPrincipal()).thenReturn(User.builder().userId(123098).networkParticipantId(119).companyId(1000)
                .roles(Arrays.asList("NETWORK_ADMIN").stream().collect(Collectors.toSet())).legacyUserId(123455).build());
        when(networkParticipantDao.getNetworkParticipantById(119)).thenReturn(NetworkParticipant.builder().id(119).inttraCompanyId(1000).build());

    }



    @Test
    public void companyStatusUpdate() {
        NetworkParticipant networkParticipant = NetworkParticipant.builder().id(1001).inttraCompanyId(12345).build();
        when(networkParticipantDao.getNetworkParticipantById(1001)).thenReturn(networkParticipant);
        when(networkParticipantDao.upsertNetworkParticipant(networkParticipant)).thenReturn(networkParticipant);
        instance.updateCompanyStatus(securityContext,1001,"Active");
    }

    @Test(expected = WebApplicationException.class)
    public void companyStatusUpdateWithException() {
        NetworkParticipant networkParticipant = NetworkParticipant.builder().id(1001).inttraCompanyId(12345).build();
        when(networkParticipantDao.getNetworkParticipantById(1001)).thenReturn(networkParticipant);
        instance.updateCompanyStatus(securityContext,007,"Active");
    }

    @Test
    public void updateCompanyName() {
        Address address = Address.builder()
                .id(8200)
                .type(Address.AddressType.Primary)
                .street1("1 Upper Pond Rd")
                .city("Parsippany")
                .subdivision("New Jersey")
                .country("USA")
                .postalCode("NJ 070543")
                .geoLocationId("100")
                .build();
        List<Address> addressList = new ArrayList<>();
        addressList.add(address);
        Country country = new Country();
        Country country2 = Country.builder().standardName("India").latitude("20.5937").longitude("78.9629").status("ACTIVE").build();

        NetworkParticipant networkParticipant = NetworkParticipant.builder().id(1001).inttraCompanyId(12345).name("Sample New").address(addressList).build();
        NetworkParticipant oldNetworkParticipant = NetworkParticipant.builder().id(1001).inttraCompanyId(12345).name("Sample").address(addressList).build();
        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
        when(networkParticipantDao.updateNetworkParticipantCompanyName(networkParticipant)).thenReturn(networkParticipant);
        when(networkParticipantDao.getNetworkParticipantById(1001)).thenReturn(oldNetworkParticipant);
        when(geographyService.getCountry(any(Country.class))).thenReturn(country2);
        when(complianceScreeningService.doCompliance(any(NPComplianceRequest.class))).thenReturn(NPComplianceResponse.builder().rpsStatus(RpsStatus.PASS).build());
        instance.updateCompanyName(securityContext, networkParticipant,false);

        verify(networkParticipantDao, times(1)).updateNetworkParticipantCompanyName(networkParticipant);
        verify(networkParticipantDao, times(1)).getNetworkParticipantById(networkParticipant.getId());
        verify(inttraCompanyDao, times(1)).updateCompanyName(networkParticipant.getInttraCompanyId(),
                                                             inttraPrincipal.getLegacyId(), networkParticipant.getName());
        // verifyNoMoreInteractions(networkParticipantDao, inttraCompanyDao);
    }

    @Test(expected = WebApplicationException.class)
    public void updateCompanyNameNotFound() {
        NetworkParticipant networkParticipant = NetworkParticipant.builder().id(1001).inttraCompanyId(12345).name("Sample New").build();
        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
        when(networkParticipantDao.updateNetworkParticipantCompanyName(networkParticipant)).thenReturn(networkParticipant);
        when(networkParticipantDao.getNetworkParticipantById(1001)).thenReturn(null);
        when(complianceScreeningService.doCompliance(any(NPComplianceRequest.class))).thenReturn(NPComplianceResponse.builder().rpsStatus(RpsStatus.PASS).build());
        instance.updateCompanyName(securityContext, networkParticipant,false);
    }

    @Test()
    public void companyNameIsDuplicate() {
        Address address = Address.builder()
                .id(8200)
                .type(Address.AddressType.Primary)
                .street1("1 Upper Pond Rd")
                .city("Parsippany")
                .subdivision("New Jersey")
                .country("USA")
                .postalCode("NJ 070543")
                .geoLocationId("100")
                .build();
        List<Address> addressList = new ArrayList<>();
        addressList.add(address);
        Country country = new Country();
        Country country2 = Country.builder().standardName("India").latitude("20.5937").longitude("78.9629").status("ACTIVE").build();
        NetworkFunction networkFunction = NetworkFunction.builder().functionCode(NetworkFunctionCodeType.Carrier_VO).build();
        NetworkFunction networkFunction1 = NetworkFunction.builder().functionCode(NetworkFunctionCodeType.Carrier_NVO).build();
        List<NetworkFunction> networkFunctionList = new ArrayList<>();
        networkFunctionList.add(networkFunction);
        networkFunctionList.add(networkFunction1);

        NetworkParticipant networkParticipant = NetworkParticipant.builder().id(1001).inttraCompanyId(12345).name("Sample New").address(addressList).networkFunction(networkFunctionList).build();
        NetworkParticipant testCompanyUpdated = JsonSupport.deepCopy(networkParticipant);
        testCompanyUpdated.setName("Test CompanyName Updated");
        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
        when(networkParticipantDao.updateNetworkParticipantCompanyName(networkParticipant)).thenReturn(networkParticipant);
        when(networkParticipantDao.getNetworkParticipantById(1001)).thenReturn(networkParticipant);
        when(geographyService.getCountry(any(Country.class))).thenReturn(country2);
        when(complianceScreeningService.doCompliance(any(NPComplianceRequest.class))).thenReturn(NPComplianceResponse.builder().rpsStatus(RpsStatus.PASS).build());
        instance.updateCompanyName(securityContext, testCompanyUpdated,false);
    }

    @Test(expected = WebApplicationException.class)
    public void companyNameIsVeryLong() {
        NetworkParticipant networkParticipant = NetworkParticipant.builder().id(1001).inttraCompanyId(12345)
                .name("Sample New01234567890123456789012345678901234567890123456789012345678901234567890123456789").build();
        NetworkParticipant oldNetworkParticipant = NetworkParticipant.builder().id(1001).inttraCompanyId(12345).name("Sample").build();
        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
        when(networkParticipantDao.updateNetworkParticipantCompanyName(networkParticipant)).thenReturn(networkParticipant);
        when(networkParticipantDao.getNetworkParticipantById(1001)).thenReturn(oldNetworkParticipant);
        when(complianceScreeningService.doCompliance(any(NPComplianceRequest.class))).thenReturn(NPComplianceResponse.builder().rpsStatus(RpsStatus.PASS).build());
        instance.updateCompanyName(securityContext, networkParticipant,false);
    }

    @Test()
    public void companyNameIsAlreadyExist() {
        Address address = Address.builder()
                .id(8200)
                .type(Address.AddressType.Primary)
                .street1("1 Upper Pond Rd")
                .city("Parsippany")
                .subdivision("New Jersey")
                .country("USA")
                .postalCode("NJ 070543")
                .geoLocationId("100")
                .build();
        List<Address> addressList = new ArrayList<>();
        addressList.add(address);
        Country country = new Country();
        Country country2 = Country.builder().standardName("India").latitude("20.5937").longitude("78.9629").status("ACTIVE").build();
        NetworkParticipant networkParticipant = NetworkParticipant.builder().id(1001).inttraCompanyId(12345).name("MSC").address(addressList)
                .build();
        NetworkParticipant oldNetworkParticipant = NetworkParticipant.builder().id(1001).inttraCompanyId(12345)
                .name("MSC").address(addressList).build();
        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
        when(networkParticipantDao.updateNetworkParticipantCompanyName(networkParticipant)).thenReturn(
                networkParticipant);
        when(networkParticipantDao.getNetworkParticipantById(1001)).thenReturn(oldNetworkParticipant);
        when(geographyService.getCountry(any(Country.class))).thenReturn(country2);
        when(complianceScreeningService.doCompliance(any(NPComplianceRequest.class))).thenReturn(NPComplianceResponse.builder().rpsStatus(RpsStatus.PASS).build());
        instance.updateCompanyName(securityContext, networkParticipant,false);
    }

    @Test
    public void updateCompanyAddress() {
        Address address = Address.builder()
                .id(8200)
                .type(Address.AddressType.Primary)
                .street1("1 Upper Pond Rd")
                .city("Parsippany")
                .subdivision("New Jersey")
                .country("USA")
                .postalCode("NJ 070543")
                .geoLocationId("100")
                .build();
        List<Address> addressList = new ArrayList<>();
        addressList.add(address);
        NetworkParticipant networkParticipant = NetworkParticipant.builder().id(119).inttraCompanyId(1000)
                .address(addressList).build();
        InttraAddress inttraAddress = inttraCompanyService.convertMercuryAddressToInttraAddress(address, networkParticipant.getInttraCompanyId());
        inttraAddress.setGeoArea(12345999);
        when(geographyService.isValidGeolocationId("100")).thenReturn(Boolean.TRUE);
        when(networkParticipantDao.updateCompanyAddress(address, networkParticipant.getId())).thenReturn(address);
        when(networkParticipantDao.getNetworkParticipantById(119)).thenReturn(networkParticipant);
        when(inttraCompanyDao.getNextSequenceNumberForGeographyArea()).thenReturn(Long.valueOf(12345999));
        when(complianceScreeningService.doCompliance(any(NPComplianceRequest.class))).thenReturn(NPComplianceResponse.builder().build().builder().rpsStatus(RpsStatus.PASS).build());
        Country country = mock(Country.class);
        when(geographyService.getCountry(any(Country.class))).thenReturn(country);
        when(country.getISOAlpha2Code()).thenReturn("US");
        instance.updateCompanyAddress(securityContext, address, 119,false);

        verify(networkParticipantDao, times(1)).updateCompanyAddress(address, networkParticipant.getId());
        verify(networkParticipantDao, times(5)).getNetworkParticipantById(networkParticipant.getId());
        verify(inttraCompanyDao, times(2)).getInttraAddressId(networkParticipant.getInttraCompanyId());
        verify(inttraCompanyDao, times(1)).getExistingGeoArea(inttraAddress);
        verify(inttraCompanyDao, times(1)).getNextSequenceNumberForGeographyArea();
        verify(inttraCompanyDao, times(1)).createGeographyArea(inttraAddress, Long.valueOf(12345999));
        verify(inttraCompanyDao, times(1)).getExistingPostalCode(inttraAddress);
        verify(inttraCompanyDao, times(1)).createPostalCode(inttraAddress);
        verify(inttraCompanyDao, times(1)).updateCompanyAddress(inttraAddress);
        verify(geographyService, times(1)).isValidGeolocationId("100");
        // verifyNoMoreInteractions(networkParticipantDao, inttraCompanyDao);
    }


    @Test(expected = WebApplicationException.class)
    public void updateCompanyAddressWithException() {
        NetworkParticipant networkParticipant = NetworkParticipant.builder().id(119).inttraCompanyId(1000).build();
        Address address = null;
        when(networkParticipantDao.updateCompanyAddress(address, networkParticipant.getId())).thenReturn(address);
        when(networkParticipantDao.getNetworkParticipantById(119)).thenReturn(networkParticipant);
        when(complianceScreeningService.doCompliance(any(NPComplianceRequest.class))).thenReturn(NPComplianceResponse.builder().rpsStatus(RpsStatus.PASS).build());
        instance.updateCompanyAddress(securityContext, address, 119,false);
    }



    @Test(expected = WebApplicationException.class)
    public void updateCompanyAddressOFACFail() {
        Address address = Address.builder()
                .id(82000)
                .type(Address.AddressType.Primary)
                .street1("1 Upper Pond Rd")
                .city("Parsippany")
                .subdivision("New Jersey")
                .country("USA")
                .postalCode("NJ 070543")
                .geoLocationId("USPPY")
                .build();
        List<Address> addressList = new ArrayList<>();
        addressList.add(address);
        NetworkParticipant networkParticipant = NetworkParticipant.builder().id(118).inttraCompanyId(1000)
                .address(addressList).build();
        when(networkParticipantDao.updateCompanyAddress(address, networkParticipant.getId())).thenReturn(address);
        when(networkParticipantDao.getNetworkParticipantById(118)).thenReturn(networkParticipant);
        when(complianceScreeningService.doCompliance(any(NPComplianceRequest.class))).thenReturn(NPComplianceResponse.builder().build().builder().rpsStatus(RpsStatus.HOLD).build());
        Country country = mock(Country.class);
        when(geographyService.getCountry(any(Country.class))).thenReturn(country);
        when(country.getISOAlpha2Code()).thenReturn("US");
        instance.updateCompanyAddress(securityContext, address, 118,false);

    }

    @Test
    public void testGetParentNetworkParticipant() {
        NetworkParticipant networkParticipant = NetworkParticipant.builder().id(201).inttraCompanyId(1000).status("active").build();
        NetworkParticipant parentNetworkParticipant = NetworkParticipant.builder().id(200).inttraCompanyId(1001).status("active").build();
        when(networkParticipantDao.getNetworkParticipantById(201)).thenReturn(networkParticipant);
        when(networkParticipantDao.getParentNetworkParticipant(201)).thenReturn(Optional.ofNullable(parentNetworkParticipant));
        when(complianceScreeningService.doCompliance(any(NPComplianceRequest.class))).thenReturn(NPComplianceResponse.builder().rpsStatus(RpsStatus.PASS).build());
        instance.getParent(securityContext,201);
    }

    @Test()
    public void testUpsertParentCompany() {
        NetworkParticipant testNp = NetworkParticipant.builder().id(201).inttraCompanyId(802442).status("active").build();
        NetworkParticipant testPnp = NetworkParticipant.builder().id(200).inttraCompanyId(802441).status("active").build();
        when(networkParticipantDao.getNetworkParticipantById(201)).thenReturn(testNp);
        when(networkParticipantDao.getNetworkParticipantById(200)).thenReturn(testPnp);
        when(networkParticipantDao.getParentNetworkParticipant(201)).thenReturn(Optional.ofNullable(testPnp));
        instance.updateParent(securityContext,201, 200);
    }
    @Test()
    public void testRemoveParentNetworkParticipant() throws IllegalAccessException {
        NetworkParticipant testNp = NetworkParticipant.builder().id(201).inttraCompanyId(802442).status("active").build();
        NetworkParticipant testPnp = NetworkParticipant.builder().id(200).inttraCompanyId(802441).status("active").build();
        when(networkParticipantDao.getNetworkParticipantById(201)).thenReturn(testNp);
        when(networkParticipantDao.getNetworkParticipantById(200)).thenReturn(testPnp);
        instance.removeParent(securityContext,201);
    }
}
