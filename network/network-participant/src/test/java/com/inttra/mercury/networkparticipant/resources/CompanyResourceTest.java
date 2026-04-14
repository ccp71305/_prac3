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
import com.inttra.mercury.model.Identifier;
import com.inttra.mercury.networkparticipant.model.Address;
import com.inttra.mercury.networkparticipant.model.InttraAddress;
import com.inttra.mercury.networkparticipant.model.NetworkFunction;
import com.inttra.mercury.networkparticipant.model.NetworkFunctionCodeType;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.model.NetworkParticipantIdentifierType;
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
import jakarta.ws.rs.ForbiddenException;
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
import static org.mockito.Mockito.atLeast;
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
        verify(networkParticipantDao, atLeast(5)).getNetworkParticipantById(networkParticipant.getId());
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

    // ======================== Identifier API Tests ========================

    /**
     * NETWORK_ADMIN can update scacCode identifier for a carrier company.
     */
    @Test
    public void upsertNetworkIdentifier_networkAdmin_scacCode() {
        NetworkFunction carrierFunction = NetworkFunction.builder()
                .functionCode(NetworkFunctionCodeType.Carrier_VO).active(true).build();
        NetworkParticipant testNp = NetworkParticipant.builder().id(1001).inttraCompanyId(12345)
                .status("Active")
                .networkFunction(Arrays.asList(carrierFunction))
                .identifier(new ArrayList<>()).build();
        when(networkParticipantDao.getNetworkParticipantById(1001)).thenReturn(testNp);
        when(networkParticipantDao.getIdentifierCount("MSCU", NetworkParticipantIdentifierType.scacCode.name())).thenReturn(0);

        Identifier<NetworkParticipantIdentifierType> identifier = Identifier.<NetworkParticipantIdentifierType>builder()
                .parentId(1001)
                .type(NetworkParticipantIdentifierType.scacCode)
                .value("MSCU")
                .build();

        Identifier<NetworkParticipantIdentifierType> result = instance.upsertNetworkIdentifier(securityContext, identifier, 1001);

        verify(networkParticipantDao, times(1)).upsertNetworkIdentifier(identifier);
    }

    /**
     * NETWORK_ADMIN can update governmentTaxId identifier.
     * governmentTaxId is also synced to Oracle (inttraCompanyDao).
     */
    @Test
    public void upsertNetworkIdentifier_networkAdmin_governmentTaxId() {
        NetworkParticipant testNp = NetworkParticipant.builder().id(1001).inttraCompanyId(12345)
                .status("Active")
                .identifier(new ArrayList<>()).build();
        when(networkParticipantDao.getNetworkParticipantById(1001)).thenReturn(testNp);
        when(networkParticipantDao.getIdentifierCount("TAX123", NetworkParticipantIdentifierType.governmentTaxId.name())).thenReturn(0);

        Identifier<NetworkParticipantIdentifierType> identifier = Identifier.<NetworkParticipantIdentifierType>builder()
                .parentId(1001)
                .type(NetworkParticipantIdentifierType.governmentTaxId)
                .value("TAX123")
                .build();

        instance.upsertNetworkIdentifier(securityContext, identifier, 1001);

        verify(networkParticipantDao, times(1)).upsertNetworkIdentifier(identifier);
        verify(inttraCompanyDao, times(1)).updateGovernmentId("TAX123", 12345,
                ((InttraPrincipal) securityContext.getUserPrincipal()).getLegacyId());
    }

    /**
     * NETWORK_ADMIN can update wt_enterprise_code.
     * Value should be auto-prefixed with inttraCompanyId if not already present.
     */
    @Test
    public void upsertNetworkIdentifier_networkAdmin_wtEnterpriseCode_autoPrefix() {
        NetworkParticipant testNp = NetworkParticipant.builder().id(1001).inttraCompanyId(12345)
                .status("Active")
                .identifier(new ArrayList<>()).build();
        when(networkParticipantDao.getNetworkParticipantById(1001)).thenReturn(testNp);

        Identifier<NetworkParticipantIdentifierType> identifier = Identifier.<NetworkParticipantIdentifierType>builder()
                .parentId(1001)
                .type(NetworkParticipantIdentifierType.wt_enterprise_code)
                .value("WTCODE")
                .build();

        instance.upsertNetworkIdentifier(securityContext, identifier, 1001);

        // Value should have been auto-prefixed to "12345-WTCODE"
        verify(networkParticipantDao, times(1)).upsertNetworkIdentifier(identifier);
        assert identifier.getValue().equals("12345-WTCODE");
    }

    /**
     * NETWORK_ADMIN can update wt_enterprise_code.
     * If value is already prefixed, it should NOT be double-prefixed.
     */
    @Test
    public void upsertNetworkIdentifier_networkAdmin_wtEnterpriseCode_alreadyPrefixed() {
        NetworkParticipant testNp = NetworkParticipant.builder().id(1001).inttraCompanyId(12345)
                .status("Active")
                .identifier(new ArrayList<>()).build();
        when(networkParticipantDao.getNetworkParticipantById(1001)).thenReturn(testNp);

        Identifier<NetworkParticipantIdentifierType> identifier = Identifier.<NetworkParticipantIdentifierType>builder()
                .parentId(1001)
                .type(NetworkParticipantIdentifierType.wt_enterprise_code)
                .value("12345-WTCODE")
                .build();

        instance.upsertNetworkIdentifier(securityContext, identifier, 1001);

        verify(networkParticipantDao, times(1)).upsertNetworkIdentifier(identifier);
        assert identifier.getValue().equals("12345-WTCODE");
    }

    /**
     * COMPANY_USER_ADMIN can update governmentTaxId — this is the only identifier type allowed for this role.
     */
    @Test
    public void upsertNetworkIdentifier_companyAdmin_governmentTaxId_allowed() {
        // Setup a COMPANY_USER_ADMIN security context
        SecurityContext companyAdminContext = mock(SecurityContext.class);
        when(companyAdminContext.getUserPrincipal()).thenReturn(
                User.builder().userId(200).networkParticipantId(500).companyId(802440)
                        .roles(Arrays.asList("COMPANY_USER_ADMIN").stream().collect(Collectors.toSet()))
                        .legacyUserId(200).build());

        NetworkParticipant loggedInUserNp = NetworkParticipant.builder().id(500).inttraCompanyId(802440).build();
        when(networkParticipantDao.getNetworkParticipantById(500)).thenReturn(loggedInUserNp);

        // Target company is a child of the logged-in user's company
        NetworkParticipant targetNp = NetworkParticipant.builder().id(501).inttraCompanyId(802441)
                .status("Active")
                .identifier(new ArrayList<>()).build();
        when(networkParticipantDao.getNetworkParticipantById(501)).thenReturn(targetNp);
        when(networkParticipantDao.getChildrenNetworkParticipantIds(500)).thenReturn(Arrays.asList(501));
        when(networkParticipantDao.getIdentifierCount("TAX999", NetworkParticipantIdentifierType.governmentTaxId.name())).thenReturn(0);

        Identifier<NetworkParticipantIdentifierType> identifier = Identifier.<NetworkParticipantIdentifierType>builder()
                .parentId(501)
                .type(NetworkParticipantIdentifierType.governmentTaxId)
                .value("TAX999")
                .build();

        instance.upsertNetworkIdentifier(companyAdminContext, identifier, 501);

        verify(networkParticipantDao, times(1)).upsertNetworkIdentifier(identifier);
        verify(inttraCompanyDao, times(1)).updateGovernmentId("TAX999", 802441, 200);
    }

    /**
     * COMPANY_USER_ADMIN cannot update non-governmentTaxId identifiers (e.g., scacCode).
     * Only NETWORK_ADMIN can update scacCode, carrierId, inttraCompanyId, externalCompanyId, wt_enterprise_code.
     */
    @Test(expected = ForbiddenException.class)
    public void upsertNetworkIdentifier_companyAdmin_scacCode_forbidden() {
        SecurityContext companyAdminContext = mock(SecurityContext.class);
        when(companyAdminContext.getUserPrincipal()).thenReturn(
                User.builder().userId(200).networkParticipantId(500).companyId(802440)
                        .roles(Arrays.asList("COMPANY_USER_ADMIN").stream().collect(Collectors.toSet()))
                        .legacyUserId(200).build());

        NetworkParticipant loggedInUserNp = NetworkParticipant.builder().id(500).inttraCompanyId(802440).build();
        when(networkParticipantDao.getNetworkParticipantById(500)).thenReturn(loggedInUserNp);

        NetworkParticipant targetNp = NetworkParticipant.builder().id(501).inttraCompanyId(802441)
                .status("Active")
                .identifier(new ArrayList<>()).build();
        when(networkParticipantDao.getNetworkParticipantById(501)).thenReturn(targetNp);
        when(networkParticipantDao.getChildrenNetworkParticipantIds(500)).thenReturn(Arrays.asList(501));

        Identifier<NetworkParticipantIdentifierType> identifier = Identifier.<NetworkParticipantIdentifierType>builder()
                .parentId(501)
                .type(NetworkParticipantIdentifierType.scacCode)
                .value("MSCU")
                .build();

        // Should throw ForbiddenException — COMPANY_USER_ADMIN can only update governmentTaxId
        instance.upsertNetworkIdentifier(companyAdminContext, identifier, 501);
    }

    /**
     * COMPANY_USER_ADMIN cannot update externalCompanyId — only NETWORK_ADMIN can.
     */
    @Test(expected = ForbiddenException.class)
    public void upsertNetworkIdentifier_companyAdmin_externalCompanyId_forbidden() {
        SecurityContext companyAdminContext = mock(SecurityContext.class);
        when(companyAdminContext.getUserPrincipal()).thenReturn(
                User.builder().userId(200).networkParticipantId(500).companyId(802440)
                        .roles(Arrays.asList("COMPANY_USER_ADMIN").stream().collect(Collectors.toSet()))
                        .legacyUserId(200).build());

        NetworkParticipant loggedInUserNp = NetworkParticipant.builder().id(500).inttraCompanyId(802440).build();
        when(networkParticipantDao.getNetworkParticipantById(500)).thenReturn(loggedInUserNp);

        NetworkParticipant targetNp = NetworkParticipant.builder().id(501).inttraCompanyId(802441)
                .status("Active").build();
        when(networkParticipantDao.getNetworkParticipantById(501)).thenReturn(targetNp);
        when(networkParticipantDao.getChildrenNetworkParticipantIds(500)).thenReturn(Arrays.asList(501));

        Identifier<NetworkParticipantIdentifierType> identifier = Identifier.<NetworkParticipantIdentifierType>builder()
                .parentId(501)
                .type(NetworkParticipantIdentifierType.externalCompanyId)
                .value("EXT001")
                .build();

        instance.upsertNetworkIdentifier(companyAdminContext, identifier, 501);
    }

    /**
     * COMPANY_USER_ADMIN cannot update identifiers for an unrelated company
     * (no parent-child relationship).
     */
    @Test(expected = ForbiddenException.class)
    public void upsertNetworkIdentifier_companyAdmin_unrelatedCompany_forbidden() {
        SecurityContext companyAdminContext = mock(SecurityContext.class);
        when(companyAdminContext.getUserPrincipal()).thenReturn(
                User.builder().userId(200).networkParticipantId(500).companyId(802440)
                        .roles(Arrays.asList("COMPANY_USER_ADMIN").stream().collect(Collectors.toSet()))
                        .legacyUserId(200).build());

        NetworkParticipant loggedInUserNp = NetworkParticipant.builder().id(500).inttraCompanyId(802440).build();
        when(networkParticipantDao.getNetworkParticipantById(500)).thenReturn(loggedInUserNp);

        NetworkParticipant unrelatedNp = NetworkParticipant.builder().id(999).inttraCompanyId(999999)
                .status("Active").build();
        when(networkParticipantDao.getNetworkParticipantById(999)).thenReturn(unrelatedNp);
        // No parent-child relationship — return empty list
        when(networkParticipantDao.getChildrenNetworkParticipantIds(500)).thenReturn(new ArrayList<>());

        Identifier<NetworkParticipantIdentifierType> identifier = Identifier.<NetworkParticipantIdentifierType>builder()
                .parentId(999)
                .type(NetworkParticipantIdentifierType.governmentTaxId)
                .value("TAX000")
                .build();

        instance.upsertNetworkIdentifier(companyAdminContext, identifier, 999);
    }

    /**
     * Identifier with null type should throw IllegalArgumentException.
     */
    @Test(expected = IllegalArgumentException.class)
    public void upsertNetworkIdentifier_nullType_throws() {
        NetworkParticipant testNp = NetworkParticipant.builder().id(1001).inttraCompanyId(12345)
                .status("Active").build();
        when(networkParticipantDao.getNetworkParticipantById(1001)).thenReturn(testNp);

        Identifier<NetworkParticipantIdentifierType> identifier = Identifier.<NetworkParticipantIdentifierType>builder()
                .parentId(1001)
                .value("SOMEVAL")
                .build();

        instance.upsertNetworkIdentifier(securityContext, identifier, 1001);
    }

    /**
     * Identifier with empty value should throw IllegalArgumentException.
     */
    @Test(expected = IllegalArgumentException.class)
    public void upsertNetworkIdentifier_emptyValue_throws() {
        NetworkParticipant testNp = NetworkParticipant.builder().id(1001).inttraCompanyId(12345)
                .status("Active").build();
        when(networkParticipantDao.getNetworkParticipantById(1001)).thenReturn(testNp);

        Identifier<NetworkParticipantIdentifierType> identifier = Identifier.<NetworkParticipantIdentifierType>builder()
                .parentId(1001)
                .type(NetworkParticipantIdentifierType.scacCode)
                .value("")
                .build();

        instance.upsertNetworkIdentifier(securityContext, identifier, 1001);
    }

    /**
     * NetworkParticipant not found should throw IllegalArgumentException.
     */
    @Test(expected = IllegalArgumentException.class)
    public void upsertNetworkIdentifier_npNotFound_throws() {
        when(networkParticipantDao.getNetworkParticipantById(9999)).thenReturn(null);

        Identifier<NetworkParticipantIdentifierType> identifier = Identifier.<NetworkParticipantIdentifierType>builder()
                .parentId(9999)
                .type(NetworkParticipantIdentifierType.scacCode)
                .value("MSCU")
                .build();

        instance.upsertNetworkIdentifier(securityContext, identifier, 9999);
    }

    /**
     * COMPANY_USER_ADMIN updating governmentTaxId for their own company (same NP) should succeed.
     */
    @Test
    public void upsertNetworkIdentifier_companyAdmin_sameCompany_governmentTaxId() {
        SecurityContext companyAdminContext = mock(SecurityContext.class);
        when(companyAdminContext.getUserPrincipal()).thenReturn(
                User.builder().userId(300).networkParticipantId(600).companyId(802450)
                        .roles(Arrays.asList("COMPANY_USER_ADMIN").stream().collect(Collectors.toSet()))
                        .legacyUserId(300).build());

        NetworkParticipant sameNp = NetworkParticipant.builder().id(600).inttraCompanyId(802450)
                .status("Active")
                .identifier(new ArrayList<>()).build();
        when(networkParticipantDao.getNetworkParticipantById(600)).thenReturn(sameNp);
        when(networkParticipantDao.getIdentifierCount("TAX_SAME", NetworkParticipantIdentifierType.governmentTaxId.name())).thenReturn(0);

        Identifier<NetworkParticipantIdentifierType> identifier = Identifier.<NetworkParticipantIdentifierType>builder()
                .parentId(600)
                .type(NetworkParticipantIdentifierType.governmentTaxId)
                .value("TAX_SAME")
                .build();

        instance.upsertNetworkIdentifier(companyAdminContext, identifier, 600);

        verify(networkParticipantDao, times(1)).upsertNetworkIdentifier(identifier);
        verify(inttraCompanyDao, times(1)).updateGovernmentId("TAX_SAME", 802450, 300);
    }

    /**
     * NETWORK_ADMIN can update carrierId identifier.
     * carrierId does NOT sync to Oracle — Mercury only.
     */
    @Test
    public void upsertNetworkIdentifier_networkAdmin_carrierId() {
        NetworkParticipant testNp = NetworkParticipant.builder().id(1001).inttraCompanyId(12345)
                .status("Active")
                .identifier(new ArrayList<>()).build();
        when(networkParticipantDao.getNetworkParticipantById(1001)).thenReturn(testNp);

        Identifier<NetworkParticipantIdentifierType> identifier = Identifier.<NetworkParticipantIdentifierType>builder()
                .parentId(1001)
                .type(NetworkParticipantIdentifierType.carrierId)
                .value("CR001")
                .build();

        instance.upsertNetworkIdentifier(securityContext, identifier, 1001);

        verify(networkParticipantDao, times(1)).upsertNetworkIdentifier(identifier);
        // carrierId does NOT sync to Oracle — only governmentTaxId triggers inttraCompanyDao.updateGovernmentId
    }
}
