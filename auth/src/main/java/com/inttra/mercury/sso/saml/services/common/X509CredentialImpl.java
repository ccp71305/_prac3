package com.inttra.mercury.sso.saml.services.common;

import lombok.extern.slf4j.Slf4j;
import org.opensaml.xml.security.credential.Credential;
import org.opensaml.xml.security.credential.CredentialContextSet;
import org.opensaml.xml.security.credential.UsageType;
import org.opensaml.xml.security.x509.X509Credential;

import javax.crypto.SecretKey;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.cert.X509CRL;
import java.security.cert.X509Certificate;
import java.util.Collection;

@Slf4j
public class X509CredentialImpl implements X509Credential {

    private X509Certificate certificate;
    private String entityId;
    private UsageType usageType;

    public X509CredentialImpl(X509Certificate certificate, String entityId, UsageType usageType) {
        this.certificate = certificate;
        this.entityId = entityId;
        this.usageType = usageType;
    }

    @Override
    public X509Certificate getEntityCertificate() {
        return certificate;
    }

    @Override
    public Collection<X509Certificate> getEntityCertificateChain() {
        return null;
    }

    @Override
    public Collection<X509CRL> getCRLs() {
        return null;
    }

    @Override
    public String getEntityId() {
        return entityId;
    }

    @Override
    public UsageType getUsageType() {
        return usageType;
    }

    @Override
    public Collection<String> getKeyNames() {
        return null;
    }

    @Override
    public PublicKey getPublicKey() {
        return this.certificate.getPublicKey();
    }

    @Override
    public PrivateKey getPrivateKey() {
        return null;
    }

    @Override
    public SecretKey getSecretKey() {
        return null;
    }

    @Override
    public CredentialContextSet getCredentalContextSet() {
        return null;
    }

    @Override
    public Class<? extends Credential> getCredentialType() {
        return null;
    }
}
