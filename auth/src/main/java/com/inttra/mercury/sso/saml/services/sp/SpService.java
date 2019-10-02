package com.inttra.mercury.sso.saml.services.sp;

import com.google.inject.Inject;
import com.inttra.mercury.auth.config.SamlConfig;
import com.inttra.mercury.auth.providers.inttra.TokenService;
import com.inttra.mercury.sso.saml.services.common.DecoderService;
import com.inttra.mercury.sso.saml.services.common.EncoderService;
import com.inttra.mercury.sso.saml.services.common.SamlService;
import lombok.extern.slf4j.Slf4j;
import org.opensaml.saml2.metadata.IDPSSODescriptor;
import org.opensaml.ws.security.SecurityPolicyResolver;
import org.springframework.security.saml.key.KeyManager;
import org.springframework.security.saml.metadata.MetadataManager;
import javax.xml.namespace.QName;
import static com.inttra.mercury.sso.saml.services.common.SAMLMessageBuilder.marshallToString;

@Slf4j
public class SpService extends SamlService {
    private SamlConfig samlConfig;
    private KeyManager keyManager;
    private DecoderService decoderService;
    private EncoderService encoderService;
    private SecurityPolicyResolver securityPolicyResolver;
    private MetadataManager metadataManager;
    private static final QName peerEntityRole = IDPSSODescriptor.DEFAULT_ELEMENT_NAME; //IDP is always peer for SP

    public static final String KEY_DESTINATION_URL = "DESTINATION_URL";
    public static final String KEY_RELAY_STATE = "RELAY_STATE";
    private static final String SAML_MESSAGE_ID_FORMAT = "_%s";
    private static final String REFERRER_ENTITY_RESOURCE_PATH = "sso/saml/referrer_entityId.json";

    @Inject
    public SpService(SamlConfig samlConfig, KeyManager keyManager, DecoderService decoderService,
                     EncoderService encoderService, SecurityPolicyResolver securityPolicyResolver,
                     MetadataManager metadataManager, TokenService tokenService) {
        super(samlConfig, keyManager, decoderService, encoderService,
                securityPolicyResolver, metadataManager, peerEntityRole, tokenService, samlConfig.getSp().getEntityId());
        this.metadataManager = metadataManager;
        this.samlConfig = samlConfig;
        this.keyManager = keyManager;
    }

    /**
     * Override this method to generate metadata (EntityDescriptor)
     * for IDP/SP
     * Marshall the entityDescriptor object to string.
     *
     * @return
     */
    @Override
    public String getMetaData() {
        try {
            return marshallToString(metadataManager.getEntityDescriptor(samlConfig.getSp().getEntityId()));
        } catch (Exception e) {
            throw new RuntimeException( "Error while generator IDP metaData", e);
        }
    }
}
