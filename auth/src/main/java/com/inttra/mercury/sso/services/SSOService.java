package com.inttra.mercury.sso.services;

import com.google.inject.Inject;
import com.inttra.mercury.auth.config.SSOConfig;
import lombok.extern.slf4j.Slf4j;
import org.opensaml.common.SignableSAMLObject;
import org.opensaml.common.binding.BasicSAMLMessageContext;
import org.opensaml.common.binding.decoding.SAMLMessageDecoder;
import org.opensaml.common.xml.SAMLConstants;
import org.opensaml.saml2.metadata.Endpoint;
import org.opensaml.saml2.metadata.KeyDescriptor;
import org.opensaml.saml2.metadata.SingleSignOnService;
import org.opensaml.ws.message.decoder.MessageDecodingException;
import org.opensaml.ws.message.encoder.MessageEncodingException;
import org.opensaml.ws.security.SecurityPolicyResolver;
import org.opensaml.ws.transport.http.HttpServletRequestAdapter;
import org.opensaml.ws.transport.http.HttpServletResponseAdapter;
import org.opensaml.xml.XMLObject;
import org.opensaml.xml.security.CriteriaSet;
import org.opensaml.xml.security.SecurityException;
import org.opensaml.xml.security.credential.Credential;
import org.opensaml.xml.security.credential.UsageType;
import org.opensaml.xml.security.criteria.EntityIDCriteria;
import org.opensaml.xml.security.keyinfo.KeyInfoGenerator;
import org.opensaml.xml.security.x509.X509KeyInfoGeneratorFactory;
import org.opensaml.xml.validation.ValidationException;
import org.opensaml.xml.validation.ValidatorSuite;
import org.springframework.security.saml.context.SAMLMessageContext;
import org.springframework.security.saml.key.KeyManager;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.net.URLEncoder;
import java.nio.charset.Charset;
import java.util.Arrays;
import java.util.List;

import static com.inttra.mercury.sso.services.SAMLMessageBuilder.buildSAMLObject;
import static java.util.Arrays.asList;
import static org.opensaml.xml.Configuration.getValidatorSuite;

@Slf4j
public abstract class SSOService {

    public static final String REQUEST_TYPE_GET = "GET";
    public static final String REQUEST_TYPE_POST = "POST";

    private static final String SAML2_CORE_SCHEMA_VALIDATOR_SUITE_ID = "saml2-core-schema-validator";
    private static final String SAML2_CORE_SPEC_VALIDATOR_SUITE_ID = "saml2-core-spec-validator";
    private static final Charset CHARSET_UTF_8 = Charset.forName("UTF-8");

    private SSOConfig ssoConfig;
    private KeyManager keyManager;
    private DecoderService decoderService;
    private EncoderService encoderService;
    private SecurityPolicyResolver securityPolicyResolver;
    private final List<ValidatorSuite> validatorSuites;


    @Inject
    public SSOService(SSOConfig ssoConfig, KeyManager keyManager, DecoderService decoderService, EncoderService encoderService, SecurityPolicyResolver securityPolicyResolver) {
        this.ssoConfig = ssoConfig;
        this.keyManager = keyManager;
        this.decoderService = decoderService;
        this.encoderService = encoderService;
        this.securityPolicyResolver = securityPolicyResolver;

        this.validatorSuites = asList(
                getValidatorSuite(SAML2_CORE_SCHEMA_VALIDATOR_SUITE_ID),
                getValidatorSuite(SAML2_CORE_SPEC_VALIDATOR_SUITE_ID));
    }

    protected Credential resolveCredential(String entityId) {
        try {
            return keyManager.resolveSingle(new CriteriaSet(new EntityIDCriteria(entityId)));
        } catch (SecurityException e) {
            throw new RuntimeException(e);
        }
    }

    protected KeyDescriptor getKeyDescriptorForSigning(Credential credential) throws SecurityException {
        X509KeyInfoGeneratorFactory keyInfoGeneratorFactory = new X509KeyInfoGeneratorFactory();
        keyInfoGeneratorFactory.setEmitEntityCertificate(true);
        KeyInfoGenerator keyInfoGenerator = keyInfoGeneratorFactory.newInstance();

        KeyDescriptor encKeyDescriptor = buildSAMLObject(KeyDescriptor.class, KeyDescriptor.DEFAULT_ELEMENT_NAME);
        encKeyDescriptor.setUse(UsageType.SIGNING);
        encKeyDescriptor.setKeyInfo(keyInfoGenerator.generate(credential));
        return encKeyDescriptor;
    }

    protected List<SingleSignOnService> getSingleSignOnServiceList() {
        SingleSignOnService singleSignOnServiceRedirect = buildSAMLObject(SingleSignOnService.class, SingleSignOnService.DEFAULT_ELEMENT_NAME);
        singleSignOnServiceRedirect.setLocation(ssoConfig.getIdp().getSingleSignOnServiceUrlRedirect());
        singleSignOnServiceRedirect.setBinding(SAMLConstants.SAML2_REDIRECT_BINDING_URI);

        SingleSignOnService singleSignOnServicePost = buildSAMLObject(SingleSignOnService.class, SingleSignOnService.DEFAULT_ELEMENT_NAME);
        singleSignOnServicePost.setLocation(ssoConfig.getIdp().getSingleSignOnServiceUrlPost());
        singleSignOnServicePost.setBinding(SAMLConstants.SAML2_POST_BINDING_URI);
        return Arrays.asList(singleSignOnServiceRedirect, singleSignOnServicePost);
    }

    protected void populateGenericContext(HttpServletRequest request, HttpServletResponse response, SAMLMessageContext context) {
        HttpServletRequestAdapter inTransport = new HttpServletRequestAdapter(request);
        HttpServletResponseAdapter outTransport = new HttpServletResponseAdapter(response, request.isSecure());
        request.setAttribute("localContextPath", request.getContextPath());
        //context.setMetadataProvider(this.metadata);
        context.setInboundMessageTransport(inTransport);
        context.setOutboundMessageTransport(outTransport);
        //context.setMessageStorage(this.storageFactory.getMessageStorage(request));
    }

    protected SAMLMessageContext extractSAMLMessageContext(HttpServletRequest request, HttpServletResponse response) throws ValidationException, SecurityException, MessageDecodingException {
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
        messageContext.setRelayState(URLEncoder.encode(relayState, CHARSET_UTF_8));
        encoderService.getEncoder().encode(messageContext);
    }
}
