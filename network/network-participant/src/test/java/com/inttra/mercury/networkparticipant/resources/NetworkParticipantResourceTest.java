package com.inttra.mercury.networkparticipant.resources;

import com.inttra.mercury.audittrail.model.AuditTrail;
import com.inttra.mercury.audittrail.model.AuditTrails;
import com.inttra.mercury.audittrail.model.EntityType;
import com.inttra.mercury.audittrail.service.AuditTrailService;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.base.IntegrationTest;
import com.inttra.mercury.base.NetworkParticipantIntegrationTestBase;
import com.inttra.mercury.integrationprofile.model.IntegrationProfile;
import com.inttra.mercury.integrationprofile.model.IntegrationProfileAttribute;
import com.inttra.mercury.integrationprofile.resources.IntegrationProfileResource;
import com.inttra.mercury.model.Identifier;
import com.inttra.mercury.networkparticipant.model.Address;
import com.inttra.mercury.networkparticipant.model.Contact;
import com.inttra.mercury.networkparticipant.model.Entitlement;
import com.inttra.mercury.networkparticipant.model.IdentifierType;
import com.inttra.mercury.networkparticipant.model.ModuleType;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.model.NetworkParticipantIdentifierType;
import com.inttra.mercury.networkparticipant.model.NetworkParticipantSearchAttributes;
import com.inttra.mercury.networkparticipant.model.ParticipantModule;
import com.inttra.mercury.networkparticipant.model.SubModuleEntitlement;
import com.inttra.mercury.networkparticipant.service.NetworkParticipantService;
import org.junit.AfterClass;
import org.junit.Assert;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.experimental.categories.Category;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.SecurityContext;
import java.sql.Date;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Test for Network Participant Resource
 * Created by rnd001 on 2/23/2017.
 * Extends NetworkParticipantIntegrationTestBase for shared database instance
 * optimization.
 */
@Category(IntegrationTest.class)
public class NetworkParticipantResourceTest extends NetworkParticipantIntegrationTestBase {

    private static NetworkParticipantResource instance;
    private static IntegrationProfileResource ipResource;
    private static AuditTrailService auditTrailService;

    private static List<Integer> npIds = null;

    private static SecurityContext securityContext = null;

    @BeforeClass
    public static void before() {
        instance = getInstance(NetworkParticipantResource.class);
        ipResource = getInstance(IntegrationProfileResource.class);
        auditTrailService = getInstance(AuditTrailService.class);
        ipResource.addIntegrationProfile(IntegrationProfile.builder().networkParticipantId(200)
                .integrationProfileAttributes(Collections.singletonList(IntegrationProfileAttribute.builder()
                        .code("ediId")
                        .value("CA2000").build()))
                .build());
        ipResource.addIntegrationProfile(IntegrationProfile.builder().networkParticipantId(200)
                .integrationProfileAttributes(Collections.singletonList(IntegrationProfileAttribute.builder()
                        .code("mftId")
                        .value("ftpId").build()))
                .build());
        npIds = new ArrayList<>();
        securityContext = mock(SecurityContext.class);
        when(securityContext.getUserPrincipal()).thenReturn(User.builder().userId(123098).build());
    }

    @AfterClass
    public static void after() {
        for (Integer npId : npIds) {
            instance.deleteNetworkParticipant(npId);
        }
    }

    @Test
    public void getNetworkParticipant() throws Exception {
        when(securityContext.isUserInRole("NETWORK_ADMIN")).thenReturn(true);
        NetworkParticipant networkParticipant = instance.addNetworkParticipant(securityContext,
                buildNetworkParticipant("Get Test", true));
        npIds.add(networkParticipant.getId());
        List<NetworkParticipant> participants = instance.getNetworkParticipant(null, networkParticipant.getName(),
                null, null, null, null, null, false, false, null, null, null, null);
        NetworkParticipant actualNetworkParticipant = participants.get(0);
        assertEquals(networkParticipant.getId(), actualNetworkParticipant.getId());
        assertEquals(networkParticipant.getName(), actualNetworkParticipant.getName());
        assertTrue(networkParticipant.isRegistered());
    }

    @Test
    public void getNetworkParticipant_Registered() throws Exception {
        when(securityContext.isUserInRole("NETWORK_ADMIN")).thenReturn(true);
        NetworkParticipant np1 = instance.addNetworkParticipant(securityContext,
                buildNetworkParticipant("Participant Unregistered", false));
        NetworkParticipant np2 = instance.addNetworkParticipant(securityContext,
                buildNetworkParticipant("Participant Registered", true));

        npIds.add(np1.getId());
        npIds.add(np2.getId());

        List<NetworkParticipant> participants = instance.getNetworkParticipant(null, "Participant%",
                null, null, null, null, null, false, false, null, null, null, null);
        NetworkParticipant actualNetworkParticipant = participants.get(0);
        assertEquals(np2.getId(), actualNetworkParticipant.getId());
        assertEquals(np2.getName(), actualNetworkParticipant.getName());
        assertTrue(actualNetworkParticipant.isRegistered());
    }

    @Test
    public void getAllNetworkParticipant() throws Exception {
        when(securityContext.isUserInRole("NETWORK_ADMIN")).thenReturn(true);
        NetworkParticipant networkParticipant = instance.addNetworkParticipant(securityContext,
                buildNetworkParticipant("Jeff Corporation", true));
        npIds.add(networkParticipant.getId());
        try {
            List<NetworkParticipant> allNetworkParticipants = instance.getNetworkParticipant(null, null, null,
                    null, null, null, null, false, false, null, null, null, null);
        } catch (WebApplicationException wae) {
            assertTrue(true);
        }

    }

    @Test
    public void testRoleforRegisteredFlag() throws Exception {
        when(securityContext.isUserInRole("NETWORK_ADMIN")).thenReturn(false);
        try {
            NetworkParticipant networkParticipant = instance.addNetworkParticipant(securityContext,
                    buildNetworkParticipant("Jeff Corporation", true));
            npIds.add(networkParticipant.getId());
        } catch (WebApplicationException wae) {
            assertEquals(403, wae.getResponse().getStatus());
        }
    }

    @Test
    public void addNetworkParticipant() throws Exception {
        when(securityContext.isUserInRole("NETWORK_ADMIN")).thenReturn(true);
        NetworkParticipant participant = buildNetworkParticipant("Jeff Corporation", false);

        final NetworkParticipant networkParticipant = instance.addNetworkParticipant(securityContext, participant);
        npIds.add(networkParticipant.getId());
        assertEquals(participant.getName(), networkParticipant.getName());
    }

    @Test
    public void deleteNetworkParticipant() throws Exception {
        when(securityContext.isUserInRole("NETWORK_ADMIN")).thenReturn(true);
        NetworkParticipant networkParticipant = instance.addNetworkParticipant(securityContext,
                buildNetworkParticipant("Jeff Corporation", false));
        instance.deleteNetworkParticipant(networkParticipant.getId());
    }

    @Test
    public void updateNetworkParticipant() throws Exception {
        when(securityContext.isUserInRole("NETWORK_ADMIN")).thenReturn(true);
        NetworkParticipant networkParticipant = instance.addNetworkParticipant(securityContext,
                buildNetworkParticipant("Jeff Corporation", false));
        npIds.add(networkParticipant.getId());
        networkParticipant.setName("Sample Update");
        NetworkParticipant networkParticipant1 = instance.updateNetworkParticipant(securityContext, networkParticipant,
                networkParticipant.getId());
        assertEquals("Sample Update", networkParticipant1.getName());
    }

    @Test
    public void participantsTreeTest() {
        // given
        final int inttraCompanyId = 1000;
        final int globalParentId = 2000;
        final String name = "ABC";
        NetworkParticipantService networkParticipantService = mock(NetworkParticipantService.class);
        NetworkParticipant networkParticipant = new NetworkParticipant();
        networkParticipant.setGlobalParentId(globalParentId);
        given(networkParticipantService.findNetworkParticipant(inttraCompanyId))
                .willReturn(Optional.of(networkParticipant));
        given(networkParticipantService.searchNetworkParticipant(any(NetworkParticipantSearchAttributes.class)))
                .willReturn(new ArrayList<>());
        SecurityContext securityContext = mock(SecurityContext.class);
        final User user = new User();
        user.setCompanyId(inttraCompanyId);
        given(securityContext.getUserPrincipal()).willReturn(user);

        // when
        List<NetworkParticipant> participantsTree = new NetworkParticipantResource(networkParticipantService)
                .getParticipantsTree(securityContext, name, null);

        // then
        assertThat(participantsTree).isEmpty();
        verify(networkParticipantService).findNetworkParticipant(inttraCompanyId);
        String namePattern = name + "%";
        verify(networkParticipantService).searchNetworkParticipant(any(NetworkParticipantSearchAttributes.class));
    }

    @Test
    public void participantsTreeTestWithInttraCompanyId() {
        // given
        final int inttraCompanyId = 1000;
        final int globalParentId = 2000;
        final String name = "ABC";
        NetworkParticipantService networkParticipantService = mock(NetworkParticipantService.class);
        NetworkParticipant networkParticipant = new NetworkParticipant();
        networkParticipant.setGlobalParentId(globalParentId);
        given(networkParticipantService.findNetworkParticipant(inttraCompanyId))
                .willReturn(Optional.of(networkParticipant));
        given(networkParticipantService.searchNetworkParticipant(any(NetworkParticipantSearchAttributes.class)))
                .willReturn(new ArrayList<>());
        SecurityContext securityContext = mock(SecurityContext.class);
        final User user = new User();
        user.setCompanyId(inttraCompanyId);
        given(securityContext.getUserPrincipal()).willReturn(user);

        // when
        List<NetworkParticipant> participantsTree = new NetworkParticipantResource(networkParticipantService)
                .getParticipantsTree(securityContext, name, 1000);

        // then
        assertThat(participantsTree).isEmpty();
        verify(networkParticipantService).findNetworkParticipant(inttraCompanyId);
        String namePattern = name + "%";
        verify(networkParticipantService).searchNetworkParticipant(any(NetworkParticipantSearchAttributes.class));
    }

    private NetworkParticipant buildNetworkParticipant(String name, boolean registered) {
        Address address = Address.builder().city("Parsippany").subdivision("New Jersey").country("United States")
                .type(Address.AddressType.Primary).build();
        List<Address> addresses = new ArrayList<>();
        addresses.add(address);

        Contact contact = Contact.builder().firstName("firstName").surname("surName").emailAddress("a@b.com")
                .department("Shipping")
                .fax("+1 111 111 1111").primaryPhone("+1 111 111 1111").mobilePhone("+1 111 111 1111")
                .preferredLanguage("English")
                .lastModifiedBy("Admin").build();

        Identifier<NetworkParticipantIdentifierType> networkParticipantIdentifierTypeIdentifier = new Identifier<NetworkParticipantIdentifierType>();
        networkParticipantIdentifierTypeIdentifier.setType(NetworkParticipantIdentifierType.inttraCompanyId);
        networkParticipantIdentifierTypeIdentifier.setLastModifiedBy("Jeffrey Getzin");
        networkParticipantIdentifierTypeIdentifier.setValue("123489");
        networkParticipantIdentifierTypeIdentifier.setEffectiveFromUtc(Date.from(Instant.now()));

        List<Identifier<NetworkParticipantIdentifierType>> identifiers = new ArrayList<>();
        identifiers.add(networkParticipantIdentifierTypeIdentifier);

        NetworkParticipant networkParticipant = new NetworkParticipant();
        networkParticipant.setName(name);
        networkParticipant.setAddress(addresses);
        networkParticipant.setContact(contact);
        networkParticipant.setIdentifier(identifiers);
        networkParticipant.setRegistered(registered);

        return networkParticipant;
    }

    @Test
    public void migrateModule() {
        NetworkParticipant networkParticipant = instance.migrateModule(120,
                ParticipantModule.builder().module("Booking").migrated(1).build());
        Assert.assertEquals(1, networkParticipant.getModuleStatus().size());
        Assert.assertEquals("Booking", networkParticipant.getModuleStatus().get(0).getModule());
        Assert.assertEquals(1, networkParticipant.getModuleStatus().get(0).getMigrated());

        NetworkParticipant networkParticipant1 = instance.migrateModule(120,
                ParticipantModule.builder().module("Booking").migrated(2).build());
        Assert.assertEquals(1, networkParticipant1.getModuleStatus().size());
        Assert.assertEquals("Booking", networkParticipant1.getModuleStatus().get(0).getModule());
        Assert.assertEquals(2, networkParticipant1.getModuleStatus().get(0).getMigrated());

        NetworkParticipant networkParticipant2 = instance.unmigrateModule(120,
                ParticipantModule.builder().module("Booking").build());
        Assert.assertEquals(0, networkParticipant2.getModuleStatus().size());

        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.DAY_OF_YEAR, 10);

        NetworkParticipant networkParticipant3 = instance.migrateModule(120,
                ParticipantModule.builder().module("Booking").migrated(3).migratedDate(calendar.getTime()).build());
        Assert.assertEquals(1, networkParticipant3.getModuleStatus().size());
        Assert.assertEquals("Booking", networkParticipant3.getModuleStatus().get(0).getModule());
        Assert.assertEquals(3, networkParticipant3.getModuleStatus().get(0).getMigrated());

    }

    @Test
    public void migrateModuleNegativeScenarios() {
        try {
            instance.migrateModule(120, ParticipantModule.builder().module("Book").build());
            Assert.assertTrue(false);
        } catch (WebApplicationException wae) {
            Assert.assertTrue(true);
        }

        try {
            instance.migrateModule(4235345, ParticipantModule.builder().module("Booking").build());
            Assert.assertTrue(false);
        } catch (WebApplicationException wae) {
            Assert.assertTrue(true);
        }

        try {
            instance.unmigrateModule(120, ParticipantModule.builder().module("Book").build());
            Assert.assertTrue(false);
        } catch (WebApplicationException wae) {
            Assert.assertTrue(true);
        }

        try {
            instance.unmigrateModule(4235345, ParticipantModule.builder().module("Booking").build());
            Assert.assertTrue(false);
        } catch (WebApplicationException wae) {
            Assert.assertTrue(true);
        }
    }

    @Test
    public void testIdentifierTypeWithValue() {
        testIdentifierSuccess(IdentifierType.NetworkParticipantId, "100");
        testIdentifierSuccess(IdentifierType.EdiId, "CA2000");
        testIdentifierSuccess(IdentifierType.InttraCompanyId, "802441");

        testIdentifierFailure(IdentifierType.NetworkParticipantId, "");
        testIdentifierFailure(IdentifierType.NetworkParticipantId, "0");
        testIdentifierFailure(IdentifierType.NetworkParticipantId, null);
        testIdentifierFailure(IdentifierType.NetworkParticipantId, "-1928");

        testIdentifierFailure(IdentifierType.EdiId, "");
        testIdentifierFailure(IdentifierType.EdiId, null);
        testIdentifierFailure(IdentifierType.InttraCompanyId, "");
        testIdentifierFailure(IdentifierType.InttraCompanyId, "0");
        testIdentifierFailure(IdentifierType.InttraCompanyId, null);
        testIdentifierFailure(IdentifierType.InttraCompanyId, "-900");
        testIdentifierFailure(null, "");
    }

    private void testIdentifierSuccess(IdentifierType identifierType, String identifierValue) {
        IdentifierType.validateIdentifierValue(identifierType, identifierValue);
    }

    private void testIdentifierFailure(IdentifierType identifierType, String identifierValue) {
        try {
            IdentifierType.validateIdentifierValue(identifierType, identifierValue);
            Assert.fail("This is not suppose to happen");
        } catch (IllegalArgumentException illegalArgumentException) {
            // This is expected.
        }
    }

    @Test
    public void getEntitlementsByIdentifier() {
        when(securityContext.isUserInRole("NETWORK_ADMIN")).thenReturn(true);
        NetworkParticipant networkParticipant = instance.addNetworkParticipant(securityContext,
                buildNetworkParticipant("Jeff Corporation", false));

        final int networkParticipantId = networkParticipant.getId();

        Entitlement entitlement1 = Entitlement.builder().networkParticipantId(networkParticipantId)
                .module(ModuleType.Booking)
                .effectiveEndDateUtc(new java.util.Date())
                .build();

        instance.addEntitlement(entitlement1);

        List<Entitlement> entitlementList = instance.getEntitlementsByIdentifier(IdentifierType.NetworkParticipantId,
                String.valueOf(networkParticipantId));
        Assert.assertNotNull(entitlementList);
        Assert.assertFalse(entitlementList.isEmpty());

        List<Entitlement> entitlementListForEDI = instance.getEntitlementsByIdentifier(IdentifierType.EdiId, "CA2000");
        Assert.assertNotNull(entitlementListForEDI);
        Assert.assertFalse(entitlementListForEDI.isEmpty());
    }

    @Test
    public void getEntitlementsByFTP() {
        when(securityContext.isUserInRole("NETWORK_ADMIN")).thenReturn(true);
        NetworkParticipant networkParticipant = instance.addNetworkParticipant(securityContext,
                buildNetworkParticipant("Jeff Corporation", false));

        final int networkParticipantId = networkParticipant.getId();

        Entitlement entitlement1 = Entitlement.builder().networkParticipantId(networkParticipantId)
                .module(ModuleType.InternalSystems)
                .effectiveEndDateUtc(new java.util.Date())
                .build();

        instance.addEntitlement(entitlement1);

        List<Entitlement> entitlementListForFtp = instance.getEntitlementsByIdentifier(IdentifierType.FtpId, "ftpId");
        Assert.assertNotNull(entitlementListForFtp);
        Assert.assertFalse(entitlementListForFtp.isEmpty());
    }

    @Test()
    public void getEntitlementsByIdentifierEx() {
        getEntitlementsByIdentifierException(IdentifierType.NetworkParticipantId, "");
        getEntitlementsByIdentifierException(IdentifierType.NetworkParticipantId, "0");
        getEntitlementsByIdentifierException(IdentifierType.NetworkParticipantId, null);
        getEntitlementsByIdentifierException(IdentifierType.NetworkParticipantId, "-1928");

        getEntitlementsByIdentifierException(IdentifierType.EdiId, "");
        getEntitlementsByIdentifierException(IdentifierType.EdiId, null);
        getEntitlementsByIdentifierException(IdentifierType.InttraCompanyId, "");
        getEntitlementsByIdentifierException(IdentifierType.InttraCompanyId, "0");
        getEntitlementsByIdentifierException(IdentifierType.InttraCompanyId, null);
        getEntitlementsByIdentifierException(IdentifierType.InttraCompanyId, "-900");
        getEntitlementsByIdentifierException(null, "");
    }

    private void getEntitlementsByIdentifierException(IdentifierType identifierType, String identifierValue) {
        try {
            instance.getEntitlementsByIdentifier(identifierType, identifierValue);
            Assert.fail("This is not expected");
        } catch (IllegalArgumentException ex) {
            // this is expected
        }
    }

    @Test
    public void addSubModuleEntitlement_shouldPersistReadableAuditTrail() {
        SecurityContext auditSecurityContext = mock(SecurityContext.class);
        User auditUser = User.builder().userId(123098).loginName("audit-user").build();
        when(auditSecurityContext.getUserPrincipal()).thenReturn(auditUser);
        when(auditSecurityContext.isUserInRole("NETWORK_ADMIN")).thenReturn(true);

        NetworkParticipant networkParticipant = instance.addNetworkParticipant(auditSecurityContext,
                buildNetworkParticipant("Submodule Audit Add", false));
        npIds.add(networkParticipant.getId());

        instance.addEntitlement(Entitlement.builder()
                .networkParticipantId(networkParticipant.getId())
                .module(ModuleType.ContainerEvent)
                .effectiveEndDateUtc(new java.util.Date())
                .build());

        SubModuleEntitlement createdSubModuleEntitlement = instance.addSubModuleEntitlement(auditSecurityContext,
                ModuleType.ContainerEvent,
                SubModuleEntitlement.builder()
                        .networkParticipantId(networkParticipant.getId())
                        .subModule("PremiumVisibility")
                        .build());

        Assert.assertNotNull(createdSubModuleEntitlement);

        AuditTrails auditTrails = auditTrailService.findAuditTrails(EntityType.NetworkParticipant,
                String.valueOf(networkParticipant.getId()), 20, 0);

        Assert.assertNotNull(auditTrails);
        Assert.assertNotNull(auditTrails.getResults());
        Assert.assertFalse(auditTrails.getResults().isEmpty());

        AuditTrail auditTrail = auditTrails.getResults().stream()
                .filter(result -> "ContainerEvent Submodule Entitlement".equals(result.getAttributeName()))
                .findFirst()
                .orElseThrow(() -> new AssertionError("Expected submodule entitlement audit trail entry"));

        Assert.assertEquals(String.valueOf(networkParticipant.getId()), auditTrail.getEntityId());
        Assert.assertEquals("PremiumVisibility [1]", auditTrail.getNewValue());
        Assert.assertEquals("123098", auditTrail.getCreatedById());
        Assert.assertNotNull(auditTrail.getAdditionalInfo());
        Assert.assertEquals("ADD", auditTrail.getAdditionalInfo().get("action"));
        Assert.assertEquals("ContainerEvent", auditTrail.getAdditionalInfo().get("moduleType"));
        Assert.assertEquals("1", String.valueOf(auditTrail.getAdditionalInfo().get("submoduleId")));
        Assert.assertEquals("PremiumVisibility", auditTrail.getAdditionalInfo().get("subModule"));
        Assert.assertTrue(auditTrail.getPreviousEntity() instanceof NetworkParticipant);
        NetworkParticipant previousEntity = (NetworkParticipant) auditTrail.getPreviousEntity();
        Assert.assertEquals(networkParticipant.getId(), previousEntity.getId());

        instance.deleteSubModuleEntitlement(auditSecurityContext, ModuleType.ContainerEvent,
                createdSubModuleEntitlement.getId());
    }

    @Test
    public void deleteSubModuleEntitlement_shouldPersistReadableAuditTrail() {
        SecurityContext auditSecurityContext = mock(SecurityContext.class);
        User auditUser = User.builder().userId(123099).loginName("delete-audit-user").build();
        when(auditSecurityContext.getUserPrincipal()).thenReturn(auditUser);
        when(auditSecurityContext.isUserInRole("NETWORK_ADMIN")).thenReturn(true);

        NetworkParticipant networkParticipant = instance.addNetworkParticipant(auditSecurityContext,
                buildNetworkParticipant("Submodule Audit Delete", false));
        npIds.add(networkParticipant.getId());

        instance.addEntitlement(Entitlement.builder()
                .networkParticipantId(networkParticipant.getId())
                .module(ModuleType.ContainerEvent)
                .effectiveEndDateUtc(new java.util.Date())
                .build());

        SubModuleEntitlement createdSubModuleEntitlement = instance.addSubModuleEntitlement(auditSecurityContext,
                ModuleType.ContainerEvent,
                SubModuleEntitlement.builder()
                        .networkParticipantId(networkParticipant.getId())
                        .subModule("PremiumVisibility")
                        .build());

        instance.deleteSubModuleEntitlement(auditSecurityContext, ModuleType.ContainerEvent,
                createdSubModuleEntitlement.getId());

        AuditTrails auditTrails = auditTrailService.findAuditTrails(EntityType.NetworkParticipant,
                String.valueOf(networkParticipant.getId()), 20, 0);

        Assert.assertNotNull(auditTrails);
        Assert.assertNotNull(auditTrails.getResults());
        Assert.assertFalse(auditTrails.getResults().isEmpty());

        AuditTrail auditTrail = auditTrails.getResults().stream()
                .filter(result -> "ContainerEvent Submodule Entitlement".equals(result.getAttributeName()))
                .filter(result -> "DELETE".equals(String.valueOf(result.getAdditionalInfo().get("action"))))
                .findFirst()
                .orElseThrow(() -> new AssertionError("Expected delete submodule entitlement audit trail entry"));

        Assert.assertEquals(String.valueOf(networkParticipant.getId()), auditTrail.getEntityId());
        Assert.assertEquals("PremiumVisibility [1]", auditTrail.getPreviousValue());
        Assert.assertEquals("", auditTrail.getNewValue());
        Assert.assertEquals("123099", auditTrail.getCreatedById());
        Assert.assertNotNull(auditTrail.getAdditionalInfo());
        Assert.assertEquals("DELETE", auditTrail.getAdditionalInfo().get("action"));
        Assert.assertEquals("ContainerEvent", auditTrail.getAdditionalInfo().get("moduleType"));
        Assert.assertEquals("1", String.valueOf(auditTrail.getAdditionalInfo().get("submoduleId")));
        Assert.assertEquals("PremiumVisibility", auditTrail.getAdditionalInfo().get("subModule"));
                Assert.assertTrue(auditTrail.getPreviousEntity() instanceof NetworkParticipant);
                NetworkParticipant previousEntity = (NetworkParticipant) auditTrail.getPreviousEntity();
                Assert.assertEquals(networkParticipant.getId(), previousEntity.getId());
    }

}
