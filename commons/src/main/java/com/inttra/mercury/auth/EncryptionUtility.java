package com.inttra.mercury.auth;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.config.ParameterStoreLookup;
import lombok.extern.slf4j.Slf4j;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.security.AlgorithmParameters;
import java.security.GeneralSecurityException;
import java.security.NoSuchAlgorithmException;
import java.security.spec.InvalidKeySpecException;
import java.util.Base64;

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
     * Encrypt value using AES/CBC/PKCS5Padding encryption, with salt for added protection
     *
     * @param saltKey SSM endpoint to salt value
     * @param value String to be encrypted
     * @return Encrypted value
     * @throws GeneralSecurityException - Thrown if encryption is not possible
     * @throws UnsupportedEncodingException - Thrown if encryption encoding is not found
     * @throws IllegalArgumentException - Thrown if saltKey is not found or missing a value
     */
    public String encrypt(String saltKey, String value) throws GeneralSecurityException, UnsupportedEncodingException {
        String salt = parameterStoreLookup.lookup(saltKey);
        if (Strings.isNullOrEmpty(salt)) {
            throw new IllegalArgumentException("Could not find salt from SSM");
        }
        SecretKeySpec key = createSecretKey(salt);
        Cipher pbeCipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
        pbeCipher.init(Cipher.ENCRYPT_MODE, key);
        AlgorithmParameters parameters = pbeCipher.getParameters();
        IvParameterSpec ivParameterSpec = parameters.getParameterSpec(IvParameterSpec.class);
        byte[] cryptoText = pbeCipher.doFinal(value.getBytes("UTF-8"));
        byte[] iv = ivParameterSpec.getIV();
        return base64Encode(iv) + ":" + base64Encode(cryptoText);
    }

    /**
     * Encode byte array into base 64 encoding
     * @param bytes Byte array (source string converted into a byte array)
     * @return String using base 64 encoding
     */
    private String base64Encode(byte[] bytes) {
        return Base64.getEncoder().encodeToString(bytes);
    }

    /**
     * Decrypt input value into original source string, using AES/CBC/PKCS5Padding encryption, with salt
     * @param saltKey SSM endpoint to salt value
     * @param input Encrypted value
     * @return Decrypted string
     * @throws GeneralSecurityException - Thrown if encryption is not possible
     * @throws UnsupportedEncodingException - Thrown if encryption encoding is not found
     */
    public String decrypt(String saltKey, String input) throws GeneralSecurityException, IOException {
        String salt = parameterStoreLookup.lookup(saltKey);
        SecretKeySpec key = createSecretKey(salt);
        String[] parts = input.split(":");
        String iv = parts[0];
        String property = parts[1];
        Cipher pbeCipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
        pbeCipher.init(Cipher.DECRYPT_MODE, key, new IvParameterSpec(base64Decode(iv)));
        return new String(pbeCipher.doFinal(base64Decode(property)), "UTF-8");
    }

    /**
     * Decodes a String in base 64 into a byte array
     * @param property String value in base 64 encoding
     * @return Byte array decoded from base 64
     */
    private byte[] base64Decode(String property) throws IOException {
        return Base64.getDecoder().decode(property);
    }

    /**
     * Create an encrypted password (PBEKey) using salt and a fixed password
     * Converts key into a bi-directional key specification, allowing decryption
     * @param salt the salt
     * @return SecretKeySpec - Key specification of encrypted password
     * @throws NoSuchAlgorithmException - Could not find PBKDF2WithHmacSHA512 encryption
     * @throws InvalidKeySpecException - Could not create Key specification
     */
    private SecretKeySpec createSecretKey(String salt) throws NoSuchAlgorithmException, InvalidKeySpecException {
        byte[] saltArray = salt.getBytes();
        char[] password = "29057219-5 fsdh9-asfKGHGJyh-9dsyf2n89dasf-9yf)*()*".toCharArray();
        int iterationCount = 40000;
        int keyLength = 128;
        SecretKeyFactory keyFactory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA512");
        PBEKeySpec keySpec = new PBEKeySpec(password, saltArray, iterationCount, keyLength);
        SecretKey keyTmp = keyFactory.generateSecret(keySpec);
        return new SecretKeySpec(keyTmp.getEncoded(), "AES");
    }

}

