package com.inttra.mercury.sso.saml.services.idp;

import com.inttra.mercury.auth.config.SamlConfig;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.converter.SamlXMLObjectConverter;
import com.inttra.mercury.auth.persistence.SamlMessageDetailDao;
import com.inttra.mercury.auth.providers.inttra.TokenService;
import com.inttra.mercury.sso.saml.SamlTestHelper;
import com.inttra.mercury.sso.saml.services.TestServletOutputStream;
import com.inttra.mercury.sso.saml.services.common.DecoderService;
import com.inttra.mercury.sso.saml.services.common.EncoderService;
import com.inttra.mercury.utils.misc.Constants;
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
import org.opensaml.ws.message.decoder.MessageDecodingException;
import org.opensaml.ws.security.SecurityPolicyResolver;
import org.opensaml.xml.XMLObject;
import org.opensaml.xml.io.MarshallingException;
import org.opensaml.xml.parse.StaticBasicParserPool;
import org.opensaml.xml.security.SecurityException;
import org.springframework.security.saml.context.SAMLMessageContext;
import org.springframework.security.saml.key.KeyManager;
import org.springframework.security.saml.metadata.MetadataManager;

import javax.servlet.ServletOutputStream;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class IdpServiceTest {

    private SamlConfig samlConfig;
    private IdpService idpService;
    private KeyManager keyManager;
    private DecoderService mockDecoderService = mock(DecoderService.class);
    private SAMLMessageDecoder mockMessageDecoder = mock(SAMLMessageDecoder.class);
    private EncoderService encoderService = new EncoderService();
    private SecurityPolicyResolver mockSecurityPolicyResolver = mock(SecurityPolicyResolver.class);
    private MetadataManager mockMetadataManager = mock(MetadataManager.class);
    private TokenService mockTokenService = mock(TokenService.class);
    private StaticBasicParserPool parserPool;
    private static final String baseResourseFilePath = "sso/saml/idp";
    private SamlMessageDetailDao samlMessageDetailDao = mock(SamlMessageDetailDao.class);


    @Before
    public void setUp() throws Exception {
        parserPool = new StaticBasicParserPool();
        parserPool.initialize();
        DefaultBootstrap.bootstrap();
        samlConfig = SamlTestHelper.getSamlConfig();
        keyManager = SamlTestHelper.getNewKeyManager(samlConfig);
        idpService = new IdpService(samlConfig, keyManager, mockDecoderService, encoderService,
                mockSecurityPolicyResolver, mockMetadataManager, mockTokenService, samlMessageDetailDao);
        Mockito.when(mockMetadataManager.getEntityDescriptor(samlConfig.getIdp().getEntityId())).thenReturn(SamlTestHelper.getIdpMetadata());
        Mockito.when(mockMetadataManager.getEntityDescriptor(SamlTestHelper.TEST_SP_ENTITTY_ID)).thenReturn(SamlTestHelper.getSpMetadata());
    }

    @Test
    public void getMetaData() {
        String metadata = idpService.getMetaData();
        Assert.assertTrue(StringUtils.isNotEmpty(metadata));
    }

    @Test
    public void doSSOWithServiceName() throws Exception {
        HttpServletResponse response = mock(HttpServletResponse.class);
        Mockito.doNothing().when(response).setHeader(anyString(), anyString());

        ServletOutputStream testServletStream = new TestServletOutputStream();
        when(response.getOutputStream()).thenReturn(testServletStream);

        InttraPrincipal loggedInUser = mock(InttraPrincipal.class);
        idpService.doSSOWithServiceName(response, loggedInUser, SamlTestHelper.TEST_SERVICE_NAME);
        validaSamlMessage(testServletStream.toString());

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

            SamlXMLObjectConverter samlXMLObjectConverter = new SamlXMLObjectConverter();
            String str = samlXMLObjectConverter.convert((XMLObject)messageContext);
            System.out.println(str);

            return messageContext;
        }).when(mockMessageDecoder).decode(any(SAMLMessageContext.class));
        when(mockDecoderService.getDecoder(anyString())).thenReturn(mockMessageDecoder);
        when(response.getOutputStream()).thenReturn(testServletStream);

        idpService.doSingleLogout(request, response);
    }

    private void validateSamlRedirect(String url) throws MalformedURLException {
        URL urlObj = new URL(url);
        Map<String, String> samlMap = new HashMap<>();
        for (String query : urlObj.getQuery().split("&")) {
            String[] samlParam = query.split("=");
            samlMap.put(samlParam[0], samlParam[1]);
        }
        Assert.assertNotNull(samlMap.getOrDefault("SAMLResponse", null));
        Assert.assertNotNull(samlMap.getOrDefault("Signature", null));
        Assert.assertNotNull(samlMap.getOrDefault("SigAlg", null));
        Assert.assertNotNull(samlMap.getOrDefault("RelayState", null));
    }

    private void validaSamlMessage(String samlHtmlMessage) {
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

    }


    private String getAttributeValue(String attributeName, Attributes attributes) {
        if(attributes != null) {
            return attributes.asList().stream().filter(att -> attributeName.equalsIgnoreCase(att.getKey())).map(Attribute::getValue).findFirst().orElse(null);
        }
        return null;
    }
}
