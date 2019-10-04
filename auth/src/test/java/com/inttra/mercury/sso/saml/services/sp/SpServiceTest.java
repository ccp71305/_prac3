package com.inttra.mercury.sso.saml.services.sp;

import com.inttra.mercury.auth.config.SamlConfig;
import com.inttra.mercury.auth.persistence.SamlMessageDetailDao;
import com.inttra.mercury.auth.providers.inttra.TokenService;
import com.inttra.mercury.sso.saml.SamlTestHelper;
import com.inttra.mercury.sso.saml.services.common.DecoderService;
import com.inttra.mercury.sso.saml.services.common.EncoderService;
import com.inttra.mercury.sso.saml.services.common.SAMLMessageBuilder;
import com.inttra.mercury.users.providers.inttra.UserService;
import org.apache.commons.lang.StringUtils;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;
import org.opensaml.DefaultBootstrap;
import org.opensaml.common.binding.decoding.SAMLMessageDecoder;
import org.opensaml.saml2.metadata.EntityDescriptor;
import org.opensaml.ws.security.SecurityPolicyResolver;
import org.opensaml.xml.XMLObject;
import org.opensaml.xml.io.UnmarshallingException;
import org.opensaml.xml.parse.StaticBasicParserPool;
import org.opensaml.xml.parse.XMLParserException;
import org.springframework.security.saml.key.KeyManager;
import org.springframework.security.saml.metadata.MetadataManager;
import static com.inttra.mercury.sso.saml.SamlTestHelper.TEST_SP_ENTITTY_ID;
import static org.mockito.Mockito.mock;

public class SpServiceTest {

    private SamlConfig samlConfig;
    private SpService spService;
    private KeyManager keyManager;
    private DecoderService mockDecoderService = mock(DecoderService.class);
    private SAMLMessageDecoder mockMessageDecoder = mock(SAMLMessageDecoder.class);
    private EncoderService encoderService = new EncoderService();
    private SecurityPolicyResolver mockSecurityPolicyResolver = mock(SecurityPolicyResolver.class);
    private MetadataManager mockMetadataManager = mock(MetadataManager.class);
    private TokenService mockTokenService = mock(TokenService.class);
    private StaticBasicParserPool parserPool;
    private SamlMessageDetailDao samlMessageDetailDao = mock(SamlMessageDetailDao.class);
    private UserService userService = mock(UserService.class);

    @Before
    public void setUp() throws Exception {
        parserPool = new StaticBasicParserPool();
        parserPool.initialize();
        DefaultBootstrap.bootstrap();
        samlConfig = SamlTestHelper.getSamlConfig();
        keyManager = SamlTestHelper.getNewKeyManager(samlConfig);
        spService = new SpService(samlConfig, keyManager, mockDecoderService, encoderService,
                mockSecurityPolicyResolver, mockMetadataManager, mockTokenService, samlMessageDetailDao, userService);
        Mockito.when(mockMetadataManager.getEntityDescriptor(samlConfig.getIdp().getEntityId())).thenReturn(SamlTestHelper.getIdpMetadata());
        Mockito.when(mockMetadataManager.getEntityDescriptor(TEST_SP_ENTITTY_ID)).thenReturn(SamlTestHelper.getSpMetadata());
    }

    @Test
    public void getMetaData() throws UnmarshallingException, XMLParserException {
        String metadata = spService.getMetaData();
        Assert.assertTrue(StringUtils.isNotEmpty(metadata));
        XMLObject xmlObject = SAMLMessageBuilder.unmarshallToXmlObject(parserPool, metadata);
        EntityDescriptor entityDescriptor = (EntityDescriptor) xmlObject;
        Assert.assertNotNull(entityDescriptor);
        Assert.assertEquals(entityDescriptor.getEntityID(), TEST_SP_ENTITTY_ID);
    }
}
