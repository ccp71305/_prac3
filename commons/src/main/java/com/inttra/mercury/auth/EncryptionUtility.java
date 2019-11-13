package com.inttra.mercury.auth;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.config.ParameterStoreLookup;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.encrypt.Encryptors;
import org.springframework.security.crypto.encrypt.TextEncryptor;

/**
 * Provides encryption / decryption using AES/CBC/PKCS5Padding
 * Requires access to SSM
 */
@Slf4j
@Singleton
public class EncryptionUtility {
    private final ParameterStoreLookup parameterStoreLookup;

    @Inject
    public EncryptionUtility(ParameterStoreLookup parameterStoreLookup) {
        this.parameterStoreLookup = parameterStoreLookup;
    }

    /**
     * Encrypt value using AES/CBC/PKCS5Padding encryption
     *
     * @param key Key to password
     * @param value Raw value to encrypted
     * @return Encrypted value
     * @throws IllegalArgumentException - Thrown if password is not found
     */
    public String encrypt(String key, String value)  {
        String password = getPassword(key);
        TextEncryptor encryptor = getEncryptor(password);
        return encryptor.encrypt(value);
    }

    /**
     * Decrypt input value into original raw string, using AES/CBC/PKCS5Padding encryption
     *
     * @param key Key to password
     * @param input Encrypted value
     * @return Original raw value
     * @throws IllegalArgumentException - Thrown if password is not found
     */
    public String decrypt(String key, String input) {
        String password = getPassword(key);
        TextEncryptor encryptor = getEncryptor(password);
        return encryptor.decrypt(input);
    }

    private String getPassword(String key) {
        String password = parameterStoreLookup.lookup(key);
        if (Strings.isNullOrEmpty(password)) {
            throw new IllegalArgumentException("Could not find password");
        }
        return password;
    }

    private TextEncryptor getEncryptor(String password) {
        String salt = "8f6cf3723de652d213423ae43093aef49d254e675cbb3e5deca878cd07d043c14eef";
        return Encryptors.delux(password, salt);
    }
}

