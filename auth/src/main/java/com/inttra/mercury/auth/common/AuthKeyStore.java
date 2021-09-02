package com.inttra.mercury.auth.common;

import com.google.common.base.Strings;
import com.inttra.mercury.auth.config.SamlComponentConfig;
import com.inttra.mercury.auth.config.SamlConfig;
import lombok.Getter;
import org.apache.commons.io.IOUtils;
import org.opensaml.xml.security.x509.X509Util;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.security.Key;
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
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AuthKeyStore {

    private static final String KEY_STORE_TYPE_JKS = "JKS";
    public static final String KEY_ALIAS_SUFFIX_FORMAT = "%s|%02d";
    public static final int MAX_KEY_COUNT_FOR_SAME_ALIAS = 10;
    public static final String SPLIT_CHAR_PIPE = "|";

    @Getter
    private KeyStore keyStore;

    @Getter
    private Map<String, String> entityIdPasswordMap = new HashMap<>();


    public AuthKeyStore (SamlConfig samlConfig) throws KeyStoreException,
            CertificateException, IOException, NoSuchAlgorithmException, InvalidKeySpecException {
        loadKeyStore(samlConfig);
    }

    private void loadKeyStore(SamlConfig samlConfig) throws KeyStoreException,
            CertificateException, IOException, NoSuchAlgorithmException, InvalidKeySpecException {
        this.keyStore = KeyStore.getInstance(KEY_STORE_TYPE_JKS);
        this.keyStore.load(null, samlConfig.getKeyStorePassPhrase().toCharArray());

        addPrivateKeyFromConfig(samlConfig.getIdp());
        addPrivateKeyFromConfig(samlConfig.getSp());
    }

    private final void addKeyEntry(String alias, Key key, char[] password, Certificate[] chain)
            throws KeyStoreException {
        int counter = 1;
        boolean keyAdded = false;
        while (counter <= MAX_KEY_COUNT_FOR_SAME_ALIAS) {
            String tempAlias = String.format(KEY_ALIAS_SUFFIX_FORMAT, alias, counter);
            if(!this.keyStore.containsAlias(tempAlias)) {
                this.keyStore.setKeyEntry(tempAlias, key, password, chain);
                keyAdded = true;
                this.entityIdPasswordMap.put(tempAlias, new String(password));
                break;
            }
            counter++;
        }

        if(!keyAdded) {
            throw new KeyStoreException(String.format("Cannot add more than %s certificates for same alias value", MAX_KEY_COUNT_FOR_SAME_ALIAS));
        }
    }

    /*
     * The SAML Spring Security library needs a private DSA key / public certificate pair for the IdP / SP
     * The Java KeyStore expects a pkcs8 DER format for RSA private keys
     * */
    private void addPrivateKeyFromConfig(SamlComponentConfig samlComponentConfig) throws InvalidKeySpecException,
            CertificateException, NoSuchAlgorithmException, KeyStoreException, IOException {
        addPrivateKey(samlComponentConfig.getEntityId(), samlComponentConfig.getPrivateKey(),
                samlComponentConfig.getCertificate(), samlComponentConfig.getKeyStorePassword());
        if(!Strings.isNullOrEmpty(samlComponentConfig.getPrivateKey2()) &&
                !Strings.isNullOrEmpty(samlComponentConfig.getCertificate2())) {
            addPrivateKey(samlComponentConfig.getEntityId(), samlComponentConfig.getPrivateKey2(),
                    samlComponentConfig.getCertificate2(), samlComponentConfig.getKeyStorePassword());
        }
    }

    private void addPrivateKey(String alias, String privateKey, String certificate, String password)
            throws IOException, NoSuchAlgorithmException, InvalidKeySpecException, KeyStoreException, CertificateException {
        byte[] decodedKey = Base64.getDecoder().decode(privateKey.getBytes());

        char[] passwordChars = password.toCharArray();
        List<Certificate> certs = Collections.singletonList(getCertificateFromString(certificate));

        byte[] privKeyBytes = IOUtils.toByteArray(new ByteArrayInputStream(decodedKey));

        KeySpec ks = new PKCS8EncodedKeySpec(privKeyBytes);
        RSAPrivateKey privKey = (RSAPrivateKey) KeyFactory.getInstance("RSA").generatePrivate(ks);
        addKeyEntry(alias, privKey, passwordChars, certs.toArray(new Certificate[certs.size()]));
    }

    private Certificate getCertificateFromString(String certificate) throws CertificateException {
        Collection<X509Certificate> certs = X509Util.decodeCertificate(org.opensaml.xml.util.Base64.decode(certificate));
        if (certs != null && certs.iterator().hasNext()) {
            return certs.iterator().next();
        } else {
            return null;
        }
    }
}
