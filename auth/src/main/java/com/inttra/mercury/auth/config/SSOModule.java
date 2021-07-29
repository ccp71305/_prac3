package com.inttra.mercury.auth.config;

import com.google.inject.AbstractModule;
import com.google.inject.Binder;
import com.inttra.mercury.AuthServiceConfig;
import com.inttra.mercury.auth.common.AuthKeyManager;
import com.inttra.mercury.dynamo.respository.module.DynamoDbConfig;
import com.inttra.mercury.sso.saml.model.SAMLMetadata;
import com.inttra.mercury.sso.saml.services.common.X509CredentialImpl;
import com.inttra.mercury.sso.saml.services.metadata.IDPMetadataProvider;
import com.inttra.mercury.sso.saml.services.metadata.SPMetadataProvider;
import com.inttra.mercury.sso.saml.services.metadata.StoredMetadataProvider;
import io.dropwizard.setup.Environment;
import lombok.extern.slf4j.Slf4j;
import org.opensaml.DefaultBootstrap;
import org.opensaml.common.binding.security.IssueInstantRule;
import org.opensaml.saml2.binding.security.SAML2HTTPPostSimpleSignRule;
import org.opensaml.saml2.binding.security.SAML2HTTPRedirectDeflateSignatureRule;
import org.opensaml.saml2.metadata.EntityDescriptor;
import org.opensaml.saml2.metadata.impl.KeyDescriptorImpl;
import org.opensaml.saml2.metadata.provider.MetadataProvider;
import org.opensaml.saml2.metadata.provider.MetadataProviderException;
import org.opensaml.ws.security.SecurityPolicy;
import org.opensaml.ws.security.SecurityPolicyResolver;
import org.opensaml.ws.security.SecurityPolicyRule;
import org.opensaml.ws.security.provider.BasicSecurityPolicy;
import org.opensaml.ws.security.provider.StaticSecurityPolicyResolver;
import org.opensaml.xml.XMLObject;
import org.opensaml.xml.parse.ParserPool;
import org.opensaml.xml.parse.StaticBasicParserPool;
import org.opensaml.xml.parse.XMLParserException;
import org.opensaml.xml.security.SecurityHelper;
import org.opensaml.xml.security.credential.CollectionCredentialResolver;
import org.opensaml.xml.security.credential.Credential;
import org.opensaml.xml.security.credential.UsageType;
import org.opensaml.xml.security.keyinfo.KeyInfoCredentialResolver;
import org.opensaml.xml.security.keyinfo.KeyInfoHelper;
import org.opensaml.xml.signature.KeyInfo;
import org.opensaml.xml.signature.SignatureTrustEngine;
import org.opensaml.xml.signature.impl.ExplicitKeySignatureTrustEngine;
import org.springframework.security.saml.metadata.MetadataManager;

import java.io.IOException;
import java.security.KeyStore;
import java.security.cert.CertificateException;
import java.security.cert.X509Certificate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Slf4j
public class SSOModule extends AbstractModule {

    private SamlConfig samlConfig;
    private Environment environment;
    private DynamoDbConfig dynamoDbConfig;

    private StaticBasicParserPool parserPool;
    private MetadataManager metadataManager = null;
    private AuthServiceConfig authServiceConfig;

    public SSOModule(AuthServiceConfig authServiceConfig, Environment environment) {
        this.samlConfig = authServiceConfig.getSamlConfig();
        this.dynamoDbConfig = authServiceConfig.getDynamoDbConfig();
        this.environment = environment;
        this.parserPool = new StaticBasicParserPool();
        this.authServiceConfig = authServiceConfig;
    }

    /**
     * Configures a {@link Binder} via the exposed methods.
     */
    @Override
    protected void configure() {
        log.info("creating keymanager");
        // Create and bind KeyManager.
        AuthKeyManager keyManager = getNewKeyManager();
        bind(AuthKeyManager.class).toInstance(keyManager);
        bind(SamlConfig.class).toInstance(samlConfig);
        bind(EnvironmentConfig.class).toInstance(authServiceConfig.getEnvironmentConfig());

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
            log.info("Loading metadata providers");
            List<MetadataProvider> metadataProviders = new ArrayList<>();
            // add IDP metadata provide
            metadataProviders.add(new IDPMetadataProvider(keyManager, samlConfig));

            // add SP Metadata
            metadataProviders.add(new SPMetadataProvider(keyManager, samlConfig));

            // add external sp metadata providers.
            addExternalMetadataProviders(metadataProviders);
            metadataManager = new MetadataManager(metadataProviders);
            metadataManager.setKeyManager(keyManager);
            metadataManager.refreshMetadata();
            bind(MetadataManager.class).toInstance(metadataManager);

        } catch (Exception e) {
            throw new RuntimeException("Error while loading external metadata", e);
        }

        SecurityPolicy securityPolicy = new BasicSecurityPolicy();
        securityPolicy.getPolicyRules().addAll(getSecurityPolicyRules());
        bind(SecurityPolicyResolver.class).toInstance(new StaticSecurityPolicyResolver(securityPolicy));
    }

    private AuthKeyManager getNewKeyManager() {

        Map<String, String> entityIdPasswordMap = new HashMap<>();


        try {
            KeyStore keyStore = KeyStoreLocator.createKeyStore(samlConfig.getKeyStorePassPhrase());
            KeyStoreLocator.addPrivateKey(keyStore, samlConfig.getIdp());
            KeyStoreLocator.addPrivateKey(keyStore, samlConfig.getIdp());
            KeyStoreLocator.addPrivateKey(keyStore, samlConfig.getSp());
            entityIdPasswordMap.put(samlConfig.getIdp().getEntityId(), samlConfig.getIdp().getKeyStorePassword());
            entityIdPasswordMap.put(samlConfig.getSp().getEntityId(), samlConfig.getSp().getKeyStorePassword());
            return new AuthKeyManager(keyStore, entityIdPasswordMap, null);
        } catch (Exception e) {
            throw new RuntimeException("Error while creating a new KeyManager", e);
        }
    }

    /**
     * Add all the external metadata from the Database.
     * @param metadataProviders List of Metadataproviders
     * @throws IOException
     */
    private void addExternalMetadataProviders(List<MetadataProvider> metadataProviders) throws IOException {

        List<SAMLMetadata> metadataList = new ExternalMetadataProvider(dynamoDbConfig).getAllMetadata();
        metadataList.forEach(metadata -> metadataProviders.add(new StoredMetadataProvider(metadata, parserPool)));
    }

    private List<SecurityPolicyRule> getSecurityPolicyRules() {
        List<SecurityPolicyRule> securityPolicyRuleList = new ArrayList<>();

        List<Credential> allCredentialList = getAllCredentials();
        CollectionCredentialResolver credResolver = new CollectionCredentialResolver(allCredentialList);
        KeyInfoCredentialResolver keyInfoResolver = SecurityHelper.buildBasicInlineKeyInfoResolver();
        SignatureTrustEngine engine = new ExplicitKeySignatureTrustEngine(credResolver, keyInfoResolver);

        // IssueInstant Rule
        securityPolicyRuleList.add(new IssueInstantRule(samlConfig.getIdp().getClockSkew(), samlConfig.getIdp().getExpiresAfter()));

        // SAML2HTTPRedirectDeflateSignatureRule
        securityPolicyRuleList.add(new SAML2HTTPRedirectDeflateSignatureRule(engine));

        //SAML2HTTPPostSimpleSignRule
        securityPolicyRuleList.add(new SAML2HTTPPostSimpleSignRule(engine, this.parserPool, keyInfoResolver));


        return securityPolicyRuleList;

    }


    private List<Credential> getAllCredentials() {
        List<Credential> credentialList = new ArrayList<>();

        if (metadataManager == null || metadataManager.getAvailableProviders() == null || metadataManager.getAvailableProviders().isEmpty()) {
            throw new RuntimeException("Metadata manager is not initialized.");
        }
        try {
            metadataManager.getAvailableProviders().forEach(provider -> {
                try {
                    XMLObject metadata = provider.getMetadata();
                    if (metadata instanceof EntityDescriptor) {
                        EntityDescriptor entityDescriptor = (EntityDescriptor) metadata;
                        List<X509Certificate> certificates = getCerificatesFromMetadata(provider.getMetadata());
                        credentialList.addAll(certificates.stream().filter(Objects::nonNull).map(cert ->
                                new X509CredentialImpl(cert, entityDescriptor.getEntityID(), UsageType.SIGNING)).collect(Collectors.toList()));
                    }
                } catch (MetadataProviderException e) {
                    throw new RuntimeException("Error loading metadata.", e);
                }
            });
        }
        catch (Exception ex) {
            throw new RuntimeException(ex);
        }
        return credentialList;
    }

    public List<X509Certificate> getCerificatesFromMetadata(XMLObject metadata) {
        List<X509Certificate> x509CertificateList = new ArrayList<>();
        if (metadata != null && metadata instanceof EntityDescriptor) {
            EntityDescriptor entityDescriptor = (EntityDescriptor) metadata;
            entityDescriptor.getRoleDescriptors().stream()
                    .filter(Objects::nonNull)
                    .map(roleDescriptor -> roleDescriptor.getKeyDescriptors())
                    .flatMap(List::stream).filter(Objects::nonNull)
                    .map(keyDescriptor -> (KeyDescriptorImpl) keyDescriptor)
                    .filter(keyDescriptor ->  UsageType.SIGNING.equals(keyDescriptor.getUse()))
                    .map(KeyDescriptorImpl::getKeyInfo)
                    .filter(Objects::nonNull)
                    .forEach(keyInfo -> addCertificateToList(x509CertificateList, keyInfo));
        }

        return x509CertificateList;
    }

    private void addCertificateToList(List<X509Certificate> x509CertificateList, KeyInfo keyInfo) {
        try {
            x509CertificateList.addAll(KeyInfoHelper.getCertificates(keyInfo));
        }
        catch (CertificateException e) {
            throw new RuntimeException("Error while loading certificates... ", e);
        }
    }
}
