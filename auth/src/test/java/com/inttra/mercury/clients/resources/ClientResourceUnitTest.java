package com.inttra.mercury.clients.resources;

import com.inttra.mercury.auth.model.Client;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.clients.model.ClientRole;
import com.inttra.mercury.clients.model.Status;
import com.inttra.mercury.clients.persistence.ClientDao;
import com.inttra.mercury.clients.providers.inttra.ClientService;
import com.inttra.mercury.entitlements.model.Entitlement;
import com.inttra.mercury.entitlements.providers.inttra.EntitlementsService;
import com.inttra.mercury.security.CryptoLib;
import com.inttra.mercury.utils.email.EmailClient;
import com.inttra.mercury.utils.email.EmailValidator;
import com.inttra.mercury.utils.templateengine.TemplateEngine;
import freemarker.template.TemplateException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;
import org.apache.ibatis.exceptions.PersistenceException;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * Unit tests for ClientResource
 */
@RunWith(MockitoJUnitRunner.Silent.class)
public class ClientResourceUnitTest {

    @Mock
    private ClientDao clientDao;

    @Mock
    private CryptoLib cryptoLib;

    @Mock
    private EmailValidator emailValidator;

    @Mock
    private EmailClient emailClient;

    @Mock
    private TemplateEngine templateEngine;

    @Mock
    private EntitlementsService entitlementsService;

    @Mock
    private ClientService clientService;

    @Mock
    private SecurityContext securityContext;

    private ClientResource clientResource;

    private InttraPrincipal testUser;

    @Before
    public void setup() {
        clientResource = new ClientResource(clientDao, cryptoLib, emailValidator, emailClient, 
                templateEngine, entitlementsService, clientService);

        testUser = User.builder()
                .userId(123)
                .companyId(1000)
                .build();
        testUser.setId("123");

        when(securityContext.getUserPrincipal()).thenReturn(testUser);
    }

    @Test
    public void testConstructor() {
        assertNotNull(clientResource);
    }

    // ============= registerClient Tests =============

    @Test
    public void testRegisterClient_WithValidClient_CreatesClientAndSendsEmail() throws Exception {
        Set<String> roles = new HashSet<>(Arrays.asList("NETWORK_USER"));

        Client clientRequest = Client.builder()
                .companyId(2000)
                .emailAddress("test@example.com")
                .clientName("Test Client")
                .roles(roles)
                .build();

        Client createdClient = Client.builder()
                .clientId("2000-123456")
                .companyId(2000)
                .clientSecret("hashed-secret")
                .emailAddress("test@example.com")
                .clientName("Test Client")
                .status(Status.ACTIVE)
                .build();

        when(emailValidator.validate("test@example.com")).thenReturn(true);
        when(cryptoLib.hash(anyString())).thenReturn("hashed-secret");
        when(clientDao.createClientForCompanyId(any(Client.class))).thenReturn(createdClient);
        when(templateEngine.prepareCustomerCommEmailMessage(any(Client.class))).thenReturn("email-body");

        Client result = clientResource.registerClient(securityContext, clientRequest);

        assertNotNull(result);
        assertEquals("2000-123456", result.getClientId());
        assertEquals(Status.ACTIVE, result.getStatus());
        verify(emailClient).sendClientSetupMail(eq("test@example.com"), anyString());
        verify(clientDao).createClientForCompanyId(any(Client.class));
    }

    @Test(expected = WebApplicationException.class)
    public void testRegisterClient_WithMissingCompanyId_ThrowsBadRequest() {
        Client clientRequest = Client.builder()
                .emailAddress("test@example.com")
                .build();

        try {
            clientResource.registerClient(securityContext, clientRequest);
        } catch (WebApplicationException e) {
            assertEquals(ClientResource.MISSING_COMPANY_ID_ERROR_MESSAGE, e.getMessage());
            assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), e.getResponse().getStatus());
            throw e;
        }
    }

    @Test(expected = WebApplicationException.class)
    public void testRegisterClient_WithZeroCompanyId_ThrowsBadRequest() {
        Client clientRequest = Client.builder()
                .companyId(0)
                .emailAddress("test@example.com")
                .build();

        try {
            clientResource.registerClient(securityContext, clientRequest);
        } catch (WebApplicationException e) {
            assertEquals(ClientResource.MISSING_COMPANY_ID_ERROR_MESSAGE, e.getMessage());
            assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), e.getResponse().getStatus());
            throw e;
        }
    }

    @Test(expected = WebApplicationException.class)
    public void testRegisterClient_WithMissingEmail_ThrowsBadRequest() {
        Client clientRequest = Client.builder()
                .companyId(2000)
                .build();

        try {
            clientResource.registerClient(securityContext, clientRequest);
        } catch (WebApplicationException e) {
            assertEquals(ClientResource.MISSING_EMAIL_ERROR_MESSAGE, e.getMessage());
            assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), e.getResponse().getStatus());
            throw e;
        }
    }

    @Test(expected = WebApplicationException.class)
    public void testRegisterClient_WithInvalidEmail_ThrowsBadRequest() {
        Client clientRequest = Client.builder()
                .companyId(2000)
                .emailAddress("invalid-email")
                .build();

        when(emailValidator.validate("invalid-email")).thenReturn(false);

        try {
            clientResource.registerClient(securityContext, clientRequest);
        } catch (WebApplicationException e) {
            assertEquals(ClientResource.EMAIL_ADDRESS_IS_INVALID, e.getMessage());
            assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), e.getResponse().getStatus());
            throw e;
        }
    }

    @Test(expected = WebApplicationException.class)
    public void testRegisterClient_WithMissingRoles_ThrowsBadRequest() {
        Client clientRequest = Client.builder()
                .companyId(2000)
                .emailAddress("test@example.com")
                .build();

        when(emailValidator.validate("test@example.com")).thenReturn(true);

        try {
            clientResource.registerClient(securityContext, clientRequest);
        } catch (WebApplicationException e) {
            assertEquals(ClientResource.ROLES_MISSING_ERROR_MESSAGE, e.getMessage());
            assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), e.getResponse().getStatus());
            throw e;
        }
    }

    @Test(expected = WebApplicationException.class)
    public void testRegisterClient_WithEmptyRoles_ThrowsBadRequest() {
        Client clientRequest = Client.builder()
                .companyId(2000)
                .emailAddress("test@example.com")
                .roles(new HashSet<>())
                .build();

        when(emailValidator.validate("test@example.com")).thenReturn(true);

        try {
            clientResource.registerClient(securityContext, clientRequest);
        } catch (WebApplicationException e) {
            assertEquals(ClientResource.ROLES_MISSING_ERROR_MESSAGE, e.getMessage());
            assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), e.getResponse().getStatus());
            throw e;
        }
    }

    @Test(expected = WebApplicationException.class)
    public void testRegisterClient_WithExistingNonInttraClient_ThrowsBadRequest() {
        Set<String> roles = new HashSet<>(Arrays.asList("NETWORK_USER"));

        Client clientRequest = Client.builder()
                .companyId(2000)
                .emailAddress("test@example.com")
                .roles(roles)
                .build();

        Client existingClient = Client.builder()
                .clientId("2000-999999")
                .companyId(2000)
                .build();

        when(emailValidator.validate("test@example.com")).thenReturn(true);
        when(clientDao.getClientbyCompanyId(2000, Status.ACTIVE)).thenReturn(Arrays.asList(existingClient));

        try {
            clientResource.registerClient(securityContext, clientRequest);
        } catch (WebApplicationException e) {
            assertEquals(ClientResource.CLIENT_ALREADY_EXISTS_ERROR_MESSAGE, e.getMessage());
            assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), e.getResponse().getStatus());
            throw e;
        }
    }

    @Test
    public void testRegisterClient_WithExistingInttraClient_AllowsMultipleClients() throws Exception {
        Set<String> roles = new HashSet<>(Arrays.asList("NETWORK_USER"));

        Client clientRequest = Client.builder()
                .companyId(1000)
                .emailAddress("test@example.com")
                .roles(roles)
                .build();

        Client existingClient = Client.builder()
                .clientId("1000-999999")
                .companyId(1000)
                .build();

        Client createdClient = Client.builder()
                .clientId("1000-123456")
                .companyId(1000)
                .clientSecret("hashed-secret")
                .emailAddress("test@example.com")
                .status(Status.ACTIVE)
                .build();

        when(emailValidator.validate("test@example.com")).thenReturn(true);
        when(clientDao.getClientbyCompanyId(1000, Status.ACTIVE)).thenReturn(Arrays.asList(existingClient));
        when(cryptoLib.hash(anyString())).thenReturn("hashed-secret");
        when(clientDao.createClientForCompanyId(any(Client.class))).thenReturn(createdClient);
        when(templateEngine.prepareCustomerCommEmailMessage(any(Client.class))).thenReturn("email-body");

        Client result = clientResource.registerClient(securityContext, clientRequest);

        assertNotNull(result);
        assertEquals("1000-123456", result.getClientId());
    }

    @Test(expected = WebApplicationException.class)
    public void testRegisterClient_WhenEmailSendFails_DeletesClientAndThrows() throws Exception {
        Set<String> roles = new HashSet<>(Arrays.asList("NETWORK_USER"));

        Client clientRequest = Client.builder()
                .companyId(2000)
                .emailAddress("test@example.com")
                .roles(roles)
                .build();

        Client createdClient = Client.builder()
                .clientId("2000-123456")
                .companyId(2000)
                .clientSecret("hashed-secret")
                .emailAddress("test@example.com")
                .status(Status.ACTIVE)
                .build();

        when(emailValidator.validate("test@example.com")).thenReturn(true);
        when(cryptoLib.hash(anyString())).thenReturn("hashed-secret");
        when(clientDao.createClientForCompanyId(any(Client.class))).thenReturn(createdClient);
        when(templateEngine.prepareCustomerCommEmailMessage(any(Client.class))).thenThrow(new TemplateException("error", null));

        try {
            clientResource.registerClient(securityContext, clientRequest);
        } catch (WebApplicationException e) {
            assertEquals(ClientResource.EMAIL_COMMUNICATION_FAILED_ERROR_MESSAGE, e.getMessage());
            assertEquals(Response.Status.INTERNAL_SERVER_ERROR.getStatusCode(), e.getResponse().getStatus());
            verify(clientDao).delete(anyString());
            throw e;
        }
    }

    // ============= resetPassword Tests =============

    @Test
    public void testResetPassword_WithValidClient_ResetsPasswordAndSendsEmail() throws Exception {
        Client existingClient = Client.builder()
                .clientId("test-client")
                .companyId(1000)
                .networkParticipantId(100)
                .emailAddress("test@example.com")
                .build();

        Client updatedClient = Client.builder()
                .clientId("test-client")
                .companyId(1000)
                .clientSecret("new-hashed-secret")
                .emailAddress("test@example.com")
                .lastModifiedBy("123")
                .build();

        when(clientDao.getClient("test-client")).thenReturn(existingClient);
        when(cryptoLib.hash(anyString())).thenReturn("new-hashed-secret");
        when(clientService.resetPassword(any(Client.class), anyString())).thenReturn(updatedClient);
        when(templateEngine.prepareClientPwdResetEmail(any(Client.class))).thenReturn("email-body");

        Client result = clientResource.resetPassword(securityContext, "test-client");

        assertNotNull(result);
        assertEquals("test-client", result.getClientId());
        assertEquals("123", result.getLastModifiedBy());
        verify(clientService).resetPassword(any(Client.class), eq("new-hashed-secret"));
        verify(emailClient).sendClientSetupMail(eq("test@example.com"), anyString());
    }

    @Test(expected = WebApplicationException.class)
    public void testResetPassword_WithNonExistentClient_ThrowsNotFound() {
        when(clientDao.getClient("unknown-client")).thenReturn(null);

        try {
            clientResource.resetPassword(securityContext, "unknown-client");
        } catch (WebApplicationException e) {
            assertEquals(Response.Status.NOT_FOUND.getStatusCode(), e.getResponse().getStatus());
            throw e;
        }
    }

    @Test(expected = WebApplicationException.class)
    public void testResetPassword_WithMissingEmail_ThrowsInternalServerError() {
        Client existingClient = Client.builder()
                .clientId("test-client")
                .companyId(1000)
                .networkParticipantId(100)
                .build();

        when(clientDao.getClient("test-client")).thenReturn(existingClient);

        try {
            clientResource.resetPassword(securityContext, "test-client");
        } catch (WebApplicationException e) {
            assertEquals(ClientResource.MISSING_EMAIL_ERROR_MESSAGE, e.getMessage());
            assertEquals(Response.Status.INTERNAL_SERVER_ERROR.getStatusCode(), e.getResponse().getStatus());
            throw e;
        }
    }

    @Test(expected = WebApplicationException.class)
    public void testResetPassword_WhenUpdateFails_ThrowsInternalServerError() {
        Client existingClient = Client.builder()
                .clientId("test-client")
                .companyId(1000)
                .networkParticipantId(100)
                .emailAddress("test@example.com")
                .build();

        when(clientDao.getClient("test-client")).thenReturn(existingClient);
        when(cryptoLib.hash(anyString())).thenReturn("new-hashed-secret");
        when(clientService.resetPassword(any(Client.class), anyString())).thenThrow(new RuntimeException("DB error"));

        try {
            clientResource.resetPassword(securityContext, "test-client");
        } catch (WebApplicationException e) {
            assertEquals(ClientResource.SECRET_UPDATE_ERROR_MESSAGE, e.getMessage());
            assertEquals(Response.Status.INTERNAL_SERVER_ERROR.getStatusCode(), e.getResponse().getStatus());
            throw e;
        }
    }

    @Test(expected = WebApplicationException.class)
    public void testResetPassword_WhenEmailFails_ThrowsInternalServerError() throws Exception {
        Client existingClient = Client.builder()
                .clientId("test-client")
                .companyId(1000)
                .networkParticipantId(100)
                .emailAddress("test@example.com")
                .build();

        Client updatedClient = Client.builder()
                .clientId("test-client")
                .companyId(1000)
                .clientSecret("new-hashed-secret")
                .emailAddress("test@example.com")
                .build();

        when(clientDao.getClient("test-client")).thenReturn(existingClient);
        when(cryptoLib.hash(anyString())).thenReturn("new-hashed-secret");
        when(clientService.resetPassword(any(Client.class), anyString())).thenReturn(updatedClient);
        when(templateEngine.prepareClientPwdResetEmail(any(Client.class))).thenThrow(new IOException("Email error"));

        try {
            clientResource.resetPassword(securityContext, "test-client");
        } catch (WebApplicationException e) {
            assertEquals(ClientResource.EMAIL_COMMUNICATION_FAILED_ERROR_MESSAGE, e.getMessage());
            assertEquals(Response.Status.INTERNAL_SERVER_ERROR.getStatusCode(), e.getResponse().getStatus());
            throw e;
        }
    }

    // ============= getClient Tests =============

    @Test
    public void testGetClient_WithValidClientId_ReturnsEnrichedClient() {
        Client testClient = Client.builder()
                .clientId("test-client")
                .companyId(1000)
                .networkParticipantId(100)
                .build();

        List<Entitlement> entitlements = Arrays.asList(
                Entitlement.builder().networkParticipantId(100).module("Booking").build()
        );

        List<ClientRole> clientRoles = Arrays.asList(
                ClientRole.builder().clientId("test-client").role("NETWORK_USER").build()
        );

        when(clientDao.getClient("test-client")).thenReturn(testClient);
        when(entitlementsService.getEntitlements(100)).thenReturn(entitlements);
        when(clientDao.getClientRoles("test-client")).thenReturn(clientRoles);

        Client result = clientResource.getClient("test-client");

        assertNotNull(result);
        assertEquals("test-client", result.getClientId());
        assertNotNull(result.getEntitlements());
        assertTrue(result.getEntitlements().contains("Booking"));
        assertNotNull(result.getRoles());
        assertTrue(result.getRoles().contains("NETWORK_USER"));
    }

    @Test(expected = WebApplicationException.class)
    public void testGetClient_WithNonExistentClient_ThrowsNotFound() {
        when(clientDao.getClient("unknown-client")).thenReturn(null);

        try {
            clientResource.getClient("unknown-client");
        } catch (WebApplicationException e) {
            assertEquals(Response.Status.NOT_FOUND.getStatusCode(), e.getResponse().getStatus());
            throw e;
        }
    }

    // ============= getClientDetailsByInttraCompanyId Tests =============

    @Test
    public void testGetClientDetailsByInttraCompanyId_WithActiveClientsOnly_ReturnsActiveClients() {
        Client client1 = Client.builder()
                .clientId("client-1")
                .companyId(1000)
                .networkParticipantId(100)
                .status(Status.ACTIVE)
                .build();

        Client client2 = Client.builder()
                .clientId("client-2")
                .companyId(1000)
                .networkParticipantId(100)
                .status(Status.ACTIVE)
                .build();

        List<Entitlement> entitlements = Arrays.asList(
                Entitlement.builder().networkParticipantId(100).module("Booking").build()
        );

        List<ClientRole> clientRoles = Arrays.asList(
                ClientRole.builder().role("NETWORK_USER").build()
        );

        when(clientDao.getClientbyCompanyId(1000, Status.ACTIVE)).thenReturn(Arrays.asList(client1, client2));
        when(entitlementsService.getEntitlements(100)).thenReturn(entitlements);
        when(clientDao.getClientRoles(anyString())).thenReturn(clientRoles);

        List<Client> results = clientResource.getClientDetailsByInttraCompanyId(1000, false);

        assertNotNull(results);
        assertEquals(2, results.size());
        verify(clientDao, never()).getClientbyCompanyId(1000, Status.INACTIVE);
    }

    @Test
    public void testGetClientDetailsByInttraCompanyId_WithIncludeInactive_ReturnsAllClients() {
        Client activeClient = Client.builder()
                .clientId("active-client")
                .companyId(1000)
                .networkParticipantId(100)
                .status(Status.ACTIVE)
                .build();

        Client inactiveClient = Client.builder()
                .clientId("inactive-client")
                .companyId(1000)
                .networkParticipantId(100)
                .status(Status.INACTIVE)
                .build();

        when(clientDao.getClientbyCompanyId(1000, Status.ACTIVE)).thenReturn(new ArrayList<>(Arrays.asList(activeClient)));
        when(clientDao.getClientbyCompanyId(1000, Status.INACTIVE)).thenReturn(Arrays.asList(inactiveClient));
        when(entitlementsService.getEntitlements(100)).thenReturn(null);
        when(clientDao.getClientRoles(anyString())).thenReturn(null);

        List<Client> results = clientResource.getClientDetailsByInttraCompanyId(1000, true);

        assertNotNull(results);
        assertEquals(2, results.size());
        verify(clientDao).getClientbyCompanyId(1000, Status.ACTIVE);
        verify(clientDao).getClientbyCompanyId(1000, Status.INACTIVE);
    }

    @Test(expected = WebApplicationException.class)
    public void testGetClientDetailsByInttraCompanyId_WithNullCompanyId_ThrowsBadRequest() {
        try {
            clientResource.getClientDetailsByInttraCompanyId(null, false);
        } catch (WebApplicationException e) {
            assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), e.getResponse().getStatus());
            throw e;
        }
    }

    @Test(expected = WebApplicationException.class)
    public void testGetClientDetailsByInttraCompanyId_WithZeroCompanyId_ThrowsBadRequest() {
        try {
            clientResource.getClientDetailsByInttraCompanyId(0, false);
        } catch (WebApplicationException e) {
            assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), e.getResponse().getStatus());
            throw e;
        }
    }

    // ============= addClient Tests (Deprecated) =============

    @Test
    public void testAddClient_WithValidClient_CreatesClient() {
        Set<String> roles = new HashSet<>(Arrays.asList("NETWORK_USER", "BOOKING_API_USER"));

        Client clientRequest = Client.builder()
                .clientId("test-client")
                .clientSecret("plain-secret")
                .companyId(1000)
                .roles(roles)
                .build();

        Client createdClient = Client.builder()
                .clientId("test-client")
                .clientSecret("hashed-secret")
                .companyId(1000)
                .build();

        when(cryptoLib.hash("plain-secret")).thenReturn("hashed-secret");
        when(clientDao.createClientForCompanyId(any(Client.class))).thenReturn(createdClient);

        Client result = clientResource.addClient(clientRequest);

        assertNotNull(result);
        assertEquals("test-client", result.getClientId());
        assertEquals("plain-secret", result.getClientSecret());
        verify(clientDao, times(2)).addClientRole(any(ClientRole.class));
    }

    @Test(expected = WebApplicationException.class)
    public void testAddClient_WithInvalidRole_RollsBackAndThrows() {
        Set<String> roles = new HashSet<>(Arrays.asList("INVALID_ROLE"));

        Client clientRequest = Client.builder()
                .clientId("test-client")
                .clientSecret("plain-secret")
                .companyId(1000)
                .roles(roles)
                .build();

        Client createdClient = Client.builder()
                .clientId("test-client")
                .clientSecret("hashed-secret")
                .companyId(1000)
                .build();

        when(cryptoLib.hash("plain-secret")).thenReturn("hashed-secret");
        when(clientDao.createClientForCompanyId(any(Client.class))).thenReturn(createdClient);
        doThrow(new PersistenceException()).when(clientDao).addClientRole(any(ClientRole.class));

        try {
            clientResource.addClient(clientRequest);
        } catch (WebApplicationException e) {
            assertEquals(ClientResource.ROLE_CREATION_FAILED_ERROR_MESSAGE, e.getMessage());
            assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), e.getResponse().getStatus());
            verify(clientDao).delete("test-client");
            throw e;
        }
    }

    @Test(expected = WebApplicationException.class)
    public void testAddClient_WhenCreationFails_ThrowsInternalServerError() {
        Client clientRequest = Client.builder()
                .clientId("test-client")
                .clientSecret("plain-secret")
                .companyId(1000)
                .build();

        when(cryptoLib.hash("plain-secret")).thenReturn("hashed-secret");
        when(clientDao.createClientForCompanyId(any(Client.class))).thenThrow(new PersistenceException());

        try {
            clientResource.addClient(clientRequest);
        } catch (WebApplicationException e) {
            assertEquals(ClientResource.CLIENT_CREATION_FAILED_ERROR_MESSAGE, e.getMessage());
            assertEquals(Response.Status.INTERNAL_SERVER_ERROR.getStatusCode(), e.getResponse().getStatus());
            throw e;
        }
    }

    // ============= deactivateClient Tests =============

    @Test
    public void testDeactivateClient_WithActiveClient_DeactivatesClient() {
        Client activeClient = Client.builder()
                .clientId("test-client")
                .companyId(1000)
                .status(Status.ACTIVE)
                .build();

        Client deactivatedClient = Client.builder()
                .clientId("test-client")
                .companyId(1000)
                .status(Status.INACTIVE)
                .lastModifiedBy("123")
                .build();

        when(clientDao.getClient("test-client")).thenReturn(activeClient);
        when(clientDao.updateClient(any(Client.class))).thenReturn(deactivatedClient);

        Client result = clientResource.deactivateClient(securityContext, "test-client");

        assertNotNull(result);
        assertEquals(Status.INACTIVE, result.getStatus());
        assertEquals("123", result.getLastModifiedBy());
        verify(clientDao).updateClient(any(Client.class));
    }

    // ============= activateClient Tests =============

    @Test
    public void testActivateClient_WithInactiveClient_ActivatesClient() {
        Client inactiveClient = Client.builder()
                .clientId("test-client")
                .companyId(1000)
                .status(Status.INACTIVE)
                .build();

        Client activatedClient = Client.builder()
                .clientId("test-client")
                .companyId(1000)
                .status(Status.ACTIVE)
                .lastModifiedBy("123")
                .build();

        when(clientDao.getClient("test-client")).thenReturn(null);
        when(clientDao.getClient("test-client", Status.INACTIVE)).thenReturn(inactiveClient);
        when(clientDao.updateClient(any(Client.class))).thenReturn(activatedClient);

        Client result = clientResource.activateClient(securityContext, "test-client");

        assertNotNull(result);
        assertEquals(Status.ACTIVE, result.getStatus());
        assertEquals("123", result.getLastModifiedBy());
        verify(clientDao).updateClient(any(Client.class));
    }

    @Test(expected = WebApplicationException.class)
    public void testActivateClient_WithNonExistentClient_ThrowsNotFound() {
        when(clientDao.getClient("unknown-client")).thenReturn(null);
        when(clientDao.getClient("unknown-client", Status.INACTIVE)).thenReturn(null);

        try {
            clientResource.activateClient(securityContext, "unknown-client");
        } catch (WebApplicationException e) {
            assertEquals(ClientResource.CLIENT_DOES_NOT_EXIST_ERROR_MESSAGE, e.getMessage());
            assertEquals(Response.Status.NOT_FOUND.getStatusCode(), e.getResponse().getStatus());
            throw e;
        }
    }

    // ============= updateClient Tests =============

    @Test
    public void testUpdateClient_WithValidClient_UpdatesClient() {
        Client existingClient = Client.builder()
                .clientId("test-client")
                .companyId(1000)
                .clientName("Old Name")
                .build();

        Client clientRequest = Client.builder()
                .clientId("test-client")
                .clientName("New Name")
                .build();

        Client updatedClient = Client.builder()
                .clientId("test-client")
                .companyId(1000)
                .clientName("New Name")
                .lastModifiedBy("123")
                .build();

        when(clientDao.getClient("test-client")).thenReturn(existingClient);
        when(clientService.updateClient(any(InttraPrincipal.class), eq(clientRequest), eq(existingClient)))
                .thenReturn(updatedClient);

        Client result = clientResource.updateClient(securityContext, clientRequest, "test-client");

        assertNotNull(result);
        assertEquals("New Name", result.getClientName());
        verify(clientService).updateClient(any(InttraPrincipal.class), eq(clientRequest), eq(existingClient));
    }

    @Test(expected = WebApplicationException.class)
    public void testUpdateClient_WithNonExistentClient_ThrowsNotFound() {
        Client clientRequest = Client.builder()
                .clientId("test-client")
                .build();

        when(clientDao.getClient("test-client")).thenReturn(null);

        try {
            clientResource.updateClient(securityContext, clientRequest, "test-client");
        } catch (WebApplicationException e) {
            assertEquals(Response.Status.NOT_FOUND.getStatusCode(), e.getResponse().getStatus());
            throw e;
        }
    }

    @Test(expected = WebApplicationException.class)
    public void testUpdateClient_WithMismatchedClientId_ThrowsNotFound() {
        Client existingClient = Client.builder()
                .clientId("test-client")
                .companyId(1000)
                .build();

        Client clientRequest = Client.builder()
                .clientId("different-client")
                .build();

        when(clientDao.getClient("test-client")).thenReturn(existingClient);

        try {
            clientResource.updateClient(securityContext, clientRequest, "test-client");
        } catch (WebApplicationException e) {
            assertEquals(Response.Status.NOT_FOUND.getStatusCode(), e.getResponse().getStatus());
            throw e;
        }
    }

    // ============= deleteClient Tests =============

    @Test
    public void testDeleteClient_DeletesClient() {
        clientResource.deleteClient("test-client");

        verify(clientDao).delete("test-client");
    }

    // ============= getClientRoles Tests =============

    @Test
    public void testGetClientRoles_ReturnsClientRoles() {
        List<ClientRole> roles = Arrays.asList(
                ClientRole.builder().clientId("test-client").role("NETWORK_USER").build(),
                ClientRole.builder().clientId("test-client").role("BOOKING_API_USER").build()
        );

        when(clientDao.getClientRoles("test-client")).thenReturn(roles);

        List<ClientRole> result = clientResource.getClientRoles("test-client");

        assertNotNull(result);
        assertEquals(2, result.size());
        verify(clientDao).getClientRoles("test-client");
    }

    // ============= addClientRole Tests =============

    @Test
    public void testAddClientRole_WithValidRoles_AddsRoles() {
        List<ClientRole> roles = Arrays.asList(
                ClientRole.builder().clientId("test-client").role("NETWORK_USER").build(),
                ClientRole.builder().clientId("test-client").role("BOOKING_API_USER").build()
        );

        clientResource.addClientRole("test-client", roles);

        verify(clientDao, times(2)).addClientRole(any(ClientRole.class));
    }

    @Test(expected = WebApplicationException.class)
    public void testAddClientRole_WithMismatchedClientId_ThrowsBadRequest() {
        List<ClientRole> roles = Arrays.asList(
                ClientRole.builder().clientId("different-client").role("NETWORK_USER").build()
        );

        try {
            clientResource.addClientRole("test-client", roles);
        } catch (WebApplicationException e) {
            assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), e.getResponse().getStatus());
            throw e;
        }
    }

    // ============= deleteClientRoles Tests =============

    @Test
    public void testDeleteClientRoles_DeletesAllRoles() {
        clientResource.deleteClientRoles("test-client");

        verify(clientDao).deleteClientRoles("test-client");
    }
}
