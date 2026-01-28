package com.inttra.mercury.eblproviders.resource;

import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.base.IntegrationTest;
import com.inttra.mercury.base.NetworkParticipantIntegrationTestBase;
import com.inttra.mercury.eblproviders.model.CarrierEblProviderConnection;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.SecurityContext;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.experimental.categories.Category;

import java.util.List;

import static org.junit.Assert.*;

@Category(IntegrationTest.class)
public class CarrierEBLProviderConnectionResourceIT extends NetworkParticipantIntegrationTestBase {

    static CarrierEBLProviderConnectionResource instance;

    @BeforeClass
    public static void before() {
        instance = getInstance(CarrierEBLProviderConnectionResource.class);
    }

    private SecurityContext getSecurityContext() {
        return new SecurityContext() {
            @Override
            public java.security.Principal getUserPrincipal() {
                return User.builder().loginName("integration-user").build();
            }
            @Override
            public boolean isUserInRole(String role) { return true; }
            @Override
            public boolean isSecure() { return false; }
            @Override
            public String getAuthenticationScheme() { return "TEST"; }
        };
    }


    /**
     * Happy path: create connection (independent)
     */
    @Test
    public void testCreateConnection() {
        CarrierEblProviderConnection newConn = CarrierEblProviderConnection.builder()
            .carrierNetworkParticipantId(122L)
            .eblProviderId(1L)
            .preferredEBLProviderCodeId(1L)
            .active(true)
            .build();
        CarrierEblProviderConnection created = instance.createConnection(getSecurityContext(), newConn);
        assertNotNull(created);
        assertEquals(Long.valueOf(122L), created.getCarrierNetworkParticipantId());
        assertEquals(Long.valueOf(1L), created.getEblProviderId());
        assertEquals(Long.valueOf(1L), created.getPreferredEBLProviderCodeId());
        assertTrue(created.getActive());
        // Cleanup
        instance.deleteConnection(getSecurityContext(), created.getId());
    }

    /**
     * Happy path: get connection by ID (independent)
     */
    @Test
    public void testGetConnection() {
        CarrierEblProviderConnection newConn = CarrierEblProviderConnection.builder()
            .carrierNetworkParticipantId(125L)
            .eblProviderId(2L)
            .preferredEBLProviderCodeId(2L)
            .active(true)
            .build();
        CarrierEblProviderConnection created = instance.createConnection(getSecurityContext(), newConn);
        CarrierEblProviderConnection conn = instance.getConnection(created.getId());
        assertNotNull(conn);
        assertEquals(created.getId(), conn.getId());
        assertEquals(Long.valueOf(125L), conn.getCarrierNetworkParticipantId());
        assertEquals(Long.valueOf(2L), conn.getEblProviderId());
        assertEquals(Long.valueOf(2L), conn.getPreferredEBLProviderCodeId());
        // Cleanup
        instance.deleteConnection(getSecurityContext(), created.getId());
    }

    /**
     * Happy path: update connection (independent)
     */
    @Test
    public void testUpdateConnection() {
        CarrierEblProviderConnection newConn = CarrierEblProviderConnection.builder()
            .carrierNetworkParticipantId(126L)
            .eblProviderId(3L)
            .preferredEBLProviderCodeId(1L)
            .active(true)
            .build();
        CarrierEblProviderConnection created = instance.createConnection(getSecurityContext(), newConn);
        created.setActive(false);
        CarrierEblProviderConnection updated = instance.updateConnection(getSecurityContext(), created.getId(), created);
        assertNotNull(updated);
        assertEquals(created.getId(), updated.getId());
        assertFalse(updated.getActive());
        // Cleanup
        instance.deleteConnection(getSecurityContext(), created.getId());
    }

    /**
     * Happy path: activate connection (independent)
     */
    @Test
    public void testActivateConnection() {
        CarrierEblProviderConnection newConn = CarrierEblProviderConnection.builder()
            .carrierNetworkParticipantId(127L)
            .eblProviderId(4L)
            .preferredEBLProviderCodeId(2L)
            .active(false)
            .build();
        CarrierEblProviderConnection created = instance.createConnection(getSecurityContext(), newConn);
        CarrierEblProviderConnection activated = instance.activateConnection(getSecurityContext(), created.getId());
        assertNotNull(activated);
        assertTrue(activated.getActive());
        // Cleanup
        instance.deleteConnection(getSecurityContext(), created.getId());
    }

    /**
     * Happy path: deactivate connection (independent)
     */
    @Test
    public void testDeactivateConnection() {
        CarrierEblProviderConnection newConn = CarrierEblProviderConnection.builder()
            .carrierNetworkParticipantId(128L)
            .eblProviderId(5L)
            .preferredEBLProviderCodeId(1L)
            .active(true)
            .build();
        CarrierEblProviderConnection created = instance.createConnection(getSecurityContext(), newConn);
        CarrierEblProviderConnection deactivated = instance.deactivateConnection(getSecurityContext(), created.getId());
        assertNotNull(deactivated);
        assertFalse(deactivated.getActive());
        // Cleanup
        instance.deleteConnection(getSecurityContext(), created.getId());
    }

    /**
     * Happy path: delete connection (independent)
     */
    @Test
    public void testDeleteConnection() {
        CarrierEblProviderConnection newConn = CarrierEblProviderConnection.builder()
            .carrierNetworkParticipantId(129L)
            .eblProviderId(6L)
            .preferredEBLProviderCodeId(2L)
            .active(true)
            .build();
        CarrierEblProviderConnection created = instance.createConnection(getSecurityContext(), newConn);
        assertNotNull(created);
        instance.deleteConnection(getSecurityContext(), created.getId());
        try {
            instance.getConnection(created.getId());
            fail("Expected WebApplicationException for deleted connection");
        } catch (WebApplicationException e) {
            assertEquals(404, e.getResponse().getStatus());
        }
    }

    /**
     * 7. Negative path: get connection by invalid ID
     */
    @Test(expected = WebApplicationException.class)
    public void test07_GetConnectionNotFound() {
        instance.getConnection(-999L);
    }

    /**
     * Negative path: get connection by invalid ID
     */
    @Test(expected = WebApplicationException.class)
    public void testGetConnectionNotFound() {
        instance.getConnection(-999L);
    }


    /**
     * Validation: missing required fields (carrierNetworkParticipantId)
     */
    @Test(expected = WebApplicationException.class)
    public void testCreateConnection_MissingCarrierNetworkParticipantId() {
        CarrierEblProviderConnection newConn = CarrierEblProviderConnection.builder()
            // .carrierNetworkParticipantId(130L) // missing
            .eblProviderId(1L)
            .preferredEBLProviderCodeId(1L)
            .active(true)
            .build();
        instance.createConnection(getSecurityContext(), newConn);
    }

    /**
     * Validation: missing required fields (eblProviderId)
     */
    @Test(expected = WebApplicationException.class)
    public void testCreateConnection_MissingEblProviderId() {
        CarrierEblProviderConnection newConn = CarrierEblProviderConnection.builder()
            .carrierNetworkParticipantId(130L)
            // .eblProviderId(1L) // missing
            .preferredEBLProviderCodeId(1L)
            .active(true)
            .build();
        instance.createConnection(getSecurityContext(), newConn);
    }

    /**
     * Validation: invalid preferredEBLProviderCodeId (not found in DB)
     */
    @Test
    public void testCreateConnection_InvalidPreferredCodeId() {
        CarrierEblProviderConnection newConn = CarrierEblProviderConnection.builder()
            .carrierNetworkParticipantId(130L)
            .eblProviderId(1L)
            .preferredEBLProviderCodeId(99999L) // assume not found
            .active(true)
            .build();
        try {
            instance.createConnection(getSecurityContext(), newConn);
            fail("Expected WebApplicationException for invalid preferredEBLProviderCodeId");
        } catch (WebApplicationException e) {
            assertEquals(400, e.getResponse().getStatus());
        }
    }

    /**
     * Edge case: duplicate creation (same carrierNetworkParticipantId, eblProviderId, preferredEBLProviderCodeId)
     */
    @Test
    public void testCreateConnection_Duplicate() {
        CarrierEblProviderConnection newConn = CarrierEblProviderConnection.builder()
            .carrierNetworkParticipantId(131L)
            .eblProviderId(2L)
            .preferredEBLProviderCodeId(1L)
            .active(true)
            .build();
        CarrierEblProviderConnection created = instance.createConnection(getSecurityContext(), newConn);
        assertNotNull(created);
        try {
            instance.createConnection(getSecurityContext(), newConn);
            fail("Expected WebApplicationException for duplicate creation");
        } catch (WebApplicationException e) {
            assertTrue(e.getResponse().getStatus() == 400 || e.getResponse().getStatus() == 409);
        } finally {
            instance.deleteConnection(getSecurityContext(), created.getId());
        }
    }
}
