package com.inttra.mercury.sso.saml.services.metadata;

import com.inttra.mercury.auth.common.AuthKeyManager;
import com.inttra.mercury.auth.config.SamlConfig;
import com.inttra.mercury.sso.saml.resources.IdpServiceResource;
import org.joda.time.DateTime;
import org.opensaml.common.xml.SAMLConstants;
import org.opensaml.saml2.core.NameIDType;
import org.opensaml.saml2.metadata.EntityDescriptor;
import org.opensaml.saml2.metadata.IDPSSODescriptor;
import org.opensaml.saml2.metadata.NameIDFormat;
import org.opensaml.saml2.metadata.SingleLogoutService;
import org.opensaml.saml2.metadata.SingleSignOnService;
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
import java.util.List;

import static com.inttra.mercury.sso.saml.services.common.SAMLMessageBuilder.buildSAMLObject;
import static com.inttra.mercury.sso.saml.services.common.SAMLMessageBuilder.getSignature;
import static com.inttra.mercury.sso.saml.services.common.SAMLMessageBuilder.marshallToElement;
import static com.inttra.mercury.sso.saml.services.common.SAMLMessageBuilder.randomSAMLId;
import static com.inttra.mercury.sso.saml.services.metadata.MetadataHelper.getKeyDescriptorForSigning;

public class IDPMetadataProvider extends AbstractMetadataProvider {

    private AuthKeyManager keyManager;
    private SamlConfig samlConfig;
    private EntityDescriptor entityDescriptor;

    private static final String SAML_IDP_BASE_PATH = "/saml/idp";
    private static final String SAML_ENDPOINT_URL_FORMAT = "%s%s/%s";

    public IDPMetadataProvider(AuthKeyManager keyManager, SamlConfig samlConfig) {
        this.keyManager = keyManager;
        this.samlConfig = samlConfig;
    }

    public EntityDescriptor getEntityDescriptor() throws MetadataProviderException {
        if(this.entityDescriptor == null) {
            try {
                this.entityDescriptor = (EntityDescriptor)doGetMetadata();
            } catch (Exception e) {
                throw new RuntimeException("Exception during IDP Metadata generation", e);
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
            return getIdpEntityDescriptor();
        } catch (Exception e) {
            throw new RuntimeException("Exception during IDP Metadata generation", e);
        }
    }

    private EntityDescriptor getIdpEntityDescriptor() throws MarshallingException, SignatureException, SecurityException {

        String entityId = samlConfig.getIdp().getEntityId();

        X509Certificate certificate = keyManager.getCertificate(entityId);
        Credential signatureCredential = keyManager.getCredential(entityId);
        Signature signature = getSignature(signatureCredential, SignatureConstants.ALGO_ID_C14N_EXCL_OMIT_COMMENTS);

        NameIDFormat nameIDFormat = buildSAMLObject(NameIDFormat.class, NameIDFormat.DEFAULT_ELEMENT_NAME);
        nameIDFormat.setFormat(NameIDType.UNSPECIFIED);

        IDPSSODescriptor idpssoDescriptor = buildSAMLObject(IDPSSODescriptor.class, IDPSSODescriptor.DEFAULT_ELEMENT_NAME);
        idpssoDescriptor.getNameIDFormats().add(nameIDFormat);
        idpssoDescriptor.addSupportedProtocol(SAMLConstants.SAML20P_NS);
        idpssoDescriptor.getSingleSignOnServices().addAll(getSingleSignOnServiceList(samlConfig));

        for (Credential credential : keyManager.getAllCredential(entityId)) {
            idpssoDescriptor.getKeyDescriptors().add(getKeyDescriptorForSigning(credential));
        }
        idpssoDescriptor.getSingleLogoutServices().addAll(getSingleLogOutService(samlConfig));
        idpssoDescriptor.setWantAuthnRequestsSigned(true);

        EntityDescriptor entityDescriptor = buildSAMLObject(EntityDescriptor.class, EntityDescriptor.DEFAULT_ELEMENT_NAME);
        entityDescriptor.setEntityID(entityId);
        entityDescriptor.setID(randomSAMLId());
        entityDescriptor.setValidUntil(new DateTime(certificate.getNotAfter()));
        entityDescriptor.setSignature(signature);

        marshallToElement(entityDescriptor);
        Signer.signObject(signature);
        entityDescriptor.getRoleDescriptors().add(idpssoDescriptor);
        return entityDescriptor;
    }

    private static List<SingleSignOnService> getSingleSignOnServiceList(SamlConfig samlConfig) {
        SingleSignOnService singleSignOnServiceRedirect = buildSAMLObject(SingleSignOnService.class, SingleSignOnService.DEFAULT_ELEMENT_NAME);
        singleSignOnServiceRedirect.setLocation(String.format(SAML_ENDPOINT_URL_FORMAT, samlConfig.getIdp().getBaseUrl(), SAML_IDP_BASE_PATH, IdpServiceResource.SINGLE_SIGN_ON_REDIRECT_PATH));
        singleSignOnServiceRedirect.setBinding(SAMLConstants.SAML2_REDIRECT_BINDING_URI);

        SingleSignOnService singleSignOnServicePost = buildSAMLObject(SingleSignOnService.class, SingleSignOnService.DEFAULT_ELEMENT_NAME);
        singleSignOnServicePost.setLocation(String.format(SAML_ENDPOINT_URL_FORMAT, samlConfig.getIdp().getBaseUrl(), SAML_IDP_BASE_PATH, IdpServiceResource.SINGLE_SIGN_ON_POST_PATH));
        singleSignOnServicePost.setBinding(SAMLConstants.SAML2_POST_BINDING_URI);
        return Arrays.asList(singleSignOnServiceRedirect, singleSignOnServicePost);
    }

    private static List<SingleLogoutService> getSingleLogOutService(SamlConfig samlConfig) {
        SingleLogoutService singleLogoutServiceRedirect = buildSAMLObject(SingleLogoutService.class, SingleLogoutService.DEFAULT_ELEMENT_NAME);
        singleLogoutServiceRedirect.setLocation(String.format(SAML_ENDPOINT_URL_FORMAT, samlConfig.getIdp().getBaseUrl(), SAML_IDP_BASE_PATH, IdpServiceResource.SINGLE_LOGOUT_REDIRECT_PATH));
        singleLogoutServiceRedirect.setBinding(SAMLConstants.SAML2_REDIRECT_BINDING_URI);

        SingleLogoutService singleLogoutServicePost = buildSAMLObject(SingleLogoutService.class, SingleLogoutService.DEFAULT_ELEMENT_NAME);
        singleLogoutServicePost.setLocation(String.format(SAML_ENDPOINT_URL_FORMAT, samlConfig.getIdp().getBaseUrl(), SAML_IDP_BASE_PATH, IdpServiceResource.SINGLE_LOGOUT_POST_PATH));
        singleLogoutServicePost.setBinding(SAMLConstants.SAML2_POST_BINDING_URI);
        return Arrays.asList(singleLogoutServiceRedirect, singleLogoutServicePost);
    }
}
