//
// Source code recreated from a .class file by IntelliJ IDEA
// (powered by FernFlower decompiler)
//

package com.inttra.mercury.sso.saml.services.common;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

import jakarta.servlet.http.HttpServletRequest;
import org.opensaml.ws.transport.http.HTTPInTransport;
import org.opensaml.xml.security.credential.Credential;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.opensaml.ws.transport.http.HTTPTransport;


public class CustomHttpServletRequestAdapter implements HTTPInTransport {
    private HttpServletRequest httpServletRequest;
    private final Logger log = LoggerFactory.getLogger(CustomHttpServletRequestAdapter.class);
    private boolean peerAuthenticated;
    private Credential peerCredential;

    public CustomHttpServletRequestAdapter(HttpServletRequest request) {
        this.httpServletRequest = request;
    }

    public Object getAttribute(String name) {
        return this.httpServletRequest.getAttribute(name);
    }

    public String getCharacterEncoding() {
        return this.httpServletRequest.getCharacterEncoding();
    }

    public String getHeaderValue(String name) {
        if (name.equalsIgnoreCase("Content-Type")) {
            return this.httpServletRequest.getContentType();
        } else {
            return name.equalsIgnoreCase("Content-Length") ? Integer.toString(this.httpServletRequest.getContentLength()) : this.httpServletRequest.getHeader(name);
        }
    }

    public String getHTTPMethod() {
        return this.httpServletRequest.getMethod();
    }

    public InputStream getIncomingStream() {
        try {
            return this.httpServletRequest.getInputStream();
        } catch (IOException var2) {
            this.log.error("Unable to recover input stream from adapted HttpServletRequest", var2);
            return null;
        }
    }

    public Credential getLocalCredential() {
        return null;
    }

    public String getParameterValue(String name) {
        return this.httpServletRequest.getParameter(name);
    }

    public List<String> getParameterValues(String name) {
        ArrayList<String> valuesList = new ArrayList();
        String[] values = this.httpServletRequest.getParameterValues(name);
        if (values != null) {
            String[] arr$ = values;
            int len$ = values.length;

            for(int i$ = 0; i$ < len$; ++i$) {
                String value = arr$[i$];
                valuesList.add(value);
            }
        }

        return valuesList;
    }

    public String getPeerAddress() {
        return this.httpServletRequest.getRemoteAddr();
    }

    public Credential getPeerCredential() {
        if (this.peerCredential == null) {
            try {
                this.peerCredential = new CustomeServletRequestX509CredentialAdapter(this.httpServletRequest);
            } catch (IllegalArgumentException var2) {
                this.log.info("Wrapped HTTP servlet request did not contain a client certificate");
            }
        }

        return this.peerCredential;
    }

    public String getPeerDomainName() {
        return this.httpServletRequest.getRemoteHost();
    }

    public int getStatusCode() {
        return -1;
    }

    public HTTPTransport.HTTP_VERSION getVersion() {
        return null;
    }

    public HttpServletRequest getWrappedRequest() {
        return this.httpServletRequest;
    }

    public boolean isAuthenticated() {
        return this.peerAuthenticated;
    }

    public boolean isConfidential() {
        return this.httpServletRequest.isSecure();
    }

    public void setAuthenticated(boolean isAuthenticated) {
        this.peerAuthenticated = isAuthenticated;
    }

    public void setConfidential(boolean isConfidential) {
    }

    public boolean isIntegrityProtected() {
        return this.httpServletRequest.isSecure();
    }

    public void setIntegrityProtected(boolean isIntegrityProtected) {
    }
}
