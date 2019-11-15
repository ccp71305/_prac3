package com.inttra.mercury.security;

import com.google.common.base.Strings;
import com.inttra.mercury.config.ParameterStoreLookup;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.encrypt.Encryptors;
import org.springframework.security.crypto.encrypt.TextEncryptor;

@Slf4j
public class CryptoLib {

    public static class Encryptor {
        private final TextEncryptor textEncryptor;
        private Encryptor(String  passwordKey, String saltKey) {
            ParameterStoreLookup parameterStoreLookup = new ParameterStoreLookup();
            String password = parameterStoreLookup.lookup(passwordKey);
            if (Strings.isNullOrEmpty(password)) {
                throw new IllegalArgumentException("Password is missing or null");
            }
            String salt = parameterStoreLookup.lookup(saltKey);
            if (Strings.isNullOrEmpty(password)) {
                throw new IllegalArgumentException("Salt is missing or null");
            }
            textEncryptor = Encryptors.text(password, salt);
        }

        /**
         * Encrypt value using AES/CBC/PKCS5Padding encryption
         *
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
         * @throws IllegalArgumentException - Thrown if password is not found
         */
        public String decrypt(String input) {
            return textEncryptor.decrypt(input);
        }

    }

    private static final int DEFAULT_LOG_ROUNDS = 10;

    private BCryptPasswordEncoder bCryptPasswordEncoder;

    public CryptoLib(int logRounds) {
        this.bCryptPasswordEncoder = new BCryptPasswordEncoder(logRounds);
    }

    public CryptoLib() {
        this.bCryptPasswordEncoder = new BCryptPasswordEncoder(DEFAULT_LOG_ROUNDS);
    }

    public CryptoLib(String passwordKey, String saltKey) {
        this.bCryptPasswordEncoder = new BCryptPasswordEncoder(DEFAULT_LOG_ROUNDS);
    }

    public String hash(String password) {
        return bCryptPasswordEncoder.encode(password);
    }

    public boolean verifyHash(String password, String hash) {
        return bCryptPasswordEncoder.matches(password, hash);
    }

    public static CryptoLib.Encryptor createEncryptor(String passwordKey, String saltKey) {
        return new Encryptor(passwordKey, saltKey);
    }
}
