package com.inttra.mercury.auth.config;

import com.google.inject.AbstractModule;
import com.google.inject.Binder;
import com.inttra.mercury.sso.saml.services.idp.MetaDataProviderService;
import com.inttra.mercury.sso.saml.services.metadata.ResourceMetadataProvider;
import io.dropwizard.setup.Environment;
import org.eclipse.jetty.server.session.SessionHandler;
import org.opensaml.DefaultBootstrap;
import org.opensaml.common.binding.security.IssueInstantRule;
import org.opensaml.saml2.metadata.provider.MetadataProvider;
import org.opensaml.saml2.metadata.provider.MetadataProviderException;
import org.opensaml.ws.security.SecurityPolicy;
import org.opensaml.ws.security.SecurityPolicyResolver;
import org.opensaml.ws.security.provider.BasicSecurityPolicy;
import org.opensaml.ws.security.provider.StaticSecurityPolicyResolver;
import org.opensaml.xml.parse.ParserPool;
import org.opensaml.xml.parse.StaticBasicParserPool;
import org.opensaml.xml.parse.XMLParserException;
import org.springframework.security.saml.key.JKSKeyManager;
import org.springframework.security.saml.key.KeyManager;

import javax.servlet.SessionTrackingMode;
import java.security.KeyStore;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SSOModule extends AbstractModule {

    private SamlConfig samlConfig;
    private Environment environment;
    private static final List<String> spMetadataListForIdp = Arrays.asList("logisticssolution_staging_e2open.xml");
    private static final String RESOURCE_PATTERN = "sso/saml/metadata/sp/%s";
    private StaticBasicParserPool parserPool;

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
            // Create and bind KeyManager.
            JKSKeyManager keyManager = getNewKeyManager();
            bind(KeyManager.class).toInstance(keyManager);
            bind(SamlConfig.class).toInstance(samlConfig);

            //setSessionHandler();
            try {
                DefaultBootstrap.bootstrap();
            } catch (Exception e) {
                throw new RuntimeException("Error while running saml bootstrap", e);
            }

            try {
                parserPool.initialize();
                bind(ParserPool.class).toInstance(parserPool);
            } catch (XMLParserException e) {
                throw new RuntimeException(e);
            }

            SecurityPolicy securityPolicy = getSamlSecurityPolicy();
            bind(SecurityPolicyResolver.class).toInstance(new StaticSecurityPolicyResolver(securityPolicy));

            try {
                Map<String, MetadataProvider> metaDataProviderMap = getMetadataProviderforIDP();
                bind(MetaDataProviderService.class).toInstance(new MetaDataProviderService(metaDataProviderMap));
            } catch (MetadataProviderException e) {
                throw new RuntimeException(e);
            }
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

    private void setSessionHandler() {
        SessionHandler sessionHandler = new SessionHandler();
        sessionHandler.setSessionCookie("SSO_Cookie");
        sessionHandler.setSessionTrackingModes(EnumSet.of(SessionTrackingMode.COOKIE));
        environment.getApplicationContext().setSessionHandler(sessionHandler);
    }

    private SecurityPolicy getSamlSecurityPolicy() {
        BasicSecurityPolicy securityPolicy = new BasicSecurityPolicy();
        securityPolicy.getPolicyRules().addAll(Arrays.asList(new IssueInstantRule(samlConfig.getIdp().getClockSkew(), samlConfig.getIdp().getExpiresAfter())));
        return securityPolicy;
    }

    private Map<String, MetadataProvider> getMetadataProviderforIDP() throws MetadataProviderException {
        Map<String, MetadataProvider> metadataProviderMap = new HashMap<>();
        try {
            for (String spResourceName : spMetadataListForIdp) {
                String fileName = String.format(RESOURCE_PATTERN, spResourceName);
                ResourceMetadataProvider resourceMetadataProvider =  new ResourceMetadataProvider(fileName, parserPool);
                metadataProviderMap.put(resourceMetadataProvider.getEntityId(), resourceMetadataProvider);
            }
        }
        catch (Exception e) {
            throw new RuntimeException(e);
        }
        return metadataProviderMap;
    }




}
