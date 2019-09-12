package com.inttra.mercury.auth.config;

import com.inttra.mercury.sso.saml.SamlTestHelper;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;
import java.security.KeyStore;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.cert.Certificate;
import java.security.cert.CertificateException;
import java.security.spec.InvalidKeySpecException;

import static org.junit.Assert.*;

public class KeyStoreLocatorTest {

    private SamlConfig samlConfig;

    @Before
    public void setUp() throws Exception {
        samlConfig = SamlTestHelper.getSamlConfig();
    }

    @Test
    public void createKeyStore() {
        KeyStore keyStore = KeyStoreLocator.createKeyStore(SamlTestHelper.PASS_PHRASE);
        Assert.assertNotNull(keyStore);
    }

    @Test
    public void addPrivateKey() throws InvalidKeySpecException, CertificateException, NoSuchAlgorithmException, KeyStoreException, IOException {
        KeyStore keyStore = KeyStoreLocator.createKeyStore(SamlTestHelper.PASS_PHRASE);
        Assert.assertNotNull(keyStore);
        KeyStoreLocator.addPrivateKey(keyStore, samlConfig.getIdp().getEntityId(), samlConfig.getIdp().getPrivateKey(),
                samlConfig.getIdp().getCertificate(), SamlTestHelper.PASS_PHRASE);
        Assert.assertNotNull(keyStore);
        Assert.assertEquals(1, keyStore.size());
        Certificate certificate = keyStore.getCertificate(samlConfig.getIdp().getEntityId());
        Assert.assertNotNull(certificate);
    }
}
