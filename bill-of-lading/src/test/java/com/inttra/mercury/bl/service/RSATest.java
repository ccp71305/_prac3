package com.inttra.mercury.bl.service;

import com.amazonaws.util.Base64;
import org.bouncycastle.jce.provider.BouncyCastleProvider;
import org.junit.Assert;
import org.junit.Test;

import java.io.IOException;
import java.nio.charset.Charset;
import java.security.GeneralSecurityException;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.Security;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;

public class RSATest {

    @Test
    public void generateKeyPairAndTest() throws GeneralSecurityException, IOException {
        KeyPairGenerator keyPairGenerator = KeyPairGenerator.getInstance("RSA");
        keyPairGenerator.initialize(2048);
        KeyPair keyPair = keyPairGenerator.generateKeyPair();
        RSAPrivateKey generatedPrivateKey = (RSAPrivateKey) keyPair.getPrivate();
        RSAPublicKey generatedPublicKey = (RSAPublicKey) keyPair.getPublic();
        String privateKeyStr = new String(Base64.encode(generatedPrivateKey.getEncoded()), Charset.defaultCharset());
        System.out.println("privateKey=" + privateKeyStr);
        String publicKeyStr = new String(Base64.encode(generatedPublicKey.getEncoded()), Charset.defaultCharset());
        System.out.println("publicKey=" + publicKeyStr);

        RSA rsa = new RSA();
        Security.addProvider(new BouncyCastleProvider());
        RSAPrivateKey priKey = rsa.getPrivateKeyFromString(privateKeyStr);
        RSAPublicKey pubKey = rsa.getPublicKeyFromString(publicKeyStr);

        String content = "abc";
        byte[] contentBytes = content.getBytes(Charset.defaultCharset());
        System.out.println("Original content：" + new String(contentBytes, Charset.defaultCharset()));

        byte[] encryptedBytes = rsa.encryptByPublicKey(contentBytes, pubKey);
        //System.out.println("encrypted bytes：" + new String(encryptedBytes, Charset.defaultCharset()));

        String encoded = new String(Base64.encode(encryptedBytes), Charset.defaultCharset());
        System.out.println("encrypted string：" + encoded);

        byte[] decoded = Base64.decode(encoded);
        System.out.println("decoded string：" + decoded);

        byte[] decryptBytes = rsa.decryptByPrivateKey(decoded, priKey);
        String decryptContent = new String(decryptBytes, Charset.defaultCharset());
        System.out.println("decrypted string：" + decryptContent);

        Assert.assertEquals(content, decryptContent);
    }
}
