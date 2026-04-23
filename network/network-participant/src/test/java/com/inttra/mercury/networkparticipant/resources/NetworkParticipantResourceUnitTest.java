package com.inttra.mercury.networkparticipant.resources;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.model.ParticipantIdentifier;
import com.inttra.mercury.model.ParticipantIdentifierType;
import com.inttra.mercury.networkparticipant.model.*;
import com.inttra.mercury.networkparticipant.service.NetworkParticipantService;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;
import jakarta.ws.rs.core.StreamingOutput;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class NetworkParticipantResourceUnitTest {

    @Mock
    private NetworkParticipantService networkParticipantService;

    @Mock
    private SecurityContext securityContext;

    @Mock
    private InttraPrincipal principal;

    @Mock
    private User user;

    @InjectMocks
    private NetworkParticipantResource resourceUnderTest;

    private NetworkParticipant networkParticipant;
    private List<NetworkParticipant> networkParticipantList;
    private NetworkParticipants networkParticipants;
    private Entitlement entitlement;
    private SubModuleEntitlement subModuleEntitlement;
    private ParticipantModule participantModule;
    private NetworkFunctionIdentifierUpdate networkFunctionUpdate;
    private ParticipantHierarchy participantHierarchy;
    private Reward reward;
    private NetworkParticipantAttribute participantAttribute;

    @BeforeEach
    void setUp() {
        // Setup security context
        when(securityContext.getUserPrincipal()).thenReturn(principal);
        when(principal.getId()).thenReturn("testUser");
        when(principal.getCompanyId()).thenReturn(1000);
        when(user.getCompanyId()).thenReturn(1000);

        // Setup NetworkParticipant
        networkParticipant = NetworkParticipant.builder()
                .id(1)
                .inttraCompanyId(1000)
                .name("Test Company")
                .globalId("100")
                .globalParentId(0)
                .registered(false)
                .status("Active")
                .build();

        networkParticipantList = new ArrayList<>(Arrays.asList(networkParticipant));

        // Setup NetworkParticipants with correct field names
        networkParticipants = NetworkParticipants.builder()
                .results(networkParticipantList)
                .totalRecords(1)
                .batchSize(1000)
                .build();

        // Setup Entitlement
        entitlement = Entitlement.builder()
                .networkParticipantId(1)
                .module(ModuleType.Booking)
                .build();

        // Setup SubModuleEntitlement
        subModuleEntitlement = SubModuleEntitlement.builder()
                .id(1)
                .networkParticipantId(1)
                .subModule("TestSubModule")
                .build();

        // Setup ParticipantModule
        participantModule = ParticipantModule.builder()
                .networkParticipantId(1)
                .module("Booking")
                .migrated(1)
                .migratedDate(new Date())
                .build();

        // Setup NetworkFunctionIdentifierUpdate with correct field name
        networkFunctionUpdate = NetworkFunctionIdentifierUpdate.builder()
                .networkParticipantId(1)
                .functionCode(NetworkFunctionCodeType.Shipper)
                .active(true)
                .build();

        // Setup ParticipantHierarchy with correct field names
        participantHierarchy = ParticipantHierarchy.builder()
                .parentInttraCompanyId(1000)
                .childInttraCompanyId(2000)
                .parentNetworkParticipantId(1)
                .childNetworkParticipantId(2)
                .companyLevel(1)
                .build();

        // Setup Reward with correct field names
        reward = Reward.builder()
                .globalCompanyName("Test Company")
                .earnedPoints(100)
                .currentTier(RewardTier.Silver)
                .nextTier(RewardTier.Gold)
                .build();

        // Setup NetworkParticipantAttribute
        participantAttribute = NetworkParticipantAttribute.builder()
                .id(1)
                .networkParticipantId(1)
                .name("TestAttribute")
                .value("TestValue")
                .build();
    }

    // ==================== GET /reference/participants/{id} ====================

    @Test
    @DisplayName("getNetworkParticipant - Success")
    void testGetNetworkParticipant_Success() {
        when(networkParticipantService.getNetworkParticipantById(1))
                .thenReturn(Optional.of(networkParticipant));

        NetworkParticipant result = resourceUnderTest.getNetworkParticipant(1);

        assertNotNull(result);
        assertEquals(1, result.getId());
        verify(networkParticipantService).getNetworkParticipantById(1);
    }

    @Test
    @DisplayName("getNetworkParticipant - Not Found")
    void testGetNetworkParticipant_NotFound() {
        when(networkParticipantService.getNetworkParticipantById(999))
                .thenReturn(Optional.empty());

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> resourceUnderTest.getNetworkParticipant(999));

        assertEquals(Response.Status.NOT_FOUND.getStatusCode(), exception.getResponse().getStatus());
        assertEquals(NetworkParticipantResource.NETWORK_PARTICIPANT_NOT_FOUND_ERROR_MSG, exception.getMessage());
    }

    // ==================== GET /reference/participants (query parameters) ====================

    @Test
    @DisplayName("getNetworkParticipant with query params - Success with globalId")
    void testGetNetworkParticipantWithQuery_SuccessWithGlobalId() {
        when(networkParticipantService.searchNetworkParticipant(any(NetworkParticipantSearchAttributes.class)))
                .thenReturn(networkParticipantList);

        List<NetworkParticipant> result = resourceUnderTest.getNetworkParticipant(
                "100", null, null, null, null, null, null, false, null, null, null, null, null);

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(networkParticipantService).searchNetworkParticipant(any(NetworkParticipantSearchAttributes.class));
    }

    @Test
    @DisplayName("getNetworkParticipant with query params - Success with name")
    void testGetNetworkParticipantWithQuery_SuccessWithName() {
        when(networkParticipantService.searchNetworkParticipant(any(NetworkParticipantSearchAttributes.class)))
                .thenReturn(networkParticipantList);

        List<NetworkParticipant> result = resourceUnderTest.getNetworkParticipant(
                null, "Test Company", null, null, null, null, null, false, null, null, null, null, null);

        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    @DisplayName("getNetworkParticipant with query params - Success with inttraCompanyId")
    void testGetNetworkParticipantWithQuery_SuccessWithInttraCompanyId() {
        when(networkParticipantService.searchNetworkParticipant(any(NetworkParticipantSearchAttributes.class)))
                .thenReturn(networkParticipantList);

        List<NetworkParticipant> result = resourceUnderTest.getNetworkParticipant(
                null, null, "1000", null, null, null, null, false, null, null, null, null, null);

        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    @DisplayName("getNetworkParticipant with query params - Success with networkFunctionCode")
    void testGetNetworkParticipantWithQuery_SuccessWithNetworkFunctionCode() {
        when(networkParticipantService.searchNetworkParticipant(any(NetworkParticipantSearchAttributes.class)))
                .thenReturn(networkParticipantList);

        List<NetworkParticipant> result = resourceUnderTest.getNetworkParticipant(
                null, null, null, null, null, "Shipper", null, false, null, null, null, null, null);

        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    @DisplayName("getNetworkParticipant with query params - Success with globalParentId")
    void testGetNetworkParticipantWithQuery_SuccessWithGlobalParentId() {
        when(networkParticipantService.searchNetworkParticipant(any(NetworkParticipantSearchAttributes.class)))
                .thenReturn(networkParticipantList);

        List<NetworkParticipant> result = resourceUnderTest.getNetworkParticipant(
                null, null, null, null, null, null, 100, false, null, null, null, null, null);

        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    @DisplayName("getNetworkParticipant with query params - Bad Request when all params empty")
    void testGetNetworkParticipantWithQuery_BadRequestAllParamsEmpty() {
        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> resourceUnderTest.getNetworkParticipant(
                        null, null, null, null, null, null, null, false, null, null, null, null, null));

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
    }

    @Test
    @DisplayName("getNetworkParticipant with query params - Invalid globalId throws BadRequest")
    void testGetNetworkParticipantWithQuery_InvalidGlobalId() {
        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> resourceUnderTest.getNetworkParticipant(
                        "invalid", null, null, null, null, null, null, false, null, null, null, null, null));

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
    }

    @Test
    @DisplayName("getNetworkParticipant with query params - Invalid inttraCompanyId throws BadRequest")
    void testGetNetworkParticipantWithQuery_InvalidInttraCompanyId() {
        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> resourceUnderTest.getNetworkParticipant(
                        null, null, "invalid", null, null, null, null, false, null, null, null, null, null));

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
    }

    @Test
    @DisplayName("getNetworkParticipant with query params - Invalid networkFunctionCode throws BadRequest")
    void testGetNetworkParticipantWithQuery_InvalidNetworkFunctionCode() {
        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> resourceUnderTest.getNetworkParticipant(
                        null, null, null, null, null, "INVALID_CODE", null, false, null, null, null, null, null));

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
    }

    // ==================== GET /reference/participants/search ====================

    @Test
    @DisplayName("searchNetworkParticipants - Success")
    void testSearchNetworkParticipants_Success() {
        when(networkParticipantService.searchNetworkParticipants(any(InttraPrincipal.class), any(NetworkParticipantSearchAttributes.class)))
                .thenReturn(networkParticipants);

        NetworkParticipants result = resourceUnderTest.searchNetworkParticipants(
                securityContext, "100", null, null, null, null, null, null, false, null, null, null, null, null, null, null);

        assertNotNull(result);
        assertEquals(1, result.getTotalRecords());
        assertEquals(1000, result.getBatchSize());
        assertEquals(1, result.getResults().size());
        verify(networkParticipantService).searchNetworkParticipants(any(InttraPrincipal.class), any(NetworkParticipantSearchAttributes.class));
    }

    @Test
    @DisplayName("searchNetworkParticipants - Bad Request when all params empty")
    void testSearchNetworkParticipants_BadRequestAllParamsEmpty() {
        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> resourceUnderTest.searchNetworkParticipants(
                        securityContext, null, null, null, null, null, null, null, false, null, null, null, null, null, null, null));

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
    }

    @Test
    @DisplayName("searchNetworkParticipants - Invalid functionCode")
    void testSearchNetworkParticipants_InvalidFunctionCode() {
        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> resourceUnderTest.searchNetworkParticipants(
                        securityContext, null, null, null, null, null, "INVALID_FUNCTION", null, false, null, null, null, null, null, null, null));

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
        assertTrue(exception.getMessage().contains("Function Code"));
    }

    @Test
    @DisplayName("searchNetworkParticipants - Invalid inttraCompanyId")
    void testSearchNetworkParticipants_InvalidInttraCompanyId() {
        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> resourceUnderTest.searchNetworkParticipants(
                        securityContext, null, null, "invalid", null, null, null, null, false, null, null, null, null, null, null, null));

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
        assertTrue(exception.getMessage().contains("Company ID"));
    }

    @Test
    @DisplayName("searchNetworkParticipants - Invalid globalId")
    void testSearchNetworkParticipants_InvalidGlobalId() {
        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> resourceUnderTest.searchNetworkParticipants(
                        securityContext, "invalid", null, null, null, null, null, null, false, null, null, null, null, null, null, null));

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
        assertTrue(exception.getMessage().contains("Global ID"));
    }

    @Test
    @DisplayName("searchNetworkParticipants - BatchSize capped at default")
    void testSearchNetworkParticipants_BatchSizeCappedAtDefault() {
        when(networkParticipantService.searchNetworkParticipants(any(InttraPrincipal.class), any(NetworkParticipantSearchAttributes.class)))
                .thenReturn(networkParticipants);

        resourceUnderTest.searchNetworkParticipants(
                securityContext, "100", null, null, null, null, null, null, false, null, null, null, 5000, null, null, null);

        verify(networkParticipantService).searchNetworkParticipants(eq(principal), argThat(attrs -> 
                attrs.getBatchSize() == 1000));
    }

    // ==================== POST /reference/participants ====================

    @Test
    @DisplayName("addNetworkParticipant - Success")
    void testAddNetworkParticipant_Success() {
        when(securityContext.isUserInRole("NETWORK_ADMIN")).thenReturn(true);
        when(networkParticipantService.addNetworkParticipant(any(NetworkParticipant.class)))
                .thenReturn(networkParticipant);

        NetworkParticipant result = resourceUnderTest.addNetworkParticipant(securityContext, networkParticipant);

        assertNotNull(result);
        assertNotNull(networkParticipant.getCreatedBy());
        assertNotNull(networkParticipant.getCreatedDateUtc());
        assertNotNull(networkParticipant.getLastModifiedDateUtc());
        assertNotNull(networkParticipant.getLastModifiedBy());
        verify(networkParticipantService).addNetworkParticipant(networkParticipant);
    }

    @Test
    @DisplayName("addNetworkParticipant - Forbidden when not admin and registered")
    void testAddNetworkParticipant_ForbiddenWhenNotAdminAndRegistered() {
        networkParticipant.setRegistered(true);
        when(securityContext.isUserInRole("NETWORK_ADMIN")).thenReturn(false);

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> resourceUnderTest.addNetworkParticipant(securityContext, networkParticipant));

        assertEquals(Response.Status.FORBIDDEN.getStatusCode(), exception.getResponse().getStatus());
    }

    @Test
    @DisplayName("addNetworkParticipant - Success when not registered")
    void testAddNetworkParticipant_SuccessWhenNotRegistered() {
        networkParticipant.setRegistered(false);
        when(securityContext.isUserInRole("NETWORK_ADMIN")).thenReturn(false);
        when(networkParticipantService.addNetworkParticipant(any(NetworkParticipant.class)))
                .thenReturn(networkParticipant);

        NetworkParticipant result = resourceUnderTest.addNetworkParticipant(securityContext, networkParticipant);

        assertNotNull(result);
        verify(networkParticipantService).addNetworkParticipant(networkParticipant);
    }

    // ==================== PUT /reference/participants/{id} ====================

    @Test
    @DisplayName("updateNetworkParticipant - Success")
    void testUpdateNetworkParticipant_Success() {
        when(securityContext.isUserInRole("NETWORK_ADMIN")).thenReturn(true);
        when(networkParticipantService.upsertNetworkParticipant(any(NetworkParticipant.class)))
                .thenReturn(networkParticipant);

        NetworkParticipant result = resourceUnderTest.updateNetworkParticipant(securityContext, networkParticipant, 1);

        assertNotNull(result);
        assertNotNull(networkParticipant.getLastModifiedDateUtc());
        assertNotNull(networkParticipant.getLastModifiedBy());
        verify(networkParticipantService).upsertNetworkParticipant(networkParticipant);
    }

    @Test
    @DisplayName("updateNetworkParticipant - Not Found when id mismatch")
    void testUpdateNetworkParticipant_NotFoundWhenIdMismatch() {
        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> resourceUnderTest.updateNetworkParticipant(securityContext, networkParticipant, 999));

        assertEquals(Response.Status.NOT_FOUND.getStatusCode(), exception.getResponse().getStatus());
    }

    @Test
    @DisplayName("updateNetworkParticipant - Forbidden when not admin and registered")
    void testUpdateNetworkParticipant_ForbiddenWhenNotAdminAndRegistered() {
        networkParticipant.setRegistered(true);
        when(securityContext.isUserInRole("NETWORK_ADMIN")).thenReturn(false);

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> resourceUnderTest.updateNetworkParticipant(securityContext, networkParticipant, 1));

        assertEquals(Response.Status.FORBIDDEN.getStatusCode(), exception.getResponse().getStatus());
    }

    // ==================== DELETE /reference/participants/{id} ====================

    @Test
    @DisplayName("deleteNetworkParticipant - Success")
    void testDeleteNetworkParticipant_Success() {
        doNothing().when(networkParticipantService).deleteNetworkParticipant(1);

        resourceUnderTest.deleteNetworkParticipant(1);

        verify(networkParticipantService).deleteNetworkParticipant(1);
    }

    // ==================== GET /reference/participants/branches ====================

    @Test
    @DisplayName("getParticipantsTree - Success with companyId")
    void testGetParticipantsTree_SuccessWithCompanyId() {
        when(securityContext.getUserPrincipal()).thenReturn(user);
        when(networkParticipantService.findNetworkParticipant(1000))
                .thenReturn(Optional.of(networkParticipant));
        when(networkParticipantService.searchNetworkParticipant(any(NetworkParticipantSearchAttributes.class)))
                .thenReturn(networkParticipantList);

        List<NetworkParticipant> result = resourceUnderTest.getParticipantsTree(securityContext, "Test", 1000);

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(networkParticipantService).findNetworkParticipant(1000);
    }

    @Test
    @DisplayName("getParticipantsTree - Success without companyId")
    void testGetParticipantsTree_SuccessWithoutCompanyId() {
        when(securityContext.getUserPrincipal()).thenReturn(user);
        when(user.getCompanyId()).thenReturn(1000);
        when(networkParticipantService.findNetworkParticipant(1000))
                .thenReturn(Optional.of(networkParticipant));
        when(networkParticipantService.searchNetworkParticipant(any(NetworkParticipantSearchAttributes.class)))
                .thenReturn(networkParticipantList);

        List<NetworkParticipant> result = resourceUnderTest.getParticipantsTree(securityContext, null, null);

        assertNotNull(result);
        verify(networkParticipantService).findNetworkParticipant(1000);
    }

    @Test
    @DisplayName("getParticipantsTree - Not Found when participant not found")
    void testGetParticipantsTree_NotFoundWhenParticipantNotFound() {
        when(securityContext.getUserPrincipal()).thenReturn(user);
        when(user.getCompanyId()).thenReturn(1000);
        when(networkParticipantService.findNetworkParticipant(1000))
                .thenReturn(Optional.empty());

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> resourceUnderTest.getParticipantsTree(securityContext, null, null));

        assertEquals(Response.Status.NOT_FOUND.getStatusCode(), exception.getResponse().getStatus());
    }

    @Test
    @DisplayName("getParticipantsTree - Not Found when user is null")
    void testGetParticipantsTree_NotFoundWhenUserIsNull() {
        when(securityContext.getUserPrincipal()).thenReturn(null);

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> resourceUnderTest.getParticipantsTree(securityContext, null, null));

        assertEquals(Response.Status.NOT_FOUND.getStatusCode(), exception.getResponse().getStatus());
    }

    // ==================== GET /reference/participants/all ====================

    @Test
    @DisplayName("getAllRelatedParticipants - Success")
    void testGetAllRelatedParticipants_Success() {
        when(securityContext.getUserPrincipal()).thenReturn(user);
        when(user.getCompanyId()).thenReturn(1000);
        when(networkParticipantService.findNetworkParticipant(1000))
                .thenReturn(Optional.of(networkParticipant));
        when(networkParticipantService.searchNetworkParticipant(any(NetworkParticipantSearchAttributes.class)))
                .thenReturn(networkParticipantList);

        List<NetworkParticipant> result = resourceUnderTest.getAllRelatedParticipants(securityContext, null);

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(networkParticipantService).searchNetworkParticipant(any(NetworkParticipantSearchAttributes.class));
    }

    @Test
    @DisplayName("getAllRelatedParticipants - Success with globalParentId")
    void testGetAllRelatedParticipants_SuccessWithGlobalParentId() {
        NetworkParticipant parentParticipant = NetworkParticipant.builder()
                .id(2)
                .globalId("200")
                .globalParentId(100)
                .build();
        when(securityContext.getUserPrincipal()).thenReturn(user);
        when(user.getCompanyId()).thenReturn(1000);
        when(networkParticipantService.findNetworkParticipant(1000))
                .thenReturn(Optional.of(parentParticipant));
        when(networkParticipantService.searchNetworkParticipant(any(NetworkParticipantSearchAttributes.class)))
                .thenReturn(networkParticipantList);
        when(networkParticipantService.getNetworkParticipantById(100))
                .thenReturn(Optional.of(networkParticipant));

        List<NetworkParticipant> result = resourceUnderTest.getAllRelatedParticipants(securityContext, null);

        assertNotNull(result);
        assertEquals(2, result.size());
        verify(networkParticipantService).getNetworkParticipantById(100);
    }

    @Test
    @DisplayName("getAllRelatedParticipants - Success with companyId for admin user")
    void testGetAllRelatedParticipants_SuccessWithCompanyIdForAdmin() {
        when(securityContext.getUserPrincipal()).thenReturn(user);
        when(user.getCompanyId()).thenReturn(1000);
        when(networkParticipantService.findNetworkParticipant(2000))
                .thenReturn(Optional.of(networkParticipant));
        when(networkParticipantService.searchNetworkParticipant(any(NetworkParticipantSearchAttributes.class)))
                .thenReturn(networkParticipantList);

        List<NetworkParticipant> result = resourceUnderTest.getAllRelatedParticipants(securityContext, 2000);

        assertNotNull(result);
        verify(networkParticipantService).findNetworkParticipant(2000);
    }

    @Test
    @DisplayName("getAllRelatedParticipants - Not Found")
    void testGetAllRelatedParticipants_NotFound() {
        when(securityContext.getUserPrincipal()).thenReturn(user);
        when(user.getCompanyId()).thenReturn(1000);
        when(networkParticipantService.findNetworkParticipant(1000))
                .thenReturn(Optional.empty());

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> resourceUnderTest.getAllRelatedParticipants(securityContext, null));

        assertEquals(Response.Status.NOT_FOUND.getStatusCode(), exception.getResponse().getStatus());
    }

    // ==================== GET /reference/participants/entitlements ====================

    @Test
    @DisplayName("getEntitlements - Success")
    void testGetEntitlements_Success() {
        List<Entitlement> entitlements = Arrays.asList(entitlement);
        when(networkParticipantService.getEntitlements(1)).thenReturn(entitlements);

        List<Entitlement> result = resourceUnderTest.getEntitlements(1);

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(networkParticipantService).getEntitlements(1);
    }

    @Test
    @DisplayName("getEntitlements - Bad Request when id is zero")
    void testGetEntitlements_BadRequestWhenIdIsZero() {
        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> resourceUnderTest.getEntitlements(0));

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
    }

    // ==================== GET /reference/participants/entitlementsbyidentifier ====================

    @Test
    @DisplayName("getEntitlementsByIdentifier - NetworkParticipantId")
    void testGetEntitlementsByIdentifier_NetworkParticipantId() {
        List<Entitlement> entitlements = Arrays.asList(entitlement);
        when(networkParticipantService.getEntitlementsByNetworkParticipantId(1))
                .thenReturn(entitlements);

        List<Entitlement> result = resourceUnderTest.getEntitlementsByIdentifier(
                IdentifierType.NetworkParticipantId, "1");

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(networkParticipantService).getEntitlementsByNetworkParticipantId(1);
    }

    @Test
    @DisplayName("getEntitlementsByIdentifier - InttraCompanyId")
    void testGetEntitlementsByIdentifier_InttraCompanyId() {
        List<Entitlement> entitlements = Arrays.asList(entitlement);
        when(networkParticipantService.getEntitlements("1000"))
                .thenReturn(entitlements);

        List<Entitlement> result = resourceUnderTest.getEntitlementsByIdentifier(
                IdentifierType.InttraCompanyId, "1000");

        assertNotNull(result);
        verify(networkParticipantService).getEntitlements("1000");
    }

    @Test
    @DisplayName("getEntitlementsByIdentifier - GlobalId")
    void testGetEntitlementsByIdentifier_GlobalId() {
        List<Entitlement> entitlements = Arrays.asList(entitlement);
        when(networkParticipantService.getEntitlementsByGlobalId(100))
                .thenReturn(entitlements);

        List<Entitlement> result = resourceUnderTest.getEntitlementsByIdentifier(
                IdentifierType.GlobalId, "100");

        assertNotNull(result);
        verify(networkParticipantService).getEntitlementsByGlobalId(100);
    }

    @Test
    @DisplayName("getEntitlementsByIdentifier - EdiId")
    void testGetEntitlementsByIdentifier_EdiId() {
        List<Entitlement> entitlements = Arrays.asList(entitlement);
        when(networkParticipantService.getEntitlementsByEdiId("EDI123"))
                .thenReturn(entitlements);

        List<Entitlement> result = resourceUnderTest.getEntitlementsByIdentifier(
                IdentifierType.EdiId, "EDI123");

        assertNotNull(result);
        verify(networkParticipantService).getEntitlementsByEdiId("EDI123");
    }

    @Test
    @DisplayName("getEntitlementsByIdentifier - FtpId")
    void testGetEntitlementsByIdentifier_FtpId() {
        List<Entitlement> entitlements = Arrays.asList(entitlement);
        when(networkParticipantService.getEntitlementsByFtpId("FTP123"))
                .thenReturn(entitlements);

        List<Entitlement> result = resourceUnderTest.getEntitlementsByIdentifier(
                IdentifierType.FtpId, "FTP123");

        assertNotNull(result);
        verify(networkParticipantService).getEntitlementsByFtpId("FTP123");
    }

    // ==================== POST /reference/participants/entitlements ====================

    @Test
    @DisplayName("addEntitlement - Success")
    void testAddEntitlement_Success() {
        when(networkParticipantService.getNetworkParticipantById(1))
                .thenReturn(Optional.of(networkParticipant));
        doNothing().when(networkParticipantService).addEntitlement(entitlement);

        resourceUnderTest.addEntitlement(entitlement);

        verify(networkParticipantService).getNetworkParticipantById(1);
        verify(networkParticipantService).addEntitlement(entitlement);
    }

    @Test
    @DisplayName("addEntitlement - Throws when participant not found")
    void testAddEntitlement_ThrowsWhenParticipantNotFound() {
        when(networkParticipantService.getNetworkParticipantById(1))
                .thenReturn(Optional.empty());

        assertThrows(WebApplicationException.class,
                () -> resourceUnderTest.addEntitlement(entitlement));
    }

    // ==================== POST /reference/participants/{module}/submoduleentitlement ====================

    @Test
    @DisplayName("addSubModuleEntitlement - Success")
    void testAddSubModuleEntitlement_Success() {
        when(networkParticipantService.addSubModuleEntitlement(
                any(InttraPrincipal.class), any(ModuleType.class), any(SubModuleEntitlement.class)))
                .thenReturn(subModuleEntitlement);

        SubModuleEntitlement result = resourceUnderTest.addSubModuleEntitlement(
                securityContext, ModuleType.Booking, subModuleEntitlement);

        assertNotNull(result);
        verify(networkParticipantService).addSubModuleEntitlement(principal, ModuleType.Booking, subModuleEntitlement);
    }

    // ==================== GET /reference/participants/{module}/submoduleentitlement ====================

    @Test
    @DisplayName("getSubModuleEntitlement - Success with networkParticipantId")
    void testGetSubModuleEntitlement_SuccessWithNetworkParticipantId() {
        List<SubModuleEntitlement> entitlements = Arrays.asList(subModuleEntitlement);
        when(networkParticipantService.getSubModuleEntitlements(
                any(ModuleType.class), any(ParticipantIdentifier.class), anyBoolean()))
                .thenReturn(entitlements);

        List<SubModuleEntitlement> result = resourceUnderTest.getSubModuleEntitlement(
                ModuleType.Booking, 1, null, false);

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(networkParticipantService).getSubModuleEntitlements(
                eq(ModuleType.Booking), any(ParticipantIdentifier.class), eq(false));
    }

    @Test
    @DisplayName("getSubModuleEntitlement - Success with inttraCompanyId")
    void testGetSubModuleEntitlement_SuccessWithInttraCompanyId() {
        List<SubModuleEntitlement> entitlements = Arrays.asList(subModuleEntitlement);
        when(networkParticipantService.getSubModuleEntitlements(
                any(ModuleType.class), any(ParticipantIdentifier.class), anyBoolean()))
                .thenReturn(entitlements);

        List<SubModuleEntitlement> result = resourceUnderTest.getSubModuleEntitlement(
                ModuleType.Booking, 0, "1000", false);

        assertNotNull(result);
        verify(networkParticipantService).getSubModuleEntitlements(
                eq(ModuleType.Booking), any(ParticipantIdentifier.class), eq(false));
    }

    @Test
    @DisplayName("getSubModuleEntitlement - Throws when no identifier provided")
    void testGetSubModuleEntitlement_ThrowsWhenNoIdentifierProvided() {
        assertThrows(IllegalArgumentException.class,
                () -> resourceUnderTest.getSubModuleEntitlement(ModuleType.Booking, 0, null, false));
    }

    // ==================== GET /reference/participants/{module}/submoduleentitlement/{id} ====================

    @Test
    @DisplayName("getSubModuleEntitlementById - Success")
    void testGetSubModuleEntitlementById_Success() {
        when(networkParticipantService.getSubModuleEntitlementById(1))
                .thenReturn(Optional.of(subModuleEntitlement));

        SubModuleEntitlement result = resourceUnderTest.getSubModuleEntitlementById(
                securityContext, ModuleType.Booking, 1);

        assertNotNull(result);
        verify(networkParticipantService).getSubModuleEntitlementById(1);
    }

    @Test
    @DisplayName("getSubModuleEntitlementById - Not Found")
    void testGetSubModuleEntitlementById_NotFound() {
        when(networkParticipantService.getSubModuleEntitlementById(999))
                .thenReturn(Optional.empty());

        assertThrows(NotFoundException.class,
                () -> resourceUnderTest.getSubModuleEntitlementById(securityContext, ModuleType.Booking, 999));
    }

    // ==================== DELETE /reference/participants/{module}/submoduleentitlement/{id} ====================

    @Test
    @DisplayName("deleteSubModuleEntitlement - Success")
    void testDeleteSubModuleEntitlement_Success() {
        doNothing().when(networkParticipantService).deleteSubModuleEntitlement(principal, ModuleType.Booking, 1);

        resourceUnderTest.deleteSubModuleEntitlement(securityContext, ModuleType.Booking, 1);

        verify(networkParticipantService).deleteSubModuleEntitlement(principal, ModuleType.Booking, 1);
    }

    // ==================== POST /reference/participants/{id}/module/migrate ====================

    @Test
    @DisplayName("migrateModule - Success")
    void testMigrateModule_Success() {
        when(networkParticipantService.getNetworkParticipantById(1))
                .thenReturn(Optional.of(networkParticipant));
        doNothing().when(networkParticipantService).migrateModule(any(ParticipantModule.class));
        when(networkParticipantService.getNetworkParticipantById(1))
                .thenReturn(Optional.of(networkParticipant));

        NetworkParticipant result = resourceUnderTest.migrateModule(1, participantModule);

        assertNotNull(result);
        verify(networkParticipantService, times(2)).getNetworkParticipantById(1);
        verify(networkParticipantService).migrateModule(any(ParticipantModule.class));
    }

    @Test
    @DisplayName("migrateModule - Not Found when participant not found")
    void testMigrateModule_NotFoundWhenParticipantNotFound() {
        when(networkParticipantService.getNetworkParticipantById(1))
                .thenReturn(Optional.empty());

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> resourceUnderTest.migrateModule(1, participantModule));

        assertEquals(Response.Status.NOT_FOUND.getStatusCode(), exception.getResponse().getStatus());
    }

    @Test
    @DisplayName("migrateModule - Bad Request when invalid module")
    void testMigrateModule_BadRequestWhenInvalidModule() {
        participantModule.setModule("InvalidModule");
        when(networkParticipantService.getNetworkParticipantById(1))
                .thenReturn(Optional.of(networkParticipant));

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> resourceUnderTest.migrateModule(1, participantModule));

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
    }

    @Test
    @DisplayName("migrateModule - Bad Request when invalid migrated status")
    void testMigrateModule_BadRequestWhenInvalidMigratedStatus() {
        participantModule.setMigrated(999);
        when(networkParticipantService.getNetworkParticipantById(1))
                .thenReturn(Optional.of(networkParticipant));

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> resourceUnderTest.migrateModule(1, participantModule));

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
    }

    @Test
    @DisplayName("migrateModule - Sets migrated date when null")
    void testMigrateModule_SetsMigratedDateWhenNull() {
        participantModule.setMigratedDate(null);
        when(networkParticipantService.getNetworkParticipantById(1))
                .thenReturn(Optional.of(networkParticipant));
        doNothing().when(networkParticipantService).migrateModule(any(ParticipantModule.class));
        when(networkParticipantService.getNetworkParticipantById(1))
                .thenReturn(Optional.of(networkParticipant));

        resourceUnderTest.migrateModule(1, participantModule);

        assertNotNull(participantModule.getMigratedDate());
    }

    // ==================== POST /reference/participants/{id}/module/unmigrate ====================

    @Test
    @DisplayName("unmigrateModule - Success")
    void testUnmigrateModule_Success() {
        when(networkParticipantService.getNetworkParticipantById(1))
                .thenReturn(Optional.of(networkParticipant));
        doNothing().when(networkParticipantService).unmigrateModule(1, "Booking");
        when(networkParticipantService.getNetworkParticipantById(1))
                .thenReturn(Optional.of(networkParticipant));

        NetworkParticipant result = resourceUnderTest.unmigrateModule(1, participantModule);

        assertNotNull(result);
        verify(networkParticipantService).unmigrateModule(1, "Booking");
    }

    @Test
    @DisplayName("unmigrateModule - Not Found when participant not found")
    void testUnmigrateModule_NotFoundWhenParticipantNotFound() {
        when(networkParticipantService.getNetworkParticipantById(1))
                .thenReturn(Optional.empty());

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> resourceUnderTest.unmigrateModule(1, participantModule));

        assertEquals(Response.Status.NOT_FOUND.getStatusCode(), exception.getResponse().getStatus());
    }

    @Test
    @DisplayName("unmigrateModule - Bad Request when invalid module")
    void testUnmigrateModule_BadRequestWhenInvalidModule() {
        participantModule.setModule("InvalidModule");
        when(networkParticipantService.getNetworkParticipantById(1))
                .thenReturn(Optional.of(networkParticipant));

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> resourceUnderTest.unmigrateModule(1, participantModule));

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
    }

    // ==================== GET /reference/participants/glv ====================

    @Test
    @DisplayName("getAllActiveGLVParticipants - Success")
    void testGetAllActiveGLVParticipants_Success() {
        List<GLVParticipantModule> glvParticipants = Arrays.asList(new GLVParticipantModule());
        when(networkParticipantService.getAllActiveGLVParticipants()).thenReturn(glvParticipants);

        List<GLVParticipantModule> result = resourceUnderTest.getAllActiveGLVParticipants();

        assertNotNull(result);
        verify(networkParticipantService).getAllActiveGLVParticipants();
    }

    // ==================== PUT /reference/participants/glv/{inttraCompanyId} ====================

    @Test
    @DisplayName("addToGLVParticipant - Success")
    void testAddToGLVParticipant_Success() {
        doNothing().when(networkParticipantService).addToGlvParticipant("1000", "testUser");

        resourceUnderTest.addToGLVParticipant(securityContext, "1000");

        verify(networkParticipantService).addToGlvParticipant("1000", "testUser");
    }

    @Test
    @DisplayName("addToGLVParticipant - Bad Request on exception")
    void testAddToGLVParticipant_BadRequestOnException() {
        doThrow(new RuntimeException("Service error"))
                .when(networkParticipantService).addToGlvParticipant(anyString(), anyString());

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> resourceUnderTest.addToGLVParticipant(securityContext, "1000"));

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
    }

    // ==================== PUT /reference/participants/{networkParticipantId}/networkfunction/{functionCode} ====================

    @Test
    @DisplayName("updateNetworkFunction - Success")
    void testUpdateNetworkFunction_Success() {
        List<NetworkFunctionIdentifierUpdate> updates = Arrays.asList(networkFunctionUpdate);
        when(networkParticipantService.updateNetworkFunction(
                anyInt(), any(InttraPrincipal.class), anyList()))
                .thenReturn(updates);

        List<NetworkFunctionIdentifierUpdate> result = resourceUnderTest.updateNetworkFunction(
                securityContext, 1, updates);

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(networkParticipantService).updateNetworkFunction(1, principal, updates);
    }

    @Test
    @DisplayName("updateNetworkFunction - Bad Request on exception")
    void testUpdateNetworkFunction_BadRequestOnException() {
        List<NetworkFunctionIdentifierUpdate> updates = Arrays.asList(networkFunctionUpdate);
        when(networkParticipantService.updateNetworkFunction(
                anyInt(), any(InttraPrincipal.class), anyList()))
                .thenThrow(new RuntimeException("Service error"));

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> resourceUnderTest.updateNetworkFunction(securityContext, 1, updates));

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
    }

    // ==================== POST /reference/participants/{networkParticipantId}/networkfunction ====================

    @Test
    @DisplayName("insertNetworkFunction - Success")
    void testInsertNetworkFunction_Success() {
        doNothing().when(networkParticipantService).insertNetworkFunction(
                anyInt(), any(InttraPrincipal.class), any(NetworkFunctionIdentifierUpdate.class));

        Response response = resourceUnderTest.insertNetworkFunction(
                securityContext, 1, networkFunctionUpdate);

        assertNotNull(response);
        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
        verify(networkParticipantService).insertNetworkFunction(1, principal, networkFunctionUpdate);
    }

    @Test
    @DisplayName("insertNetworkFunction - Bad Request on exception")
    void testInsertNetworkFunction_BadRequestOnException() {
        doThrow(new RuntimeException("Service error"))
                .when(networkParticipantService).insertNetworkFunction(
                        anyInt(), any(InttraPrincipal.class), any(NetworkFunctionIdentifierUpdate.class));

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> resourceUnderTest.insertNetworkFunction(securityContext, 1, networkFunctionUpdate));

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
    }

    // ==================== POST /reference/participants/glv/{inttraCompanyId}/{status} ====================

    @Test
    @DisplayName("updateGLVParticipant - Success")
    void testUpdateGLVParticipant_Success() {
        doNothing().when(networkParticipantService).updateGLVStatus("1000", true, "testUser");

        resourceUnderTest.updateGLVParticipant(securityContext, "1000", true);

        verify(networkParticipantService).updateGLVStatus("1000", true, "testUser");
    }

    @Test
    @DisplayName("updateGLVParticipant - Bad Request on exception")
    void testUpdateGLVParticipant_BadRequestOnException() {
        doThrow(new RuntimeException("Service error"))
                .when(networkParticipantService).updateGLVStatus(anyString(), anyBoolean(), anyString());

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> resourceUnderTest.updateGLVParticipant(securityContext, "1000", true));

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
    }

    // ==================== DELETE /reference/participants/glv/{inttraCompanyId} ====================

    @Test
    @DisplayName("deleteGLVParticipant - Success")
    void testDeleteGLVParticipant_Success() {
        doNothing().when(networkParticipantService).deleteGLVParticipant("1000");

        resourceUnderTest.deleteGLVParticipant("1000");

        verify(networkParticipantService).deleteGLVParticipant("1000");
    }

    // ==================== DELETE /reference/participants/{networkParticipantId}/networkfunction/{functionCode} ====================

    @Test
    @DisplayName("deleteNetworkFunction - Success")
    void testDeleteNetworkFunction_Success() {
        doNothing().when(networkParticipantService).deleteNetworkFunction(1, "Shipper");

        Response response = resourceUnderTest.deleteNetworkFunction(1, "Shipper");

        assertNotNull(response);
        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
        verify(networkParticipantService).deleteNetworkFunction(1, "Shipper");
    }

    @Test
    @DisplayName("deleteNetworkFunction - Bad Request on exception")
    void testDeleteNetworkFunction_BadRequestOnException() {
        doThrow(new RuntimeException("Service error"))
                .when(networkParticipantService).deleteNetworkFunction(anyInt(), anyString());

        Response response = resourceUnderTest.deleteNetworkFunction(1, "Shipper");

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), response.getStatus());
    }

    // ==================== GET /reference/participants/{inttraCompanyId}/children ====================

    @Test
    @DisplayName("getChildren - Success")
    void testGetChildren_Success() {
        List<ParticipantHierarchy> children = Arrays.asList(participantHierarchy);
        when(networkParticipantService.getAllChildren(1000)).thenReturn(children);

        List<ParticipantHierarchy> result = resourceUnderTest.getChildren(1000);

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(networkParticipantService).getAllChildren(1000);
    }

    // ==================== GET /reference/participants/{parentNetworkParticipantId}/v2/children ====================

    @Test
    @DisplayName("getNetworkParticipantChildren - Success")
    void testGetNetworkParticipantChildren_Success() {
        when(networkParticipantService.getActiveNetworkParticipantChildren(1))
                .thenReturn(networkParticipantList);

        List<NetworkParticipant> result = resourceUnderTest.getNetworkParticipantChildren(1);

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(networkParticipantService).getActiveNetworkParticipantChildren(1);
    }

    // ==================== GET /reference/participants/reward/{inttraCompanyId} ====================

    @Test
    @DisplayName("getRewards - Success")
    void testGetRewards_Success() {
        when(networkParticipantService.getReward("1000")).thenReturn(reward);

        Reward result = resourceUnderTest.getRewards("1000");

        assertNotNull(result);
        assertEquals("Test Company", result.getGlobalCompanyName());
        assertEquals(100, result.getEarnedPoints());
        verify(networkParticipantService).getReward("1000");
    }

    // ==================== GET /reference/participants/attributes/{networkParticipantId} ====================

    @Test
    @DisplayName("getParticipantAttributeByCompany - Success")
    void testGetParticipantAttributeByCompany_Success() {
        List<NetworkParticipantAttribute> attributes = Arrays.asList(participantAttribute);
        when(networkParticipantService.getParticipantAttributesByNetworkParticipantId(1))
                .thenReturn(attributes);

        List<NetworkParticipantAttribute> result = resourceUnderTest.getParticipantAttributeByCompany(1);

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(networkParticipantService).getParticipantAttributesByNetworkParticipantId(1);
    }

    // ==================== POST /reference/participants/attributes ====================

    @Test
    @DisplayName("addOrUpdateParticipantAttribute - Add new attribute")
    void testAddOrUpdateParticipantAttribute_AddNew() {
        participantAttribute.setId(0);
        when(networkParticipantService.addParticipantAttribute(
                any(InttraPrincipal.class), any(NetworkParticipantAttribute.class)))
                .thenReturn(participantAttribute);

        NetworkParticipantAttribute result = resourceUnderTest.addOrUpdateParticipantAttribute(
                securityContext, participantAttribute);

        assertNotNull(result);
        verify(networkParticipantService).addParticipantAttribute(principal, participantAttribute);
    }

    @Test
    @DisplayName("addOrUpdateParticipantAttribute - Update existing attribute")
    void testAddOrUpdateParticipantAttribute_Update() {
        participantAttribute.setId(1);
        when(networkParticipantService.updateParticipantAttribute(
                any(InttraPrincipal.class), any(NetworkParticipantAttribute.class)))
                .thenReturn(participantAttribute);

        NetworkParticipantAttribute result = resourceUnderTest.addOrUpdateParticipantAttribute(
                securityContext, participantAttribute);

        assertNotNull(result);
        verify(networkParticipantService).updateParticipantAttribute(principal, participantAttribute);
    }

    // ==================== DELETE /reference/participants/attributes/{participantAttributeId} ====================

    @Test
    @DisplayName("deleteParticipantAttribute - Success")
    void testDeleteParticipantAttribute_Success() {
        doNothing().when(networkParticipantService).deleteParticipantAttribute(principal, 1);

        resourceUnderTest.deleteParticipantAttribute(securityContext, 1);

        verify(networkParticipantService).deleteParticipantAttribute(principal, 1);
    }

    // ==================== GET /reference/participants/export ====================

    @Test
    @DisplayName("exportCompany - Success")
    void testExportCompany_Success() {
        StreamingOutput streamingOutput = outputStream -> outputStream.write("test".getBytes());
        when(networkParticipantService.exportFile(
                any(InttraPrincipal.class), any(NetworkParticipantSearchAttributes.class)))
                .thenReturn(streamingOutput);

        Response response = resourceUnderTest.exportCompany(
                securityContext, "Test Company", null, null, null, false);

        assertNotNull(response);
        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
        verify(networkParticipantService).exportFile(any(InttraPrincipal.class), any(NetworkParticipantSearchAttributes.class));
    }

    @Test
    @DisplayName("exportCompany - Bad Request when all params empty")
    void testExportCompany_BadRequestWhenAllParamsEmpty() {
        Response response = resourceUnderTest.exportCompany(
                securityContext, null, null, null, null, false);

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), response.getStatus());
    }

    @Test
    @DisplayName("exportCompany - Bad Request when invalid inttraCompanyId")
    void testExportCompany_BadRequestWhenInvalidInttraCompanyId() {
        Response response = resourceUnderTest.exportCompany(
                securityContext, null, "invalid", null, null, false);

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), response.getStatus());
    }

    @Test
    @DisplayName("exportCompany - Success with inttraCompanyId")
    void testExportCompany_SuccessWithInttraCompanyId() {
        StreamingOutput streamingOutput = outputStream -> outputStream.write("test".getBytes());
        when(networkParticipantService.exportFile(
                any(InttraPrincipal.class), any(NetworkParticipantSearchAttributes.class)))
                .thenReturn(streamingOutput);

        Response response = resourceUnderTest.exportCompany(
                securityContext, null, "1000", null, null, false);

        assertNotNull(response);
        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
    }

    @Test
    @DisplayName("exportCompany - Bad Request on service exception")
    void testExportCompany_BadRequestOnServiceException() {
        when(networkParticipantService.exportFile(
                any(InttraPrincipal.class), any(NetworkParticipantSearchAttributes.class)))
                .thenThrow(new RuntimeException("Service error"));

        Response response = resourceUnderTest.exportCompany(
                securityContext, "Test", null, null, null, false);

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), response.getStatus());
    }

    // ==================== Additional Edge Cases ====================

    @Test
    @DisplayName("getParticipantsTree - Success with companyId=0")
    void testGetParticipantsTree_SuccessWithCompanyIdZero() {
        when(securityContext.getUserPrincipal()).thenReturn(user);
        when(user.getCompanyId()).thenReturn(1000);
        when(networkParticipantService.findNetworkParticipant(1000))
                .thenReturn(Optional.of(networkParticipant));
        when(networkParticipantService.searchNetworkParticipant(any(NetworkParticipantSearchAttributes.class)))
                .thenReturn(networkParticipantList);

        List<NetworkParticipant> result = resourceUnderTest.getParticipantsTree(securityContext, null, 0);

        assertNotNull(result);
        verify(networkParticipantService).findNetworkParticipant(1000);
    }

    @Test
    @DisplayName("getAllRelatedParticipants - Success with companyId=0 and non-admin user")
    void testGetAllRelatedParticipants_SuccessWithCompanyIdZeroNonAdmin() {
        when(securityContext.getUserPrincipal()).thenReturn(user);
        when(user.getCompanyId()).thenReturn(2000);
        when(networkParticipantService.findNetworkParticipant(2000))
                .thenReturn(Optional.of(networkParticipant));
        when(networkParticipantService.searchNetworkParticipant(any(NetworkParticipantSearchAttributes.class)))
                .thenReturn(networkParticipantList);

        List<NetworkParticipant> result = resourceUnderTest.getAllRelatedParticipants(securityContext, 0);

        assertNotNull(result);
        verify(networkParticipantService).findNetworkParticipant(2000);
    }

    @Test
    @DisplayName("searchNetworkParticipants - Success with all params")
    void testSearchNetworkParticipants_SuccessWithAllParams() {
        when(networkParticipantService.searchNetworkParticipants(any(InttraPrincipal.class), any(NetworkParticipantSearchAttributes.class)))
                .thenReturn(networkParticipants);

        NetworkParticipants result = resourceUnderTest.searchNetworkParticipants(
                securityContext, "100", "Test", "1000", "CARR123", "SCAC", "Shipper", 
                200, true, true, "TestCity", "US", 500, 0, "name", "ASC");

        assertNotNull(result);
        verify(networkParticipantService).searchNetworkParticipants(any(InttraPrincipal.class), any(NetworkParticipantSearchAttributes.class));
    }

    @Test
    @DisplayName("getNetworkParticipant with query params - Success with all params")
    void testGetNetworkParticipantWithQuery_SuccessWithAllParams() {
        when(networkParticipantService.searchNetworkParticipant(any(NetworkParticipantSearchAttributes.class)))
                .thenReturn(networkParticipantList);

        List<NetworkParticipant> result = resourceUnderTest.getNetworkParticipant(
                "100", "Test", "1000", "CARR123", "SCAC", "Shipper", 200, true, true, "TestCity", "US", 500, 0);

        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    @DisplayName("getSubModuleEntitlement - Success with fromParent=true")
    void testGetSubModuleEntitlement_SuccessWithFromParent() {
        List<SubModuleEntitlement> entitlements = Arrays.asList(subModuleEntitlement);
        when(networkParticipantService.getSubModuleEntitlements(
                any(ModuleType.class), any(ParticipantIdentifier.class), anyBoolean()))
                .thenReturn(entitlements);

        List<SubModuleEntitlement> result = resourceUnderTest.getSubModuleEntitlement(
                ModuleType.BillOfLading, 1, null, true);

        assertNotNull(result);
        verify(networkParticipantService).getSubModuleEntitlements(
                eq(ModuleType.BillOfLading), any(ParticipantIdentifier.class), eq(true));
    }

    @Test
        @DisplayName("getAllAvailableEntitlements - Success")
        void testGetAllAvailableEntitlements_Success() {
        List<Entitlement> entitlements = Arrays.asList(entitlement);
        when(networkParticipantService.getAllAvailableEntitlements()).thenReturn(entitlements);

                List<Entitlement> result = resourceUnderTest.getAllAvailableEntitlements();

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(networkParticipantService, times(1)).getAllAvailableEntitlements();
    }

    @Test
        @DisplayName("getAllAvailableEntitlements - Empty list")
        void testGetAllAvailableEntitlements_EmptyList() {
        when(networkParticipantService.getAllAvailableEntitlements()).thenReturn(Collections.emptyList());

                List<Entitlement> result = resourceUnderTest.getAllAvailableEntitlements();

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(networkParticipantService, times(1)).getAllAvailableEntitlements();
    }

    @Test
        @DisplayName("getAllAvailableEntitlements - Propagates service exception")
        void testGetAllAvailableEntitlements_PropagatesServiceException() {
        when(networkParticipantService.getAllAvailableEntitlements()).thenThrow(new RuntimeException("Service failure"));

        RuntimeException exception = assertThrows(RuntimeException.class,
                                () -> resourceUnderTest.getAllAvailableEntitlements());

        assertEquals("Service failure", exception.getMessage());
        verify(networkParticipantService, times(1)).getAllAvailableEntitlements();
    }

        @Test
        @DisplayName("deleteSubModuleEntitlement - Delegates principal and module")
        void testDeleteSubModuleEntitlement_DelegatesPrincipalAndModule() {
                doNothing().when(networkParticipantService).deleteSubModuleEntitlement(principal, ModuleType.Booking, 1);

                resourceUnderTest.deleteSubModuleEntitlement(securityContext, ModuleType.Booking, 1);

                verify(networkParticipantService).deleteSubModuleEntitlement(principal, ModuleType.Booking, 1);
        }
}
