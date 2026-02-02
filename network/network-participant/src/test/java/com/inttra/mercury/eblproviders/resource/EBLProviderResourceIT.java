package com.inttra.mercury.eblproviders.resource;

import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.base.IntegrationTest;
import com.inttra.mercury.base.NetworkParticipantIntegrationTestBase;
import com.inttra.mercury.eblproviders.model.EBLProvider;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.SecurityContext;

import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.experimental.categories.Category;
import org.junit.rules.ExpectedException;

import java.util.List;

import static org.junit.Assert.*;

@Category(IntegrationTest.class)
public class EBLProviderResourceIT extends NetworkParticipantIntegrationTestBase {

    public ExpectedException expectedException = ExpectedException.none();

    static EBLProviderResource instance;

    @BeforeClass
    public static void before() {
        instance = getInstance(EBLProviderResource.class);
    }

    /**
     * Happy path: get all providers
     */
    @Test
    public void testGetAllProviders() {
        List<EBLProvider> result = instance.getAllProviders();
        assertNotNull(result);
    }

    /**
     * Happy path: get active providers
     */
    @Test
    public void testGetActiveProviders() {
        List<EBLProvider> result = instance.getActiveProviders();
        assertNotNull(result);
    }

    /**
     * Happy path: get provider by ID (assumes 1 exists in test data)
     */
    @Test
    public void testGetProviderById() {
        EBLProvider provider = instance.getProvider(1L);
        assertNotNull(provider);
        assertEquals(Long.valueOf(1L), provider.getId());
    }

    /**
     * 404: get provider by invalid ID
     */
    @Test(expected = WebApplicationException.class)
    public void testGetProviderByIdNotFound() {
        expectedException.expect(WebApplicationException.class);
        expectedException.expectMessage("HTTP 404");
        instance.getProvider(-999L);
    }

    /**
     * Happy path: create provider
     */
    @Test
    public void testCreateProvider() {
        EBLProvider provider = EBLProvider.builder()
                .name("IntegrationTestProvider")
                .code("ITP")
                .dcsaCode("DCSA_ITP")
                .active(true)
                .build();
        // Should not throw
        EBLProvider created = instance.createProvider(getSecurityContext(), provider).readEntity(EBLProvider.class);
        assertNotNull(created);
        assertEquals("IntegrationTestProvider", created.getName());
        assertEquals("ITP", created.getCode());
        assertTrue(created.getActive());
    }

    /**
     * Happy path: update provider
     */
    @Test
    public void testUpdateProvider() {
        EBLProvider provider = instance.getProvider(1L);
        provider.setName("UpdatedName");
        EBLProvider updated = instance.updateProvider(getSecurityContext(), 1L, provider);
        assertNotNull(updated);
        assertEquals("UpdatedName", updated.getName());
    }

    /**
     * Happy path: delete provider
     */
    @Test
    public void testDeleteProvider() {
        // Create a provider to delete
        EBLProvider provider = EBLProvider.builder()
                .name("DeleteMe")
                .code("DEL")
                .dcsaCode("DCSA_DEL")
                .active(true)
                .build();
        EBLProvider created = instance.createProvider(getSecurityContext(), provider).readEntity(EBLProvider.class);
        assertNotNull(created);
        // Should not throw
        instance.deleteProvider(getSecurityContext(), created.getId());
        // Should throw on getProvider
        try {
            instance.getProvider(created.getId());
            fail("Expected WebApplicationException for deleted provider");
        } catch (WebApplicationException e) {
            assertEquals(404, e.getResponse().getStatus());
        }
    }

    /**
     * Happy path: activate provider
     */
    @Test
    public void testActivateProvider() {
        EBLProvider provider = instance.getProvider(1L);
        provider.setActive(false);
        EBLProvider deactivated = instance.deactivateProvider(getSecurityContext(), 1L);
        assertFalse(deactivated.getActive());
        EBLProvider activated = instance.activateProvider(getSecurityContext(), 1L);
        assertTrue(activated.getActive());
    }

    /**
     * Happy path: deactivate provider
     */
    @Test
    public void testDeactivateProvider() {
        EBLProvider provider = instance.getProvider(1L);
        EBLProvider deactivated = instance.deactivateProvider(getSecurityContext(), 1L);
        assertFalse(deactivated.getActive());
    }

    // Helper to get a SecurityContext for integration tests
    private SecurityContext getSecurityContext() {
        return new SecurityContext() {
            @Override
            public java.security.Principal getUserPrincipal() {
                // Use the application's existing User or InttraPrincipal implementation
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

    // Additional integration tests for create, update, delete, activate, deactivate can be added as needed.

    /**
     * Validation: missing required fields (name)
     */
    @Test(expected = WebApplicationException.class)
    public void testCreateProvider_MissingName() {
        EBLProvider provider = EBLProvider.builder()
                // .name("NoName") // missing
                .code("NONAME")
                .dcsaCode("DCSA_NONAME")
                .active(true)
                .build();
        instance.createProvider(getSecurityContext(), provider);
    }

    /**
     * Validation: missing required fields (code)
     */
    @Test(expected = WebApplicationException.class)
    public void testCreateProvider_MissingCode() {
        EBLProvider provider = EBLProvider.builder()
                .name("NoCode")
                // .code("NOCODE") // missing
                .dcsaCode("DCSA_NOCODE")
                .active(true)
                .build();
        instance.createProvider(getSecurityContext(), provider);
    }

    /**
     * Validation: duplicate code (should fail with 400 or 409)
     */
    @Test
    public void testCreateProvider_DuplicateCode() {
        EBLProvider provider = EBLProvider.builder()
                .name("DupCode")
                .code("DUPLICATE_CODE")
                .dcsaCode("DCSA_DUP")
                .active(true)
                .build();
        EBLProvider created = instance.createProvider(getSecurityContext(), provider).readEntity(EBLProvider.class);
        assertNotNull(created);
        try {
            instance.createProvider(getSecurityContext(), provider);
            fail("Expected WebApplicationException for duplicate code");
        } catch (WebApplicationException e) {
            assertTrue(e.getResponse().getStatus() == 400 || e.getResponse().getStatus() == 409);
        } finally {
            instance.deleteProvider(getSecurityContext(), created.getId());
        }
    }

    /**
     * Validation: update non-existent provider (should 404)
     */
    @Test(expected = WebApplicationException.class)
    public void testUpdateProvider_NotFound() {
        EBLProvider provider = EBLProvider.builder()
                .name("NotFound")
                .code("NOTFOUND")
                .dcsaCode("DCSA_NOTFOUND")
                .active(true)
                .build();
        instance.updateProvider(getSecurityContext(), -999L, provider);
    }

    /**
     * Validation: delete non-existent provider (should 404)
     */
    @Test(expected = WebApplicationException.class)
    public void testDeleteProvider_NotFound() {
        instance.deleteProvider(getSecurityContext(), -999L);
    }
}
