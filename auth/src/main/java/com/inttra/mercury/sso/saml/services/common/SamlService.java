package com.inttra.mercury.sso.saml.services.common;

import com.google.inject.Inject;
import com.inttra.mercury.auth.config.SamlConfig;
import lombok.extern.slf4j.Slf4j;
import org.opensaml.common.SignableSAMLObject;
import org.opensaml.common.binding.BasicSAMLMessageContext;
import org.opensaml.common.binding.decoding.SAMLMessageDecoder;
import org.opensaml.saml2.metadata.Endpoint;
import org.opensaml.saml2.metadata.SingleSignOnService;
import org.opensaml.saml2.metadata.provider.MetadataProviderException;
import org.opensaml.ws.message.decoder.MessageDecodingException;
import org.opensaml.ws.message.encoder.MessageEncodingException;
import org.opensaml.ws.security.SecurityPolicyResolver;
import org.opensaml.ws.transport.http.HttpServletRequestAdapter;
import org.opensaml.ws.transport.http.HttpServletResponseAdapter;
import org.opensaml.xml.XMLObject;
import org.opensaml.xml.security.SecurityException;
import org.opensaml.xml.security.credential.Credential;
import org.opensaml.xml.validation.ValidationException;
import org.opensaml.xml.validation.ValidatorSuite;
import org.springframework.security.saml.context.SAMLMessageContext;
import org.springframework.security.saml.key.KeyManager;
import org.springframework.security.saml.metadata.MetadataManager;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.xml.namespace.QName;
import java.util.List;

import static com.inttra.mercury.sso.saml.services.common.SAMLMessageBuilder.buildSAMLObject;
import static java.util.Arrays.asList;
import static org.opensaml.xml.Configuration.getValidatorSuite;

@Slf4j
public abstract class SamlService extends CredentialService {

    private static final String SAML2_CORE_SCHEMA_VALIDATOR_SUITE_ID = "saml2-core-schema-validator";
    private static final String SAML2_CORE_SPEC_VALIDATOR_SUITE_ID = "saml2-core-spec-validator";

    private SamlConfig samlConfig;
    private DecoderService decoderService;
    private EncoderService encoderService;
    private SecurityPolicyResolver securityPolicyResolver;
    private final List<ValidatorSuite> validatorSuites;
    private MetadataManager metadataManager;
    private QName peerEntityRole;


    @Inject
    protected SamlService(SamlConfig samlConfig, KeyManager keyManager, DecoderService decoderService,
                       EncoderService encoderService, SecurityPolicyResolver securityPolicyResolver,
                       MetadataManager metadataManager, QName peerEntityRole) {
        super(keyManager);
        this.samlConfig = samlConfig;
        this.decoderService = decoderService;
        this.encoderService = encoderService;
        this.securityPolicyResolver = securityPolicyResolver;
        this.metadataManager = metadataManager;
        this.peerEntityRole = peerEntityRole;
        this.validatorSuites = asList(
                getValidatorSuite(SAML2_CORE_SCHEMA_VALIDATOR_SUITE_ID),
                getValidatorSuite(SAML2_CORE_SPEC_VALIDATOR_SUITE_ID));
    }


    /**
     *  Override this method to generate metadata (EntityDescriptor)
     *  for IDP/SP
     *  Marshall the entityDescriptor object to string.
     * @return
     */
    public abstract String getMetaData();

    /**
     *
     * @param request
     * @param response
     * @return
     * @throws SecurityException
     * @throws MessageDecodingException
     * @throws MetadataProviderException
     */
    protected SAMLMessageContext extractSAMLMessageContext(HttpServletRequest request, HttpServletResponse response)
            throws SecurityException, MessageDecodingException, MetadataProviderException {
        SAMLMessageContext messageContext = new SAMLMessageContext();
        populateGenericContext(request, response, messageContext);
        messageContext.setSecurityPolicyResolver(securityPolicyResolver);
        SAMLMessageDecoder samlMessageDecoder = decoderService.getDecoder(request.getMethod());
        samlMessageDecoder.decode(messageContext);
        return messageContext;
    }

    protected void validateSAMLMessage(XMLObject xmlObject) throws ValidationException {
        for (ValidatorSuite validatorSuite : validatorSuites) {
            validatorSuite.validate(xmlObject);
        }
    }

    protected void sendSAMLObject(SignableSAMLObject samlObject, HttpServletResponse response, String endPointLocation, String issueEntityId, String relayState) throws MessageEncodingException {
        Endpoint endpoint = buildSAMLObject(Endpoint.class, SingleSignOnService.DEFAULT_ELEMENT_NAME);
        endpoint.setLocation(endPointLocation);

        Credential credential = resolveCredential(issueEntityId);
        HttpServletResponseAdapter outTransport = new HttpServletResponseAdapter(response, false);

        BasicSAMLMessageContext messageContext = new BasicSAMLMessageContext();
        messageContext.setOutboundMessageTransport(outTransport);
        messageContext.setPeerEntityEndpoint(endpoint);
        messageContext.setOutboundSAMLMessage(samlObject);
        messageContext.setOutboundSAMLMessageSigningCredential(credential);
        messageContext.setOutboundMessageIssuer(issueEntityId);
        messageContext.setRelayState(relayState);
        encoderService.getEncoder().encode(messageContext);
    }

    private void populateGenericContext(HttpServletRequest request, HttpServletResponse response, SAMLMessageContext context) {
        HttpServletRequestAdapter inTransport = new HttpServletRequestAdapter(request);
        HttpServletResponseAdapter outTransport = new HttpServletResponseAdapter(response, request.isSecure());
        context.setInboundMessageTransport(inTransport);
        context.setOutboundMessageTransport(outTransport);
        context.setMetadataProvider(this.metadataManager);
        context.setPeerEntityRole(peerEntityRole);
    }
}
