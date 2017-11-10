package com.inttra.mercury.utils.misc;

import lombok.extern.slf4j.Slf4j;

import java.security.SecureRandom;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

@Slf4j
public final class RandomGenerator {

    private static SecureRandom prng;
    private static MessageDigest sha;

    static {
        try {
            prng = SecureRandom.getInstance("SHA1PRNG");
            sha = MessageDigest.getInstance("SHA-1");
        } catch (NoSuchAlgorithmException e) {
            log.error("SecureRandom Initialization Failed", e);
        }
    }

    public static String generate () {
        String randomNum = new Integer(prng.nextInt()).toString();
        byte[] result =  sha.digest(randomNum.getBytes());
        return hexEncode(result);
    }

    public static int generateRandomInt(){
        return prng.nextInt(100000);
    }

    private static String hexEncode(byte[] aInput){
        StringBuilder result = new StringBuilder();
        char[] digits = {'0', '1', '2', '3', '4','5','6','7','8','9','a','b','c','d','e','f'};
        for (int idx = 0; idx < aInput.length; ++idx) {
            byte b = aInput[idx];
            result.append(digits[ (b&0xf0) >> 4 ]);
            result.append(digits[ b&0x0f]);
        }
        return result.toString();
    }
}
