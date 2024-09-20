//
// Source code recreated from a .class file by IntelliJ IDEA
// (powered by FernFlower decompiler)
//

package com.inttra.mercury.sso.saml.services.common;

import java.io.IOException;
import java.io.OutputStream;
import java.util.List;

import jakarta.servlet.http.HttpServletResponse;
import org.opensaml.ws.transport.http.HTTPOutTransport;
import org.opensaml.xml.security.credential.Credential;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.opensaml.ws.transport.http.HTTPTransport;

public class CustomHttpServletResponseAdapter implements HTTPOutTransport {
    private HttpServletResponse httpServletResponse;
    private final Logger log = LoggerFactory.getLogger(CustomHttpServletResponseAdapter.class);
    private boolean peerAuthenticated;
    private boolean secure;

    public CustomHttpServletResponseAdapter(HttpServletResponse response, boolean isSecure) {
        this.httpServletResponse = response;
        this.secure = isSecure;
    }

    public Object getAttribute(String name) {
        return null;
    }

    public String getCharacterEncoding() {
        return this.httpServletResponse.getCharacterEncoding();
    }

    public String getHeaderValue(String name) {
        return null;
    }

    public String getHTTPMethod() {
        return null;
    }

    public Credential getLocalCredential() {
        return null;
    }

    public OutputStream getOutgoingStream() {
        try {
            return this.httpServletResponse.getOutputStream();
        } catch (IOException var2) {
            this.log.error("Unable to recover input stream from adapted HttpServletResponse", var2);
            return null;
        }
    }

    public String getParameterValue(String name) {
        return null;
    }

    public List<String> getParameterValues(String name) {
        return null;
    }

    public Credential getPeerCredential() {
        return null;
    }

    public int getStatusCode() {
        return -1;
    }

    public HTTPTransport.HTTP_VERSION getVersion() {
        return null;
    }

    public HttpServletResponse getWrappedResponse() {
        return this.httpServletResponse;
    }

    public boolean isAuthenticated() {
        return this.peerAuthenticated;
    }

    public boolean isConfidential() {
        return this.secure;
    }

    public void sendRedirect(String location) {
        try {
            this.httpServletResponse.sendRedirect(location);
        } catch (IOException var3) {
            this.log.error("Unable to send redirect message", var3);
        }

    }

    public void setAttribute(String name, Object value) {
    }

    public void setAuthenticated(boolean isAuthenticated) {
        this.peerAuthenticated = isAuthenticated;
    }

    public void setCharacterEncoding(String encoding) {
        this.httpServletResponse.setCharacterEncoding(encoding);
    }

    public void setConfidential(boolean isConfidential) {
    }

    public void setHeader(String name, String value) {
        if (name != null) {
            if (name.equalsIgnoreCase("Content-Type")) {
                this.httpServletResponse.setContentType(value);
            } else if (name.equalsIgnoreCase("Content-Length")) {
                this.httpServletResponse.setContentLength(Integer.parseInt(value));
            }

            this.httpServletResponse.setHeader(name, value);
        }
    }

    public void addParameter(String name, String value) {
    }

    public void setStatusCode(int code) {
        this.httpServletResponse.setStatus(code);
    }

    public void setVersion(HTTPTransport.HTTP_VERSION version) {
    }

    public boolean isIntegrityProtected() {
        return this.secure;
    }

    public void setIntegrityProtected(boolean isIntegrityProtected) {
    }
}
