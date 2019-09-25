package com.inttra.mercury.sso.saml.services.sp;

import com.inttra.mercury.auth.config.SamlConfig;
import com.inttra.mercury.auth.providers.inttra.TokenService;
import com.inttra.mercury.sso.saml.SamlTestHelper;
import com.inttra.mercury.sso.saml.services.common.DecoderService;
import com.inttra.mercury.sso.saml.services.common.EncoderService;
import org.apache.commons.lang.StringUtils;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;
import org.opensaml.DefaultBootstrap;
import org.opensaml.common.binding.decoding.SAMLMessageDecoder;
import org.opensaml.ws.security.SecurityPolicyResolver;
import org.opensaml.xml.parse.StaticBasicParserPool;
import org.springframework.security.saml.key.KeyManager;
import org.springframework.security.saml.metadata.MetadataManager;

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

    @Before
    public void setUp() throws Exception {
        parserPool = new StaticBasicParserPool();
        parserPool.initialize();
        DefaultBootstrap.bootstrap();
        samlConfig = SamlTestHelper.getSamlConfig();
        keyManager = SamlTestHelper.getNewKeyManager(samlConfig);
        spService = new SpService(samlConfig, keyManager, mockDecoderService, encoderService,
                mockSecurityPolicyResolver, mockMetadataManager, mockTokenService);
        Mockito.when(mockMetadataManager.getEntityDescriptor(samlConfig.getIdp().getEntityId())).thenReturn(SamlTestHelper.getIdpMetadata());
        Mockito.when(mockMetadataManager.getEntityDescriptor(SamlTestHelper.TEST_SP_ENTITTY_ID)).thenReturn(SamlTestHelper.getSpMetadata());
    }

    @Test
    public void getMetaData() {
        String metadata = spService.getMetaData();
        Assert.assertTrue(StringUtils.isNotEmpty(metadata));
    }
}
