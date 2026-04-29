package com.inttra.mercury.sso.saml.services.common;

import com.inttra.mercury.auth.common.AuthKeyManager;
import com.inttra.mercury.auth.config.SamlConfig;
import com.inttra.mercury.auth.model.Token;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.auth.providers.inttra.TokenService;
import com.inttra.mercury.cache.ServiceCache;
import com.inttra.mercury.sso.saml.services.metadata.HostEvaluationService;
import com.inttra.mercury.users.providers.inttra.UserService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.joda.time.DateTime;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.opensaml.common.binding.decoding.SAMLMessageDecoder;
import org.opensaml.saml2.core.LogoutRequest;
import org.opensaml.saml2.core.LogoutResponse;
import org.opensaml.saml2.core.NameID;
import org.opensaml.saml2.core.StatusCode;
import org.opensaml.saml2.metadata.*;
import org.opensaml.saml2.metadata.provider.MetadataProviderException;
import org.opensaml.ws.message.encoder.MessageEncodingException;
import org.opensaml.ws.security.SecurityPolicyResolver;
import org.opensaml.ws.security.SecurityPolicyRule;
import org.opensaml.xml.security.credential.Credential;
import org.springframework.security.saml.context.SAMLMessageContext;
import org.springframework.security.saml.metadata.MetadataManager;

import javax.xml.namespace.QName;
import java.io.IOException;
import java.net.URISyntaxException;
import java.util.*;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Test class for SamlService with comprehensive coverage.
 */
@RunWith(MockitoJUnitRunner.Silent.class)
public class SamlServiceTest {

    @Mock
    private SamlConfig samlConfig;
    
    @Mock
    private AuthKeyManager keyManager;
    
    @Mock
    private DecoderService decoderService;
    
    @Mock
    private EncoderService encoderService;
    
    @Mock
    private SecurityPolicyResolver securityPolicyResolver;
    
    @Mock
    private MetadataManager metadataManager;
    
    @Mock
    private TokenService tokenService;
    
    @Mock
    private UserService userService;
    
    @Mock
    private HostEvaluationService hostEvaluationService;
    
    @Mock
    private SamlMessageStorageService samlMessageStorageService;
    
    @Mock
    private ServiceCache<String, String> entityIdAuthProviderNamesCache;
    
    @Mock
    private HttpServletRequest request;
    
    @Mock
    private HttpServletResponse response;
    
    @Mock
    private SAMLMessageDecoder samlMessageDecoder;
    
    @Mock
    private EntityDescriptor entityDescriptor;
    
    @Mock
    private SPSSODescriptor spSSODescriptor;
    
    @Mock
    private IDPSSODescriptor idpSSODescriptor;
    
    @Mock
    private SingleLogoutService singleLogoutService;
    
    @Mock
    private Token token;
    
    @Mock
    private User user;
    
    @Mock
    private Credential credential;
    
    @Mock
    private LogoutRequest logoutRequest;
    
    @Mock
    private LogoutResponse logoutResponse;
    
    @Mock
    private org.opensaml.saml2.core.Issuer issuer;
    
    @Mock
    private org.opensaml.saml2.core.Status status;
    
    @Mock
    private org.opensaml.saml2.core.StatusCode statusCodeObj;

    private TestSamlService samlService;
    private final String HOST_ENTITY_ID = "test-entity-id";
    private final QName PEER_ENTITY_ROLE = SPSSODescriptor.DEFAULT_ELEMENT_NAME;

    @Before
    public void setUp() {
        samlService = new TestSamlService(
            samlConfig, keyManager, decoderService, encoderService,
            securityPolicyResolver, metadataManager, PEER_ENTITY_ROLE,
            tokenService, HOST_ENTITY_ID, samlMessageStorageService,
            userService, hostEvaluationService, entityIdAuthProviderNamesCache
        );
    }

    // ========== Constructor Tests ==========

    @Test
    public void testConstructor_InitializesCorrectly() {
        assertNotNull(samlService);
        assertEquals(HOST_ENTITY_ID, samlService.getHostEntityId());
        assertNotNull(samlService.customSecurityValidationRules);
        assertTrue(samlService.customSecurityValidationRules.isEmpty());
    }

    // ========== getHostEntityId Tests ==========

    @Test
    public void testGetHostEntityId_ReturnsCorrectValue() {
        assertEquals(HOST_ENTITY_ID, samlService.getHostEntityId());
    }

    // ========== getMetadataForEntityIdAsString Tests ==========



    @Test(expected = MetadataProviderException.class)
    public void testGetMetadataForEntityIdAsString_EntityNotFound() throws Exception {
        // Arrange
        String entityId = "nonexistent-entity";
        String encodedEntityId = Base64.getEncoder().encodeToString(entityId.getBytes());
        when(metadataManager.getEntityDescriptor(entityId)).thenReturn(null);

        // Act
        samlService.getMetadataForEntityIdAsString(encodedEntityId);
    }

    // ========== getAuthToken Tests ==========

    @Test
    public void testGetAuthToken_FromHeader_Success() {
        // Arrange
        String authToken = "test-auth-token";
        when(request.getHeader("Authorization")).thenReturn(authToken);

        // Act
        String result = samlService.testGetAuthToken(request);

        // Assert
        assertEquals(authToken, result);
    }

    @Test
    public void testGetAuthToken_FromCookie_Success() {
        // Arrange
        String authToken = "test-auth-token-from-cookie";
        Cookie cookie = new Cookie("TOKEN", authToken);
        when(request.getHeader("Authorization")).thenReturn(null);
        when(request.getCookies()).thenReturn(new Cookie[]{cookie});

        // Act
        String result = samlService.testGetAuthToken(request);

        // Assert
        assertEquals(authToken, result);
    }

    @Test
    public void testGetAuthToken_MultipleCookies_FindsToken() {
        // Arrange
        String authToken = "test-auth-token-from-cookie";
        Cookie cookie1 = new Cookie("OTHER", "other-value");
        Cookie cookie2 = new Cookie("TOKEN", authToken);
        Cookie cookie3 = new Cookie("ANOTHER", "another-value");
        when(request.getHeader("Authorization")).thenReturn(null);
        when(request.getCookies()).thenReturn(new Cookie[]{cookie1, cookie2, cookie3});

        // Act
        String result = samlService.testGetAuthToken(request);

        // Assert
        assertEquals(authToken, result);
    }

    @Test
    public void testGetAuthToken_NoCookies_ReturnsNull() {
        // Arrange
        when(request.getHeader("Authorization")).thenReturn(null);
        when(request.getCookies()).thenReturn(null);

        // Act
        String result = samlService.testGetAuthToken(request);

        // Assert
        assertNull(result);
    }

    @Test
    public void testGetAuthToken_EmptyCookies_ReturnsNull() {
        // Arrange
        when(request.getHeader("Authorization")).thenReturn(null);
        when(request.getCookies()).thenReturn(new Cookie[]{});

        // Act
        String result = samlService.testGetAuthToken(request);

        // Assert
        assertNull(result);
    }


    // ========== getEntityDescriptor Tests ==========

    @Test
    public void testGetEntityDescriptor_Success() throws Exception {
        // Arrange
        String entityId = "test-entity";
        List<RoleDescriptor> roleDescriptors = new ArrayList<>();
        roleDescriptors.add(spSSODescriptor);
        when(metadataManager.getEntityDescriptor(entityId)).thenReturn(entityDescriptor);
        when(entityDescriptor.getRoleDescriptors()).thenReturn(roleDescriptors);

        // Act
        EntityDescriptor result = samlService.testGetEntityDescriptor(entityId);

        // Assert
        assertEquals(entityDescriptor, result);
    }

    @Test
    public void testGetEntityDescriptor_NullDescriptor_ThrowsException() throws MetadataProviderException {
        // Arrange
        String entityId = "test-entity";
        when(metadataManager.getEntityDescriptor(entityId)).thenReturn(null);

        // Act & Assert
        try {
            samlService.testGetEntityDescriptor(entityId);
            fail("Should have thrown MetadataProviderException");
        } catch (MetadataProviderException e) {
            assertTrue(e.getMessage().contains("No metadata found"));
        }
    }

    @Test
    public void testGetEntityDescriptor_EmptyRoleDescriptors_ThrowsException() throws MetadataProviderException {
        // Arrange
        String entityId = "test-entity";
        when(metadataManager.getEntityDescriptor(entityId)).thenReturn(entityDescriptor);
        when(entityDescriptor.getRoleDescriptors()).thenReturn(new ArrayList<>());

        // Act & Assert
        try {
            samlService.testGetEntityDescriptor(entityId);
            fail("Should have thrown MetadataProviderException");
        } catch (MetadataProviderException e) {
            assertTrue(e.getMessage().contains("No metadata found"));
        }
    }

    // ========== getFirstSPSSODescriptor Tests ==========

    @Test
    public void testGetFirstSPSSODescriptor_Success() throws Exception {
        // Arrange
        String entityId = "test-entity";
        List<RoleDescriptor> roleDescriptors = new ArrayList<>();
        roleDescriptors.add(spSSODescriptor);
        when(metadataManager.getEntityDescriptor(entityId)).thenReturn(entityDescriptor);
        when(entityDescriptor.getRoleDescriptors()).thenReturn(roleDescriptors);

        // Act
        SPSSODescriptor result = samlService.testGetFirstSPSSODescriptor(entityId);

        // Assert
        assertEquals(spSSODescriptor, result);
    }

    @Test
    public void testGetFirstSPSSODescriptor_NotFound_ThrowsException() throws MetadataProviderException {
        // Arrange
        String entityId = "test-entity";
        List<RoleDescriptor> roleDescriptors = new ArrayList<>();
        roleDescriptors.add(idpSSODescriptor);
        when(metadataManager.getEntityDescriptor(entityId)).thenReturn(entityDescriptor);
        when(entityDescriptor.getRoleDescriptors()).thenReturn(roleDescriptors);

        // Act & Assert
        try {
            samlService.testGetFirstSPSSODescriptor(entityId);
            fail("Should have thrown MetadataProviderException");
        } catch (MetadataProviderException e) {
            assertTrue(e.getMessage().contains("SPSSODescriptor not found"));
        }
    }

    // ========== getFirstIDPSSODescriptor Tests ==========

    @Test
    public void testGetFirstIDPSSODescriptor_Success() throws MetadataProviderException {
        // Arrange
        String entityId = "test-entity";
        List<RoleDescriptor> roleDescriptors = new ArrayList<>();
        roleDescriptors.add(idpSSODescriptor);
        when(metadataManager.getEntityDescriptor(entityId)).thenReturn(entityDescriptor);
        when(entityDescriptor.getRoleDescriptors()).thenReturn(roleDescriptors);

        // Act
        IDPSSODescriptor result = samlService.testGetFirstIDPSSODescriptor(entityId);

        // Assert
        assertEquals(idpSSODescriptor, result);
    }

    @Test
    public void testGetFirstIDPSSODescriptor_NotFound_ThrowsException() throws MetadataProviderException {
        // Arrange
        String entityId = "test-entity";
        List<RoleDescriptor> roleDescriptors = new ArrayList<>();
        roleDescriptors.add(spSSODescriptor);
        when(metadataManager.getEntityDescriptor(entityId)).thenReturn(entityDescriptor);
        when(entityDescriptor.getRoleDescriptors()).thenReturn(roleDescriptors);

        // Act & Assert
        try {
            samlService.testGetFirstIDPSSODescriptor(entityId);
            fail("Should have thrown MetadataProviderException");
        } catch (MetadataProviderException e) {
            assertTrue(e.getMessage().contains("IDPSSODescriptor not found"));
        }
    }

    // ========== getFirstEndPoint Tests ==========

    @Test
    public void testGetFirstEndPoint_Success() throws MetadataProviderException {
        // Arrange
        String entityId = "test-entity";
        List<RoleDescriptor> roleDescriptors = new ArrayList<>();
        List<Endpoint> endpoints = new ArrayList<>();
        endpoints.add(singleLogoutService);
        
        when(metadataManager.getEntityDescriptor(entityId)).thenReturn(entityDescriptor);
        when(entityDescriptor.getRoleDescriptors()).thenReturn(roleDescriptors);
        when(spSSODescriptor.getEndpoints()).thenReturn(endpoints);
        when(singleLogoutService.getElementQName()).thenReturn(SingleLogoutService.DEFAULT_ELEMENT_NAME);
        roleDescriptors.add(spSSODescriptor);

        // Act
        SingleLogoutService result = samlService.testGetFirstEndPoint(entityId, SingleLogoutService.DEFAULT_ELEMENT_NAME);

        // Assert
        assertEquals(singleLogoutService, result);
    }

    @Test
    public void testGetFirstEndPoint_NotFound_ReturnsNull() throws MetadataProviderException {
        // Arrange
        String entityId = "test-entity";
        List<RoleDescriptor> roleDescriptors = new ArrayList<>();
        List<Endpoint> endpoints = new ArrayList<>();
        
        when(metadataManager.getEntityDescriptor(entityId)).thenReturn(entityDescriptor);
        when(entityDescriptor.getRoleDescriptors()).thenReturn(roleDescriptors);
        when(spSSODescriptor.getEndpoints()).thenReturn(endpoints);
        roleDescriptors.add(spSSODescriptor);

        // Act
        SingleLogoutService result = samlService.testGetFirstEndPoint(entityId, SingleLogoutService.DEFAULT_ELEMENT_NAME);

        // Assert
        assertNull(result);
    }

    // ========== getEntityIDFromReferrer Tests ==========

    @Test
    public void testGetEntityIDFromReferrer_Success() throws URISyntaxException, IOException {
        // Arrange
        String referrer = "https://test.example.com/path";
        String entityId = "test-entity-id";
        when(hostEvaluationService.getEntityIdForHost("test.example.com")).thenReturn(entityId);

        // Act
        String result = samlService.testGetEntityIDFromReferrer(referrer);

        // Assert
        assertEquals(entityId, result);
    }

    // ========== getUserFromToken Tests ==========

    @Test
    public void testGetUserFromToken_Success() {
        // Arrange
        String authToken = "test-token";
        String principalDetails = "{\"loginName\":\"testuser\",\"email\":\"test@example.com\"}";
        when(tokenService.getToken(authToken)).thenReturn(token);
        when(token.getPrincipalDetails()).thenReturn(principalDetails);

        // Act
        User result = samlService.testGetUserFromToken(authToken);

        // Assert
        assertNotNull(result);
    }

    @Test
    public void testGetUserFromToken_NullToken_ReturnsNull() {
        // Arrange
        when(tokenService.getToken(null)).thenReturn(null);

        // Act
        User result = samlService.testGetUserFromToken(null);

        // Assert
        assertNull(result);
    }

    @Test
    public void testGetUserFromToken_EmptyToken_ReturnsNull() {
        // Arrange
        when(tokenService.getToken("")).thenReturn(null);

        // Act
        User result = samlService.testGetUserFromToken("");

        // Assert
        assertNull(result);
    }

    @Test
    public void testGetUserFromToken_NullPrincipalDetails_ReturnsNull() {
        // Arrange
        String authToken = "test-token";
        when(tokenService.getToken(authToken)).thenReturn(token);
        when(token.getPrincipalDetails()).thenReturn(null);

        // Act
        User result = samlService.testGetUserFromToken(authToken);

        // Assert
        assertNull(result);
    }

    @Test
    public void testGetUserFromToken_ExceptionThrown_ReturnsNull() {
        // Arrange
        String authToken = "test-token";
        when(tokenService.getToken(authToken)).thenThrow(new RuntimeException("Test exception"));

        // Act
        User result = samlService.testGetUserFromToken(authToken);

        // Assert
        assertNull(result);
    }

    // ========== getAuthenticationProviderNameFromEntityId Tests ==========

    @Test
    public void testGetAuthenticationProviderNameFromEntityId_Found() {
        // Arrange
        String entityId = "test-entity";
        String providerName = "test-provider";
        when(entityIdAuthProviderNamesCache.getValue(entityId)).thenReturn(Optional.of(providerName));

        // Act
        Optional<String> result = samlService.testGetAuthenticationProviderNameFromEntityId(entityId);

        // Assert
        assertTrue(result.isPresent());
        assertEquals(providerName, result.get());
    }

    @Test
    public void testGetAuthenticationProviderNameFromEntityId_NotFound() {
        // Arrange
        String entityId = "test-entity";
        when(entityIdAuthProviderNamesCache.getValue(entityId)).thenReturn(Optional.empty());

        // Act
        Optional<String> result = samlService.testGetAuthenticationProviderNameFromEntityId(entityId);

        // Assert
        assertFalse(result.isPresent());
    }

    // ========== updateUserWithAdditionalInfo Tests ==========

    @Test
    public void testUpdateUserWithAdditionalInfo_CallsUserService() {
        // Arrange
        User testUser = new User();

        // Act
        samlService.testUpdateUserWithAdditionalInfo(testUser);

        // Assert
        verify(userService).updatedUserWithAdditionalInfo(testUser);
    }

    // ========== Extract SAML Message Context Tests ==========

    @Test
    public void testExtractSAMLMessageContext_Success() throws MetadataProviderException, org.opensaml.ws.message.decoder.MessageDecodingException, org.opensaml.xml.security.SecurityException {
        // Arrange
        when(request.getMethod()).thenReturn("POST");
        when(request.isSecure()).thenReturn(true);
        when(decoderService.getDecoder("POST")).thenReturn(samlMessageDecoder);
        doNothing().when(samlMessageDecoder).decode(any(SAMLMessageContext.class));

        // Act
        SAMLMessageContext result = samlService.testExtractSAMLMessageContext(request, response);

        // Assert
        assertNotNull(result);
        verify(samlMessageDecoder).decode(any(SAMLMessageContext.class));
    }

    @Test
    public void testExtractSAMLMessageContext_WithCustomSecurityRules() throws MetadataProviderException, org.opensaml.ws.message.decoder.MessageDecodingException, org.opensaml.xml.security.SecurityException, org.opensaml.ws.security.SecurityPolicyException {
        // Arrange
        SecurityPolicyRule rule1 = mock(SecurityPolicyRule.class);
        SecurityPolicyRule rule2 = mock(SecurityPolicyRule.class);
        samlService.customSecurityValidationRules.add(rule1);
        samlService.customSecurityValidationRules.add(rule2);
        
        when(request.getMethod()).thenReturn("GET");
        when(request.isSecure()).thenReturn(false);
        when(decoderService.getDecoder("GET")).thenReturn(samlMessageDecoder);
        doNothing().when(samlMessageDecoder).decode(any(SAMLMessageContext.class));
        doNothing().when(rule1).evaluate(any());
        doNothing().when(rule2).evaluate(any());

        // Act
        SAMLMessageContext result = samlService.testExtractSAMLMessageContext(request, response);

        // Assert
        assertNotNull(result);
        verify(rule1).evaluate(any());
        verify(rule2).evaluate(any());
    }

    @Test
    public void testProcessLogout_WhenSingleLogoutServiceMissing_DoesNotFail() throws Exception {
        // Arrange
        TestSamlService spySamlService = spy(samlService);
        SAMLMessageContext requestMessageContext = mock(SAMLMessageContext.class);
        String authToken = "logout-token";
        String issuerEntityId = "issuer-entity";

        when(requestMessageContext.getInboundSAMLMessage()).thenReturn(logoutRequest);
        when(logoutRequest.getIssuer()).thenReturn(issuer);
        when(issuer.getValue()).thenReturn(issuerEntityId);
        when(request.getHeader("Authorization")).thenReturn(authToken);
        doReturn(requestMessageContext).when(spySamlService).extractSAMLMessageContext(request, response);
        doNothing().when(spySamlService).validateSAMLMessage(logoutRequest);
        doReturn(null).when(spySamlService).getFirstEndPoint(issuerEntityId, SingleLogoutService.DEFAULT_ELEMENT_NAME);

        // Act
        spySamlService.processLogout(request, response);

        // Assert
        verify(tokenService).invalidateToken(authToken);
        verify(spySamlService, never()).buildAndSendSamlOutboundMessage(any(), eq(response), any(), anyString());
    }

    // Test concrete implementation of abstract SamlService
    private static class TestSamlService extends SamlService {

        public TestSamlService(SamlConfig samlConfig, AuthKeyManager keyManager,
                               DecoderService decoderService, EncoderService encoderService,
                               SecurityPolicyResolver securityPolicyResolver,
                               MetadataManager metadataManager, QName peerEntityRole,
                               TokenService tokenService, String hostEntityId,
                               SamlMessageStorageService samlMessageStorageService,
                               UserService userService, HostEvaluationService hostEvaluationService,
                               ServiceCache<String, String> entityIdAuthProviderNamesCache) {
            super(samlConfig, keyManager, decoderService, encoderService, securityPolicyResolver,
                  metadataManager, peerEntityRole, tokenService, hostEntityId,
                  samlMessageStorageService, userService, hostEvaluationService, 
                  entityIdAuthProviderNamesCache);
        }

        @Override
        public String getMetaData() {
            return "<metadata>test</metadata>";
        }

        @Override
        protected Set<String> getRecipientEntityIdsForLogout(String authToken) {
            return new HashSet<>(Arrays.asList("entity1", "entity2"));
        }

        // Expose protected methods for testing
        public String testGetAuthToken(HttpServletRequest request) {
            return super.getAuthToken(request);
        }

        public EntityDescriptor testGetEntityDescriptor(String entityId) throws MetadataProviderException {
            return super.getEntityDesciptor(entityId);
        }

        public SPSSODescriptor testGetFirstSPSSODescriptor(String entityId) throws MetadataProviderException {
            return super.getFirstSPSSODescriptor(entityId);
        }

        public IDPSSODescriptor testGetFirstIDPSSODescriptor(String entityId) throws MetadataProviderException {
            return super.getFirstIDPSSODescriptor(entityId);
        }

        public <T extends Endpoint> T testGetFirstEndPoint(String entityId, QName qName) throws MetadataProviderException {
            return super.getFirstEndPoint(entityId, qName);
        }

        public String testGetEntityIDFromReferrer(String referrer) throws URISyntaxException, IOException {
            return super.getEntityIDFromReferrer(referrer);
        }

        public User testGetUserFromToken(String authToken) {
            return super.getUserFromToken(authToken);
        }

        public Optional<String> testGetAuthenticationProviderNameFromEntityId(String entityId) {
            return super.getAuthenticationProviderNameFromEntityId(entityId);
        }

        public void testUpdateUserWithAdditionalInfo(User user) {
            super.updateUserWithAdditionalInfo(user);
        }

        public SAMLMessageContext testExtractSAMLMessageContext(HttpServletRequest request, HttpServletResponse response) 
                throws MetadataProviderException, org.opensaml.ws.message.decoder.MessageDecodingException, org.opensaml.xml.security.SecurityException {
            return super.extractSAMLMessageContext(request, response);
        }
    }
}
