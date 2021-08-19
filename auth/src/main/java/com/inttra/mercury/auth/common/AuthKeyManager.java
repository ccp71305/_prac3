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
import static com.inttra.mercury.auth.common.AuthKeyStore.KEY_ALIAS_SUFFIX_FORMAT;
import static com.inttra.mercury.auth.common.AuthKeyStore.MAX_KEY_COUNT_FOR_SAME_ALIAS;
import static com.inttra.mercury.auth.common.AuthKeyStore.SPLIT_CHAR_PIPE;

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

        final Date now = new Date();
        return getKeyListForAlias(alias).stream()
                .map(tempAlias -> super.getCertificate(tempAlias))
                .filter(Objects::nonNull)
                .filter(x509Certificate -> !now.after(x509Certificate.getNotAfter()))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("No valid certificate found for alias: " + alias));

    }

    public List<X509Certificate> getAllCertificates(String alias) {
        return getKeyListForAlias(alias).stream()
                .map(tempAlias -> super.getCertificate(tempAlias))
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    @Override
    public Credential getCredential(String keyName) {

        // return credential for trustedKey
        if(keyName.contains(SPLIT_CHAR_PIPE)) {
            return super.getCredential(keyName);
        }

        final Date now = new Date();
        return getKeyListForAlias(keyName).stream()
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
        return getKeyListForAlias(keyName).stream()
                .filter(Objects::nonNull)
                .map(key -> super.getCredential(key))
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

    }

    private boolean containsAlias(String aliasName) {
        return getAvailableCredentials().stream().anyMatch(key -> key.equalsIgnoreCase(aliasName));
    }

    private List<String> getKeyListForAlias(String key) {
        return SUFFIX_LIST.stream()
                .map(suffix -> String.format(KEY_ALIAS_SUFFIX_FORMAT, key, suffix))
                .filter(this::containsAlias)
                .collect(Collectors.toList());
    }
}