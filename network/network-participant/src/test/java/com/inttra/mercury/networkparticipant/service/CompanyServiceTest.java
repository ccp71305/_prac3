package com.inttra.mercury.networkparticipant.service;

import com.inttra.mercury.audittrail.model.AuditTrail;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.compliance.services.ComplianceScreeningService;
import com.inttra.mercury.audittrail.service.AuditTrailService;
import com.inttra.mercury.geography.services.GeographyService;
import com.inttra.mercury.model.Identifier;
import com.inttra.mercury.networkparticipant.model.Address;
import com.inttra.mercury.networkparticipant.model.NetworkFunction;
import com.inttra.mercury.networkparticipant.model.NetworkFunctionCodeType;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.model.NetworkParticipantIdentifierType;
import com.inttra.mercury.networkparticipant.model.ParticipantHierarchy;
import com.inttra.mercury.networkparticipant.persistence.NetworkParticipantDao;
import com.inttra.mercury.networkparticipant.service.provider.inttra.InttraCompanyService;
import com.inttra.mercury.networkparticipant.service.provider.mercury.MercuryCompanyService;
import com.inttra.mercury.user.persistence.mercury.model.UserCompany;
import com.inttra.mercury.user.service.UserService;
import com.inttra.mercury.util.JsonSupport;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.ArgumentCaptor;
import org.mockito.junit.MockitoJUnitRunner;
import static org.junit.Assert.assertEquals;

import jakarta.ws.rs.ForbiddenException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.SecurityContext;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import static com.inttra.mercury.user.utils.Constants.COMPANY_USER_ADMIN_ROLE;
import static com.inttra.mercury.util.CommonConstants.NETWORK_ADMIN_ROLE;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.atMost;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.Silent.class) // Use Silent runner for lenient mode
public class CompanyServiceTest {

    @Mock
    private InttraCompanyService inttraCompanyService;

    @Mock
    private MercuryCompanyService mercuryCompanyService;

    @Mock
    private ComplianceScreeningService complianceScreeningService;

    @Mock
    private GeographyService geographyService;

    @Mock
    private UserService userService;

    @Mock
    private NetworkParticipantDao networkParticipantDao;

    private static SecurityContext securityContext;

    private CompanyService companyService;

    @Mock
    private AuditTrailService auditTrailService;

    @Mock
    private NetworkParticipantNotificationService notificationService;

    @BeforeClass
    public static void before() {
        securityContext = mock(SecurityContext.class);
        when(securityContext.getUserPrincipal())
                .thenReturn(User.builder().userId(123098).networkParticipantId(119).companyId(1000)
                        .roles(Arrays.asList("NETWORK_ADMIN").stream().collect(Collectors.toSet())).legacyUserId(123455)
                        .build());
    }

    @Before
    public void setUp() {
        companyService = new CompanyService(inttraCompanyService, mercuryCompanyService, complianceScreeningService,
                geographyService, userService,
                networkParticipantDao, auditTrailService, notificationService);

        // Default mock: logged-in user is INTTRA admin (companyId=1000)
        NetworkParticipant inttraNp = NetworkParticipant.builder().id(119).inttraCompanyId(1000).build();
        when(mercuryCompanyService.getLoggedInUserNetworkParticipantSupplier(any(InttraPrincipal.class)))
                .thenReturn(() -> Optional.of(inttraNp));
    }

    /**
     * Test Scan code update.
     * Scac code update is only limited to Networks.
     */
    @Test
    public void createOrUpdateNetworkIdentifier_scac() {
        NetworkParticipant testNp = NetworkParticipant.builder().id(101).inttraCompanyId(802441)
                .identifier(new ArrayList<>()).build();
        when(mercuryCompanyService.getNetworkParticipantById(101)).thenReturn(testNp);
        Identifier<NetworkParticipantIdentifierType> identifier = Identifier.<NetworkParticipantIdentifierType>builder()
                .parentId(101)
                .type(NetworkParticipantIdentifierType.scacCode)
                .value("COMP_SCAC")
                .build();
        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
        companyService.createOrUpdateNetworkIdentifier(inttraPrincipal, 101, identifier);
        verify(mercuryCompanyService, times(2)).getNetworkParticipantById(eq(101));
        verify(mercuryCompanyService, times(1)).getLoggedInUserNetworkParticipantSupplier(eq(inttraPrincipal));
        verify(mercuryCompanyService, times(1)).getIdentifier(eq(101), eq(NetworkParticipantIdentifierType.scacCode));
        verify(mercuryCompanyService, times(1)).upsertNetworkIdentifier(eq(inttraPrincipal), eq(identifier),
                eq(testNp));
        verifyNoMoreInteractions(mercuryCompanyService, inttraCompanyService, complianceScreeningService,
                geographyService);
    }

    @Test
    public void createOrUpdateNetworkIdentifier_wtEnterprisePrefixAdded() {
        // WT enterprise code must be prefixed with inttraCompanyId-
        NetworkParticipant testNp = NetworkParticipant.builder().id(150).inttraCompanyId(5555)
                .identifier(new ArrayList<>()).build();
        when(mercuryCompanyService.getNetworkParticipantById(150)).thenReturn(testNp);

        Identifier<NetworkParticipantIdentifierType> identifier = Identifier.<NetworkParticipantIdentifierType>builder()
                .parentId(150)
                .type(NetworkParticipantIdentifierType.wt_enterprise_code)
                .value("WTCODE") // missing prefix
                .build();

        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
        companyService.createOrUpdateNetworkIdentifier(inttraPrincipal, 150, identifier);

        // After call, upsert should be invoked and mercury getIdentifier called
        verify(mercuryCompanyService, times(2)).getNetworkParticipantById(eq(150));
        ArgumentCaptor<Identifier> captor = ArgumentCaptor.forClass(Identifier.class);
        verify(mercuryCompanyService, times(1)).upsertNetworkIdentifier(eq(inttraPrincipal), captor.capture(), eq(testNp));
        // The value passed to upsert should be prefixed with inttraCompanyId-
        Identifier captured = captor.getValue();
        assertEquals("5555-WTCODE", captured.getValue());
        // The final returned identifier is fetched by getIdentifier; verify call
        verify(mercuryCompanyService, times(1)).getIdentifier(eq(150), eq(NetworkParticipantIdentifierType.wt_enterprise_code));
    }

    @Test(expected = IllegalArgumentException.class)
    public void createOrUpdateNetworkIdentifier_invalidIdentifierThrows() {
        NetworkParticipant testNp = NetworkParticipant.builder().id(160).inttraCompanyId(6666).build();
        when(mercuryCompanyService.getNetworkParticipantById(160)).thenReturn(testNp);

        // identifier missing type
        Identifier<NetworkParticipantIdentifierType> identifier = Identifier.<NetworkParticipantIdentifierType>builder()
                .parentId(160)
                .value("SOMEVAL")
                .build();

        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
        companyService.createOrUpdateNetworkIdentifier(inttraPrincipal, 160, identifier);
    }

    @Test
    public void createOrUpdateNetworkIdentifier_wtEnterpriseAlreadyPrefixed() {
        // If value already contains the prefix, service should not add it again
        NetworkParticipant testNp = NetworkParticipant.builder().id(170).inttraCompanyId(5555)
                .identifier(new ArrayList<>()).build();
        when(mercuryCompanyService.getNetworkParticipantById(170)).thenReturn(testNp);

        Identifier<NetworkParticipantIdentifierType> identifier = Identifier.<NetworkParticipantIdentifierType>builder()
                .parentId(170)
                .type(NetworkParticipantIdentifierType.wt_enterprise_code)
                .value("5555-WTCODE") // already prefixed
                .build();

        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
        companyService.createOrUpdateNetworkIdentifier(inttraPrincipal, 170, identifier);

        verify(mercuryCompanyService, times(2)).getNetworkParticipantById(eq(170));
        ArgumentCaptor<Identifier> captor = ArgumentCaptor.forClass(Identifier.class);
        verify(mercuryCompanyService, times(1)).upsertNetworkIdentifier(eq(inttraPrincipal), captor.capture(), eq(testNp));
        Identifier captured = captor.getValue();
        assertEquals("5555-WTCODE", captured.getValue());
        verify(mercuryCompanyService, times(1)).getIdentifier(eq(170), eq(NetworkParticipantIdentifierType.wt_enterprise_code));
    }

    /**
     * Test: Identifier already exists, value changes (audit previousValue)
     */
    @Test
    public void createOrUpdateNetworkIdentifier_updateExistingIdentifier() {
        Identifier<NetworkParticipantIdentifierType> oldIdentifier = Identifier
                .<NetworkParticipantIdentifierType>builder().parentId(101)
                .type(NetworkParticipantIdentifierType.scacCode)
                .value("OLD_SCAC")
                .build();
        List<Identifier<NetworkParticipantIdentifierType>> identifiers = new ArrayList<>();
        identifiers.add(oldIdentifier);
        NetworkParticipant testNp = NetworkParticipant.builder().id(101).inttraCompanyId(802441)
                .identifier(identifiers).build();
        when(mercuryCompanyService.getNetworkParticipantById(101)).thenReturn(testNp);
        Identifier<NetworkParticipantIdentifierType> newIdentifier = Identifier
                .<NetworkParticipantIdentifierType>builder().parentId(101)
                .type(NetworkParticipantIdentifierType.scacCode)
                .value("NEW_SCAC")
                .build();
        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
        companyService.createOrUpdateNetworkIdentifier(inttraPrincipal, 101, newIdentifier);
        verify(mercuryCompanyService, times(2)).getNetworkParticipantById(eq(101));
        verify(mercuryCompanyService, times(1)).getLoggedInUserNetworkParticipantSupplier(eq(inttraPrincipal));
        verify(mercuryCompanyService, times(1)).getIdentifier(eq(101), eq(NetworkParticipantIdentifierType.scacCode));
        verify(mercuryCompanyService, times(1)).upsertNetworkIdentifier(eq(inttraPrincipal), eq(newIdentifier),
                eq(testNp));
        verify(auditTrailService, times(1)).addAuditTrail(any(AuditTrail.class));
        verifyNoMoreInteractions(mercuryCompanyService, inttraCompanyService, complianceScreeningService,
                geographyService);
    }

    @Test(expected = IllegalArgumentException.class)
    public void createOrUpdateNetworkIdentifier_networkParticipantNotFound() {
        when(mercuryCompanyService.getNetworkParticipantById(999)).thenReturn(null);
        Identifier<NetworkParticipantIdentifierType> identifier = Identifier.<NetworkParticipantIdentifierType>builder()
                .parentId(999)
                .type(NetworkParticipantIdentifierType.scacCode)
                .value("SOME_SCAC")
                .build();
        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
        companyService.createOrUpdateNetworkIdentifier(inttraPrincipal, 999, identifier);
    }

    @Test
    public void getParentNetworkParticipant() {
        NetworkParticipant testNp = NetworkParticipant.builder().id(201).status("active").inttraCompanyId(802442)
                .build();
        NetworkParticipant parentNetworkParticipant = NetworkParticipant.builder().id(200).status("active")
                .inttraCompanyId(802441).build();
        when(mercuryCompanyService.getNetworkParticipantById(201)).thenReturn(testNp);
        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
        companyService.getParent(inttraPrincipal, 201);
        verify(mercuryCompanyService).getNetworkParticipantById(201);
        verify(mercuryCompanyService).getParentNetworkParticipant(201);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetParentNetworkParticipant() {
        NetworkParticipant testNp = NetworkParticipant.builder().id(201).status("inactive").inttraCompanyId(802442)
                .build();
        when(mercuryCompanyService.getNetworkParticipantById(201))
                .thenThrow(new IllegalArgumentException("Invalid networkparticipant id"));
        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
        companyService.getParent(inttraPrincipal, 201);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testUpsertParentCompany1() {
        User inttraAdminUser = User.builder().networkParticipantId(101).userId(100320).companyId(1000)
                .companyName("Inttra")
                .firstName("Test").surName("User")
                .entitlements(new HashSet<>(Arrays.asList("ContainerAllocationManagement", "Network", "Booking")))
                .roles(new HashSet<>(Arrays.asList(NETWORK_ADMIN_ROLE)))
                .build();
        NetworkParticipant testNp = NetworkParticipant.builder().id(201).inttraCompanyId(802442).build();
        testNp.setStatus("inactive");
        NetworkParticipant parentNetworkParticipant = NetworkParticipant.builder().id(180).inttraCompanyId(900395)
                .build();
        when(mercuryCompanyService.getActiveNetworkParticipantByIdOrThrow(201, "Invalid NetworkParticipant Id"))
                .thenThrow(new IllegalArgumentException("Invalid networkparticipant id"));
        when(mercuryCompanyService.getNetworkParticipantById(180)).thenReturn(parentNetworkParticipant);
        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
        companyService.updateParent(inttraAdminUser, 201, 180);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testUpsertParentCompany2() {
        User inttraAdminUser = User.builder().networkParticipantId(101).userId(100320).companyId(1000)
                .companyName("Inttra")
                .firstName("Test").surName("User")
                .entitlements(new HashSet<>(Arrays.asList("ContainerAllocationManagement", "Network", "Booking")))
                .roles(new HashSet<>(Arrays.asList(NETWORK_ADMIN_ROLE)))
                .build();
        NetworkParticipant testNp = NetworkParticipant.builder().id(201).inttraCompanyId(802442).build();
        NetworkParticipant parentNetworkParticipant = NetworkParticipant.builder().id(180).inttraCompanyId(900395)
                .build();
        parentNetworkParticipant.setStatus("inactive");
        when(mercuryCompanyService.getActiveNetworkParticipantByIdOrThrow(201, "Invalid NetworkParticipant Id"))
                .thenReturn(testNp);
        when(mercuryCompanyService.getActiveNetworkParticipantByIdOrThrow(180, "Invalid Parent Id"))
                .thenThrow(new IllegalArgumentException("Invalid Parent Id"));
        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
        companyService.updateParent(inttraAdminUser, 201, 180);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testUpsertParentCompany3() {
        User inttraAdminUser = User.builder().networkParticipantId(101).userId(100320).companyId(1000)
                .companyName("Inttra")
                .firstName("Test").surName("User")
                .entitlements(new HashSet<>(Arrays.asList("ContainerAllocationManagement", "Network", "Booking")))
                .roles(new HashSet<>(Arrays.asList(NETWORK_ADMIN_ROLE)))
                .build();
        NetworkParticipant testNp = NetworkParticipant.builder().id(201).build();
        NetworkParticipant parentNetworkParticipant = NetworkParticipant.builder().id(201).build();
        when(mercuryCompanyService.getActiveNetworkParticipantByIdOrThrow(201, "Invalid NetworkParticipant Id"))
                .thenReturn(testNp);
        when(mercuryCompanyService.getActiveNetworkParticipantByIdOrThrow(201, "Invalid Parent Id"))
                .thenReturn(parentNetworkParticipant);
        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
        companyService.updateParent(inttraAdminUser, 201, 201);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testUpsertParentCompany4() {
        User inttraAdminUser = User.builder().networkParticipantId(101).userId(100320).companyId(1000)
                .companyName("Inttra")
                .firstName("Test").surName("User")
                .entitlements(new HashSet<>(Arrays.asList("ContainerAllocationManagement", "Network", "Booking")))
                .roles(new HashSet<>(Arrays.asList(NETWORK_ADMIN_ROLE)))
                .build();
        NetworkParticipant testNp = NetworkParticipant.builder().id(201).inttraCompanyId(802442).status("active")
                .build();
        NetworkParticipant testPnp = NetworkParticipant.builder().id(200).inttraCompanyId(0).status("active").build();
        when(mercuryCompanyService.getActiveNetworkParticipantByIdOrThrow(201, "Invalid NetworkParticipant Id"))
                .thenReturn(testNp);
        when(mercuryCompanyService.getActiveNetworkParticipantByIdOrThrow(200, "Invalid Parent Id"))
                .thenReturn(testPnp);
        when(mercuryCompanyService.getParentNetworkParticipant(201)).thenReturn(Optional.ofNullable(testPnp));
        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
        companyService.updateParent(inttraAdminUser, 201, 200);
    }

    @Test()
    public void testUpsertParentCompany5() {
        User inttraAdminUser = User.builder().networkParticipantId(101).userId(100320).companyId(1000)
                .companyName("Inttra")
                .firstName("Test").surName("User")
                .entitlements(new HashSet<>(Arrays.asList("ContainerAllocationManagement", "Network", "Booking")))
                .roles(new HashSet<>(Arrays.asList(NETWORK_ADMIN_ROLE)))
                .build();
        NetworkParticipant testNp = NetworkParticipant.builder().id(200).inttraCompanyId(802441).status("active")
                .globalParentId(120).build();
        NetworkParticipant testNp1 = NetworkParticipant.builder().id(201).inttraCompanyId(802442).status("active")
                .build();
        NetworkParticipant parentNetworkParticipant = NetworkParticipant.builder().id(180).inttraCompanyId(900395)
                .status("active").build();
        NetworkParticipant pNp = NetworkParticipant.builder().id(120).inttraCompanyId(800000).status("inactive")
                .build();
        ParticipantHierarchy ph = ParticipantHierarchy.builder()
                .parentNetworkParticipantId(200)
                .parentInttraCompanyId(802441)
                .childInttraCompanyId(802442)
                .childNetworkParticipantId(201)
                .companyLevel(1).build();
        List<ParticipantHierarchy> participantHierarchyList1 = new ArrayList<>();
        participantHierarchyList1.add(ph);
        ParticipantHierarchy ph1 = ParticipantHierarchy.builder()
                .parentNetworkParticipantId(120)
                .parentInttraCompanyId(800000)
                .childInttraCompanyId(802441)
                .childNetworkParticipantId(200)
                .companyLevel(1).build();
        List<ParticipantHierarchy> participantHierarchyList = new ArrayList<>();
        participantHierarchyList.add(ph1);

        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
        when(mercuryCompanyService.getActiveNetworkParticipantByIdOrThrow(200, "Invalid NetworkParticipant Id"))
                .thenReturn(testNp);
        when(mercuryCompanyService.getActiveNetworkParticipantByIdOrThrow(180, "Invalid Parent Id"))
                .thenReturn(parentNetworkParticipant);
        when(mercuryCompanyService.getParentNetworkParticipant(200)).thenReturn(Optional.ofNullable(testNp1));
        when(mercuryCompanyService.getParticipantHierarchy(200, 1)).thenReturn(ph1);
        when(mercuryCompanyService.getNetworkParticipantById(201)).thenReturn(testNp1);
        when(mercuryCompanyService.getNetworkParticipantById(120)).thenReturn(pNp);
        when(mercuryCompanyService.getNetworkParticipantById(200)).thenReturn(testNp);
        when(mercuryCompanyService.getNetworkParticipantByInttraCompanyId(String.valueOf(802441))).thenReturn(testNp);
        when(mercuryCompanyService.getAllChildren(200)).thenReturn(participantHierarchyList1);
        when(mercuryCompanyService.getAllParents(802441)).thenReturn(participantHierarchyList);
        mercuryCompanyService.updateGlobalParent(200, 120);

        companyService.updateParent(inttraAdminUser, 200, 180);
    }

    @Test()
    public void testRemoveParentNetworkParticipant() throws IllegalAccessException {
        NetworkParticipant testNp = NetworkParticipant.builder().id(201).inttraCompanyId(802442).build();
        NetworkParticipant testPnp = NetworkParticipant.builder().id(200).inttraCompanyId(802441).build();
        NetworkParticipant parentNetworkParticipant = NetworkParticipant.builder().id(180).inttraCompanyId(900395)
                .build();
        ParticipantHierarchy ph = ParticipantHierarchy.builder()
                .parentNetworkParticipantId(200)
                .parentInttraCompanyId(802441)
                .childInttraCompanyId(802442)
                .childNetworkParticipantId(201)
                .companyLevel(1).build();
        ParticipantHierarchy ph1 = ParticipantHierarchy.builder()
                .parentNetworkParticipantId(200)
                .parentInttraCompanyId(802441)
                .childInttraCompanyId(900395)
                .childNetworkParticipantId(180)
                .companyLevel(1).build();
        List<ParticipantHierarchy> participantHierarchyList = new ArrayList<>();
        participantHierarchyList.add(ph);
        participantHierarchyList.add(ph1);
        when(mercuryCompanyService.getNetworkParticipantById(201)).thenReturn(testNp);
        when(mercuryCompanyService.getActiveNetworkParticipantByIdOrThrow(200, "Invalid NetworkParticipantId"))
                .thenReturn(testPnp);
        when(mercuryCompanyService.getNetworkParticipantById(200)).thenReturn(testPnp);
        when(mercuryCompanyService.getNetworkParticipantById(180)).thenReturn(parentNetworkParticipant);
        when(mercuryCompanyService.getParentNetworkParticipant(201)).thenReturn(Optional.ofNullable(testPnp));
        when(mercuryCompanyService.getAllChildren(200)).thenReturn(participantHierarchyList);
        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
        companyService.removeParent(inttraPrincipal, 200);
    }

    /**
     * Government TaxId will be updated in both Networks and Legacy
     */
    @Test
    public void createOrUpdateNetworkIdentifier_governmentTaxtId() {
        NetworkParticipant testNp = NetworkParticipant.builder().id(101).inttraCompanyId(802441).build();
        when(mercuryCompanyService.getNetworkParticipantById(101)).thenReturn(testNp);
        Identifier<NetworkParticipantIdentifierType> identifier = Identifier.<NetworkParticipantIdentifierType>builder()
                .parentId(101)
                .type(NetworkParticipantIdentifierType.governmentTaxId)
                .value("1292SSAS91192")
                .build();
        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
        companyService.createOrUpdateNetworkIdentifier(inttraPrincipal, 101, identifier);
        verify(mercuryCompanyService, times(2)).getNetworkParticipantById(eq(101));
        verify(mercuryCompanyService, times(1)).getLoggedInUserNetworkParticipantSupplier(eq(inttraPrincipal));
        verify(mercuryCompanyService, times(1)).getIdentifier(eq(101),
                eq(NetworkParticipantIdentifierType.governmentTaxId));
        verify(mercuryCompanyService, times(1)).upsertNetworkIdentifier(eq(inttraPrincipal), eq(identifier),
                eq(testNp));
        verify(inttraCompanyService, times(1)).updateGovernmentTaxId(eq(inttraPrincipal), eq(identifier.getValue()),
                eq(802441));
        verifyNoMoreInteractions(mercuryCompanyService, inttraCompanyService, complianceScreeningService,
                geographyService);
    }

    /**
     * COMPANY_USER_ADMIN can update governmentTaxId for own company
     */
    @Test
    public void createOrUpdateNetworkIdentifier_companyAdmin_governmentTaxId_ownCompany() {
        User companyAdmin = User.builder().userId(200).networkParticipantId(101).companyId(802441)
                .roles(new HashSet<>(Arrays.asList(COMPANY_USER_ADMIN_ROLE)))
                .build();

        NetworkParticipant loggedInUserNp = NetworkParticipant.builder().id(101).inttraCompanyId(802441).build();
        NetworkParticipant testNp = NetworkParticipant.builder().id(101).inttraCompanyId(802441).build();

        when(mercuryCompanyService.getLoggedInUserNetworkParticipantSupplier(eq(companyAdmin)))
                .thenReturn(() -> Optional.of(loggedInUserNp));
        when(mercuryCompanyService.getNetworkParticipantById(101)).thenReturn(testNp);

        Identifier<NetworkParticipantIdentifierType> identifier = Identifier.<NetworkParticipantIdentifierType>builder()
                .parentId(101)
                .type(NetworkParticipantIdentifierType.governmentTaxId)
                .value("TAX123")
                .build();

        companyService.createOrUpdateNetworkIdentifier(companyAdmin, 101, identifier);

        verify(mercuryCompanyService, times(1)).upsertNetworkIdentifier(eq(companyAdmin), eq(identifier), eq(testNp));
        verify(inttraCompanyService, times(1)).updateGovernmentTaxId(eq(companyAdmin), eq("TAX123"), eq(802441));
    }

    /**
     * COMPANY_USER_ADMIN can update governmentTaxId for child company (parent-child relationship)
     */
    @Test
    public void createOrUpdateNetworkIdentifier_companyAdmin_governmentTaxId_childCompany() {
        User companyAdmin = User.builder().userId(200).networkParticipantId(100).companyId(802440)
                .roles(new HashSet<>(Arrays.asList(COMPANY_USER_ADMIN_ROLE)))
                .build();

        NetworkParticipant loggedInUserNp = NetworkParticipant.builder().id(100).inttraCompanyId(802440).build();
        NetworkParticipant childNp = NetworkParticipant.builder().id(101).inttraCompanyId(802441).build();

        when(mercuryCompanyService.getLoggedInUserNetworkParticipantSupplier(eq(companyAdmin)))
                .thenReturn(() -> Optional.of(loggedInUserNp));
        when(mercuryCompanyService.getNetworkParticipantById(101)).thenReturn(childNp);
        when(mercuryCompanyService.checkIfParentChildRelationshipExists(100, 101)).thenReturn(true);

        Identifier<NetworkParticipantIdentifierType> identifier = Identifier.<NetworkParticipantIdentifierType>builder()
                .parentId(101)
                .type(NetworkParticipantIdentifierType.governmentTaxId)
                .value("CHILD_TAX123")
                .build();

        companyService.createOrUpdateNetworkIdentifier(companyAdmin, 101, identifier);

        verify(mercuryCompanyService, times(1)).upsertNetworkIdentifier(eq(companyAdmin), eq(identifier), eq(childNp));
        verify(inttraCompanyService, times(1)).updateGovernmentTaxId(eq(companyAdmin), eq("CHILD_TAX123"), eq(802441));
    }

    /**
     * COMPANY_USER_ADMIN cannot update non-governmentTaxId identifier types
     */
    @Test(expected = ForbiddenException.class)
    public void createOrUpdateNetworkIdentifier_companyAdmin_nonGovernmentTaxId_forbidden() {
        User companyAdmin = User.builder().userId(200).networkParticipantId(101).companyId(802441)
                .roles(new HashSet<>(Arrays.asList(COMPANY_USER_ADMIN_ROLE)))
                .build();

        NetworkParticipant loggedInUserNp = NetworkParticipant.builder().id(101).inttraCompanyId(802441).build();
        NetworkParticipant testNp = NetworkParticipant.builder().id(101).inttraCompanyId(802441).build();

        when(mercuryCompanyService.getLoggedInUserNetworkParticipantSupplier(eq(companyAdmin)))
                .thenReturn(() -> Optional.of(loggedInUserNp));
        when(mercuryCompanyService.getNetworkParticipantById(101)).thenReturn(testNp);

        Identifier<NetworkParticipantIdentifierType> identifier = Identifier.<NetworkParticipantIdentifierType>builder()
                .parentId(101)
                .type(NetworkParticipantIdentifierType.scacCode)
                .value("SCAC123")
                .build();

        companyService.createOrUpdateNetworkIdentifier(companyAdmin, 101, identifier);
    }

    /**
     * COMPANY_USER_ADMIN cannot update identifier for unrelated company (no parent-child relationship)
     */
    @Test(expected = ForbiddenException.class)
    public void createOrUpdateNetworkIdentifier_companyAdmin_unrelatedCompany_forbidden() {
        User companyAdmin = User.builder().userId(200).networkParticipantId(100).companyId(802440)
                .roles(new HashSet<>(Arrays.asList(COMPANY_USER_ADMIN_ROLE)))
                .build();

        NetworkParticipant loggedInUserNp = NetworkParticipant.builder().id(100).inttraCompanyId(802440).build();
        NetworkParticipant unrelatedNp = NetworkParticipant.builder().id(999).inttraCompanyId(999999).build();

        when(mercuryCompanyService.getLoggedInUserNetworkParticipantSupplier(eq(companyAdmin)))
                .thenReturn(() -> Optional.of(loggedInUserNp));
        when(mercuryCompanyService.getNetworkParticipantById(999)).thenReturn(unrelatedNp);
        when(mercuryCompanyService.checkIfParentChildRelationshipExists(100, 999)).thenReturn(false);

        Identifier<NetworkParticipantIdentifierType> identifier = Identifier.<NetworkParticipantIdentifierType>builder()
                .parentId(999)
                .type(NetworkParticipantIdentifierType.governmentTaxId)
                .value("TAX_UNRELATED")
                .build();

        companyService.createOrUpdateNetworkIdentifier(companyAdmin, 999, identifier);
    }

    @Test()
    public void updateCompanyNameWithINTTRA_ADMIN() {
        User inttraAdminUser = User.builder().networkParticipantId(101).userId(100320).companyId(1000)
                .companyName("Inttra")
                .firstName("Test").surName("User")
                .entitlements(new HashSet<>(Arrays.asList("ContainerAllocationManagement", "Network", "Booking")))
                .roles(new HashSet<>(Arrays.asList(NETWORK_ADMIN_ROLE)))
                .build();
        NetworkParticipant testNp = NetworkParticipant.builder().id(101).name("Test Company Name")
                .inttraCompanyId(802441).build();
        NetworkParticipant testCompanyUpdated = JsonSupport.deepCopy(testNp);
        testCompanyUpdated.setName("Test CompanyName Updated");

        when(mercuryCompanyService.getLoggedInUserNetworkParticipantSupplier(inttraAdminUser))
                .thenReturn(() -> Optional.ofNullable(testNp));
        when(mercuryCompanyService.getNetworkParticipantById(101)).thenReturn(testNp);
        testCompanyNameUpdate(inttraAdminUser, testCompanyUpdated, false);
    }

    @Test()
    public void updateCompanyNameWith_CompanyAdmin() {
        User adminFromSameCompany = User.builder().networkParticipantId(101).userId(101).companyId(802441)
                .companyName("Inttra")
                .firstName("Test").surName("User")
                .entitlements(new HashSet<>(Arrays.asList("ContainerAllocationManagement", "Network", "Booking")))
                .roles(new HashSet<>(Arrays.asList(COMPANY_USER_ADMIN_ROLE)))
                .build();
        NetworkParticipant testNp = NetworkParticipant.builder().id(101).name("Test Company Name")
                .inttraCompanyId(802441).build();
        NetworkParticipant testCompanyUpdated = JsonSupport.deepCopy(testNp);
        testCompanyUpdated.setName("Test CompanyName Updated");

        when(mercuryCompanyService.getNetworkParticipantById(101)).thenReturn(testNp);
        when(mercuryCompanyService.getLoggedInUserNetworkParticipantSupplier(adminFromSameCompany))
                .thenReturn(() -> Optional.ofNullable(testNp));
        testCompanyNameUpdate(adminFromSameCompany, testCompanyUpdated, true);
    }

    @Test(expected = WebApplicationException.class)
    public void updateCompanyNameWith_CompanyAdmin_Of_DifferentCompany() {
        User adminFromDifferentCompany = User.builder().userId(102).networkParticipantId(1029).companyId(802442)
                .companyName("Inttra")
                .firstName("Test").surName("User")
                .entitlements(new HashSet<>(Arrays.asList("ContainerAllocationManagement", "Network", "Booking")))
                .roles(new HashSet<>(Arrays.asList(COMPANY_USER_ADMIN_ROLE)))
                .build();
        NetworkParticipant testNp = NetworkParticipant.builder().id(101).name("Test Company Name")
                .inttraCompanyId(802441).build();
        NetworkParticipant testCompanyUpdated = JsonSupport.deepCopy(testNp);
        testCompanyUpdated.setName("Test CompanyName Updated");

        NetworkParticipant userNp = NetworkParticipant.builder().id(1209).inttraCompanyId(802442).name("TestCompany")
                .build();
        when(mercuryCompanyService.getLoggedInUserNetworkParticipantSupplier(adminFromDifferentCompany))
                .thenReturn(() -> Optional.ofNullable(userNp));
        when(mercuryCompanyService.getNetworkParticipantById(101)).thenReturn(testNp);
        testCompanyNameUpdate(adminFromDifferentCompany, testCompanyUpdated, false);
    }

    private void testCompanyNameUpdate(InttraPrincipal loggedInUser, NetworkParticipant testCompanyUpdated,
            boolean matchCompanyRelationship) {
        companyService.updateCompanyName(testCompanyUpdated, loggedInUser, true);
        verify(mercuryCompanyService, times(1)).getNetworkParticipantById(testCompanyUpdated.getId());
        verify(mercuryCompanyService, times(1)).updateCompanyName(any(NetworkParticipant.class));
        verify(inttraCompanyService, times(1)).updateCompanyName(any(NetworkParticipant.class), eq(loggedInUser));
        verify(mercuryCompanyService, times(1)).getLoggedInUserNetworkParticipantSupplier(loggedInUser);
        verify(mercuryCompanyService, atMost(1)).checkIfParentChildRelationshipExists(
                loggedInUser.getNetworkParticipantId(), testCompanyUpdated.getId());
        verifyNoMoreInteractions(mercuryCompanyService, inttraCompanyService);
    }

    @Test()
    public void updateCompanyNameEx1() {
        User adminFromSameCompany = User.builder().userId(101).networkParticipantId(101).companyId(802441)
                .companyName("Inttra")
                .firstName("Test").surName("User")
                .entitlements(new HashSet<>(Arrays.asList("ContainerAllocationManagement", "Network", "Booking")))
                .roles(new HashSet<>(Arrays.asList(COMPANY_USER_ADMIN_ROLE)))
                .build();
        NetworkFunction networkFunction = NetworkFunction.builder().functionCode(NetworkFunctionCodeType.Carrier_VO)
                .build();
        NetworkFunction networkFunction1 = NetworkFunction.builder().functionCode(NetworkFunctionCodeType.Carrier_NVO)
                .build();
        List<NetworkFunction> networkFunctionList = new ArrayList<>();
        networkFunctionList.add(networkFunction);
        networkFunctionList.add(networkFunction1);

        NetworkParticipant testNp = NetworkParticipant.builder().id(101).name("Test Company Name")
                .inttraCompanyId(802441).networkFunction(networkFunctionList).build();
        NetworkParticipant testCompanyUpdated = JsonSupport.deepCopy(testNp);
        testCompanyUpdated.setName("Test CompanyName Updated");
        when(mercuryCompanyService.getLoggedInUserNetworkParticipantSupplier(adminFromSameCompany))
                .thenReturn(() -> Optional.ofNullable(testNp));
        when(mercuryCompanyService.getNetworkParticipantById(101)).thenReturn(testNp);
        companyService.updateCompanyName(testCompanyUpdated, adminFromSameCompany, true);
    }

    @Test()
    public void updateCompanyAddressWithINTTRA_ADMIN() {
        User inttraAdminUser = User.builder().userId(100320).networkParticipantId(119).companyId(1000)
                .companyName("Inttra")
                .firstName("Test").surName("User")
                .entitlements(new HashSet<>(Arrays.asList("ContainerAllocationManagement", "Network", "Booking")))
                .roles(new HashSet<>(Arrays.asList(NETWORK_ADMIN_ROLE)))
                .build();
        NetworkParticipant userNp = NetworkParticipant.builder().id(119).inttraCompanyId(1000).name("Inttra").build();
        when(mercuryCompanyService.getLoggedInUserNetworkParticipantSupplier(eq(inttraAdminUser)))
                .thenReturn(() -> Optional.ofNullable(userNp));
        testCompanyAddressUpdate(inttraAdminUser, false);
    }

    @Test()
    public void updateCompanyAddressWith_CompanyAdmin() {
        User adminFromSameCompany = User.builder().userId(100320).networkParticipantId(1209).companyId(802442)
                .companyName("TestCompany")
                .firstName("Test").surName("User")
                .entitlements(new HashSet<>(Arrays.asList("ContainerAllocationManagement", "Network", "Booking")))
                .roles(new HashSet<>(Arrays.asList(COMPANY_USER_ADMIN_ROLE)))
                .build();
        NetworkParticipant userNp = NetworkParticipant.builder().id(1209).inttraCompanyId(802442).name("TestCompany")
                .build();
        when(mercuryCompanyService.getLoggedInUserNetworkParticipantSupplier(eq(adminFromSameCompany)))
                .thenReturn(() -> Optional.ofNullable(userNp));
        testCompanyAddressUpdate(adminFromSameCompany, true);
    }

    @Test(expected = WebApplicationException.class)
    public void updateCompanyAddressWith_CompanyAdmin_Of_DifferentCompany() {
        User adminFromDifferentCompany = User.builder().userId(100320).networkParticipantId(1209).companyId(802442)
                .companyName("TestCompany")
                .firstName("Test").surName("User")
                .entitlements(new HashSet<>(Arrays.asList("ContainerAllocationManagement", "Network", "Booking")))
                .roles(new HashSet<>(Arrays.asList(COMPANY_USER_ADMIN_ROLE)))
                .build();
        NetworkParticipant userNp = NetworkParticipant.builder().id(1209).inttraCompanyId(802442).name("TestCompany")
                .build();
        when(mercuryCompanyService.getLoggedInUserNetworkParticipantSupplier(eq(adminFromDifferentCompany)))
                .thenReturn(() -> Optional.ofNullable(userNp));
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

        NetworkParticipant testNp = NetworkParticipant.builder().id(101).name("Test Company Name")
                .inttraCompanyId(802441)
                .address(Arrays.asList(currentAddress))
                .build();
        when(mercuryCompanyService.getNetworkParticipantById(testNp.getId())).thenReturn(testNp);
        when(mercuryCompanyService.checkIfParentChildRelationshipExists(loggedInUser.getNetworkParticipantId(),
                testNp.getId())).thenReturn(matchCompanyRelationship);
        companyService.updateCompanyAddress(newAddress, testNp.getId(), loggedInUser, true);
        verify(mercuryCompanyService, times(1)).getNetworkParticipantById(testNp.getId());
        verify(mercuryCompanyService, times(1)).updateCompanyAddress(eq(newAddress), eq(testNp.getId()));
        verify(mercuryCompanyService, times(1)).getLoggedInUserNetworkParticipantSupplier(loggedInUser);
        verify(mercuryCompanyService, atMost(1))
                .checkIfParentChildRelationshipExists(loggedInUser.getNetworkParticipantId(), testNp.getId());
        verify(inttraCompanyService, times(1)).updateCompanyAddress(eq(newAddress), any(Integer.class));
        verifyNoMoreInteractions(mercuryCompanyService, inttraCompanyService);
    }
//
//    @Test
//    public void testRemoveParent_deletesUserCompanyLinks() throws IllegalAccessException {
//        // Given
//        User inttraAdminUser = User.builder().networkParticipantId(119).userId(100320).companyId(1000)
//                .roles(new HashSet<>(Arrays.asList(NETWORK_ADMIN_ROLE)))
//                .build();
//
//        NetworkParticipant networkParticipant = NetworkParticipant.builder().id(201).inttraCompanyId(802442).status("active").globalParentId(100).build();
//        when(mercuryCompanyService.getActiveNetworkParticipantByIdOrThrow(201, "Invalid NetworkParticipantId")).thenReturn(networkParticipant);
//        when(mercuryCompanyService.getNetworkParticipantById(201)).thenReturn(networkParticipant);
//
//        int parentInttraCompanyId = 802441;
//        when(mercuryCompanyService.getFirstParent(networkParticipant.getInttraCompanyId())).thenReturn(parentInttraCompanyId);
//
//        UserCompany uc1 = new UserCompany();
//        uc1.setId(1);
//        uc1.setUserId(101);
//        UserCompany uc2 = new UserCompany();
//        uc2.setId(2);
//        uc2.setUserId(102);
//        List<UserCompany> userCompanies = Arrays.asList(uc1, uc2);
//        when(userService.getLinkedUsersForInttraCompanyId(parentInttraCompanyId)).thenReturn(userCompanies);
//
//        ParticipantHierarchy childHierarchy = ParticipantHierarchy.builder().childInttraCompanyId(802443).childNetworkParticipantId(202).build();
//        when(mercuryCompanyService.getAllChildren(networkParticipant.getId())).thenReturn(Arrays.asList(childHierarchy));
//
//        when(userService.getPreferredOneUserDetails(101)).thenReturn(802442); // This one should be deleted
//        when(userService.getPreferredOneUserDetails(102)).thenReturn(999999); // This one should NOT be deleted
//
//        // Mock getAllParents to return empty list
//        when(mercuryCompanyService.getAllParents(networkParticipant.getInttraCompanyId())).thenReturn(Collections.emptyList());
//
//        // Mock getNetworkParticipantById for child
//        NetworkParticipant childNp = NetworkParticipant.builder().id(202).inttraCompanyId(802443).globalParentId(100).build();
//        when(mercuryCompanyService.getNetworkParticipantById(202)).thenReturn(childNp);
//
//        // When
//        companyService.removeParent(inttraAdminUser, 201);
//
//        // Then
//        verify(userService).deleteUserCompanyById(1);
//        verify(userService, times(0)).deleteUserCompanyById(2);
//    }



}