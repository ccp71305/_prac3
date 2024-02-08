package com.inttra.mercury.networkparticipant.service;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.compliance.services.ComplianceScreeningService;
import com.inttra.mercury.audittrail.service.AuditTrailService;
import com.inttra.mercury.geography.services.GeographyService;
import com.inttra.mercury.model.Identifier;
import com.inttra.mercury.networkparticipant.model.Address;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.model.NetworkParticipantIdentifierType;
import com.inttra.mercury.networkparticipant.service.provider.inttra.InttraCompanyService;
import com.inttra.mercury.networkparticipant.service.provider.mercury.MercuryCompanyService;
import com.inttra.mercury.util.JsonSupport;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.SecurityContext;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Optional;

import static com.inttra.mercury.user.utils.Constants.COMPANY_USER_ADMIN_ROLE;
import static com.inttra.mercury.util.CommonConstants.NETWORK_ADMIN_ROLE;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.atMost;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class CompanyServiceTest {

    @Mock
    private InttraCompanyService inttraCompanyService;

    @Mock
    private MercuryCompanyService mercuryCompanyService;

    @Mock
    private ComplianceScreeningService complianceScreeningService;

    @Mock
    private GeographyService geographyService;

    private static SecurityContext securityContext;

    private CompanyService companyService;

    @Mock
    private AuditTrailService auditTrailService;

    @Mock
    private NetworkParticipantNotificationService notificationService;

    @BeforeClass
    public static void before() {
        securityContext = mock(SecurityContext.class);
        when(securityContext.getUserPrincipal()).thenReturn(User.builder().userId(12345).legacyUserId(12232).firstName("LoggedInUser").build());
    }

    @Before
    public void setUp() {
        companyService = new CompanyService(inttraCompanyService, mercuryCompanyService, complianceScreeningService, geographyService, auditTrailService, notificationService);
    }

    /**
     * Test Scan code update.
     * Scac code update is only limited to Networks.
     */
    @Test
    public void createOrUpdateNetworkIdentifier_scac() {
        NetworkParticipant testNp = NetworkParticipant.builder().id(101).inttraCompanyId(802441).build();
        when(mercuryCompanyService.getNetworkParticipantById(101)).thenReturn(testNp);
        Identifier<NetworkParticipantIdentifierType> identifier = Identifier.<NetworkParticipantIdentifierType>builder().parentId(101)
                .type(NetworkParticipantIdentifierType.scacCode)
                .value("COMP_SCAC")
                .build();
        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
        companyService.createOrUpdateNetworkIdentifier(inttraPrincipal , 101, identifier);
        verify(mercuryCompanyService, times(1)).getNetworkParticipantById(eq(101));
        verify(mercuryCompanyService, times(1)).getIdentifier(eq(101), eq(NetworkParticipantIdentifierType.scacCode));
        verify(mercuryCompanyService, times(1)).upsertNetworkIdentifier(eq(inttraPrincipal), eq(identifier), eq(testNp));
        verifyNoMoreInteractions(mercuryCompanyService, inttraCompanyService, complianceScreeningService, geographyService);
    }

    /**
     * Government TaxId will be updated in both Networks and Legacy
     */
    @Test
    public void createOrUpdateNetworkIdentifier_governmentTaxtId() {
        NetworkParticipant testNp = NetworkParticipant.builder().id(101).inttraCompanyId(802441).build();
        when(mercuryCompanyService.getNetworkParticipantById(101)).thenReturn(testNp);
        Identifier<NetworkParticipantIdentifierType> identifier = Identifier.<NetworkParticipantIdentifierType>builder().parentId(101)
                .type(NetworkParticipantIdentifierType.governmentTaxId)
                .value("1292SSAS91192")
                .build();
        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
        companyService.createOrUpdateNetworkIdentifier(inttraPrincipal , 101, identifier);
        verify(mercuryCompanyService, times(1)).getNetworkParticipantById(eq(101));
        verify(mercuryCompanyService, times(1)).getIdentifier(eq(101), eq(NetworkParticipantIdentifierType.governmentTaxId));
        verify(mercuryCompanyService, times(1)).upsertNetworkIdentifier(eq(inttraPrincipal), eq(identifier), eq(testNp));
        verify(inttraCompanyService, times(1)).updateGovernmentTaxId(eq(inttraPrincipal), eq(identifier.getValue()), eq(802441));
        verifyNoMoreInteractions(mercuryCompanyService, inttraCompanyService, complianceScreeningService, geographyService);
    }

    @Test()
    public void updateCompanyNameWithINTTRA_ADMIN() {
        User inttraAdminUser = User.builder().networkParticipantId(101).userId(100320).companyId(1000).companyName("Inttra")
                .firstName("Test").surName("User")
                .entitlements(new HashSet<>(Arrays.asList("ContainerAllocationManagement", "Network", "Booking")))
                .roles(new HashSet<>(Arrays.asList(NETWORK_ADMIN_ROLE)))
                .build();
        NetworkParticipant testNp = NetworkParticipant.builder().id(101).name("Test Company Name").inttraCompanyId(802441).build();
        NetworkParticipant testCompanyUpdated = JsonSupport.deepCopy(testNp);
        testCompanyUpdated.setName("Test CompanyName Updated");

        when(mercuryCompanyService.getLoggedInUserNetworkParticipantSupplier(inttraAdminUser)).thenReturn(() -> Optional.ofNullable(testNp));
        when(mercuryCompanyService.getNetworkParticipantById(101)).thenReturn(testNp);
        testCompanyNameUpdate(inttraAdminUser, testCompanyUpdated, false);
    }

    @Test()
    public void updateCompanyNameWith_CompanyAdmin() {
        User adminFromSameCompany = User.builder().networkParticipantId(101).userId(101).companyId(802441).companyName("Inttra")
                .firstName("Test").surName("User")
                .entitlements(new HashSet<>(Arrays.asList("ContainerAllocationManagement", "Network", "Booking")))
                .roles(new HashSet<>(Arrays.asList(COMPANY_USER_ADMIN_ROLE)))
                .build();
        NetworkParticipant testNp = NetworkParticipant.builder().id(101).name("Test Company Name").inttraCompanyId(802441).build();
        NetworkParticipant testCompanyUpdated = JsonSupport.deepCopy(testNp);
        testCompanyUpdated.setName("Test CompanyName Updated");

        when(mercuryCompanyService.getNetworkParticipantById(101)).thenReturn(testNp);
        when(mercuryCompanyService.getLoggedInUserNetworkParticipantSupplier(adminFromSameCompany)).thenReturn(() -> Optional.ofNullable(testNp));
        testCompanyNameUpdate(adminFromSameCompany, testCompanyUpdated, true);
    }

    @Test(expected = WebApplicationException.class)
    public void updateCompanyNameWith_CompanyAdmin_Of_DifferentCompany() {
        User adminFromDifferentCompany = User.builder().userId(102).networkParticipantId(1029).companyId(802442).companyName("Inttra")
                .firstName("Test").surName("User")
                .entitlements(new HashSet<>(Arrays.asList("ContainerAllocationManagement", "Network", "Booking")))
                .roles(new HashSet<>(Arrays.asList(COMPANY_USER_ADMIN_ROLE)))
                .build();
        NetworkParticipant testNp = NetworkParticipant.builder().id(101).name("Test Company Name").inttraCompanyId(802441).build();
        NetworkParticipant testCompanyUpdated = JsonSupport.deepCopy(testNp);
        testCompanyUpdated.setName("Test CompanyName Updated");

        NetworkParticipant userNp = NetworkParticipant.builder().id(1209).inttraCompanyId(802442).name("TestCompany").build();
        when(mercuryCompanyService.getLoggedInUserNetworkParticipantSupplier(adminFromDifferentCompany)).thenReturn(() -> Optional.ofNullable(userNp));
        when(mercuryCompanyService.getNetworkParticipantById(101)).thenReturn(testNp);
        testCompanyNameUpdate(adminFromDifferentCompany, testCompanyUpdated, false);
    }

    private void testCompanyNameUpdate(InttraPrincipal loggedInUser, NetworkParticipant testCompanyUpdated, boolean matchCompanyRelationship) {
        companyService.updateCompanyName(testCompanyUpdated, loggedInUser, true);
        verify(mercuryCompanyService, times(1)).getNetworkParticipantById(testCompanyUpdated.getId());
        verify(mercuryCompanyService, times(1)).updateCompanyName(any(NetworkParticipant.class));
        verify(inttraCompanyService, times(1)).updateCompanyName(any(NetworkParticipant.class), eq(loggedInUser));
        verify(mercuryCompanyService, times(1)).getLoggedInUserNetworkParticipantSupplier(loggedInUser);
        verify(mercuryCompanyService, atMost(1)).checkIfParentChildRelationshipExists(loggedInUser.getNetworkParticipantId(), testCompanyUpdated.getId());
        verifyNoMoreInteractions(mercuryCompanyService, inttraCompanyService);
    }

    @Test(expected = WebApplicationException.class)
    public void updateCompanyNameEx1() {
        // Same name exception
        when(securityContext.getUserPrincipal()).thenReturn(User.builder().userId(100320).companyId(1000).companyName("Inttra")
                .firstName("Test").surName("User")
                .entitlements(new HashSet<>(Arrays.asList("ContainerAllocationManagement", "Network", "Booking")))
                .roles(new HashSet<>(Arrays.asList(NETWORK_ADMIN_ROLE)))
                .build());

        NetworkParticipant testNp = NetworkParticipant.builder().id(101).name("Test Company Name").inttraCompanyId(802441).build();
        when(mercuryCompanyService.getNetworkParticipantById(101)).thenReturn(testNp);
        companyService.updateCompanyName(testNp, (InttraPrincipal) securityContext.getUserPrincipal(), true);
    }

    @Test()
    public void updateCompanyAddressWithINTTRA_ADMIN() {
        User inttraAdminUser = User.builder().userId(100320).networkParticipantId(119).companyId(1000).companyName("Inttra")
                .firstName("Test").surName("User")
                .entitlements(new HashSet<>(Arrays.asList("ContainerAllocationManagement", "Network", "Booking")))
                .roles(new HashSet<>(Arrays.asList(NETWORK_ADMIN_ROLE)))
                .build();
        NetworkParticipant userNp = NetworkParticipant.builder().id(119).inttraCompanyId(1000).name("Inttra").build();
        when(mercuryCompanyService.getLoggedInUserNetworkParticipantSupplier(eq(inttraAdminUser))).thenReturn(() -> Optional.ofNullable(userNp));
        testCompanyAddressUpdate(inttraAdminUser, false);
    }

    @Test()
    public void updateCompanyAddressWith_CompanyAdmin() {
        User adminFromSameCompany = User.builder().userId(100320).networkParticipantId(1209).companyId(802442).companyName("TestCompany")
                .firstName("Test").surName("User")
                .entitlements(new HashSet<>(Arrays.asList("ContainerAllocationManagement", "Network", "Booking")))
                .roles(new HashSet<>(Arrays.asList(COMPANY_USER_ADMIN_ROLE)))
                .build();
        NetworkParticipant userNp = NetworkParticipant.builder().id(1209).inttraCompanyId(802442).name("TestCompany").build();
        when(mercuryCompanyService.getLoggedInUserNetworkParticipantSupplier(eq(adminFromSameCompany))).thenReturn(() -> Optional.ofNullable(userNp));
        testCompanyAddressUpdate(adminFromSameCompany, true);
    }

    @Test(expected = WebApplicationException.class)
    public void updateCompanyAddressWith_CompanyAdmin_Of_DifferentCompany() {
        User adminFromDifferentCompany = User.builder().userId(100320).networkParticipantId(1209).companyId(802442).companyName("TestCompany")
                .firstName("Test").surName("User")
                .entitlements(new HashSet<>(Arrays.asList("ContainerAllocationManagement", "Network", "Booking")))
                .roles(new HashSet<>(Arrays.asList(COMPANY_USER_ADMIN_ROLE)))
                .build();
        NetworkParticipant userNp = NetworkParticipant.builder().id(1209).inttraCompanyId(802442).name("TestCompany").build();
        when(mercuryCompanyService.getLoggedInUserNetworkParticipantSupplier(eq(adminFromDifferentCompany))).thenReturn(() -> Optional.ofNullable(userNp));
        testCompanyAddressUpdate(adminFromDifferentCompany, false);
    }

    private void testCompanyAddressUpdate(InttraPrincipal loggedInUser, boolean matchCompanyRelationship) {
        Address newAddress = Address.builder()
                .type(Address.AddressType.Primary)
                .street1("14 Sylvan Way")
                .city("Parsippany")
                .subdivision("New Jersey")
                .country("USA")
                .postalCode("07054")
                .build();
        Address currentAddress = Address.builder()
                .type(Address.AddressType.Primary)
                .street1("1 Upper pond road")
                .city("Parsippany")
                .subdivision("New Jersey")
                .country("USA")
                .postalCode("07054")
                .build();

        NetworkParticipant testNp = NetworkParticipant.builder().id(101).name("Test Company Name").inttraCompanyId(802441)
                .address(Arrays.asList(currentAddress))
                .build();
        when(mercuryCompanyService.getNetworkParticipantById(testNp.getId())).thenReturn(testNp);
        when(mercuryCompanyService.checkIfParentChildRelationshipExists(loggedInUser.getNetworkParticipantId(), testNp.getId())).thenReturn(matchCompanyRelationship);
        companyService.updateCompanyAddress(newAddress, testNp.getId(), loggedInUser, true);
        verify(mercuryCompanyService, times(1)).getNetworkParticipantById(testNp.getId());
        verify(mercuryCompanyService, times(1)).updateCompanyAddress(eq(newAddress), eq(testNp.getId()));
        verify(mercuryCompanyService, times(1)).getLoggedInUserNetworkParticipantSupplier(loggedInUser);
        verify(mercuryCompanyService, atMost(1)).checkIfParentChildRelationshipExists(loggedInUser.getNetworkParticipantId(), testNp.getId());
        verify(inttraCompanyService, times(1)).updateCompanyAddress(eq(newAddress), any(Integer.class));
        verifyNoMoreInteractions(mercuryCompanyService, inttraCompanyService);
    }
}