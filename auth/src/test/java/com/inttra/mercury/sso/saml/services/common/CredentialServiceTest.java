package com.inttra.mercury.sso.saml.services.common;

import com.inttra.mercury.auth.common.AuthKeyManager;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.opensaml.xml.security.credential.Credential;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Test class for CredentialService with 100% coverage.
 */
@RunWith(MockitoJUnitRunner.Silent.class)
public class CredentialServiceTest {

    @Mock
    private AuthKeyManager keyManager;

    @Mock
    private Credential credential;

    private CredentialService credentialService;

    @Before
    public void setUp() {
        credentialService = new CredentialService(keyManager);
    }

    // ========== resolveCredential Tests ==========

    /**
     * Test resolveCredential returns credential when found.
     */
    @Test
    public void testResolveCredential_Success() {
        // Arrange
        String entityId = "test-entity-123";
        when(keyManager.getCredential(eq(entityId))).thenReturn(credential);

        // Act
        Credential result = credentialService.resolveCredential(entityId);

        // Assert
        Assert.assertNotNull(result);
        Assert.assertEquals(credential, result);
        verify(keyManager, times(1)).getCredential(eq(entityId));
    }

    /**
     * Test resolveCredential throws exception when credential is null.
     */
    @Test(expected = RuntimeException.class)
    public void testResolveCredential_ThrowsExceptionWhenNull() {
        // Arrange
        String entityId = "test-entity-123";
        when(keyManager.getCredential(eq(entityId))).thenReturn(null);

        // Act
        credentialService.resolveCredential(entityId);

        // Assert - exception should be thrown
    }

    /**
     * Test resolveCredential exception message.
     */
    @Test
    public void testResolveCredential_ExceptionMessage() {
        // Arrange
        String entityId = "test-entity-456";
        when(keyManager.getCredential(eq(entityId))).thenReturn(null);

        try {
            // Act
            credentialService.resolveCredential(entityId);
            Assert.fail("Expected RuntimeException to be thrown");
        } catch (RuntimeException e) {
            // Assert
            Assert.assertTrue(e.getMessage().contains("Security exception occured"));
            Assert.assertTrue(e.getMessage().contains("test-entity-456"));
        }
    }

    /**
     * Test resolveCredential with different entity IDs.
     */
    @Test
    public void testResolveCredential_DifferentEntityIds() {
        // Arrange
        String entityId1 = "entity-1";
        String entityId2 = "entity-2";
        when(keyManager.getCredential(eq(entityId1))).thenReturn(credential);
        when(keyManager.getCredential(eq(entityId2))).thenReturn(credential);

        // Act
        Credential result1 = credentialService.resolveCredential(entityId1);
        Credential result2 = credentialService.resolveCredential(entityId2);

        // Assert
        Assert.assertEquals(credential, result1);
        Assert.assertEquals(credential, result2);
        verify(keyManager, times(1)).getCredential(eq(entityId1));
        verify(keyManager, times(1)).getCredential(eq(entityId2));
    }

    /**
     * Test resolveCredential with null entity ID.
     */
    @Test(expected = RuntimeException.class)
    public void testResolveCredential_NullEntityId() {
        // Arrange
        when(keyManager.getCredential(null)).thenReturn(null);

        // Act
        credentialService.resolveCredential(null);

        // Assert - exception should be thrown
    }

    /**
     * Test resolveCredential with empty entity ID.
     */
    @Test
    public void testResolveCredential_EmptyEntityId() {
        // Arrange
        String entityId = "";
        when(keyManager.getCredential(eq(entityId))).thenReturn(credential);

        // Act
        Credential result = credentialService.resolveCredential(entityId);

        // Assert
        Assert.assertEquals(credential, result);
        verify(keyManager, times(1)).getCredential(eq(entityId));
    }

    /**
     * Test resolveCredential called multiple times.
     */
    @Test
    public void testResolveCredential_MultipleCalls() {
        // Arrange
        String entityId = "test-entity";
        when(keyManager.getCredential(eq(entityId))).thenReturn(credential);

        // Act
        Credential result1 = credentialService.resolveCredential(entityId);
        Credential result2 = credentialService.resolveCredential(entityId);
        Credential result3 = credentialService.resolveCredential(entityId);

        // Assert
        Assert.assertEquals(credential, result1);
        Assert.assertEquals(credential, result2);
        Assert.assertEquals(credential, result3);
        verify(keyManager, times(3)).getCredential(eq(entityId));
    }

    /**
     * Test resolveCredential delegates to keyManager.
     */
    @Test
    public void testResolveCredential_DelegatesToKeyManager() {
        // Arrange
        String entityId = "delegation-test";
        when(keyManager.getCredential(eq(entityId))).thenReturn(credential);

        // Act
        credentialService.resolveCredential(entityId);

        // Assert
        verify(keyManager, times(1)).getCredential(eq(entityId));
    }

    // ========== Constructor Tests ==========

    /**
     * Test constructor initializes keyManager.
     */
    @Test
    public void testConstructor_InitializesKeyManager() {
        // Act
        CredentialService service = new CredentialService(keyManager);

        // Assert
        Assert.assertNotNull(service);
    }

    /**
     * Test constructor with null keyManager.
     */
    @Test
    public void testConstructor_NullKeyManager() {
        // Act
        CredentialService service = new CredentialService(null);

        // Assert
        Assert.assertNotNull(service);
    }

    /**
     * Test resolveCredential with special characters in entity ID.
     */
    @Test
    public void testResolveCredential_SpecialCharactersInEntityId() {
        // Arrange
        String entityId = "entity!@#$%^&*()_+";
        when(keyManager.getCredential(eq(entityId))).thenReturn(credential);

        // Act
        Credential result = credentialService.resolveCredential(entityId);

        // Assert
        Assert.assertEquals(credential, result);
        verify(keyManager, times(1)).getCredential(eq(entityId));
    }

    /**
     * Test resolveCredential with very long entity ID.
     */
    @Test
    public void testResolveCredential_LongEntityId() {
        // Arrange
        String entityId = "a".repeat(1000);
        when(keyManager.getCredential(eq(entityId))).thenReturn(credential);

        // Act
        Credential result = credentialService.resolveCredential(entityId);

        // Assert
        Assert.assertEquals(credential, result);
        verify(keyManager, times(1)).getCredential(eq(entityId));
    }
}
