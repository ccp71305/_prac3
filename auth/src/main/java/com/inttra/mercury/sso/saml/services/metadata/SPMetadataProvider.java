package com.inttra.mercury.sso.saml.services.metadata;

import com.inttra.mercury.auth.common.AuthKeyManager;
import com.inttra.mercury.auth.config.SamlConfig;
import com.inttra.mercury.auth.config.SpConfig;
import com.inttra.mercury.sso.saml.resources.SpServiceResource;
import org.joda.time.DateTime;
import org.opensaml.common.xml.SAMLConstants;
import org.opensaml.saml2.core.NameIDType;
import org.opensaml.saml2.metadata.AssertionConsumerService;
import org.opensaml.saml2.metadata.EntityDescriptor;
import org.opensaml.saml2.metadata.NameIDFormat;
import org.opensaml.saml2.metadata.SPSSODescriptor;
import org.opensaml.saml2.metadata.SingleLogoutService;
import org.opensaml.saml2.metadata.impl.AssertionConsumerServiceBuilder;
import org.opensaml.saml2.metadata.provider.AbstractMetadataProvider;
import org.opensaml.saml2.metadata.provider.MetadataProviderException;
import org.opensaml.xml.XMLObject;
import org.opensaml.xml.io.MarshallingException;
import org.opensaml.xml.security.SecurityException;
import org.opensaml.xml.security.credential.Credential;
import org.opensaml.xml.signature.Signature;
import org.opensaml.xml.signature.SignatureConstants;
import org.opensaml.xml.signature.SignatureException;
import org.opensaml.xml.signature.Signer;

import java.security.cert.X509Certificate;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;

import static com.inttra.mercury.sso.saml.services.common.SAMLMessageBuilder.buildSAMLObject;
import static com.inttra.mercury.sso.saml.services.common.SAMLMessageBuilder.getSignature;
import static com.inttra.mercury.sso.saml.services.common.SAMLMessageBuilder.marshallToElement;
import static com.inttra.mercury.sso.saml.services.common.SAMLMessageBuilder.randomSAMLId;
import static com.inttra.mercury.sso.saml.services.metadata.MetadataHelper.getKeyDescriptorForSigning;

/**
 * This class provides metadata for INTTRA as Service Provider.
 */
public class SPMetadataProvider extends AbstractMetadataProvider {

    private AuthKeyManager keyManager;
    private SamlConfig samlConfig;
    private EntityDescriptor entityDescriptor;

    private static final String SAML_SP_BASE_PATH = "/saml/sp";
    private static final String SAML_ENDPOINT_URL_FORMAT = "%s%s%s";

    public SPMetadataProvider(AuthKeyManager keyManager, SamlConfig samlConfig) {
        this.keyManager = keyManager;
        this.samlConfig = samlConfig;
    }

    public EntityDescriptor getEntityDescriptor() throws MetadataProviderException {
        if (this.entityDescriptor == null) {
            try {
                this.entityDescriptor = (EntityDescriptor)doGetMetadata();
            } catch (Exception e) {
                throw new RuntimeException("Exception during SP Metadata generation", e);
            }
        }
        return entityDescriptor;
    }

    public String getEntityId() throws MetadataProviderException {
        return this.getEntityDescriptor().getEntityID();
    }

    @Override
    protected XMLObject doGetMetadata() throws MetadataProviderException {
        try {
            return getSPEntityDescriptor();
        } catch (Exception e) {
            throw new RuntimeException("Exception during SP Metadata generation", e);
        }
    }

    private EntityDescriptor getSPEntityDescriptor() throws MarshallingException, SignatureException, SecurityException {

        String entityId = samlConfig.getSp().getEntityId();

        X509Certificate certificate = keyManager.getCertificate(entityId);
        Credential signatureCredential = keyManager.getCredential(entityId);
        Signature signature = getSignature(signatureCredential, SignatureConstants.ALGO_ID_C14N_EXCL_OMIT_COMMENTS);

        NameIDFormat nameIDFormat = buildSAMLObject(NameIDFormat.class, NameIDFormat.DEFAULT_ELEMENT_NAME);
        nameIDFormat.setFormat(NameIDType.UNSPECIFIED);

        SPSSODescriptor spssoDescriptor = buildSAMLObject(SPSSODescriptor.class, SPSSODescriptor.DEFAULT_ELEMENT_NAME);
        spssoDescriptor.getNameIDFormats().add(nameIDFormat);
        spssoDescriptor.addSupportedProtocol(SAMLConstants.SAML20P_NS);

        for (Credential credential : keyManager.getAllCredential(entityId)) {
            spssoDescriptor.getKeyDescriptors().add(getKeyDescriptorForSigning(credential));
        }
        spssoDescriptor.setAuthnRequestsSigned(true);
        spssoDescriptor.getSingleLogoutServices().addAll(getSingleLogoutServiceList(samlConfig.getSp()));
        spssoDescriptor.getAssertionConsumerServices().addAll(getAssertionConsumerServiceList(samlConfig.getSp()));

        EntityDescriptor entityDescriptor = buildSAMLObject(EntityDescriptor.class, EntityDescriptor.DEFAULT_ELEMENT_NAME);
        entityDescriptor.setEntityID(entityId);
        entityDescriptor.setID(randomSAMLId());
        entityDescriptor.setValidUntil(new DateTime(certificate.getNotAfter()));
        entityDescriptor.setSignature(signature);

        marshallToElement(entityDescriptor);
        Signer.signObject(signature);
        entityDescriptor.getRoleDescriptors().add(spssoDescriptor);
        return entityDescriptor;
    }

    private static Collection<SingleLogoutService> getSingleLogoutServiceList(SpConfig samlSpConfig) {
        SingleLogoutService singleLogoutServiceRedirect = buildSAMLObject(SingleLogoutService.class, SingleLogoutService.DEFAULT_ELEMENT_NAME);
        singleLogoutServiceRedirect.setLocation(String.format(SAML_ENDPOINT_URL_FORMAT, samlSpConfig.getBaseUrl(), SAML_SP_BASE_PATH, SpServiceResource.SINGLE_LOGOUT_REDIRECT_PATH));
        singleLogoutServiceRedirect.setBinding(SAMLConstants.SAML2_REDIRECT_BINDING_URI);

        SingleLogoutService singleLogoutServicePost = buildSAMLObject(SingleLogoutService.class, SingleLogoutService.DEFAULT_ELEMENT_NAME);
        singleLogoutServicePost.setLocation(String.format(SAML_ENDPOINT_URL_FORMAT, samlSpConfig.getBaseUrl(), SAML_SP_BASE_PATH, SpServiceResource.SINGLE_LOGOUT_POST_PATH));
        singleLogoutServicePost.setBinding(SAMLConstants.SAML2_POST_BINDING_URI);
        return  Arrays.asList(singleLogoutServiceRedirect, singleLogoutServicePost);
    }

    private static Collection<AssertionConsumerService> getAssertionConsumerServiceList(SpConfig samlSpConfig) {
        AssertionConsumerService assertionConsumerService = new AssertionConsumerServiceBuilder().buildObject();
        assertionConsumerService.setLocation(String.format(SAML_ENDPOINT_URL_FORMAT, samlSpConfig.getBaseUrl(), SAML_SP_BASE_PATH, SpServiceResource.ASSERTION_CONSUMER_SERVICE_POST_PATH));
        assertionConsumerService.setBinding(SAMLConstants.SAML2_POST_BINDING_URI);
        return Collections.singletonList(assertionConsumerService);
    }


}
