package com.inttra.mercury.users.providers.ptui.utils;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.binary.Hex;

import java.io.UnsupportedEncodingException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

@Slf4j
public class MD5Util {
    public static String generateDigest(String s) throws Exception {
        try {
            return new String(Hex.encodeHex(MessageDigest.getInstance("MD5").digest(s.getBytes("UTF-8"))));
        } catch (NoSuchAlgorithmException e) {
            log.error("Unable to get MD5 from hash", e);
            throw e;
        } catch (UnsupportedEncodingException e) {
            log.error("Unsupported UTF-8 encoding from string", e);
            throw e;
        }
    }

}
