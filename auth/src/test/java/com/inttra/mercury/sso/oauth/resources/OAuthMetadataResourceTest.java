package com.inttra.mercury.sso.oauth.resources;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.sso.oauth.model.OAuthClientInfo;
import com.inttra.mercury.sso.oauth.model.OAuthMetadata;
import com.inttra.mercury.sso.oauth.model.OAuthMetadataType;
import com.inttra.mercury.sso.oauth.model.ProviderUpdateRequest;
import com.inttra.mercury.sso.oauth.model.ReferrerRequest;
import com.inttra.mercury.sso.oauth.services.OAuthMetadataService;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

import java.util.Arrays;
import java.util.Base64;
import java.util.HashSet;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

/**
 * Test class for OAuthMetadataResource delete endpoint.
 */
public class OAuthMetadataResourceTest {

    private OAuthMetadataService oAuthMetadataService;
    private OAuthMetadataResource oAuthMetadataResource;
    private SecurityContext securityContext;
    private InttraPrincipal loggedInUser;

    @Before
    public void setUp() {
        oAuthMetadataService = mock(OAuthMetadataService.class);
        oAuthMetadataResource = new OAuthMetadataResource(oAuthMetadataService);
        securityContext = mock(SecurityContext.class);
        
        loggedInUser = User.builder()
                .userId(123)
                .companyId(1000)
                .companyName("Inttra")
                .firstName("Test")
                .surName("User")
                .entitlements(new HashSet<>(Arrays.asList("ContainerAllocationManagement", "Network", "Booking")))
                .roles(new HashSet<>(Arrays.asList("SSO_ADMIN")))
                .build();
        
        when(securityContext.getUserPrincipal()).thenReturn(loggedInUser);
    }

    /**
     * Test successful deletion of metadata.
     */
    @Test
    public void testDeleteMetadataSuccess() {
        // Arrange
        String id = "https://accounts.provider.com";
        String metadataType = OAuthMetadataType.PROVIDER.name();
        
        doAnswer(new Answer<Void>() {
            @Override
            public Void answer(InvocationOnMock invocation) throws Throwable {
                InttraPrincipal principal = (InttraPrincipal) invocation.getArgument(0);
                String idArg = (String) invocation.getArgument(1);
                String typeArg = (String) invocation.getArgument(2);
                
                Assert.assertNotNull(principal);
                Assert.assertEquals(loggedInUser.getId(), principal.getId());
                Assert.assertEquals(id, idArg);
                Assert.assertEquals(metadataType, typeArg);
                return null;
            }
        }).when(oAuthMetadataService).deleteMetadata(any(InttraPrincipal.class), eq(id), eq(metadataType));

        // Act
        Response response = oAuthMetadataResource.deleteMetadata(securityContext, id, metadataType, false);

        // Assert
        Assert.assertNotNull(response);
        Assert.assertEquals(Response.Status.NO_CONTENT.getStatusCode(), response.getStatus());
        verify(oAuthMetadataService, times(1)).deleteMetadata(any(InttraPrincipal.class), eq(id), eq(metadataType));
        verifyNoMoreInteractions(oAuthMetadataService);
    }

    /**
     * Test deletion with base64 encoded id.
     */
    @Test
    public void testDeleteMetadataWithEncodedId() {
        // Arrange
        String id = "https://accounts.provider.com";
        String encodedId = Base64.getEncoder().encodeToString(id.getBytes());
        String metadataType = OAuthMetadataType.PROVIDER.name();
        
        doAnswer(new Answer<Void>() {
            @Override
            public Void answer(InvocationOnMock invocation) throws Throwable {
                String idArg = (String) invocation.getArgument(1);
                Assert.assertEquals(id, idArg);
                return null;
            }
        }).when(oAuthMetadataService).deleteMetadata(any(InttraPrincipal.class), eq(id), eq(metadataType));

        // Act
        Response response = oAuthMetadataResource.deleteMetadata(securityContext, encodedId, metadataType, true);

        // Assert
        Assert.assertNotNull(response);
        Assert.assertEquals(Response.Status.NO_CONTENT.getStatusCode(), response.getStatus());
        verify(oAuthMetadataService, times(1)).deleteMetadata(any(InttraPrincipal.class), eq(id), eq(metadataType));
        verifyNoMoreInteractions(oAuthMetadataService);
    }

    /**
     * Test deletion with CLIENT metadata type.
     */
    @Test
    public void testDeleteMetadataClientType() {
        // Arrange
        String id = "test-client-id";
        String metadataType = OAuthMetadataType.CLIENT.name();
        
        doAnswer(new Answer<Void>() {
            @Override
            public Void answer(InvocationOnMock invocation) throws Throwable {
                String typeArg = (String) invocation.getArgument(2);
                Assert.assertEquals(metadataType, typeArg);
                return null;
            }
        }).when(oAuthMetadataService).deleteMetadata(any(InttraPrincipal.class), eq(id), eq(metadataType));

        // Act
        Response response = oAuthMetadataResource.deleteMetadata(securityContext, id, metadataType, false);

        // Assert
        Assert.assertNotNull(response);
        Assert.assertEquals(Response.Status.NO_CONTENT.getStatusCode(), response.getStatus());
        verify(oAuthMetadataService, times(1)).deleteMetadata(any(InttraPrincipal.class), eq(id), eq(metadataType));
        verifyNoMoreInteractions(oAuthMetadataService);
    }

    /**
     * Test deletion throws NotFoundException when metadata not found.
     */
    @Test(expected = NotFoundException.class)
    public void testDeleteMetadataNotFound() {
        // Arrange
        String id = "https://nonexistent.provider.com";
        String metadataType = OAuthMetadataType.PROVIDER.name();
        
        doThrow(new NotFoundException("No metadata found for id: " + id))
                .when(oAuthMetadataService).deleteMetadata(any(InttraPrincipal.class), eq(id), eq(metadataType));

        // Act
        oAuthMetadataResource.deleteMetadata(securityContext, id, metadataType, false);

        // Assert - exception expected
    }

    /**
     * Test deletion throws IllegalArgumentException when id is null.
     */
    @Test(expected = IllegalArgumentException.class)
    public void testDeleteMetadataNullId() {
        // Arrange
        String metadataType = OAuthMetadataType.PROVIDER.name();
        
        doThrow(new IllegalArgumentException("Id cannot be blank"))
                .when(oAuthMetadataService).deleteMetadata(any(InttraPrincipal.class), eq(null), eq(metadataType));

        // Act
        oAuthMetadataResource.deleteMetadata(securityContext, null, metadataType, false);

        // Assert - exception expected
    }

    /**
     * Test deletion throws IllegalArgumentException when id is empty.
     */
    @Test(expected = IllegalArgumentException.class)
    public void testDeleteMetadataEmptyId() {
        // Arrange
        String id = "";
        String metadataType = OAuthMetadataType.PROVIDER.name();
        
        doThrow(new IllegalArgumentException("Id cannot be blank"))
                .when(oAuthMetadataService).deleteMetadata(any(InttraPrincipal.class), eq(id), eq(metadataType));

        // Act
        oAuthMetadataResource.deleteMetadata(securityContext, id, metadataType, false);

        // Assert - exception expected
    }

    /**
     * Test deletion throws IllegalArgumentException when metadataType is invalid.
     */
    @Test(expected = IllegalArgumentException.class)
    public void testDeleteMetadataInvalidType() {
        // Arrange
        String id = "https://accounts.provider.com";
        String metadataType = "INVALID_TYPE";
        
        doThrow(new IllegalArgumentException("Invalid value for MetadataType"))
                .when(oAuthMetadataService).deleteMetadata(any(InttraPrincipal.class), eq(id), eq(metadataType));

        // Act
        oAuthMetadataResource.deleteMetadata(securityContext, id, metadataType, false);

        // Assert - exception expected
    }

    /**
     * Test deletion with special characters in id.
     */
    @Test
    public void testDeleteMetadataSpecialCharactersInId() {
        // Arrange
        String id = "https://accounts.provider.com/oauth?param=test&special=@#$%";
        String metadataType = OAuthMetadataType.PROVIDER.name();
        
        doAnswer(new Answer<Void>() {
            @Override
            public Void answer(InvocationOnMock invocation) throws Throwable {
                String idArg = (String) invocation.getArgument(1);
                Assert.assertEquals(id, idArg);
                Assert.assertTrue(idArg.contains("?"));
                Assert.assertTrue(idArg.contains("&"));
                Assert.assertTrue(idArg.contains("@#$%"));
                return null;
            }
        }).when(oAuthMetadataService).deleteMetadata(any(InttraPrincipal.class), eq(id), eq(metadataType));

        // Act
        Response response = oAuthMetadataResource.deleteMetadata(securityContext, id, metadataType, false);

        // Assert
        Assert.assertNotNull(response);
        Assert.assertEquals(Response.Status.NO_CONTENT.getStatusCode(), response.getStatus());
        verify(oAuthMetadataService, times(1)).deleteMetadata(any(InttraPrincipal.class), eq(id), eq(metadataType));
        verifyNoMoreInteractions(oAuthMetadataService);
    }

    /**
     * Test deletion with very long id.
     */
    @Test
    public void testDeleteMetadataLongId() {
        // Arrange
        StringBuilder longIdBuilder = new StringBuilder("https://accounts.provider.com/");
        for (int i = 0; i < 100; i++) {
            longIdBuilder.append("verylongpath/");
        }
        String longId = longIdBuilder.toString();
        String metadataType = OAuthMetadataType.PROVIDER.name();
        
        doAnswer(new Answer<Void>() {
            @Override
            public Void answer(InvocationOnMock invocation) throws Throwable {
                String idArg = (String) invocation.getArgument(1);
                Assert.assertEquals(longId, idArg);
                Assert.assertTrue(idArg.length() > 1000);
                return null;
            }
        }).when(oAuthMetadataService).deleteMetadata(any(InttraPrincipal.class), eq(longId), eq(metadataType));

        // Act
        Response response = oAuthMetadataResource.deleteMetadata(securityContext, longId, metadataType, false);

        // Assert
        Assert.assertNotNull(response);
        Assert.assertEquals(Response.Status.NO_CONTENT.getStatusCode(), response.getStatus());
        verify(oAuthMetadataService, times(1)).deleteMetadata(any(InttraPrincipal.class), eq(longId), eq(metadataType));
        verifyNoMoreInteractions(oAuthMetadataService);
    }

    /**
     * Test deletion with case variations in metadataType.
     */
    @Test
    public void testDeleteMetadataTypeCase() {
        // Arrange
        String id = "https://accounts.provider.com";
        String metadataType = "provider"; // lowercase
        
        doAnswer(new Answer<Void>() {
            @Override
            public Void answer(InvocationOnMock invocation) throws Throwable {
                String typeArg = (String) invocation.getArgument(2);
                Assert.assertEquals(metadataType, typeArg);
                return null;
            }
        }).when(oAuthMetadataService).deleteMetadata(any(InttraPrincipal.class), eq(id), eq(metadataType));

        // Act
        Response response = oAuthMetadataResource.deleteMetadata(securityContext, id, metadataType, false);

        // Assert
        Assert.assertNotNull(response);
        Assert.assertEquals(Response.Status.NO_CONTENT.getStatusCode(), response.getStatus());
        verify(oAuthMetadataService, times(1)).deleteMetadata(any(InttraPrincipal.class), eq(id), eq(metadataType));
        verifyNoMoreInteractions(oAuthMetadataService);
    }

    /**
     * Test that SecurityContext is properly passed to service layer.
     */
    @Test
    public void testDeleteMetadataSecurityContextPropagation() {
        // Arrange
        String id = "https://accounts.provider.com";
        String metadataType = OAuthMetadataType.PROVIDER.name();
        
        doAnswer(new Answer<Void>() {
            @Override
            public Void answer(InvocationOnMock invocation) throws Throwable {
                InttraPrincipal principal = (InttraPrincipal) invocation.getArgument(0);
                Assert.assertNotNull(principal);
                Assert.assertEquals("123", principal.getId());
                Assert.assertEquals("Test", ((User) principal).getFirstName());
                Assert.assertEquals("User", ((User) principal).getSurName());
                Assert.assertTrue(((User) principal).getRoles().contains("SSO_ADMIN"));
                return null;
            }
        }).when(oAuthMetadataService).deleteMetadata(any(InttraPrincipal.class), eq(id), eq(metadataType));

        // Act
        Response response = oAuthMetadataResource.deleteMetadata(securityContext, id, metadataType, false);

        // Assert
        Assert.assertNotNull(response);
        Assert.assertEquals(Response.Status.NO_CONTENT.getStatusCode(), response.getStatus());
        verify(securityContext, times(1)).getUserPrincipal();
        verify(oAuthMetadataService, times(1)).deleteMetadata(any(InttraPrincipal.class), eq(id), eq(metadataType));
        verifyNoMoreInteractions(oAuthMetadataService);
    }

    /**
     * Test deletion with base64 encoded id containing special characters.
     */
    @Test
    public void testDeleteMetadataEncodedIdWithSpecialChars() {
        // Arrange
        String id = "https://accounts.provider.com/oauth?redirect=http://callback&state=xyz123";
        String encodedId = Base64.getEncoder().encodeToString(id.getBytes());
        String metadataType = OAuthMetadataType.PROVIDER.name();
        
        doAnswer(new Answer<Void>() {
            @Override
            public Void answer(InvocationOnMock invocation) throws Throwable {
                String idArg = (String) invocation.getArgument(1);
                Assert.assertEquals(id, idArg);
                Assert.assertTrue(idArg.contains("redirect="));
                Assert.assertTrue(idArg.contains("state="));
                return null;
            }
        }).when(oAuthMetadataService).deleteMetadata(any(InttraPrincipal.class), eq(id), eq(metadataType));

        // Act
        Response response = oAuthMetadataResource.deleteMetadata(securityContext, encodedId, metadataType, true);

        // Assert
        Assert.assertNotNull(response);
        Assert.assertEquals(Response.Status.NO_CONTENT.getStatusCode(), response.getStatus());
        verify(oAuthMetadataService, times(1)).deleteMetadata(any(InttraPrincipal.class), eq(id), eq(metadataType));
        verifyNoMoreInteractions(oAuthMetadataService);
    }

    // ========== createOrUpdateStaticMetadata Tests ==========

    /**
     * Test createOrUpdateStaticMetadata with PROVIDER type.
     */
    @Test
    public void testCreateOrUpdateStaticMetadata_Provider() {
        // Arrange
        String metadata = "{\"issuer\":\"https://provider.com\"}";
        String metadataType = OAuthMetadataType.PROVIDER.name();
        OAuthMetadata expectedMetadata = new OAuthMetadata();
        expectedMetadata.setId("https://provider.com");
        expectedMetadata.setMetadataType(metadataType);

        when(oAuthMetadataService.createOrUpdateStaticMetadata(any(InttraPrincipal.class), eq(metadata), eq(metadataType)))
                .thenReturn(expectedMetadata);

        // Act
        OAuthMetadata result = oAuthMetadataResource.createOrUpdateStaticMetadata(securityContext, metadata, metadataType);

        // Assert
        Assert.assertNotNull(result);
        Assert.assertEquals("https://provider.com", result.getId());
        verify(oAuthMetadataService, times(1)).createOrUpdateStaticMetadata(any(InttraPrincipal.class), eq(metadata), eq(metadataType));
    }

    /**
     * Test createOrUpdateStaticMetadata with CLIENT type.
     */
    @Test
    public void testCreateOrUpdateStaticMetadata_Client() {
        // Arrange
        String metadata = "{\"client_id\":\"test-client\"}";
        String metadataType = OAuthMetadataType.CLIENT.name();
        OAuthMetadata expectedMetadata = new OAuthMetadata();
        expectedMetadata.setId("test-client");
        expectedMetadata.setMetadataType(metadataType);

        when(oAuthMetadataService.createOrUpdateStaticMetadata(any(InttraPrincipal.class), eq(metadata), eq(metadataType)))
                .thenReturn(expectedMetadata);

        // Act
        OAuthMetadata result = oAuthMetadataResource.createOrUpdateStaticMetadata(securityContext, metadata, metadataType);

        // Assert
        Assert.assertNotNull(result);
        Assert.assertEquals("test-client", result.getId());
        verify(oAuthMetadataService, times(1)).createOrUpdateStaticMetadata(any(InttraPrincipal.class), eq(metadata), eq(metadataType));
    }

    /**
     * Test createOrUpdateStaticMetadata extracts InttraPrincipal correctly.
     */
    @Test
    public void testCreateOrUpdateStaticMetadata_PrincipalExtraction() {
        // Arrange
        String metadata = "{\"issuer\":\"https://provider.com\"}";
        String metadataType = OAuthMetadataType.PROVIDER.name();
        OAuthMetadata expectedMetadata = new OAuthMetadata();

        when(oAuthMetadataService.createOrUpdateStaticMetadata(any(InttraPrincipal.class), anyString(), anyString()))
                .thenAnswer(invocation -> {
                    InttraPrincipal principal = invocation.getArgument(0);
                    Assert.assertEquals("123", principal.getId());
                    return expectedMetadata;
                });

        // Act
        oAuthMetadataResource.createOrUpdateStaticMetadata(securityContext, metadata, metadataType);

        // Assert
        verify(securityContext, times(1)).getUserPrincipal();
    }

    // ========== createOrUpdateDynamicMetadata Tests ==========

    /**
     * Test createOrUpdateDynamicMetadata with valid issuer payload.
     */
    @Test
    public void testCreateOrUpdateDynamicMetadata_Success() {
        // Arrange
        String issuerPayload = "https://accounts.provider.com";
        OAuthMetadata expectedMetadata = new OAuthMetadata();
        expectedMetadata.setId(issuerPayload);
        expectedMetadata.setMetadataType(OAuthMetadataType.PROVIDER.name());

        when(oAuthMetadataService.createOrUpdateDynamicMetadataForProvider(any(InttraPrincipal.class), eq(issuerPayload)))
                .thenReturn(expectedMetadata);

        // Act
        OAuthMetadata result = oAuthMetadataResource.createOrUpdateDynamicMetadata(securityContext, issuerPayload);

        // Assert
        Assert.assertNotNull(result);
        Assert.assertEquals(issuerPayload, result.getId());
        verify(oAuthMetadataService, times(1)).createOrUpdateDynamicMetadataForProvider(any(InttraPrincipal.class), eq(issuerPayload));
    }

    /**
     * Test createOrUpdateDynamicMetadata extracts InttraPrincipal correctly.
     */
    @Test
    public void testCreateOrUpdateDynamicMetadata_PrincipalExtraction() {
        // Arrange
        String issuerPayload = "https://accounts.provider.com";
        OAuthMetadata expectedMetadata = new OAuthMetadata();

        when(oAuthMetadataService.createOrUpdateDynamicMetadataForProvider(any(InttraPrincipal.class), anyString()))
                .thenAnswer(invocation -> {
                    InttraPrincipal principal = invocation.getArgument(0);
                    Assert.assertEquals("123", principal.getId());
                    return expectedMetadata;
                });

        // Act
        oAuthMetadataResource.createOrUpdateDynamicMetadata(securityContext, issuerPayload);

        // Assert
        verify(securityContext, times(1)).getUserPrincipal();
    }

    // ========== getMetadata Tests ==========

    /**
     * Test getMetadata with non-encoded id.
     */
    @Test
    public void testGetMetadata_NonEncodedId() {
        // Arrange
        String id = "https://provider.com";
        String metadataType = OAuthMetadataType.PROVIDER.name();
        OAuthMetadata expectedMetadata = new OAuthMetadata();
        expectedMetadata.setId(id);
        expectedMetadata.setMetadataType(metadataType);

        when(oAuthMetadataService.get(eq(id), eq(metadataType))).thenReturn(expectedMetadata);

        // Act
        OAuthMetadata result = oAuthMetadataResource.getMetadata(id, metadataType, false);

        // Assert
        Assert.assertNotNull(result);
        Assert.assertEquals(id, result.getId());
        verify(oAuthMetadataService, times(1)).get(eq(id), eq(metadataType));
    }

    /**
     * Test getMetadata with base64 encoded id.
     */
    @Test
    public void testGetMetadata_EncodedId() {
        // Arrange
        String id = "https://provider.com";
        String encodedId = Base64.getEncoder().encodeToString(id.getBytes());
        String metadataType = OAuthMetadataType.PROVIDER.name();
        OAuthMetadata expectedMetadata = new OAuthMetadata();
        expectedMetadata.setId(id);

        when(oAuthMetadataService.get(eq(id), eq(metadataType))).thenReturn(expectedMetadata);

        // Act
        OAuthMetadata result = oAuthMetadataResource.getMetadata(encodedId, metadataType, true);

        // Assert
        Assert.assertNotNull(result);
        Assert.assertEquals(id, result.getId());
        verify(oAuthMetadataService, times(1)).get(eq(id), eq(metadataType));
    }

    /**
     * Test getMetadata throws NotFoundException when not found.
     */
    @Test(expected = NotFoundException.class)
    public void testGetMetadata_NotFound() {
        // Arrange
        String id = "https://non-existent.com";
        String metadataType = OAuthMetadataType.PROVIDER.name();

        when(oAuthMetadataService.get(eq(id), eq(metadataType)))
                .thenThrow(new NotFoundException("Metadata not found"));

        // Act
        oAuthMetadataResource.getMetadata(id, metadataType, false);
    }

    // ========== addReferrerHosts Tests ==========

    /**
     * Test addReferrerHosts without override.
     */
    @Test
    public void testAddReferrerHosts_NoOverride() {
        // Arrange
        ReferrerRequest referrerRequest = new ReferrerRequest();
        OAuthMetadata expectedMetadata = new OAuthMetadata();

        when(oAuthMetadataService.addReferrer(any(InttraPrincipal.class), any(ReferrerRequest.class), eq(false)))
                .thenReturn(expectedMetadata);

        // Act
        OAuthMetadata result = oAuthMetadataResource.addReferrerHosts(securityContext, referrerRequest, false);

        // Assert
        Assert.assertNotNull(result);
        verify(oAuthMetadataService, times(1)).addReferrer(any(InttraPrincipal.class), eq(referrerRequest), eq(false));
    }

    /**
     * Test addReferrerHosts with override.
     */
    @Test
    public void testAddReferrerHosts_WithOverride() {
        // Arrange
        ReferrerRequest referrerRequest = new ReferrerRequest();
        OAuthMetadata expectedMetadata = new OAuthMetadata();

        when(oAuthMetadataService.addReferrer(any(InttraPrincipal.class), any(ReferrerRequest.class), eq(true)))
                .thenReturn(expectedMetadata);

        // Act
        OAuthMetadata result = oAuthMetadataResource.addReferrerHosts(securityContext, referrerRequest, true);

        // Assert
        Assert.assertNotNull(result);
        verify(oAuthMetadataService, times(1)).addReferrer(any(InttraPrincipal.class), eq(referrerRequest), eq(true));
    }

    // ========== enableMetadata Tests ==========

    /**
     * Test enableMetadata with non-encoded id.
     */
    @Test
    public void testEnableMetadata_NonEncodedId() {
        // Arrange
        String id = "https://provider.com";
        String metadataType = OAuthMetadataType.PROVIDER.name();
        OAuthMetadata expectedMetadata = new OAuthMetadata();
        expectedMetadata.setActiveFlag(true);

        when(oAuthMetadataService.updateStatus(any(InttraPrincipal.class), eq(id), eq(metadataType), eq(true)))
                .thenReturn(expectedMetadata);

        // Act
        OAuthMetadata result = oAuthMetadataResource.enableMetadata(securityContext, id, metadataType, false);

        // Assert
        Assert.assertNotNull(result);
        Assert.assertTrue(result.getActiveFlag());
        verify(oAuthMetadataService, times(1)).updateStatus(any(InttraPrincipal.class), eq(id), eq(metadataType), eq(true));
    }

    /**
     * Test enableMetadata with encoded id.
     */
    @Test
    public void testEnableMetadata_EncodedId() {
        // Arrange
        String id = "https://provider.com";
        String encodedId = Base64.getEncoder().encodeToString(id.getBytes());
        String metadataType = OAuthMetadataType.PROVIDER.name();
        OAuthMetadata expectedMetadata = new OAuthMetadata();
        expectedMetadata.setActiveFlag(true);

        when(oAuthMetadataService.updateStatus(any(InttraPrincipal.class), eq(id), eq(metadataType), eq(true)))
                .thenReturn(expectedMetadata);

        // Act
        OAuthMetadata result = oAuthMetadataResource.enableMetadata(securityContext, encodedId, metadataType, true);

        // Assert
        Assert.assertNotNull(result);
        Assert.assertTrue(result.getActiveFlag());
        verify(oAuthMetadataService, times(1)).updateStatus(any(InttraPrincipal.class), eq(id), eq(metadataType), eq(true));
    }

    // ========== disableMetadata Tests ==========

    /**
     * Test disableMetadata with non-encoded id.
     */
    @Test
    public void testDisableMetadata_NonEncodedId() {
        // Arrange
        String id = "https://provider.com";
        String metadataType = OAuthMetadataType.PROVIDER.name();
        OAuthMetadata expectedMetadata = new OAuthMetadata();
        expectedMetadata.setActiveFlag(false);

        when(oAuthMetadataService.updateStatus(any(InttraPrincipal.class), eq(id), eq(metadataType), eq(false)))
                .thenReturn(expectedMetadata);

        // Act
        OAuthMetadata result = oAuthMetadataResource.disableMetadata(securityContext, id, metadataType, false);

        // Assert
        Assert.assertNotNull(result);
        Assert.assertFalse(result.getActiveFlag());
        verify(oAuthMetadataService, times(1)).updateStatus(any(InttraPrincipal.class), eq(id), eq(metadataType), eq(false));
    }

    /**
     * Test disableMetadata with encoded id.
     */
    @Test
    public void testDisableMetadata_EncodedId() {
        // Arrange
        String id = "https://provider.com";
        String encodedId = Base64.getEncoder().encodeToString(id.getBytes());
        String metadataType = OAuthMetadataType.PROVIDER.name();
        OAuthMetadata expectedMetadata = new OAuthMetadata();
        expectedMetadata.setActiveFlag(false);

        when(oAuthMetadataService.updateStatus(any(InttraPrincipal.class), eq(id), eq(metadataType), eq(false)))
                .thenReturn(expectedMetadata);

        // Act
        OAuthMetadata result = oAuthMetadataResource.disableMetadata(securityContext, encodedId, metadataType, true);

        // Assert
        Assert.assertNotNull(result);
        Assert.assertFalse(result.getActiveFlag());
        verify(oAuthMetadataService, times(1)).updateStatus(any(InttraPrincipal.class), eq(id), eq(metadataType), eq(false));
    }

    // ========== fetchAllMetadata Tests ==========

    /**
     * Test fetchAllMetadata returns all metadata.
     */
    @Test
    public void testFetchAllMetadata_MultipleItems() {
        // Arrange
        OAuthMetadata metadata1 = new OAuthMetadata();
        metadata1.setId("https://provider1.com");
        OAuthMetadata metadata2 = new OAuthMetadata();
        metadata2.setId("https://provider2.com");

        List<OAuthMetadata> expectedList = Arrays.asList(metadata1, metadata2);
        when(oAuthMetadataService.fetchAll()).thenReturn(expectedList);

        // Act
        List<OAuthMetadata> result = oAuthMetadataResource.fetchAllMetadata();

        // Assert
        Assert.assertNotNull(result);
        Assert.assertEquals(2, result.size());
        verify(oAuthMetadataService, times(1)).fetchAll();
    }

    /**
     * Test fetchAllMetadata returns empty list.
     */
    @Test
    public void testFetchAllMetadata_EmptyList() {
        // Arrange
        when(oAuthMetadataService.fetchAll()).thenReturn(Arrays.asList());

        // Act
        List<OAuthMetadata> result = oAuthMetadataResource.fetchAllMetadata();

        // Assert
        Assert.assertNotNull(result);
        Assert.assertEquals(0, result.size());
        verify(oAuthMetadataService, times(1)).fetchAll();
    }

    // ========== addClientInfo Tests ==========

    /**
     * Test addClientInfo with non-encoded id.
     */
    @Test
    public void testAddClientInfo_NonEncodedId() {
        // Arrange
        String id = "https://provider.com";
        String metadataType = OAuthMetadataType.PROVIDER.name();
        OAuthClientInfo clientInfo = new OAuthClientInfo();
        OAuthMetadata expectedMetadata = new OAuthMetadata();

        when(oAuthMetadataService.addClientInfo(any(InttraPrincipal.class), eq(clientInfo), eq(id), eq(metadataType)))
                .thenReturn(expectedMetadata);

        // Act
        OAuthMetadata result = oAuthMetadataResource.addClientInfo(securityContext, id, metadataType, clientInfo, false);

        // Assert
        Assert.assertNotNull(result);
        verify(oAuthMetadataService, times(1)).addClientInfo(any(InttraPrincipal.class), eq(clientInfo), eq(id), eq(metadataType));
    }

    /**
     * Test addClientInfo with encoded id.
     */
    @Test
    public void testAddClientInfo_EncodedId() {
        // Arrange
        String id = "https://provider.com";
        String encodedId = Base64.getEncoder().encodeToString(id.getBytes());
        String metadataType = OAuthMetadataType.PROVIDER.name();
        OAuthClientInfo clientInfo = new OAuthClientInfo();
        OAuthMetadata expectedMetadata = new OAuthMetadata();

        when(oAuthMetadataService.addClientInfo(any(InttraPrincipal.class), eq(clientInfo), eq(id), eq(metadataType)))
                .thenReturn(expectedMetadata);

        // Act
        OAuthMetadata result = oAuthMetadataResource.addClientInfo(securityContext, encodedId, metadataType, clientInfo, true);

        // Assert
        Assert.assertNotNull(result);
        verify(oAuthMetadataService, times(1)).addClientInfo(any(InttraPrincipal.class), eq(clientInfo), eq(id), eq(metadataType));
    }

    // ========== getClientInfo Tests ==========

    /**
     * Test getClientInfo with non-encoded id.
     */
    @Test
    public void testGetClientInfo_NonEncodedId() {
        // Arrange
        String id = "https://provider.com";
        String metadataType = OAuthMetadataType.PROVIDER.name();
        OAuthClientInfo expectedClientInfo = new OAuthClientInfo();

        when(oAuthMetadataService.getClientInfo(eq(id), eq(metadataType))).thenReturn(expectedClientInfo);

        // Act
        OAuthClientInfo result = oAuthMetadataResource.getClientInfo(securityContext, id, metadataType, false);

        // Assert
        Assert.assertNotNull(result);
        verify(oAuthMetadataService, times(1)).getClientInfo(eq(id), eq(metadataType));
    }

    /**
     * Test getClientInfo with encoded id.
     */
    @Test
    public void testGetClientInfo_EncodedId() {
        // Arrange
        String id = "https://provider.com";
        String encodedId = Base64.getEncoder().encodeToString(id.getBytes());
        String metadataType = OAuthMetadataType.PROVIDER.name();
        OAuthClientInfo expectedClientInfo = new OAuthClientInfo();

        when(oAuthMetadataService.getClientInfo(eq(id), eq(metadataType))).thenReturn(expectedClientInfo);

        // Act
        OAuthClientInfo result = oAuthMetadataResource.getClientInfo(securityContext, encodedId, metadataType, true);

        // Assert
        Assert.assertNotNull(result);
        verify(oAuthMetadataService, times(1)).getClientInfo(eq(id), eq(metadataType));
    }

    // ========== isSamlHost Tests ==========

    /**
     * Test isSamlHost returns true for OAuth host.
     */
    @Test
    public void testIsSamlHost_IsOAuthHost() {
        // Arrange
        String hostUrl = "https://oauth-host.com";
        when(oAuthMetadataService.isOAuthHost(eq(hostUrl))).thenReturn(true);

        // Act
        boolean result = oAuthMetadataResource.isSamlHost(hostUrl);

        // Assert
        Assert.assertTrue(result);
        verify(oAuthMetadataService, times(1)).isOAuthHost(eq(hostUrl));
    }

    /**
     * Test isSamlHost returns false for non-OAuth host.
     */
    @Test
    public void testIsSamlHost_NotOAuthHost() {
        // Arrange
        String hostUrl = "https://regular-host.com";
        when(oAuthMetadataService.isOAuthHost(eq(hostUrl))).thenReturn(false);

        // Act
        boolean result = oAuthMetadataResource.isSamlHost(hostUrl);

        // Assert
        Assert.assertFalse(result);
        verify(oAuthMetadataService, times(1)).isOAuthHost(eq(hostUrl));
    }

    // ========== addOrUpdateAuthenticationProviderName Tests ==========

    /**
     * Test addOrUpdateAuthenticationProviderName successfully adds provider.
     */
    @Test
    public void testAddOrUpdateAuthenticationProviderName_Success() {
        // Arrange
        ProviderUpdateRequest providerUpdateRequest = new ProviderUpdateRequest();
        OAuthMetadata expectedMetadata = new OAuthMetadata();

        when(oAuthMetadataService.addOrUpdateAuthenticationProviderName(any(InttraPrincipal.class), eq(providerUpdateRequest)))
                .thenReturn(expectedMetadata);

        // Act
        OAuthMetadata result = oAuthMetadataResource.addOrUpdateAuthenticationProviderName(securityContext, providerUpdateRequest);

        // Assert
        Assert.assertNotNull(result);
        verify(oAuthMetadataService, times(1)).addOrUpdateAuthenticationProviderName(any(InttraPrincipal.class), eq(providerUpdateRequest));
    }

    /**
     * Test addOrUpdateAuthenticationProviderName extracts InttraPrincipal correctly.
     */
    @Test
    public void testAddOrUpdateAuthenticationProviderName_PrincipalExtraction() {
        // Arrange
        ProviderUpdateRequest providerUpdateRequest = new ProviderUpdateRequest();
        OAuthMetadata expectedMetadata = new OAuthMetadata();

        when(oAuthMetadataService.addOrUpdateAuthenticationProviderName(any(InttraPrincipal.class), any(ProviderUpdateRequest.class)))
                .thenAnswer(invocation -> {
                    InttraPrincipal principal = invocation.getArgument(0);
                    Assert.assertEquals("123", principal.getId());
                    return expectedMetadata;
                });

        // Act
        oAuthMetadataResource.addOrUpdateAuthenticationProviderName(securityContext, providerUpdateRequest);

        // Assert
        verify(securityContext, times(1)).getUserPrincipal();
    }

    // ========== fetchAllAuthenticationProviderNames Tests ==========

    /**
     * Test fetchAllAuthenticationProviderNames returns provider names.
     */
    @Test
    public void testFetchAllAuthenticationProviderNames_MultipleProviders() {
        // Arrange
        List<String> expectedProviders = Arrays.asList("azure-ad", "google", "okta");
        when(oAuthMetadataService.fetchAllAuthenticationProviderNames()).thenReturn(expectedProviders);

        // Act
        List<String> result = oAuthMetadataResource.fetchAllAuthenticationProviderNames();

        // Assert
        Assert.assertNotNull(result);
        Assert.assertEquals(3, result.size());
        Assert.assertTrue(result.contains("azure-ad"));
        Assert.assertTrue(result.contains("google"));
        Assert.assertTrue(result.contains("okta"));
        verify(oAuthMetadataService, times(1)).fetchAllAuthenticationProviderNames();
    }

    /**
     * Test fetchAllAuthenticationProviderNames returns empty list.
     */
    @Test
    public void testFetchAllAuthenticationProviderNames_EmptyList() {
        // Arrange
        when(oAuthMetadataService.fetchAllAuthenticationProviderNames()).thenReturn(Arrays.asList());

        // Act
        List<String> result = oAuthMetadataResource.fetchAllAuthenticationProviderNames();

        // Assert
        Assert.assertNotNull(result);
        Assert.assertEquals(0, result.size());
        verify(oAuthMetadataService, times(1)).fetchAllAuthenticationProviderNames();
    }
}
