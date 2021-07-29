package com.inttra.mercury.auth.common;

import org.opensaml.xml.security.credential.Credential;
import org.springframework.security.saml.key.JKSKeyManager;

import java.security.KeyStore;
import java.security.cert.X509Certificate;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static com.inttra.mercury.auth.common.AuthKeyStore.KEY_ALIAS_SUFFIX_FORMAT;
import static com.inttra.mercury.auth.common.AuthKeyStore.MAX_KEY_COUNT_FOR_SAME_ALIAS;

public class AuthKeyManager extends JKSKeyManager {

    private final List<String> SUFFIX_LIST = new ArrayList<>();


    public AuthKeyManager(KeyStore keyStore, Map<String, String> passwords, String defaultKey) {
        super(keyStore, passwords, defaultKey);
        loadSuffixList();
    }

    private void loadSuffixList() {
        SUFFIX_LIST.clear();
        for (int counter = 1; counter <= MAX_KEY_COUNT_FOR_SAME_ALIAS; counter++) {
            SUFFIX_LIST.add(String.valueOf(counter));
        }
    }

    @Override
    public X509Certificate getCertificate(String alias) {
        int counter = 1;

        List<String> aliasList = SUFFIX_LIST.stream()
                .map(str -> String.format(KEY_ALIAS_SUFFIX_FORMAT, alias, str)).collect(Collectors.toList());




        while (counter <= MAX_KEY_COUNT_FOR_SAME_ALIAS) {
            String tempAlias = String.format(KEY_ALIAS_SUFFIX_FORMAT, alias, counter);
            X509Certificate certificate = super.getCertificate(tempAlias);
            Date now = new Date();
            if(certificate != null && !now.after(certificate.getNotAfter())) {
                return certificate;
            }
            counter++;
        }
        throw new RuntimeException("No valid certificate found for alias: " + alias);
    }

    public List<X509Certificate> getAllCertificates(String alias) {
        List<X509Certificate> certificateList = new ArrayList<>();
        int counter = 1;
        while (counter <= MAX_KEY_COUNT_FOR_SAME_ALIAS) {
            String tempAlias = String.format(KEY_ALIAS_SUFFIX_FORMAT, alias, counter);
            certificateList.add(getCertificate(tempAlias));
            counter++;
        }
        return certificateList;
    }

    @Override
    public Credential getCredential(String keyName) {
        int counter = 1;
        while (counter <= MAX_KEY_COUNT_FOR_SAME_ALIAS) {
            String tempKeyName = String.format(KEY_ALIAS_SUFFIX_FORMAT, keyName, counter);
            Credential credential = super.getCredential(tempKeyName);
            if(credential != null) {
                X509Certificate certificate = (X509Certificate) credential.getPrivateKey();
                Date now = new Date();
                if(certificate != null && !now.after(certificate.getNotAfter())) {
                    return credential;
                }
            }
        }
        throw new RuntimeException("No valid credentials found for key: " + keyName);
    }

    public List<Credential> getAllCredential(String keyName) {
        List<Credential> credentialList = new ArrayList<>();
        int counter = 1;
        while (counter <= MAX_KEY_COUNT_FOR_SAME_ALIAS) {
            String tempKeyName = String.format(KEY_ALIAS_SUFFIX_FORMAT, keyName, counter);
            if(getAvailableCredentials().contains(tempKeyName)) {

            }
            Credential credential = super.getCredential(tempKeyName);
            if(credential !=null) {
                credentialList.add(credential);
            }
        }
        return credentialList;
    }

    private boolean containsAlias(String aliasName) {
        return getAvailableCredentials().stream().anyMatch(key -> key.equalsIgnoreCase(aliasName));
    }
}
