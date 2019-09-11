package com.inttra.mercury.sso.saml.services.idp;

import com.inttra.mercury.auth.config.SamlConfig;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.sso.saml.SamlTestHelper;
import com.inttra.mercury.sso.saml.services.TestServletOutputStream;
import com.inttra.mercury.sso.saml.services.common.DecoderService;
import com.inttra.mercury.sso.saml.services.common.EncoderService;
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
import org.opensaml.DefaultBootstrap;
import org.opensaml.ws.security.SecurityPolicyResolver;
import org.springframework.security.saml.key.KeyManager;
import org.springframework.security.saml.metadata.MetadataManager;

import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletResponse;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class IdpServiceTest {

    private SamlConfig samlConfig;
    private IdpService idpService;
    private KeyManager keyManager;
    private DecoderService decoderService = mock(DecoderService.class);
    private EncoderService encoderService = new EncoderService();
    private SecurityPolicyResolver securityPolicyResolver = mock(SecurityPolicyResolver.class);
    private MetadataManager metadataManager = mock(MetadataManager.class);
    private boolean setUpOnce = false;

    @Before
    public void setUp() throws Exception {
        if(!setUpOnce) {
            DefaultBootstrap.bootstrap();
            samlConfig = SamlTestHelper.getSamlConfig();
            keyManager = SamlTestHelper.getNewKeyManager(samlConfig);
            idpService = new IdpService(samlConfig, keyManager, decoderService, encoderService, securityPolicyResolver, metadataManager);
            Mockito.when(metadataManager.getEntityDescriptor(samlConfig.getIdp().getEntityId())).thenReturn(SamlTestHelper.getIdpMetadata());
        }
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
