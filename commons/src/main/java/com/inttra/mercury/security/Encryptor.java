package com.inttra.mercury.security;

import com.google.common.base.Strings;
import com.inttra.mercury.config.ParameterStoreLookup;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.codec.Hex;
import org.springframework.security.crypto.encrypt.Encryptors;
import org.springframework.security.crypto.encrypt.TextEncryptor;

/**
 * Encrypt/decrypt value using AES/CBC/PKCS5Padding encryption
 */
@Slf4j
public class Encryptor {
    private static final String PASSWORD_LABEL = "Password";
    private static final String SALT_LABEL = "Salt";

    private final TextEncryptor textEncryptor;
    private final ParameterStoreLookup parameterStoreLookup;

    public Encryptor(String passwordKey, String saltKey) {
        parameterStoreLookup = new ParameterStoreLookup();
        String password = getStoredParameter(passwordKey, PASSWORD_LABEL);
        String salt = getStoredParameter(saltKey, SALT_LABEL);

        // Salt must have even number of characters
        if (salt.length() % 2 != 0) {
            salt = salt + "x";
        }

        String hexString = new String(Hex.encode(salt.getBytes()));
        textEncryptor = Encryptors.text(password, hexString);
    }

    private String getStoredParameter(String key, String label) {
        String value = parameterStoreLookup.lookup(key);
        if (Strings.isNullOrEmpty(value)) {
            throw new IllegalArgumentException(label + " is missing or null");
        }
        return value;
    }

    /**
     * Encrypt value using AES/CBC/PKCS5Padding encryption
     * @param value Raw value to encrypted
     * @return Encrypted value
     */
    public String encrypt(String value)  {
        return textEncryptor.encrypt(value);
    }

    /**
     * Decrypt input value into original raw string, using AES/CBC/PKCS5Padding encryption
     *
     * @param input Encrypted value
     * @return Original raw value
     */
    public String decrypt(String input) {
        return textEncryptor.decrypt(input);
    }

}
