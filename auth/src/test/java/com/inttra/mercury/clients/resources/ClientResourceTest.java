package com.inttra.mercury.clients.resources;

import com.inttra.mercury.auth.model.Client;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.auth.persistence.mapper.aurora.RolesMapper;
import com.inttra.mercury.base.GuiceDatabaseRule;
import com.inttra.mercury.base.IntegrationTest;
import com.inttra.mercury.clients.model.ClientRole;
import com.inttra.mercury.clients.model.Status;
import com.inttra.mercury.clients.persistence.ClientDao;
import com.inttra.mercury.clients.persistence.mapper.aurora.ClientMapper;
import com.inttra.mercury.clients.persistence.mapper.aurora.ClientMapperReadOnly;
import com.inttra.mercury.clients.providers.inttra.ClientService;
import com.inttra.mercury.config.ApplicationConfiguration;
import com.inttra.mercury.config.MailConfig;
import com.inttra.mercury.db.migration.ServiceName;
import com.inttra.mercury.entitlements.persistence.mapper.aurora.EntitlementsMapper;
import com.inttra.mercury.entitlements.providers.inttra.EntitlementsService;
import com.inttra.mercury.security.CryptoLib;
import com.inttra.mercury.utils.email.EmailClient;
import com.inttra.mercury.utils.email.EmailValidator;
import com.inttra.mercury.utils.misc.RandomGenerator;
import com.inttra.mercury.utils.templateengine.TemplateEngine;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;
import org.junit.AfterClass;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Test;
import org.junit.experimental.categories.Category;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 *
 */
@Category(IntegrationTest.class)
public class ClientResourceTest {
    public static final String ROLE_CREATION_FAILED_ERROR_MESSAGE = "Role Creation Failed";
    public static final String CLIENT_ALREADY_EXISTS_ERROR_MESSAGE = "Client Already Exists";
    public static final String MISSING_COMPANY_ID_ERROR_MESSAGE = "Missing Company Id";
    public static final String MISSING_EMAIL_ERROR_MESSAGE = "Missing Customer Email Address";
    public static final String EMAIL_ADDRESS_IS_INVALID = "Email Address is Invalid";
    public static final String ROLES_MISSING_ERROR_MESSAGE = "Roles Missing";


    public static final String CLIENT_SECRET = "Secret";

    private static ClientResource instance;

    private static Client expectedClientResult;

    private static Client expectInttraClientResult;

    private static Client testDeactivateClient;

    private static Client testActivateClient;

    private static Client expectedClientResultForRole;

    private static List<String> clientIds = null;

    private static Set<String> clientRoles = new HashSet<>();

    private static CryptoLib cryptoLib = new CryptoLib();

    protected static SecurityContext securityContext;

    @ClassRule
    public static GuiceDatabaseRule databaseRule = new GuiceDatabaseRule(
            Arrays.asList(ClientMapper.class, ClientMapperReadOnly.class, EntitlementsMapper.class, RolesMapper.class),
            Collections.emptyList(),
            ServiceName.NETWORK_PARTICIPANT, ServiceName.AUTH
    );

    @BeforeClass
    public static void before() {
        securityContext = mock(SecurityContext.class);
        when(securityContext.getUserPrincipal()).thenReturn(User.builder().userId(123).companyId(1000).companyName("Inttra")
                .firstName("Test").surName("User")
                .entitlements(new HashSet<>(Arrays.asList("ContainerAllocationManagement", "Network", "Booking")))
                .roles(new HashSet<>(Arrays.asList("NETWORK_ADMIN")))
                .build());

        ClientDao clientDao = databaseRule.getInstance(ClientDao.class);
        ApplicationConfiguration applicationConfiguration = new ApplicationConfiguration();
        applicationConfiguration.setMailConfig(MailConfig.builder().senderEmailAddress("raghul.nandagopal@inttra.com").build());
        EmailClient emailClient = mock(EmailClient.class);

        instance = new ClientResource(clientDao, new CryptoLib(), new EmailValidator(), emailClient, new TemplateEngine(), databaseRule.getInstance(EntitlementsService.class), databaseRule.getInstance(ClientService.class));
        expectedClientResult = Client.builder().clientId("4").clientName("Test").clientSecret(CLIENT_SECRET)
                .companyId(1000).clientType("Application").status("Active").callbackUrl("https://inttra.com").domain("*.inttra.com").build();
        expectInttraClientResult = Client.builder().clientId("7").clientName("Test").clientSecret(CLIENT_SECRET)
                .companyId(1000).clientType("Application").status("Active").callbackUrl("https://inttra.com")
                .domain("*.inttra.com").networkParticipantId(119).roles(Collections.emptySet())
                .entitlements(Stream.of("ContainerEvent", "Rates", "ContainerAllocationManagement", "Network", "Vas", "Booking", "OceanSchedule", "IOT").collect(Collectors.toSet())).build();
        testDeactivateClient = Client.builder().clientId("8").clientName("Test").clientSecret(CLIENT_SECRET)
                .companyId(1000).clientType("Application").status(Status.ACTIVE).callbackUrl("https://inttra.com")
                .domain("*.inttra.com").networkParticipantId(119).roles(Collections.emptySet())
                .entitlements(Stream.of("Rates", "ContainerAllocationManagement", "Network", "Booking", "OceanSchedule").collect(Collectors.toSet())).build();
        testActivateClient = Client.builder().clientId("9").clientName("Test").clientSecret(CLIENT_SECRET)
                .companyId(1000).clientType("Application").status(Status.ACTIVE).callbackUrl("https://inttra.com")
                .domain("*.inttra.com").networkParticipantId(119).roles(Collections.emptySet())
                .entitlements(Stream.of("Rates", "ContainerAllocationManagement", "Network", "Booking", "OceanSchedule").collect(Collectors.toSet())).build();
        expectedClientResultForRole = Client.builder().clientId("2").clientName("Test").clientSecret("Secret").clientType("Application").companyId(1000).status("Active").build();
        clientIds = new ArrayList<>();

        ClientRole role1 = ClientRole.builder().clientId(expectedClientResultForRole.getClientId()).role("NETWORK_USER").build();
        ClientRole role2 = ClientRole.builder().clientId(expectedClientResultForRole.getClientId()).role("OCEANSCHEDULE_USER").build();
        clientRoles.add(role1.getRole());
        clientRoles.add(role2.getRole());
        expectedClientResultForRole.setRoles(clientRoles);
        Client client = instance.addClient(expectedClientResultForRole);
        clientIds.add(client.getClientId());

        assertEquals(2, client.getRoles().size());
    }

    @Test
    public void createClient() throws Exception {
        expectedClientResult.setClientId("test1");
        expectedClientResult.setClientSecret(CLIENT_SECRET);
        Client client = instance.addClient(expectedClientResult);
        clientIds.add(expectedClientResult.getClientId());
        assertEquals(expectedClientResult.getClientId(), client.getClientId());
        assertEquals(new Integer(1000), client.getCompanyId());
    }

    @Test
    public void registerClient() {
        Client clientBase = Client.builder().build();

        // test missing company id
        try {
            clientBase.setClientId("-" + RandomGenerator.generateRandomInt());
            instance.registerClient(securityContext, clientBase);
        } catch (WebApplicationException wae) {
            assertEquals(MISSING_COMPANY_ID_ERROR_MESSAGE, wae.getMessage());
        }

        int testCompanyId = 1000;
        clientBase.setCompanyId(testCompanyId);

        // Test missing email
        try {
            clientBase.setClientId(testCompanyId + "-" + RandomGenerator.generateRandomInt());
            instance.registerClient(securityContext, clientBase);
        } catch (WebApplicationException wae) {
            assertEquals(MISSING_EMAIL_ERROR_MESSAGE, wae.getMessage());
        }

        clientBase.setEmailAddress("acom");

        // Test invalid email
        try {
            clientBase.setClientId(testCompanyId + "-" + RandomGenerator.generateRandomInt());
            instance.registerClient(securityContext, clientBase);
        } catch (WebApplicationException wae) {
            assertEquals(EMAIL_ADDRESS_IS_INVALID, wae.getMessage());
        }

        clientBase.setEmailAddress("a@b.com");

        // Test no roles
        try {
            clientBase.setClientId(testCompanyId + "-" + RandomGenerator.generateRandomInt());
            instance.registerClient(securityContext, clientBase);
        } catch (WebApplicationException wae) {
            assertEquals(ROLES_MISSING_ERROR_MESSAGE, wae.getMessage());
        }

        testCompanyId = 800000;
        clientBase.setCompanyId(testCompanyId);

        // Test wrong roles
        try {
            Set<String> wrongRoles = new HashSet<>();
            wrongRoles.add("wrong role");

            clientBase.setRoles(wrongRoles);
            clientBase.setClientId(testCompanyId + "-" + RandomGenerator.generateRandomInt());
            instance.registerClient(securityContext, clientBase);
        } catch (WebApplicationException wae) {
            assertEquals(ROLE_CREATION_FAILED_ERROR_MESSAGE, wae.getMessage());
        }

        clientBase.setRoles(clientRoles);
        clientBase.setCallbackUrl("https://inttra.com");
        clientBase.setDomain("*.inttra.com");
        clientBase.setStatus(Status.ACTIVE);

        Client client = instance.registerClient(securityContext, clientBase);

        clientIds.add(client.getClientId());
        assertEquals(new Integer(testCompanyId), client.getCompanyId());
        assertEquals("https://inttra.com", client.getCallbackUrl());
        assertEquals("*.inttra.com", client.getDomain());
        assertEquals(Status.ACTIVE, client.getStatus());
        assertEquals("123", client.getCreatedBy());

        // Test when client already exists
        try {
            clientBase.setClientId(testCompanyId + "-" + RandomGenerator.generateRandomInt());
            instance.registerClient(securityContext, clientBase);
        } catch (WebApplicationException wae) {
            assertEquals(CLIENT_ALREADY_EXISTS_ERROR_MESSAGE, wae.getMessage());
        }
    }

    @Test
    public void updateClient() throws Exception {
        Client client = instance.addClient(expectedClientResult);
        clientIds.add(expectedClientResult.getClientId());
        Client testClient;

        // Handle invalid client ID
        try {
            client.setClientId("-1");
            instance.updateClient(securityContext, client, client.getClientId());
        } catch (WebApplicationException e) {
            assertEquals(Response.Status.NOT_FOUND.getStatusCode(), e.getResponse().getStatus());
        }

        // Handle mismatch client ID
        try {
            client.setClientId("1000");
            instance.updateClient(securityContext, client, "1");
        } catch (WebApplicationException e) {
            assertEquals(Response.Status.NOT_FOUND.getStatusCode(), e.getResponse().getStatus());
        }

        // Test updating name
        client.setClientId(expectedClientResult.getClientId());
        client.setClientName("Random Name");
        assertEquals(expectedClientResult.getName(), instance.getClient(client.getClientId()).getClientName());
        testClient = instance.updateClient(securityContext, client, client.getClientId());
        assertEquals("Random Name", testClient.getClientName());

        // Test adding roles
        client.setRoles(new HashSet<>(Arrays.asList("NETWORK_USER", "OCEANSCHEDULE_API_USER")));
        assertEquals(instance.getClientRoles(client.getClientId()).size(), 0);
        instance.updateClient(securityContext, client, client.getClientId());
        assertEquals(instance.getClientRoles(client.getClientId()).size(), 2);

        // Test adding invalid roles
        client.setRoles(new HashSet<>(Arrays.asList("123")));
        assertEquals(instance.getClientRoles(client.getClientId()).size(), 2);
        try {
            instance.updateClient(securityContext, client, client.getClientId());
        } catch (WebApplicationException wae) {
            assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), wae.getResponse().getStatus());
        }
        assertEquals(instance.getClientRoles(client.getClientId()).size(), 2);

        // Test removing roles
        client.setRoles(new HashSet<>());
        assertEquals(instance.getClientRoles(client.getClientId()).size(), 2);
        testClient = instance.updateClient(securityContext, client, client.getClientId());
        assertEquals(instance.getClientRoles(client.getClientId()).size(), 0);

        // Verify audit
        assertEquals(testClient.getLastModifiedBy(), "123");
    }

    //TODO: Convert DAO to mock & predict the return result count (to replace flaky assert)

    @Test
    public void getClient() throws Exception {
        expectedClientResult.setClientId("test4");
        Client client = instance.addClient(expectedClientResult);
        clientIds.add(expectedClientResult.getClientId());
        Client client1 = instance.getClient(client.getClientId());
        assertEquals(expectedClientResult.getClientName(), client1.getClientName());

        // handle non-existent client
        try {
            instance.getClient("client-that-does-not-exist");
        } catch (WebApplicationException wae) {
            assertEquals(Response.Status.NOT_FOUND.getStatusCode(), wae.getResponse().getStatus());
        }
    }

    @Test
    public void getClientRoles() throws Exception {
        List<ClientRole> clientRolesResult = instance.getClientRoles(expectedClientResultForRole.getClientId());
        assertEquals(clientRoles.size(), clientRolesResult.size());
        for (ClientRole role : clientRolesResult) {
            assertTrue(clientRoles.contains(role.getRole()));
        }
    }

    @Test
    public void getClientDetailsByInttraCompanyId() {
        expectInttraClientResult.setClientId("test7");

        Client client = instance.addClient(expectInttraClientResult);
        clientIds.add(expectInttraClientResult.getClientId());

        Client client1 = instance.getClient(client.getClientId());

        assertEquals(
                Stream.of(expectInttraClientResult).collect(Collectors.toList()),
                Stream.of(client1).collect(Collectors.toList())
        );
    }

    @Test
    public void deactivateClient() {
        Client client = instance.addClient(testDeactivateClient);
        clientIds.add(testDeactivateClient.getClientId());

        assertEquals(client.getStatus(), Status.ACTIVE);
        assertNull(client.getLastModifiedBy());

        client = instance.deactivateClient(securityContext, testDeactivateClient.getClientId());

        InttraPrincipal currentUser = (InttraPrincipal) securityContext.getUserPrincipal();
        assertEquals(client.getStatus(), Status.INACTIVE);
        assertEquals(client.getLastModifiedBy(), currentUser.getId());
    }

    @Test
    public void activateClient() {
        Client client = instance.addClient(testActivateClient);
        clientIds.add(testActivateClient.getClientId());

        assertEquals(client.getStatus(), Status.ACTIVE);
        assertNull(client.getLastModifiedBy());

        // Since clients are added in activated state, first it needs to be deactivated
        client = instance.deactivateClient(securityContext, testActivateClient.getClientId());
        InttraPrincipal currentUser = (InttraPrincipal) securityContext.getUserPrincipal();
        assertEquals(client.getStatus(), Status.INACTIVE);
        assertEquals(client.getLastModifiedBy(), currentUser.getId());

        client = instance.activateClient(securityContext, testActivateClient.getClientId());
        assertEquals(client.getStatus(), Status.ACTIVE);
    }

    @Test
    public void resetPassword() {
        expectedClientResult.setClientId("resetPassword-test");
        expectedClientResult.setClientSecret(CLIENT_SECRET);
        expectedClientResult.setEmailAddress("fake-email");

        Client client = instance.addClient(expectedClientResult);
        clientIds.add(expectedClientResult.getClientId());

        Client testClient = instance.resetPassword(securityContext, client.getClientId());

        assertNotEquals(client.getClientSecret(), testClient.getClientSecret());
        assertEquals(testClient.getLastModifiedBy(), "123");
    }

    @AfterClass
    public static void after() {
        for (String clientId : clientIds) {
            instance.deleteClientRoles(expectedClientResultForRole.getClientId());
            instance.deleteClient(clientId);
        }
    }
}
