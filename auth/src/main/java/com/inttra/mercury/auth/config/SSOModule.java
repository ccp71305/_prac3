package com.inttra.mercury.auth.config;

import com.google.inject.AbstractModule;
import com.google.inject.Binder;
import com.inttra.mercury.sso.saml.services.common.SamlServiceHelper;
import com.inttra.mercury.sso.saml.services.common.X509CredentialImpl;
import com.inttra.mercury.sso.saml.services.idp.MetaDataProviderService;
import com.inttra.mercury.sso.saml.services.metadata.ResourceMetadataProvider;
import io.dropwizard.setup.Environment;
import lombok.extern.slf4j.Slf4j;
import org.opensaml.DefaultBootstrap;
import org.opensaml.common.binding.security.IssueInstantRule;
import org.opensaml.common.binding.security.SAMLProtocolMessageXMLSignatureSecurityPolicyRule;
import org.opensaml.saml2.metadata.impl.EntityDescriptorImpl;
import org.opensaml.saml2.metadata.provider.MetadataProviderException;
import org.opensaml.ws.security.SecurityPolicy;
import org.opensaml.ws.security.SecurityPolicyResolver;
import org.opensaml.ws.security.SecurityPolicyRule;
import org.opensaml.ws.security.provider.BasicSecurityPolicy;
import org.opensaml.ws.security.provider.StaticSecurityPolicyResolver;
import org.opensaml.xml.parse.ParserPool;
import org.opensaml.xml.parse.StaticBasicParserPool;
import org.opensaml.xml.parse.XMLParserException;
import org.opensaml.xml.security.SecurityHelper;
import org.opensaml.xml.security.credential.CollectionCredentialResolver;
import org.opensaml.xml.security.credential.Credential;
import org.opensaml.xml.security.keyinfo.KeyInfoCredentialResolver;
import org.opensaml.xml.signature.SignatureTrustEngine;
import org.opensaml.xml.signature.impl.ExplicitKeySignatureTrustEngine;
import org.springframework.security.saml.key.JKSKeyManager;
import org.springframework.security.saml.key.KeyManager;

import java.security.KeyStore;
import java.security.cert.X509Certificate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Slf4j
public class SSOModule extends AbstractModule {

    private SamlConfig samlConfig;
    private Environment environment;
    private static final List<String> spMetadataListForIdp = Arrays.asList("logisticssolution_staging_e2open.xml");
    private static final String RESOURCE_PATTERN = "sso/saml/metadata/sp/%s";
    private StaticBasicParserPool parserPool;
    Map<String, EntityDescriptorImpl> entityDescriptorMap = null;

    public SSOModule(SamlConfig samlConfig, Environment environment) {
        this.samlConfig = samlConfig;
        this.environment = environment;
        this.parserPool = new StaticBasicParserPool();
    }

    /**
     * Configures a {@link Binder} via the exposed methods.
     */
    @Override
    protected void configure() {

        if(samlConfig.isEnabled()) {
            log.info("creating keymanager");
            // Create and bind KeyManager.
            JKSKeyManager keyManager = getNewKeyManager();
            bind(KeyManager.class).toInstance(keyManager);
            bind(SamlConfig.class).toInstance(samlConfig);

            //setSessionHandler();
            try {
                log.info("Default bootstrap");
                DefaultBootstrap.bootstrap();
            } catch (Exception e) {
                throw new RuntimeException("Error while running saml bootstrap", e);
            }

            try {
                log.info("parserpool initialization");
                parserPool.initialize();
                bind(ParserPool.class).toInstance(parserPool);
            } catch (XMLParserException e) {
                throw new RuntimeException("Error while initialization of parser pool", e);
            }

            try {
                log.info("Loading external metadata");
                this.entityDescriptorMap = getExternalMetadataforIDP();
                bind(MetaDataProviderService.class).toInstance(new MetaDataProviderService(this.entityDescriptorMap));
            } catch (MetadataProviderException e) {
                throw new RuntimeException("Error while loading external metadata", e);
            }

            SecurityPolicy securityPolicy = getSamlSecurityPolicy();
            bind(SecurityPolicyResolver.class).toInstance(new StaticSecurityPolicyResolver(securityPolicy));
        }
    }

    private JKSKeyManager getNewKeyManager() {

        // IDP Keys
        IdpConfig idpConfig = samlConfig.getIdp();

        try {
            KeyStore keyStore = KeyStoreLocator.createKeyStore(samlConfig.getKeyStorePassPhrase());
            KeyStoreLocator.addPrivateKey(keyStore, idpConfig.getEntityId(), idpConfig.getPrivateKey(), idpConfig.getCertificate(), samlConfig.getKeyStorePassPhrase());
            return new JKSKeyManager(keyStore, Collections.singletonMap(idpConfig.getEntityId(), samlConfig.getKeyStorePassPhrase()), idpConfig.getEntityId());
        } catch (Exception e) {
            throw new RuntimeException("Error while creating a new KeyManager", e);
        }
    }

    private SecurityPolicy getSamlSecurityPolicy() {
        BasicSecurityPolicy securityPolicy = new BasicSecurityPolicy();
        securityPolicy.getPolicyRules().addAll(Arrays.asList(getIssueInstantRule(), getSignatureSecurityPolicyRule()));
        return securityPolicy;
    }

    private Map<String, EntityDescriptorImpl> getExternalMetadataforIDP() throws MetadataProviderException {
        Map<String, EntityDescriptorImpl> metadataMap = new HashMap<>();
        try {
            for (String spResourceName : spMetadataListForIdp) {
                String fileName = String.format(RESOURCE_PATTERN, spResourceName);
                ResourceMetadataProvider resourceMetadataProvider =  new ResourceMetadataProvider(fileName, parserPool);
                metadataMap.put(resourceMetadataProvider.getEntityId(), (EntityDescriptorImpl) resourceMetadataProvider.getEntityDescriptor());
            }
        }
        catch (Exception e) {
            throw new RuntimeException(e);
        }
        return metadataMap;
    }

    private SecurityPolicyRule getIssueInstantRule() {
        return new IssueInstantRule(samlConfig.getIdp().getClockSkew(), samlConfig.getIdp().getExpiresAfter());
    }

    private SecurityPolicyRule getSignatureSecurityPolicyRule()  {
        try {
            List<X509Certificate> certificates = new ArrayList<>();
            for (Map.Entry<String, EntityDescriptorImpl> entry : this.entityDescriptorMap.entrySet()) {
                certificates.addAll(SamlServiceHelper.getCerificatesFromEntityDescriptor(entry.getValue()));
            }

            List<Credential> credentialList = certificates.stream().filter(Objects::nonNull).map(cert -> new X509CredentialImpl(cert)).collect(Collectors.toList());
            CollectionCredentialResolver credResolver = new CollectionCredentialResolver(credentialList);
            KeyInfoCredentialResolver kiResolver = SecurityHelper.buildBasicInlineKeyInfoResolver();
            SignatureTrustEngine engine = new ExplicitKeySignatureTrustEngine(credResolver, kiResolver);
            return new SAMLProtocolMessageXMLSignatureSecurityPolicyRule(engine);
        }
        catch (Exception ex) {
            throw new RuntimeException(ex);
        }
    }
}
