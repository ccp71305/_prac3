package com.inttra.mercury.sso.saml.services.idp;

import com.inttra.mercury.auth.common.AuthKeyManager;
import com.inttra.mercury.auth.config.SamlConfig;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.SamlMessageDetail;
import com.inttra.mercury.auth.model.Token;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.auth.persistence.SamlMessageDetailDao;
import com.inttra.mercury.auth.providers.inttra.TokenService;
import com.inttra.mercury.cache.ServiceCache;
import com.inttra.mercury.sso.saml.SamlTestHelper;
import com.inttra.mercury.sso.saml.services.TestServletOutputStream;
import com.inttra.mercury.sso.saml.services.common.DecoderService;
import com.inttra.mercury.sso.saml.services.common.EncoderService;
import com.inttra.mercury.sso.saml.services.common.SamlMessageStorageService;
import com.inttra.mercury.sso.saml.services.metadata.HostEvaluationService;
import com.inttra.mercury.users.providers.inttra.UserService;
import com.inttra.mercury.utils.misc.JsonHelper;
import com.inttra.mercury.utils.saml.Constants;
import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.commons.lang.StringUtils;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Attribute;
import org.jsoup.nodes.Attributes;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.nodes.FormElement;
import org.jsoup.nodes.Node;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;
import org.mockito.stubbing.Answer;
import org.opensaml.DefaultBootstrap;
import org.opensaml.common.SAMLObject;
import org.opensaml.common.binding.decoding.SAMLMessageDecoder;
import org.opensaml.saml2.core.AuthnRequest;
import org.opensaml.saml2.core.Response;
import org.opensaml.saml2.metadata.provider.MetadataProviderException;
import org.opensaml.ws.message.decoder.MessageDecodingException;
import org.opensaml.ws.message.encoder.MessageEncodingException;
import org.opensaml.ws.security.SecurityPolicyResolver;
import org.opensaml.xml.io.MarshallingException;
import org.opensaml.xml.parse.StaticBasicParserPool;
import org.opensaml.xml.security.SecurityException;
import org.opensaml.xml.util.Base64;
import org.springframework.security.saml.context.SAMLMessageContext;
import org.springframework.security.saml.metadata.MetadataManager;

import jakarta.ws.rs.core.SecurityContext;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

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
import static com.inttra.mercury.sso.saml.SamlTestHelper.unmarshallMessage;
import static com.inttra.mercury.sso.saml.SamlTestHelper.validateSamlRedirect;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class IdpServiceTest {

    private SamlConfig samlConfig;
    private IdpService idpService;
    private AuthKeyManager keyManager;
    private DecoderService mockDecoderService = mock(DecoderService.class);
    private SAMLMessageDecoder mockMessageDecoder = mock(SAMLMessageDecoder.class);
    private EncoderService encoderService = new EncoderService();
    private SecurityPolicyResolver mockSecurityPolicyResolver = mock(SecurityPolicyResolver.class);
    private MetadataManager mockMetadataManager = mock(MetadataManager.class);
    private TokenService mockTokenService = mock(TokenService.class);
    private StaticBasicParserPool parserPool;
    private static final String baseResourseFilePath = "sso/saml/idp";
    private SamlMessageDetailDao samlMessageDetailDao = mock(SamlMessageDetailDao.class);
    private SamlMessageStorageService samlMessageStorageService = mock(SamlMessageStorageService.class);
    private UserService userService = mock(UserService.class);
    private HostEvaluationService hostEvaluationService =  mock(HostEvaluationService.class);
    private ServiceCache<String, String> entityAuthProviderMappingCache = mock(ServiceCache.class);

    public static final String IDP_TESTFILES_PATH_FORMAT = "sso/saml/idp/testfiles/%s";


    @Before
    public void setUp() throws Exception {
        parserPool = new StaticBasicParserPool();
        parserPool.initialize();
        DefaultBootstrap.bootstrap();
        samlConfig = SamlTestHelper.getSamlConfig();
        keyManager = SamlTestHelper.getNewKeyManager(samlConfig);
        idpService = new IdpService(samlConfig, keyManager, mockDecoderService, encoderService,
                mockSecurityPolicyResolver, mockMetadataManager, mockTokenService, samlMessageStorageService, userService,
                hostEvaluationService, entityAuthProviderMappingCache);
        when(mockMetadataManager.getEntityDescriptor(Mockito.eq(INTTRA_IDP_ENTITY_ID))).thenReturn(getIdpMetadata(INTTRA_IDP_METADATA_FILE));
        when(mockMetadataManager.getEntityDescriptor(Mockito.eq(E2OPEN_IDP_ENTITY_ID))).thenReturn(getIdpMetadata(E2OPEN_IDP_METADATA_FILE));
        when(mockMetadataManager.getEntityDescriptor(Mockito.eq(INTTRA_SP_ENTITY_ID))).thenReturn(getSpMetadata(INTTRA_SP_METADATA_FILE));
        when(mockMetadataManager.getEntityDescriptor(Mockito.eq(E2OPEN_SP_ENTITY_ID))).thenReturn(getSpMetadata(E2OPEN_SP_METADATA_FILE));
    }

    @Test
    public void getMetaData() {
        String metadata = idpService.getMetaData();
        Assert.assertTrue(StringUtils.isNotEmpty(metadata));
    }

    @Test
    public void doSSOWithServiceName() throws Exception {
        HttpServletResponse response = mock(HttpServletResponse.class);
        HttpServletRequest request = mock(HttpServletRequest.class);
        Mockito.doNothing().when(response).setHeader(anyString(), anyString());
        ServletOutputStream testServletStream = new TestServletOutputStream();
        when(response.getOutputStream()).thenReturn(testServletStream);
        InttraPrincipal loggedInUser = mock(InttraPrincipal.class);
        when(loggedInUser.getName()).thenReturn("testUser");
        idpService.doSSOWithServiceName(request, response, loggedInUser, SamlTestHelper.TEST_SERVICE_NAME);
        validateSamlMessage(testServletStream.toString());
    }

    @Test
    public void processLogoutRequest() throws IOException, SecurityException, MessageDecodingException, MarshallingException {

        SAMLObject testLogoutRequest = SamlTestHelper.getTestLogoutRequest();
        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpServletResponse response = mock(HttpServletResponse.class);
        ServletOutputStream testServletStream = new TestServletOutputStream();

        // mock methods
        when(request.getMethod()).thenReturn(Constants.HTTPMETHOD_GET);
        when(request.getCookies()).thenReturn(new Cookie[] { SamlTestHelper.getAuthCookie()});
        doAnswer((Answer) invocation -> {
            String redirectUrl = invocation.getArgument(0);
            validateSamlRedirect(redirectUrl);
            return redirectUrl;
        }).when(response).sendRedirect(anyString());
        doAnswer((Answer) invocation -> {
            SAMLMessageContext messageContext = invocation.getArgument(0);
            messageContext.setRelayState("testRelayState");
            messageContext.setInboundMessage(testLogoutRequest);
            messageContext.setInboundSAMLMessage(testLogoutRequest);
            return messageContext;
        }).when(mockMessageDecoder).decode(any(SAMLMessageContext.class));
        when(mockDecoderService.getDecoder(anyString())).thenReturn(mockMessageDecoder);
        when(response.getOutputStream()).thenReturn(testServletStream);
        idpService.doSingleLogout(request, response);
    }

    private Response validateSamlMessage(String samlHtmlMessage) {
        Assert.assertNotNull(samlHtmlMessage);
        Document htmlDoc = Jsoup.parse(samlHtmlMessage);
        Assert.assertNotNull(htmlDoc);
        FormElement formElement = htmlDoc.body().children().forms().get(0);
        Assert.assertNotNull(formElement);
        Map<String, String> elementNameValueMap = new HashMap<>();
        List<Node> nodeList = formElement.childNodes().stream().filter(node -> node instanceof Element).collect(Collectors.toList());
        List<Node> inputNodeList = nodeList.stream().map(node -> node.childNodes()).flatMap(List::stream).filter(node -> node instanceof Element).collect(Collectors.toList());
        inputNodeList.stream().forEach(node ->{
            elementNameValueMap.put(getAttributeValue("Name", node.attributes()), getAttributeValue("value", node.attributes()));
        });
        Assert.assertNotNull(elementNameValueMap.getOrDefault("SAMLResponse", null));
        Assert.assertNotNull(elementNameValueMap.getOrDefault("Signature", null));
        Assert.assertNotNull(elementNameValueMap.getOrDefault("SigAlg", null));
        Assert.assertNotNull(elementNameValueMap.getOrDefault("KeyInfo", null));

        String samlResponseSTREndoded = elementNameValueMap.getOrDefault("SAMLResponse", null);
        String samlResponseStr = new String(Base64.decode(samlResponseSTREndoded));
        Response response = (Response) unmarshallMessage(samlResponseStr, Response.DEFAULT_ELEMENT_NAME);

        Assert.assertNotNull(response);
        Assert.assertNotNull(response.getAssertions());
        Assert.assertFalse(response.getAssertions().isEmpty());
        Assert.assertNotNull(response.getAssertions().get(0));
        return response;
    }

    private String getAttributeValue(String attributeName, Attributes attributes) {
        if (attributes != null) {
            return attributes.asList().stream().filter(att -> attributeName.equalsIgnoreCase(att.getKey())).map(Attribute::getValue).findFirst().orElse(null);
        }
        return null;
    }

    @Test
    public void initiateSingleLogout() throws MetadataProviderException, MessageEncodingException, IOException {
        HttpServletResponse response = mock(HttpServletResponse.class);
        HttpServletRequest request = mock(HttpServletRequest.class);
        ServletOutputStream testServletStream = new TestServletOutputStream();
        when(request.getMethod()).thenReturn(Constants.HTTPMETHOD_GET);
        when(request.getCookies()).thenReturn(new Cookie[] { SamlTestHelper.getAuthCookie()});
        User testUser = User.builder().loginName("test@test.com").build();
        when(mockTokenService.getToken(anyString())).thenReturn(Token.builder().principalDetails(JsonHelper.toJson(testUser)).build());
        SamlMessageDetail samlMessageDetail = SamlMessageDetail.builder().entityId(E2OPEN_SP_ENTITY_ID).messageType(Response.DEFAULT_ELEMENT_LOCAL_NAME).build();
        when(samlMessageStorageService.getAllSamlMessageDetailsForMessageId(anyString())).thenReturn(Collections.singletonList(samlMessageDetail));
        doAnswer((Answer) invocation -> {
            String redirectUrl = invocation.getArgument(0);
            validateSamlRedirect(redirectUrl);
            return redirectUrl;
        }).when(response).sendRedirect(anyString());
        idpService.initiateSingleLogout(request, response);

    }

    @Test
    public void doSSOWithAuthnRequest() throws Exception {
        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpServletResponse response = mock(HttpServletResponse.class);
        User actor = Mockito.mock(User.class);
        String userLoginName = "testUserName";
        when(actor.getName()).thenReturn(userLoginName);

        SAMLObject testAuthNRequest =
            (SAMLObject)
                SamlTestHelper.getXmlObjectFromResource(
                    String.format(IDP_TESTFILES_PATH_FORMAT, "authnrequest.xml"),
                    AuthnRequest.DEFAULT_ELEMENT_NAME);
        ServletOutputStream testServletStream = new TestServletOutputStream();

        when(request.getMethod()).thenReturn(Constants.HTTPMETHOD_GET);
        doAnswer(
                (Answer)
                    invocation -> {
                      SAMLMessageContext messageContext = invocation.getArgument(0);
                      messageContext.setRelayState("testRelayState");
                      messageContext.setInboundMessage(testAuthNRequest);
                      messageContext.setInboundSAMLMessage(testAuthNRequest);
                      return messageContext;
                    })
            .when(mockMessageDecoder)
            .decode(any(SAMLMessageContext.class));
        when(mockDecoderService.getDecoder(anyString())).thenReturn(mockMessageDecoder);
        when(response.getOutputStream()).thenReturn(testServletStream);
        idpService.doSSOWithAuthnRequest(request, response, actor);
        Response responseSent = validateSamlMessage(testServletStream.toString());
        String nameIdValue = responseSent.getAssertions().get(0).getSubject().getNameID().getValue();
        Assert.assertEquals(userLoginName.toLowerCase(), nameIdValue);
    }


    @Test
    public void doSSOWithAuthnRequestWithSPCustomization() throws Exception {
        samlConfig = SamlTestHelper.getSamlConfig(SamlTestHelper.getIdpConfigWithCustomization(), SamlTestHelper.getSpConfig());
        keyManager = SamlTestHelper.getNewKeyManager(samlConfig);
        idpService = new IdpService(samlConfig, keyManager, mockDecoderService, encoderService,
                mockSecurityPolicyResolver, mockMetadataManager, mockTokenService, samlMessageStorageService, userService,
                hostEvaluationService, entityAuthProviderMappingCache);

        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpServletResponse response = mock(HttpServletResponse.class);
        User actor = Mockito.mock(User.class);
        String userLoginName = "testUserName";
        when(actor.getName()).thenReturn(userLoginName);

        SAMLObject testAuthNRequest =
                (SAMLObject)
                        SamlTestHelper.getXmlObjectFromResource(
                                String.format(IDP_TESTFILES_PATH_FORMAT, "authnrequest.xml"),
                                AuthnRequest.DEFAULT_ELEMENT_NAME);
        ServletOutputStream testServletStream = new TestServletOutputStream();

        when(request.getMethod()).thenReturn(Constants.HTTPMETHOD_GET);
        doAnswer(
                (Answer)
                        invocation -> {
                            SAMLMessageContext messageContext = invocation.getArgument(0);
                            messageContext.setRelayState("testRelayState");
                            messageContext.setInboundMessage(testAuthNRequest);
                            messageContext.setInboundSAMLMessage(testAuthNRequest);
                            return messageContext;
                        })
                .when(mockMessageDecoder)
                .decode(any(SAMLMessageContext.class));
        when(mockDecoderService.getDecoder(anyString())).thenReturn(mockMessageDecoder);
        when(response.getOutputStream()).thenReturn(testServletStream);
        idpService.doSSOWithAuthnRequest(request, response, actor);
        Response resonseSent = validateSamlMessage(testServletStream.toString());
        String nameIdValue = resonseSent.getAssertions().get(0).getSubject().getNameID().getValue();
        Assert.assertEquals(userLoginName.toLowerCase() + "-inttra-dev", nameIdValue);
    }

    @Test
    public void doSSOWithAuthnRequestWithMultipleCustomHandlers() throws Exception {
        // Configure samlConfig with multiple custom handlers (NameID and ExtendedAttributes)
        samlConfig = SamlTestHelper.getSamlConfig(SamlTestHelper.getIdpConfigWithMultipleCustomHandlers(), SamlTestHelper.getSpConfig());
        keyManager = SamlTestHelper.getNewKeyManager(samlConfig);
        idpService = new IdpService(samlConfig, keyManager, mockDecoderService, encoderService,
                mockSecurityPolicyResolver, mockMetadataManager, mockTokenService, samlMessageStorageService, userService,
                hostEvaluationService, entityAuthProviderMappingCache);

        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpServletResponse response = mock(HttpServletResponse.class);
        User actor = Mockito.mock(User.class);
        String userLoginName = "testUserName";
        when(actor.getName()).thenReturn(userLoginName);
        
        // Mock user attributes for ExtendedAttributes customization
        when(actor.getFirstName()).thenReturn("John");
        when(actor.getSurName()).thenReturn("Doe");
        when(actor.getEmailAddress()).thenReturn("john.doe@example.com");
        when(actor.getCompanyName()).thenReturn("TestCompany");

        SAMLObject testAuthNRequest =
                (SAMLObject)
                        SamlTestHelper.getXmlObjectFromResource(
                                String.format(IDP_TESTFILES_PATH_FORMAT, "authnrequest.xml"),
                                AuthnRequest.DEFAULT_ELEMENT_NAME);
        ServletOutputStream testServletStream = new TestServletOutputStream();

        when(request.getMethod()).thenReturn(Constants.HTTPMETHOD_GET);
        doAnswer(
                (Answer)
                        invocation -> {
                            SAMLMessageContext messageContext = invocation.getArgument(0);
                            messageContext.setRelayState("testRelayState");
                            messageContext.setInboundMessage(testAuthNRequest);
                            messageContext.setInboundSAMLMessage(testAuthNRequest);
                            return messageContext;
                        })
                .when(mockMessageDecoder)
                .decode(any(SAMLMessageContext.class));
        when(mockDecoderService.getDecoder(anyString())).thenReturn(mockMessageDecoder);
        when(response.getOutputStream()).thenReturn(testServletStream);
        idpService.doSSOWithAuthnRequest(request, response, (InttraPrincipal) actor);
        Response responseSent = validateSamlMessage(testServletStream.toString());
        
        // Validate NameID custom handler - should have customization applied
        String nameIdValue = responseSent.getAssertions().get(0).getSubject().getNameID().getValue();
        Assert.assertEquals(userLoginName.toLowerCase() + "-inttra-dev", nameIdValue);
        
        // Validate ExtendedAttributes custom handler - should have attribute statements
        Assert.assertNotNull(responseSent.getAssertions().get(0).getAttributeStatements());
        Assert.assertFalse(responseSent.getAssertions().get(0).getAttributeStatements().isEmpty());
        Assert.assertTrue(responseSent.getAssertions().get(0).getAttributeStatements().size() > 0);
        
        // Validate assertionAttributesKeyNameMapping - should have mapped attributes with correct names
        org.opensaml.saml2.core.AttributeStatement attrStatement = responseSent.getAssertions().get(0).getAttributeStatements().get(0);
        Assert.assertNotNull(attrStatement.getAttributes());
        Assert.assertFalse(attrStatement.getAttributes().isEmpty());
        
        // Verify the custom attribute names are used (firstName, lastName, emailAddress, companyName)
        java.util.List<String> attributeNames = attrStatement.getAttributes().stream()
                .map(org.opensaml.saml2.core.Attribute::getName)
                .collect(java.util.stream.Collectors.toList());
        
        Assert.assertTrue("Should contain mapped firstName attribute", attributeNames.contains("firstName"));
        Assert.assertTrue("Should contain mapped lastName attribute", attributeNames.contains("lastName"));
        Assert.assertTrue("Should contain mapped emailAddress attribute", attributeNames.contains("emailAddress"));
        Assert.assertTrue("Should contain mapped companyName attribute", attributeNames.contains("companyName"));
    }

    @Test
    public void testRequiresSamlLogoutReturnsTrueWhenResponseMessageExists() {
        String authToken = "testToken";
        SamlMessageDetail detail = SamlMessageDetail.builder()
                .messageType(Response.DEFAULT_ELEMENT_LOCAL_NAME)
                .entityId("testEntityId")
                .build();
        when(samlMessageStorageService.getAllSamlMessageDetailsForMessageId(authToken))
                .thenReturn(Collections.singletonList(detail));

        boolean result = idpService.requiresSamlLogout(authToken);
        Assert.assertTrue(result);
    }

    @Test
    public void testRequiresSamlLogoutReturnsFalseWhenNoResponseMessage() {
        String authToken = "testToken";
        SamlMessageDetail detail = SamlMessageDetail.builder()
                .messageType("LogoutRequest")
                .entityId("testEntityId")
                .build();
        when(samlMessageStorageService.getAllSamlMessageDetailsForMessageId(authToken))
                .thenReturn(Collections.singletonList(detail));

        boolean result = idpService.requiresSamlLogout(authToken);
        Assert.assertFalse(result);
    }

    @Test
    public void testRequiresSamlLogoutReturnsFalseWhenMessageListIsNull() {
        String authToken = "testToken";
        when(samlMessageStorageService.getAllSamlMessageDetailsForMessageId(authToken))
                .thenReturn(null);

        boolean result = idpService.requiresSamlLogout(authToken);
        Assert.assertFalse(result);
    }

    @Test
    public void testRequiresSamlLogoutReturnsFalseWhenMessageListIsEmpty() {
        String authToken = "testToken";
        when(samlMessageStorageService.getAllSamlMessageDetailsForMessageId(authToken))
                .thenReturn(Collections.emptyList());

        boolean result = idpService.requiresSamlLogout(authToken);
        Assert.assertFalse(result);
    }

    @Test
    public void testValidateSecurityContextRedirectsWhenSecurityContextIsNull() throws IOException {
        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpServletResponse response = mock(HttpServletResponse.class);
        when(request.getRequestURL()).thenReturn(new StringBuffer("http://test.com/path"));
        when(request.getQueryString()).thenReturn("param=value");

        try {
            idpService.validateSecurityContext(null, request, response);
        } catch (RuntimeException e) {
            // Expected exception when redirect fails
        }

        Mockito.verify(response, Mockito.times(1)).sendRedirect(anyString());
    }

    @Test
    public void testValidateSecurityContextRedirectsWhenPrincipalIsNull() throws IOException {
        SecurityContext securityContext = mock(SecurityContext.class);
        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpServletResponse response = mock(HttpServletResponse.class);
        when(securityContext.getUserPrincipal()).thenReturn(null);
        when(request.getRequestURL()).thenReturn(new StringBuffer("http://test.com/path"));
        when(request.getQueryString()).thenReturn(null);

        try {
            idpService.validateSecurityContext(securityContext, request, response);
        } catch (RuntimeException e) {
            // Expected exception when redirect fails
        }

        Mockito.verify(response, Mockito.times(1)).sendRedirect(anyString());
    }

    @Test
    public void testValidateSecurityContextDoesNothingWhenValid() throws IOException {
        SecurityContext securityContext = mock(SecurityContext.class);
        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpServletResponse response = mock(HttpServletResponse.class);
        InttraPrincipal principal = mock(InttraPrincipal.class);
        when(securityContext.getUserPrincipal()).thenReturn(principal);

        idpService.validateSecurityContext(securityContext, request, response);

        Mockito.verify(response, Mockito.never()).sendRedirect(anyString());
    }

    @Test
    public void testGetRecipientEntityIdsForLogoutReturnsEmptySetWhenListIsNull() {
        String authToken = "testToken";
        when(samlMessageStorageService.getAllSamlMessageDetailsForMessageId(authToken))
                .thenReturn(null);

        Set<String> result = idpService.getRecipientEntityIdsForLogout(authToken);
        Assert.assertNotNull(result);
        Assert.assertTrue(result.isEmpty());
    }

    @Test
    public void testGetRecipientEntityIdsForLogoutReturnsEmptySetWhenNoResponseMessages() {
        String authToken = "testToken";
        SamlMessageDetail detail1 = SamlMessageDetail.builder()
                .messageType("LogoutRequest")
                .entityId("entity1")
                .build();
        SamlMessageDetail detail2 = SamlMessageDetail.builder()
                .messageType("AuthnRequest")
                .entityId("entity2")
                .build();
        List<SamlMessageDetail> details = List.of(detail1, detail2);
        when(samlMessageStorageService.getAllSamlMessageDetailsForMessageId(authToken))
                .thenReturn(details);

        Set<String> result = idpService.getRecipientEntityIdsForLogout(authToken);
        Assert.assertNotNull(result);
        Assert.assertTrue(result.isEmpty());
    }

    @Test
    public void testGetRecipientEntityIdsForLogoutFiltersResponseMessages() {
        String authToken = "testToken";
        SamlMessageDetail detail1 = SamlMessageDetail.builder()
                .messageType(Response.DEFAULT_ELEMENT_LOCAL_NAME)
                .entityId("entity1")
                .build();
        SamlMessageDetail detail2 = SamlMessageDetail.builder()
                .messageType("LogoutRequest")
                .entityId("entity2")
                .build();
        SamlMessageDetail detail3 = SamlMessageDetail.builder()
                .messageType(Response.DEFAULT_ELEMENT_LOCAL_NAME)
                .entityId("entity3")
                .build();
        List<SamlMessageDetail> details = List.of(detail1, detail2, detail3);
        when(samlMessageStorageService.getAllSamlMessageDetailsForMessageId(authToken))
                .thenReturn(details);

        Set<String> result = idpService.getRecipientEntityIdsForLogout(authToken);
        Assert.assertNotNull(result);
        Assert.assertEquals(2, result.size());
        Assert.assertTrue(result.contains("entity1"));
        Assert.assertTrue(result.contains("entity3"));
        Assert.assertFalse(result.contains("entity2"));
    }

    @Test
    public void testGetRecipientEntityIdsForLogoutHandlesNullDetails() {
        String authToken = "testToken";
        SamlMessageDetail detail1 = SamlMessageDetail.builder()
                .messageType(Response.DEFAULT_ELEMENT_LOCAL_NAME)
                .entityId("entity1")
                .build();
        List<SamlMessageDetail> details = new ArrayList<>();
        details.add(detail1);
        details.add(null);
        when(samlMessageStorageService.getAllSamlMessageDetailsForMessageId(authToken))
                .thenReturn(details);

        Set<String> result = idpService.getRecipientEntityIdsForLogout(authToken);
        Assert.assertNotNull(result);
        Assert.assertEquals(1, result.size());
        Assert.assertTrue(result.contains("entity1"));
    }
}
