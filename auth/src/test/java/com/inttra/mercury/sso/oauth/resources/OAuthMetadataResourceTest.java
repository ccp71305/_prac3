package com.inttra.mercury.sso.oauth.resources;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.sso.oauth.model.OAuthMetadata;
import com.inttra.mercury.sso.oauth.model.OAuthMetadataType;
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

import static org.mockito.ArgumentMatchers.any;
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
}
