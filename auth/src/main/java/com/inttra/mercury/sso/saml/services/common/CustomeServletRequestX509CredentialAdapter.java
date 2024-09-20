//
// Source code recreated from a .class file by IntelliJ IDEA
// (powered by FernFlower decompiler)
//

package com.inttra.mercury.sso.saml.services.common;

import java.security.cert.X509Certificate;
import java.util.Arrays;

import jakarta.servlet.ServletRequest;
import org.opensaml.xml.security.credential.UsageType;
import org.opensaml.xml.security.x509.BasicX509Credential;
import org.opensaml.xml.security.x509.X509Credential;

public class CustomeServletRequestX509CredentialAdapter extends BasicX509Credential implements X509Credential {
    public static final String X509_CERT_REQUEST_ATTRIBUTE = "jakarta.servlet.request.X509Certificate";

    public CustomeServletRequestX509CredentialAdapter(ServletRequest request) {
        X509Certificate[] chain = (X509Certificate[])((X509Certificate[])request.getAttribute("jakarta.servlet.request.X509Certificate"));
        if (chain != null && chain.length != 0) {
            this.setEntityCertificate(chain[0]);
            this.setEntityCertificateChain(Arrays.asList(chain));
            this.setUsageType(UsageType.SIGNING);
        } else {
            throw new IllegalArgumentException("Servlet request does not contain X.509 certificates in attribute jakarta.servlet.request.X509Certificate");
        }
    }
}
