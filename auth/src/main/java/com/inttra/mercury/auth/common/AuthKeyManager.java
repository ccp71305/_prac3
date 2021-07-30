package com.inttra.mercury.auth.common;

import org.opensaml.xml.security.credential.Credential;
import org.opensaml.xml.security.x509.BasicX509Credential;
import org.springframework.security.saml.key.JKSKeyManager;

import java.security.KeyStore;
import java.security.cert.X509Certificate;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static com.inttra.mercury.auth.common.AuthKeyStore.*;

public class AuthKeyManager extends JKSKeyManager {

    private final List<Integer> SUFFIX_LIST = Stream.iterate(1, x -> x + 1)
            .limit(MAX_KEY_COUNT_FOR_SAME_ALIAS).collect(Collectors.toList());


    public AuthKeyManager(KeyStore keyStore, Map<String, String> passwords, String defaultKey) {
        super(keyStore, passwords, defaultKey);
    }

    @Override
    public X509Certificate getCertificate(String alias) {

        // return certificate for trustedKey
        if(alias.contains(SPLIT_CHAR_PIPE)) {
            return super.getCertificate(alias);
        }
        List<String> filteredAliasList = SUFFIX_LIST.stream()
                .map(str -> String.format(KEY_ALIAS_SUFFIX_FORMAT, alias, str))
                .filter(this::containsAlias)
                .collect(Collectors.toList());
        final Date now = new Date();
        return filteredAliasList.stream().map(tempAlias -> super.getCertificate(tempAlias))
                .filter(Objects::nonNull)
                .filter(x509Certificate -> !now.after(x509Certificate.getNotAfter()))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("No valid certificate found for alias: " + alias));

    }

    public List<X509Certificate> getAllCertificates(String alias) {
        List<String> filteredAliasList = SUFFIX_LIST.stream()
                .map(str -> String.format(KEY_ALIAS_SUFFIX_FORMAT, alias, str))
                .filter(this::containsAlias)
                .collect(Collectors.toList());
        return filteredAliasList.stream().map(tempAlias -> super.getCertificate(tempAlias))
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    @Override
    public Credential getCredential(String keyName) {

        // return credential for trustedKey
        if(keyName.contains(SPLIT_CHAR_PIPE)) {
            return super.getCredential(keyName);
        }

        List<String> filteredKeyList = SUFFIX_LIST.stream()
                .map(str -> String.format(KEY_ALIAS_SUFFIX_FORMAT, keyName, str))
                .filter(this::containsAlias)
                .collect(Collectors.toList());
        final Date now = new Date();
        return filteredKeyList.stream()
                .filter(Objects::nonNull)
                .map(key -> super.getCredential(key))
                .filter(Objects::nonNull)
                .filter(credential -> {
                    X509Certificate certificate = ((BasicX509Credential) credential).getEntityCertificate();
                    return certificate != null && !now.after(certificate.getNotAfter());
                })
                .filter(Objects::nonNull)
                .findFirst()
                .orElseThrow(() -> new RuntimeException("No valid credentials found for key: " + keyName));
    }

    public List<Credential> getAllCredential(String keyName) {
        List<String> filteredKeyList = SUFFIX_LIST.stream()
                .map(str -> String.format(KEY_ALIAS_SUFFIX_FORMAT, keyName, str))
                .filter(this::containsAlias)
                .collect(Collectors.toList());

        return filteredKeyList.stream()
                .filter(Objects::nonNull)
                .map(key -> super.getCredential(key))
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

    }

    private boolean containsAlias(String aliasName) {
        return getAvailableCredentials().stream().anyMatch(key -> key.equalsIgnoreCase(aliasName));
    }
}
