package com.inttra.mercury.sso.saml.services.sp;

import com.google.common.base.Strings;
import com.inttra.mercury.auth.common.AuthKeyManager;
import com.inttra.mercury.auth.config.SamlConfig;
import com.inttra.mercury.auth.config.EnvironmentConfig;
import com.inttra.mercury.auth.model.SamlMessageDetail;
import com.inttra.mercury.auth.model.Token;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.auth.persistence.SamlMessageDetailDao;
import com.inttra.mercury.auth.providers.inttra.TokenService;
import com.inttra.mercury.cache.ServiceCache;
import com.inttra.mercury.sso.common.services.UrlMappingService;
import com.inttra.mercury.sso.saml.SamlTestHelper;
import com.inttra.mercury.sso.saml.services.TestServletOutputStream;
import com.inttra.mercury.sso.saml.services.common.DecoderService;
import com.inttra.mercury.sso.saml.services.common.EncoderService;
import com.inttra.mercury.sso.saml.services.common.SAMLMessageBuilder;
import com.inttra.mercury.sso.saml.services.common.SamlMessageStorageService;
import com.inttra.mercury.sso.saml.services.metadata.HostEvaluationService;
import com.inttra.mercury.storedconfiguration.service.UIConfigurationService;
import com.inttra.mercury.users.providers.inttra.UserService;
import com.inttra.mercury.utils.misc.JsonHelper;
import com.inttra.mercury.utils.saml.Constants;
import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.commons.lang.StringUtils;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.mockito.stubbing.Answer;
import org.opensaml.DefaultBootstrap;
import org.opensaml.common.SAMLObject;
import org.opensaml.common.binding.decoding.SAMLMessageDecoder;
import org.opensaml.saml2.metadata.EntityDescriptor;
import org.opensaml.saml2.metadata.provider.MetadataProviderException;
import org.opensaml.ws.message.decoder.MessageDecodingException;
import org.opensaml.ws.message.encoder.MessageEncodingException;
import org.opensaml.ws.security.SecurityPolicyResolver;
import org.opensaml.xml.XMLObject;
import org.opensaml.xml.io.UnmarshallingException;
import org.opensaml.xml.parse.StaticBasicParserPool;
import org.opensaml.xml.parse.XMLParserException;
import org.opensaml.xml.security.SecurityException;
import org.opensaml.xml.validation.ValidationException;
import org.springframework.security.saml.context.SAMLMessageContext;
import org.springframework.security.saml.metadata.MetadataManager;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Collections;
import java.util.Optional;
import java.util.UUID;

import static com.inttra.mercury.sso.saml.SamlTestHelper.E2OPEN_IDP_ENTITY_ID;
import static com.inttra.mercury.sso.saml.SamlTestHelper.E2OPEN_IDP_METADATA_FILE;
import static com.inttra.mercury.sso.saml.SamlTestHelper.E2OPEN_SP_ENTITY_ID;
import static com.inttra.mercury.sso.saml.SamlTestHelper.E2OPEN_SP_METADATA_FILE;
import static com.inttra.mercury.sso.saml.SamlTestHelper.INTTRA_IDP_ENTITY_ID;
import static com.inttra.mercury.sso.saml.SamlTestHelper.INTTRA_IDP_METADATA_FILE;
import static com.inttra.mercury.sso.saml.SamlTestHelper.INTTRA_SP_ENTITY_ID;
import static com.inttra.mercury.sso.saml.SamlTestHelper.INTTRA_SP_METADATA_FILE;
import static com.inttra.mercury.sso.saml.SamlTestHelper.getIdpMetadata;
import static com.inttra.mercury.sso.saml.SamlTestHelper.getSpMetadata;
import static com.inttra.mercury.sso.saml.SamlTestHelper.validateSamlRedirect;
import static com.inttra.mercury.utils.misc.Constants.LOGIN_WITH_DOMAIN_SYNC_URL_PATTERN;
import static com.inttra.mercury.utils.sso.Constants.COOKIE_NAME_SCOPE;
import static com.inttra.mercury.utils.sso.Constants.COOKIE_NAME_TOKEN;
import static org.junit.Assert.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class SpServiceTest {

    private SamlConfig samlConfig;
    private SpService spService;
    private AuthKeyManager keyManager;
    private EnvironmentConfig environmentConfig = mock(EnvironmentConfig.class);
    private DecoderService mockDecoderService = mock(DecoderService.class);
    private SAMLMessageDecoder mockMessageDecoder = mock(SAMLMessageDecoder.class);
    private EncoderService encoderService = new EncoderService();
    private SecurityPolicyResolver mockSecurityPolicyResolver = mock(SecurityPolicyResolver.class);
    private MetadataManager mockMetadataManager = mock(MetadataManager.class);
    private TokenService mockTokenService = mock(TokenService.class);
    private StaticBasicParserPool parserPool;
    private SamlMessageDetailDao samlMessageDetailDao = mock(SamlMessageDetailDao.class);
    private UserService userService = mock(UserService.class);
    private SamlMessageStorageService samlMessageStorageService = mock(SamlMessageStorageService.class);
    private HostEvaluationService hostEvaluationService =  mock(HostEvaluationService.class);
    private ServiceCache<String, String> entityAuthProviderMappingCache = mock(ServiceCache.class);

    private UIConfigurationService uiConfigurationService = mock(UIConfigurationService.class);

    private UrlMappingService urlMappingService = mock (UrlMappingService.class);
    private Token token = Token.builder().accessToken(UUID.randomUUID().toString()).build();

    @Before
    public void setUp() throws Exception {
        parserPool = new StaticBasicParserPool();
        parserPool.initialize();
        DefaultBootstrap.bootstrap();
        samlConfig = SamlTestHelper.getSamlConfig();
        keyManager = SamlTestHelper.getNewKeyManager(samlConfig);
        when(mockMetadataManager.getEntityDescriptor(Mockito.eq(INTTRA_IDP_ENTITY_ID))).thenReturn(getIdpMetadata(INTTRA_IDP_METADATA_FILE));
        when(mockMetadataManager.getEntityDescriptor(Mockito.eq(E2OPEN_IDP_ENTITY_ID))).thenReturn(getIdpMetadata(E2OPEN_IDP_METADATA_FILE));
        when(mockMetadataManager.getEntityDescriptor(Mockito.eq(INTTRA_SP_ENTITY_ID))).thenReturn(getSpMetadata(INTTRA_SP_METADATA_FILE));
        when(mockMetadataManager.getEntityDescriptor(Mockito.eq(E2OPEN_SP_ENTITY_ID))).thenReturn(getSpMetadata(E2OPEN_SP_METADATA_FILE));

        User user = User.builder().emailAddress("test@test.com").userStatus("ACTIVE").roles(Collections.emptySet()).entitlements(Collections.emptySet()).build();
        User ofacFaileduser = User.builder().emailAddress("ofacFailedUser@test.com").userOfacStatus("USER_REJECTED").roles(Collections.emptySet()).entitlements(Collections.emptySet()).build();
        when(userService.getSSOUserByLogin("test@test.com", "E2OPEN")).thenReturn(user);
        when(userService.getSSOUserByLogin("ofacFailedUser@test.com", "E2OPEN")).thenReturn(ofacFaileduser);
        when(userService.getScope(Mockito.any())).thenReturn("SCOPES");
        when(mockTokenService.generateToken(any(User.class), anyString(), anyString(), anyString())).thenReturn(token);
        when(entityAuthProviderMappingCache.getValue(anyString())).thenReturn(Optional.of("E2OPEN"));
        when(uiConfigurationService.getDomainSwitchFlag()).thenReturn(false);
        when(environmentConfig.getAuthApiURL()).thenReturn("https://auth.inttra.com/auth");

        spService = new SpService(samlConfig, environmentConfig, keyManager, mockDecoderService, encoderService,
                mockSecurityPolicyResolver, mockMetadataManager, mockTokenService, samlMessageStorageService, userService,
                hostEvaluationService, entityAuthProviderMappingCache, uiConfigurationService, urlMappingService);
    }

    @Test
    public void getMetaData() throws UnmarshallingException, XMLParserException {
        String metadata = spService.getMetaData();
        Assert.assertTrue(StringUtils.isNotEmpty(metadata));
        XMLObject xmlObject = SAMLMessageBuilder.unmarshallToXmlObject(parserPool, metadata);
        EntityDescriptor entityDescriptor = (EntityDescriptor) xmlObject;
        assertNotNull(entityDescriptor);
        Assert.assertEquals(entityDescriptor.getEntityID(), INTTRA_SP_ENTITY_ID);
    }

    @Test(expected = RuntimeException.class)
    public void sendAuthNRequestNoEntityIdFound() throws Exception {
        HttpServletResponse response = mock(HttpServletResponse.class);
        String refererUrl = Base64.getEncoder().encodeToString("https://www.teste2open.com".getBytes());
        String requestUrl = Base64.getEncoder().encodeToString("https://ship.inttra.com".getBytes());
        spService.sendAuthNRequest(response, refererUrl, requestUrl);
    }

    @Test
    public void sendAuthNRequest() throws Exception {
        HttpServletResponse response = mock(HttpServletResponse.class);
        when(samlMessageStorageService.persistSamlMessageDetail(anyString(), anyString(), anyString(), anyMap())).thenReturn(SamlMessageDetail.builder().build());
        Mockito.doNothing().when(response).setHeader(anyString(), anyString());

        when(hostEvaluationService.getEntityIdForHost(anyString())).thenReturn("staging-idp.staging.e2open.com");

        ServletOutputStream testServletStream = new TestServletOutputStream();
        when(response.getOutputStream()).thenReturn(testServletStream);
        String refererUrl = Base64.getEncoder().encodeToString("https://www.staging.e2open.com".getBytes());
        String requestUrl = Base64.getEncoder().encodeToString("https://ship.inttra.com".getBytes());

        doAnswer((Answer) invocation -> {
            String redirectUrl = invocation.getArgument(0);
            validateSamlRedirect(redirectUrl);
            return redirectUrl;
        }).when(response).sendRedirect(anyString());
        spService.sendAuthNRequest(response, refererUrl, requestUrl);
    }

    @Test
    public void processResponseMessage() throws IOException, SecurityException, MessageDecodingException, MetadataProviderException, ValidationException {
        SAMLObject testResponseMessage = SamlTestHelper.getTestResponseMessage("test@test.com");
        HttpServletRequest request = mock(HttpServletRequest.class);
        Mockito.when(request.getRequestURL()).thenReturn(new StringBuffer("https://api-alpha.inttra.com/auth/saml/sp/post/assertionconsumerservice"));
        HttpServletResponse response = mock(HttpServletResponse.class);
        ServletOutputStream testServletStream = new TestServletOutputStream();
        String relayState = "http://ship.inttra.com";

        // mock methods
        when(request.getMethod()).thenReturn(Constants.HTTPMETHOD_GET);
        doAnswer((Answer) invocation -> {
            String redirectUrl = invocation.getArgument(0);
            Assert.assertNotNull(redirectUrl);
            String destinationEncodedUrl = (URLEncoder.encode(Base64.getEncoder().encodeToString(relayState.getBytes(StandardCharsets.UTF_8))));
            String expectedRedirectUrl = String.format(LOGIN_WITH_DOMAIN_SYNC_URL_PATTERN, environmentConfig.getAuthApiURL(), token.getAccessToken(), Strings.nullToEmpty(destinationEncodedUrl));
            Assert.assertEquals(expectedRedirectUrl, redirectUrl);
            return redirectUrl;
        }).when(response).sendRedirect(anyString());
        doAnswer((Answer) invocation -> {
            SAMLMessageContext messageContext = invocation.getArgument(0);
            messageContext.setRelayState(relayState);
            messageContext.setInboundMessage(testResponseMessage);
            messageContext.setInboundSAMLMessage(testResponseMessage);
            return messageContext;
        }).when(mockMessageDecoder).decode(any(SAMLMessageContext.class));
        when(mockDecoderService.getDecoder(anyString())).thenReturn(mockMessageDecoder);
        when(response.getOutputStream()).thenReturn(testServletStream);
        spService.processResponseMessage(request, response);

        verify(entityAuthProviderMappingCache, times(1)).getValue(E2OPEN_SP_ENTITY_ID);
        verify(userService, times(1)).getSSOUserByLogin(eq("test@test.com"), anyString());
        verify(userService, times(1)).getScope(any(User.class));
        verify(mockTokenService, times(1)).generateToken(any(User.class), anyString(), anyString(), anyString());
    }

    @Test(expected = SecurityException.class)
    public void processResponseMessageInvalidUser() throws IOException, SecurityException, MessageDecodingException, MetadataProviderException, ValidationException {
        SAMLObject testResponseMessage = SamlTestHelper.getTestResponseMessage("ofacFailedUser@test.com");
        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpServletResponse response = mock(HttpServletResponse.class);
        ServletOutputStream testServletStream = new TestServletOutputStream();
        String relayState = "http://ship.inttra.com";

        doAnswer((Answer) invocation -> {
            SAMLMessageContext messageContext = invocation.getArgument(0);
            messageContext.setRelayState(relayState);
            messageContext.setInboundMessage(testResponseMessage);
            messageContext.setInboundSAMLMessage(testResponseMessage);
            return messageContext;
        }).when(mockMessageDecoder).decode(any(SAMLMessageContext.class));
        // mock methods
        when(request.getMethod()).thenReturn(Constants.HTTPMETHOD_GET);
        when(request.getCookies()).thenReturn(new Cookie[] { SamlTestHelper.getAuthCookie()});
        when(mockDecoderService.getDecoder(anyString())).thenReturn(mockMessageDecoder);
        when(response.getOutputStream()).thenReturn(testServletStream);
        spService.processResponseMessage(request, response);

    }

    @Test
    public void initiateSingleLogout() throws IOException, MetadataProviderException, MessageEncodingException {
        HttpServletResponse response = mock(HttpServletResponse.class);
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(request.getMethod()).thenReturn(Constants.HTTPMETHOD_GET);
        when(request.getCookies()).thenReturn(new Cookie[] { SamlTestHelper.getAuthCookie()});
        User testUser = User.builder().loginName("test@test.com").idpProvider("E2OPEN").build();
        when(mockTokenService.getToken(anyString())).thenReturn(Token.builder().principalDetails(JsonHelper.toJson(testUser)).build());
        when(userService.getEntityIdForLoginName(anyString())).thenReturn(E2OPEN_IDP_ENTITY_ID);
        doAnswer((Answer) invocation -> {
            String redirectUrl = invocation.getArgument(0);
            validateSamlRedirect(redirectUrl);
            return redirectUrl;
        }).when(response).sendRedirect(anyString());
        spService.initiateSingleLogout(request, response);
    }
}

