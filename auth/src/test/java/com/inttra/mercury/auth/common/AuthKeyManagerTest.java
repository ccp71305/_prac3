package com.inttra.mercury.auth.common;

import com.inttra.mercury.sso.saml.SamlTestHelper;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.opensaml.xml.security.credential.Credential;
import org.opensaml.xml.security.x509.BasicX509Credential;

import java.security.cert.X509Certificate;
import java.util.Date;
import java.util.List;

import static com.inttra.mercury.sso.saml.SamlTestHelper.INTTRA_IDP_ENTITY_ID;

public class AuthKeyManagerTest {

    private AuthKeyManager authKeyManager;

    @Before
    public void setUp() throws Exception {
        AuthKeyStore keyStore = new AuthKeyStore(SamlTestHelper.getSamlConfig());
        authKeyManager = new AuthKeyManager(keyStore.getKeyStore(), keyStore.getEntityIdPasswordMap(), null);
    }

    @Test
    public void getCertificate() {
        X509Certificate certificate = authKeyManager.getCertificate(INTTRA_IDP_ENTITY_ID);
        Assert.assertTrue(validCertificate(certificate));
    }

    @Test
    public void getAllCertificates() {
        List<X509Certificate> certificateList = authKeyManager.getAllCertificates(INTTRA_IDP_ENTITY_ID);
        Assert.assertNotNull(certificateList);
        Assert.assertEquals(2, certificateList.size());
        Assert.assertTrue(certificateList.stream().anyMatch(this::validCertificate));
        Assert.assertTrue(certificateList.stream().anyMatch(certificate -> !validCertificate(certificate)));
    }

    @Test
    public void getCredential() {
        Credential credential = authKeyManager.getCredential(INTTRA_IDP_ENTITY_ID);
        X509Certificate certificate = ((BasicX509Credential) credential).getEntityCertificate();
        Assert.assertTrue(validCertificate(certificate));
    }

    @Test
    public void getAllCredential() {
        List<Credential> credentialList = authKeyManager.getAllCredential(INTTRA_IDP_ENTITY_ID);
        Assert.assertNotNull(credentialList);
        Assert.assertEquals(2, credentialList.size());
        Assert.assertTrue(credentialList.stream().map(cred -> ((BasicX509Credential) cred).getEntityCertificate()).anyMatch(this::validCertificate));
        Assert.assertTrue(credentialList.stream().map(cred -> ((BasicX509Credential) cred).getEntityCertificate()).anyMatch(cert -> !validCertificate(cert)));
    }

    private boolean validCertificate(X509Certificate certificate) {
        Date now = new Date();
        return certificate != null && now.before(certificate.getNotAfter());
    }
}
