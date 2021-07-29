package com.inttra.mercury.auth.common;

import java.security.Key;
import java.security.KeyStore;
import java.security.KeyStoreException;
import java.security.KeyStoreSpi;
import java.security.Provider;
import java.security.cert.Certificate;

public class AuthKeyStore extends KeyStore {

    private static final String KEY_STORE_TYPE_JKS = "JKS";
    public static final String KEY_ALIAS_SUFFIX_FORMAT = "%S|%S";
    public static final int MAX_KEY_COUNT_FOR_SAME_ALIAS = 10;

    /**
     * Creates a KeyStore object of the given type, and encapsulates the given
     * provider implementation (SPI object) in it.
     *
     * @param keyStoreSpi the provider implementation.
     * @param provider    the provider.
     * @param type        the keystore type.
     */
    protected AuthKeyStore(KeyStoreSpi keyStoreSpi, Provider provider, String type) {
        super(keyStoreSpi, provider, type);
    }

    public static AuthKeyStore getInstance() throws KeyStoreException {
        return (AuthKeyStore) getInstance(KEY_STORE_TYPE_JKS);
    }

    public final void addKeyEntry(String alias, Key key, char[] password, Certificate[] chain)
            throws KeyStoreException {
        int counter = 1;
        boolean keyAdded = false;
        while (counter <= MAX_KEY_COUNT_FOR_SAME_ALIAS) {
            String tempAlias = String.format(KEY_ALIAS_SUFFIX_FORMAT, alias, counter);
            if(!containsAlias(tempAlias)) {
                setKeyEntry(tempAlias, key, password, chain);
                keyAdded = true;
                break;
            }
            counter++;
        }

        if(!keyAdded) {
            throw new KeyStoreException(String.format("Cannot add more than %s certificates for same alias value", MAX_KEY_COUNT_FOR_SAME_ALIAS));
        }
    }


}
