package com.inttra.mercury.clients.providers.inttra;

import com.inttra.mercury.auth.model.Client;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.persistence.RolesDao;
import com.inttra.mercury.clients.model.ClientRole;
import com.inttra.mercury.clients.persistence.ClientDao;
import com.inttra.mercury.entitlements.model.Entitlement;
import com.inttra.mercury.entitlements.providers.inttra.EntitlementsService;
import com.inttra.mercury.security.CryptoLib;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import org.apache.ibatis.exceptions.PersistenceException;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * Unit tests for ClientService
 */
@RunWith(MockitoJUnitRunner.Silent.class)
public class ClientServiceUnitTest {

    @Mock
    private ClientDao clientDao;

    @Mock
    private RolesDao rolesDao;

    @Mock
    private CryptoLib cryptoLib;

    @Mock
    private EntitlementsService entitlementsService;

    private ClientService clientService;

    @Before
    public void setup() {
        clientService = new ClientService(clientDao, rolesDao, cryptoLib, entitlementsService);
    }

    @Test
    public void testConstructor() {
        assertNotNull(clientService);
    }

    // ============= validateCredentials Tests =============

    @Test
    public void testValidateCredentials_WithValidClientCredentialsGrant_ReturnsClient() {
        String clientId = "test-client";
        String clientSecret = "test-secret";
        String grantType = ClientService.CLIENT_CREDENTIALS;

        Client testClient = Client.builder()
                .clientId(clientId)
                .clientSecret("hashed-secret")
                .networkParticipantId(100)
                .companyId(1000)
                .build();

        List<Entitlement> entitlements = Arrays.asList(
                Entitlement.builder().networkParticipantId(100).module("Booking").build()
        );

        List<ClientRole> clientRoles = Arrays.asList(
                ClientRole.builder().clientId(clientId).role("NETWORK_USER").build()
        );

        when(clientDao.getClient(clientId)).thenReturn(testClient);
        when(entitlementsService.getEntitlements(100)).thenReturn(entitlements);
        when(clientDao.getClientRoles(clientId)).thenReturn(clientRoles);
        when(cryptoLib.verifyHash(clientSecret, "hashed-secret")).thenReturn(true);

        Client result = clientService.validateCredentials(clientId, clientSecret, grantType);

        assertNotNull(result);
        assertEquals(clientId, result.getClientId());
        assertNotNull(result.getEntitlements());
        assertEquals(1, result.getEntitlements().size());
        assertTrue(result.getEntitlements().contains("Booking"));
        assertNotNull(result.getRoles());
        assertEquals(1, result.getRoles().size());
        assertTrue(result.getRoles().contains("NETWORK_USER"));
    }

    @Test
    public void testValidateCredentials_WithAuthorizationCodeGrant_ReturnsClient() {
        String clientId = "test-client";
        String clientSecret = "test-secret";
        String grantType = "authorization_code";

        Client testClient = Client.builder()
                .clientId(clientId)
                .clientSecret("hashed-secret")
                .companyId(1000)
                .networkParticipantId(100)
                .build();

        when(clientDao.getClient(clientId)).thenReturn(testClient);
        when(entitlementsService.getEntitlements(anyString())).thenReturn(null);
        when(clientDao.getClientRoles(clientId)).thenReturn(null);
        when(cryptoLib.verifyHash(clientSecret, "hashed-secret")).thenReturn(true);

        Client result = clientService.validateCredentials(clientId, clientSecret, grantType);

        assertNotNull(result);
        assertEquals(clientId, result.getClientId());
    }

    @Test
    public void testValidateCredentials_WithPasswordGrantAndNoSecret_ReturnsClient() {
        String clientId = "test-client";
        String clientSecret = "test-secret";
        String grantType = ClientService.PASSWORD;

        Client testClient = Client.builder()
                .clientId(clientId)
                .clientSecret(null)
                .companyId(1000)
                .networkParticipantId(100)
                .build();

        when(clientDao.getClient(clientId)).thenReturn(testClient);
        when(entitlementsService.getEntitlements(anyString())).thenReturn(null);
        when(clientDao.getClientRoles(clientId)).thenReturn(null);

        Client result = clientService.validateCredentials(clientId, clientSecret, grantType);

        assertNotNull(result);
        assertEquals(clientId, result.getClientId());
        verify(cryptoLib, never()).verifyHash(anyString(), anyString());
    }

    @Test
    public void testValidateCredentials_WithSessionKeyGrant_ReturnsClient() {
        String clientId = "test-client";
        String clientSecret = "test-secret";
        String grantType = ClientService.SESSION_KEY;

        Client testClient = Client.builder()
                .clientId(clientId)
                .clientSecret("hashed-secret")
                .companyId(1000)
                .networkParticipantId(100)
                .build();

        when(clientDao.getClient(clientId)).thenReturn(testClient);
        when(entitlementsService.getEntitlements(anyString())).thenReturn(null);
        when(clientDao.getClientRoles(clientId)).thenReturn(null);

        Client result = clientService.validateCredentials(clientId, clientSecret, grantType);

        assertNotNull(result);
        assertEquals(clientId, result.getClientId());
        verify(cryptoLib, never()).verifyHash(anyString(), anyString());
    }

    @Test(expected = WebApplicationException.class)
    public void testValidateCredentials_WithNullClient_ThrowsUnauthorized() {
        when(clientDao.getClient(anyString())).thenReturn(null);

        try {
            clientService.validateCredentials("unknown-client", "secret", ClientService.CLIENT_CREDENTIALS);
        } catch (WebApplicationException e) {
            assertEquals(Response.Status.UNAUTHORIZED.getStatusCode(), e.getResponse().getStatus());
            throw e;
        }
    }

    @Test(expected = WebApplicationException.class)
    public void testValidateCredentials_WithInvalidSecretForClientCredentials_ThrowsUnauthorized() {
        String clientId = "test-client";
        String clientSecret = "wrong-secret";
        String grantType = ClientService.CLIENT_CREDENTIALS;

        Client testClient = Client.builder()
                .clientId(clientId)
                .clientSecret("hashed-secret")
                .companyId(1000)
                .networkParticipantId(100)
                .build();

        when(clientDao.getClient(clientId)).thenReturn(testClient);
        when(entitlementsService.getEntitlements(anyString())).thenReturn(null);
        when(clientDao.getClientRoles(clientId)).thenReturn(null);
        when(cryptoLib.verifyHash(clientSecret, "hashed-secret")).thenReturn(false);

        try {
            clientService.validateCredentials(clientId, clientSecret, grantType);
        } catch (WebApplicationException e) {
            assertEquals(Response.Status.UNAUTHORIZED.getStatusCode(), e.getResponse().getStatus());
            throw e;
        }
    }

    @Test(expected = WebApplicationException.class)
    public void testValidateCredentials_WithInvalidSecretForAuthorizationCode_ThrowsUnauthorized() {
        String clientId = "test-client";
        String clientSecret = "wrong-secret";
        String grantType = "authorization_code";

        Client testClient = Client.builder()
                .clientId(clientId)
                .clientSecret("hashed-secret")
                .companyId(1000)
                .networkParticipantId(100)
                .build();

        when(clientDao.getClient(clientId)).thenReturn(testClient);
        when(entitlementsService.getEntitlements(anyString())).thenReturn(null);
        when(clientDao.getClientRoles(clientId)).thenReturn(null);
        when(cryptoLib.verifyHash(clientSecret, "hashed-secret")).thenReturn(false);

        try {
            clientService.validateCredentials(clientId, clientSecret, grantType);
        } catch (WebApplicationException e) {
            assertEquals(Response.Status.UNAUTHORIZED.getStatusCode(), e.getResponse().getStatus());
            throw e;
        }
    }

    @Test
    public void testValidateCredentials_WithPlainTextSecretMatch_ReturnsClient() {
        String clientId = "test-client";
        String clientSecret = "plain-secret";
        String grantType = ClientService.CLIENT_CREDENTIALS;

        Client testClient = Client.builder()
                .clientId(clientId)
                .clientSecret("plain-secret")
                .companyId(1000)
                .networkParticipantId(100)
                .build();

        when(clientDao.getClient(clientId)).thenReturn(testClient);
        when(entitlementsService.getEntitlements(anyString())).thenReturn(null);
        when(clientDao.getClientRoles(clientId)).thenReturn(null);
        when(cryptoLib.verifyHash(clientSecret, "plain-secret")).thenReturn(false);

        Client result = clientService.validateCredentials(clientId, clientSecret, grantType);

        assertNotNull(result);
        assertEquals(clientId, result.getClientId());
    }

    @Test
    public void testValidateCredentials_WithEmptyClientSecret_ReturnsClient() {
        String clientId = "test-client";
        String clientSecret = "any-secret";
        String grantType = ClientService.CLIENT_CREDENTIALS;

        Client testClient = Client.builder()
                .clientId(clientId)
                .clientSecret("")
                .companyId(1000)
                .networkParticipantId(100)
                .build();

        when(clientDao.getClient(clientId)).thenReturn(testClient);
        when(entitlementsService.getEntitlements(anyString())).thenReturn(null);
        when(clientDao.getClientRoles(clientId)).thenReturn(null);

        Client result = clientService.validateCredentials(clientId, clientSecret, grantType);

        assertNotNull(result);
        assertEquals(clientId, result.getClientId());
        verify(cryptoLib, never()).verifyHash(anyString(), anyString());
    }

    // ============= getClient Tests =============

    @Test
    public void testGetClient_WithValidClientId_ReturnsEnrichedClient() {
        String clientId = "test-client";

        Client testClient = Client.builder()
                .clientId(clientId)
                .networkParticipantId(100)
                .companyId(1000)
                .build();

        List<Entitlement> entitlements = Arrays.asList(
                Entitlement.builder().networkParticipantId(100).module("Booking").build(),
                Entitlement.builder().networkParticipantId(100).module("Network").build()
        );

        List<ClientRole> clientRoles = Arrays.asList(
                ClientRole.builder().clientId(clientId).role("NETWORK_USER").build(),
                ClientRole.builder().clientId(clientId).role("BOOKING_API_USER").build()
        );

        when(clientDao.getClient(clientId)).thenReturn(testClient);
        when(entitlementsService.getEntitlements(100)).thenReturn(entitlements);
        when(clientDao.getClientRoles(clientId)).thenReturn(clientRoles);

        Client result = clientService.getClient(clientId);

        assertNotNull(result);
        assertEquals(clientId, result.getClientId());
        assertNotNull(result.getEntitlements());
        assertEquals(2, result.getEntitlements().size());
        assertTrue(result.getEntitlements().contains("Booking"));
        assertTrue(result.getEntitlements().contains("Network"));
        assertNotNull(result.getRoles());
        assertEquals(2, result.getRoles().size());
        assertTrue(result.getRoles().contains("NETWORK_USER"));
        assertTrue(result.getRoles().contains("BOOKING_API_USER"));
    }

    @Test(expected = WebApplicationException.class)
    public void testGetClient_WithNullClient_ThrowsUnauthorized() {
        when(clientDao.getClient(anyString())).thenReturn(null);

        try {
            clientService.getClient("unknown-client");
        } catch (WebApplicationException e) {
            assertEquals(Response.Status.UNAUTHORIZED.getStatusCode(), e.getResponse().getStatus());
            throw e;
        }
    }

    @Test
    public void testGetClient_WithNullEntitlements_ReturnsClientWithoutEntitlements() {
        String clientId = "test-client";

        Client testClient = Client.builder()
                .clientId(clientId)
                .networkParticipantId(100)
                .companyId(1000)
                .build();

        when(clientDao.getClient(clientId)).thenReturn(testClient);
        when(entitlementsService.getEntitlements(100)).thenReturn(null);
        when(clientDao.getClientRoles(clientId)).thenReturn(null);

        Client result = clientService.getClient(clientId);

        assertNotNull(result);
        assertEquals(clientId, result.getClientId());
        // Entitlements may be empty set or null depending on Client class initialization
        if (result.getEntitlements() != null) {
            assertTrue(result.getEntitlements().isEmpty());
        }
        // Roles may be empty set or null depending on Client class initialization
        if (result.getRoles() != null) {
            assertTrue(result.getRoles().isEmpty());
        }
    }

    // ============= getInttraPrincipalForClient Tests =============

    @Test
    public void testGetInttraPrincipalForClient_WithoutSudoParams_ReturnsClientWithChannelAndType() {
        Client testClient = Client.builder()
                .clientId("test-client")
                .companyId(1000)
                .build();

        InttraPrincipal result = clientService.getInttraPrincipalForClient(testClient, null, null);

        assertNotNull(result);
        assertEquals("test-client", result.getId());
        assertEquals(ClientService.API_CHANNEL, result.getChannel());
        assertEquals(ClientService.CLIENT_PRINCIPAL_TYPE, result.getPrincipalType());
    }

    @Test
    public void testGetInttraPrincipalForClient_WithEmptySudoParams_ReturnsClientWithChannelAndType() {
        Client testClient = Client.builder()
                .clientId("test-client")
                .companyId(1000)
                .build();

        InttraPrincipal result = clientService.getInttraPrincipalForClient(testClient, "", "");

        assertNotNull(result);
        assertEquals("test-client", result.getId());
        assertEquals(ClientService.API_CHANNEL, result.getChannel());
        assertEquals(ClientService.CLIENT_PRINCIPAL_TYPE, result.getPrincipalType());
    }

    @Test
    public void testGetInttraPrincipalForClient_WithSudoAdminAndValidModule_ReturnsSudoClient() {
        Set<String> roles = new HashSet<>(Arrays.asList(ClientService.SUDO_ADMIN_ROLE));

        Client testClient = Client.builder()
                .clientId("test-client")
                .companyId(1000)
                .roles(roles)
                .build();

        List<Entitlement> sudoEntitlements = Arrays.asList(
                Entitlement.builder().networkParticipantId(200).module("Booking").build()
        );

        Set<String> moduleRoles = new HashSet<>(Arrays.asList("BOOKING_USER", "BOOKING_ADMIN"));

        when(entitlementsService.getEntitlements("2000")).thenReturn(sudoEntitlements);
        when(rolesDao.getRolesForModule("Booking")).thenReturn(moduleRoles);

        InttraPrincipal result = clientService.getInttraPrincipalForClient(testClient, "2000", "Booking");

        assertNotNull(result);
        assertEquals("test-client", result.getId());
        assertEquals(ClientService.API_CHANNEL, result.getChannel());
        assertEquals(ClientService.CLIENT_PRINCIPAL_TYPE, result.getPrincipalType());
        assertEquals(ClientService.SUDO_CLIENT_TYPE, ((Client) result).getClientType());
        assertEquals(Integer.valueOf(2000), ((Client) result).getCompanyId());
        assertEquals(200, (long) ((Client) result).getNetworkParticipantId());
        assertNotNull(((Client) result).getRoles());
        assertEquals(2, ((Client) result).getRoles().size());
        assertTrue(((Client) result).getRoles().contains("BOOKING_USER"));
        assertTrue(((Client) result).getRoles().contains("BOOKING_ADMIN"));
    }

    @Test(expected = WebApplicationException.class)
    public void testGetInttraPrincipalForClient_WithSudoAdminButInvalidModule_ThrowsUnauthorized() {
        Set<String> roles = new HashSet<>(Arrays.asList(ClientService.SUDO_ADMIN_ROLE));

        Client testClient = Client.builder()
                .clientId("test-client")
                .companyId(1000)
                .roles(roles)
                .build();

        List<Entitlement> sudoEntitlements = Arrays.asList(
                Entitlement.builder().networkParticipantId(200).module("Network").build()
        );

        when(entitlementsService.getEntitlements("2000")).thenReturn(sudoEntitlements);

        try {
            clientService.getInttraPrincipalForClient(testClient, "2000", "Booking");
        } catch (WebApplicationException e) {
            assertEquals(Response.Status.UNAUTHORIZED.getStatusCode(), e.getResponse().getStatus());
            throw e;
        }
    }

    @Test(expected = WebApplicationException.class)
    public void testGetInttraPrincipalForClient_WithSudoAdminButNullEntitlements_ThrowsUnauthorized() {
        Set<String> roles = new HashSet<>(Arrays.asList(ClientService.SUDO_ADMIN_ROLE));

        Client testClient = Client.builder()
                .clientId("test-client")
                .companyId(1000)
                .roles(roles)
                .build();

        when(entitlementsService.getEntitlements("2000")).thenReturn(null);

        try {
            clientService.getInttraPrincipalForClient(testClient, "2000", "Booking");
        } catch (WebApplicationException e) {
            assertEquals(Response.Status.UNAUTHORIZED.getStatusCode(), e.getResponse().getStatus());
            throw e;
        }
    }

    @Test(expected = WebApplicationException.class)
    public void testGetInttraPrincipalForClient_WithSudoAdminButEmptyEntitlements_ThrowsUnauthorized() {
        Set<String> roles = new HashSet<>(Arrays.asList(ClientService.SUDO_ADMIN_ROLE));

        Client testClient = Client.builder()
                .clientId("test-client")
                .companyId(1000)
                .roles(roles)
                .build();

        when(entitlementsService.getEntitlements("2000")).thenReturn(Collections.emptyList());

        try {
            clientService.getInttraPrincipalForClient(testClient, "2000", "Booking");
        } catch (WebApplicationException e) {
            assertEquals(Response.Status.UNAUTHORIZED.getStatusCode(), e.getResponse().getStatus());
            throw e;
        }
    }

    @Test(expected = WebApplicationException.class)
    public void testGetInttraPrincipalForClient_WithoutSudoAdminRole_ThrowsUnauthorized() {
        Set<String> roles = new HashSet<>(Arrays.asList("NETWORK_USER"));

        Client testClient = Client.builder()
                .clientId("test-client")
                .companyId(1000)
                .roles(roles)
                .build();

        try {
            clientService.getInttraPrincipalForClient(testClient, "2000", "Booking");
        } catch (WebApplicationException e) {
            assertEquals(Response.Status.UNAUTHORIZED.getStatusCode(), e.getResponse().getStatus());
            throw e;
        }
    }

    // ============= updateClient Tests =============

    @Test
    public void testUpdateClient_WithClientNameUpdate_UpdatesClientName() {
        InttraPrincipal currentUser = Client.builder()
                .clientId("admin-client")
                .build();
        currentUser.setId("admin-123");

        Client clientRequest = Client.builder()
                .clientName("Updated Name")
                .build();

        Client existingClient = Client.builder()
                .clientId("test-client")
                .clientName("Old Name")
                .companyId(1000)
                .build();

        when(clientDao.getClientRoles("test-client")).thenReturn(Collections.emptyList());
        when(clientDao.updateClient(any(Client.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Client result = clientService.updateClient(currentUser, clientRequest, existingClient);

        assertNotNull(result);
        assertEquals("Updated Name", result.getClientName());
        assertNotNull(result.getLastModifiedByDateUtc());
        assertEquals("admin-123", result.getLastModifiedBy());
        verify(clientDao).updateClient(any(Client.class));
    }

    @Test
    public void testUpdateClient_WithNullClientName_DoesNotUpdateClientName() {
        InttraPrincipal currentUser = Client.builder()
                .clientId("admin-client")
                .build();
        currentUser.setId("admin-123");

        Client clientRequest = Client.builder()
                .clientName(null)
                .build();

        Client existingClient = Client.builder()
                .clientId("test-client")
                .clientName("Original Name")
                .companyId(1000)
                .build();

        when(clientDao.getClientRoles("test-client")).thenReturn(Collections.emptyList());
        when(clientDao.updateClient(any(Client.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Client result = clientService.updateClient(currentUser, clientRequest, existingClient);

        assertNotNull(result);
        assertEquals("Original Name", result.getClientName());
    }

    @Test
    public void testUpdateClient_WithAddingNewRoles_AddsRoles() {
        InttraPrincipal currentUser = Client.builder()
                .clientId("admin-client")
                .build();
        currentUser.setId("admin-123");

        Set<String> newRoles = new HashSet<>(Arrays.asList("NETWORK_USER", "BOOKING_API_USER"));

        Client clientRequest = Client.builder()
                .roles(newRoles)
                .build();

        Client existingClient = Client.builder()
                .clientId("test-client")
                .companyId(1000)
                .build();

        when(clientDao.getClientRoles("test-client")).thenReturn(Collections.emptyList());
        when(clientDao.updateClient(any(Client.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Client result = clientService.updateClient(currentUser, clientRequest, existingClient);

        assertNotNull(result);
        verify(clientDao, times(2)).addClientRole(any(ClientRole.class));
        ArgumentCaptor<ClientRole> captor = ArgumentCaptor.forClass(ClientRole.class);
        verify(clientDao, times(2)).addClientRole(captor.capture());
        List<ClientRole> addedRoles = captor.getAllValues();
        assertEquals(2, addedRoles.size());
    }

    @Test
    public void testUpdateClient_WithRemovingExistingRoles_RemovesRoles() {
        InttraPrincipal currentUser = Client.builder()
                .clientId("admin-client")
                .build();
        currentUser.setId("admin-123");

        Client clientRequest = Client.builder()
                .roles(new HashSet<>())
                .build();

        Client existingClient = Client.builder()
                .clientId("test-client")
                .companyId(1000)
                .build();

        List<ClientRole> existingRoles = Arrays.asList(
                ClientRole.builder().clientId("test-client").role("NETWORK_USER").build(),
                ClientRole.builder().clientId("test-client").role("BOOKING_API_USER").build()
        );

        when(clientDao.getClientRoles("test-client")).thenReturn(existingRoles);
        when(clientDao.updateClient(any(Client.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Client result = clientService.updateClient(currentUser, clientRequest, existingClient);

        assertNotNull(result);
        verify(clientDao, times(2)).deleteClientRole(eq("test-client"), any(ClientRole.class));
    }

    @Test
    public void testUpdateClient_WithMixedRoleChanges_AddsAndRemovesRoles() {
        InttraPrincipal currentUser = Client.builder()
                .clientId("admin-client")
                .build();
        currentUser.setId("admin-123");

        Set<String> newRoles = new HashSet<>(Arrays.asList("NETWORK_USER", "OCEANSCHEDULE_USER"));

        Client clientRequest = Client.builder()
                .roles(newRoles)
                .build();

        Client existingClient = Client.builder()
                .clientId("test-client")
                .companyId(1000)
                .build();

        List<ClientRole> existingRoles = Arrays.asList(
                ClientRole.builder().clientId("test-client").role("NETWORK_USER").build(),
                ClientRole.builder().clientId("test-client").role("BOOKING_API_USER").build()
        );

        when(clientDao.getClientRoles("test-client")).thenReturn(existingRoles);
        when(clientDao.updateClient(any(Client.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Client result = clientService.updateClient(currentUser, clientRequest, existingClient);

        assertNotNull(result);
        verify(clientDao, times(1)).deleteClientRole(eq("test-client"), any(ClientRole.class));
        verify(clientDao, times(1)).addClientRole(any(ClientRole.class));
    }

    @Test(expected = WebApplicationException.class)
    public void testUpdateClient_WithInvalidRole_ThrowsBadRequest() {
        InttraPrincipal currentUser = Client.builder()
                .clientId("admin-client")
                .build();
        currentUser.setId("admin-123");

        Set<String> newRoles = new HashSet<>(Arrays.asList("INVALID_ROLE"));

        Client clientRequest = Client.builder()
                .roles(newRoles)
                .build();

        Client existingClient = Client.builder()
                .clientId("test-client")
                .companyId(1000)
                .build();

        when(clientDao.getClientRoles("test-client")).thenReturn(Collections.emptyList());
        doThrow(new PersistenceException()).when(clientDao).addClientRole(any(ClientRole.class));

        try {
            clientService.updateClient(currentUser, clientRequest, existingClient);
        } catch (WebApplicationException e) {
            assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), e.getResponse().getStatus());
            assertTrue(e.getMessage().contains(ClientService.UPDATING_ROLE_ERROR_MESSAGE));
            assertTrue(e.getMessage().contains("INVALID_ROLE"));
            throw e;
        }
    }

    @Test
    public void testUpdateClient_WithNullRoles_DoesNotModifyRoles() {
        InttraPrincipal currentUser = Client.builder()
                .clientId("admin-client")
                .build();
        currentUser.setId("admin-123");

        Client clientRequest = Client.builder()
                .roles(null)
                .build();

        Client existingClient = Client.builder()
                .clientId("test-client")
                .companyId(1000)
                .build();

        when(clientDao.updateClient(any(Client.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Client result = clientService.updateClient(currentUser, clientRequest, existingClient);

        assertNotNull(result);
        verify(clientDao, never()).getClientRoles(anyString());
        verify(clientDao, never()).addClientRole(any(ClientRole.class));
        verify(clientDao, never()).deleteClientRole(anyString(), any(ClientRole.class));
    }

    // ============= resetPassword Tests =============

    @Test
    public void testResetPassword_UpdatesClientSecret() {
        Client testClient = Client.builder()
                .clientId("test-client")
                .companyId(1000)
                .build();

        String hashedSecret = "new-hashed-secret";

        Client updatedClient = Client.builder()
                .clientId("test-client")
                .clientSecret(hashedSecret)
                .companyId(1000)
                .build();

        when(clientDao.updateSecret(testClient, hashedSecret)).thenReturn(updatedClient);

        Client result = clientService.resetPassword(testClient, hashedSecret);

        assertNotNull(result);
        assertEquals(hashedSecret, result.getClientSecret());
        verify(clientDao).updateSecret(testClient, hashedSecret);
    }
}
