package com.inttra.mercury.auth.config;

import java.security.KeyStore;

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


}
