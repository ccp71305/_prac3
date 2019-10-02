package com.inttra.mercury.auth.config;

import org.apache.commons.io.IOUtils;
import org.opensaml.xml.security.x509.X509Util;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.security.KeyFactory;
import java.security.KeyStore;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.cert.Certificate;
import java.security.cert.CertificateException;
import java.security.cert.X509Certificate;
import java.security.interfaces.RSAPrivateKey;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.KeySpec;
import java.security.spec.PKCS8EncodedKeySpec;
import java.util.Base64;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

public class KeyStoreLocator {

    public static final String KEY_STORE_TYPE_JKS = "JKS";

    /** +
     * Creates a new In-memory keystore.
     * @param pemPassPhrase passPhrase
     * @return
     */
    public static KeyStore createKeyStore(String pemPassPhrase) {
        try {
            KeyStore keyStore = KeyStore.getInstance(KEY_STORE_TYPE_JKS);
            keyStore.load(null, pemPassPhrase.toCharArray());
            return keyStore;
        } catch (Exception e) {
            throw new RuntimeException("Error while creating in-memory keystore", e);
        }
    }


    private static void addPrivateKey(KeyStore keyStore, String alias, String privateKey, String certificate, String password)
            throws IOException, NoSuchAlgorithmException, InvalidKeySpecException, KeyStoreException, CertificateException {
        byte[] decodedKey = Base64.getDecoder().decode(privateKey.getBytes());

        char[] passwordChars = password.toCharArray();
        List<Certificate> certs = Collections.singletonList(getCertificateFromString(certificate));

        byte[] privKeyBytes = IOUtils.toByteArray(new ByteArrayInputStream(decodedKey));

        KeySpec ks = new PKCS8EncodedKeySpec(privKeyBytes);
        RSAPrivateKey privKey = (RSAPrivateKey) KeyFactory.getInstance("RSA").generatePrivate(ks);
        keyStore.setKeyEntry(alias, privKey, passwordChars, certs.toArray(new Certificate[certs.size()]));
    }


    /*
     * The SAML Spring Security library needs a private DSA key / public certificate pair for the IdP / SP
     * The Java KeyStore expects a pkcs8 DER format for RSA private keys
     * */
    public static void addPrivateKey(KeyStore keyStore, SamlComponentConfig samlComponentConfig) throws InvalidKeySpecException,
            CertificateException, NoSuchAlgorithmException, KeyStoreException, IOException {
        addPrivateKey(keyStore, samlComponentConfig.getEntityId(), samlComponentConfig.getPrivateKey(),
                samlComponentConfig.getCertificate(), samlComponentConfig.getKeyStorePassword());
    }


    private static Certificate getCertificateFromString(String certificate) throws CertificateException {
        Collection<X509Certificate> certs = X509Util.decodeCertificate(org.opensaml.xml.util.Base64.decode(certificate));
        if (certs != null && certs.iterator().hasNext()) {
            return certs.iterator().next();
        } else {
            return null;
        }
    }
}
