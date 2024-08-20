
package com.inttra.mercury.sso.saml.customsaml.decoder;

import com.inttra.mercury.sso.saml.services.common.CustomHttpServletRequestAdapter;
import jakarta.servlet.http.HttpServletRequest;
import org.opensaml.common.SAMLObject;
import org.opensaml.common.SignableSAMLObject;
import org.opensaml.common.binding.SAMLMessageContext;
import org.opensaml.common.binding.decoding.BasicURLComparator;
import org.opensaml.common.binding.decoding.SAMLMessageDecoder;
import org.opensaml.common.binding.decoding.URIComparator;
import org.opensaml.ws.message.decoder.BaseMessageDecoder;
import org.opensaml.ws.message.decoder.MessageDecodingException;
import org.opensaml.ws.transport.InTransport;
import org.opensaml.xml.parse.ParserPool;
import org.opensaml.xml.security.SecurityException;
import org.opensaml.xml.util.DatatypeHelper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public abstract class CustomBaseSAMLMessageDecoder extends BaseMessageDecoder implements SAMLMessageDecoder {
    private final Logger log = LoggerFactory.getLogger(CustomBaseSAMLMessageDecoder.class);
    private URIComparator uriComparator;

    public CustomBaseSAMLMessageDecoder() {
        this.setURIComparator(new BasicURLComparator());
    }

    public CustomBaseSAMLMessageDecoder(ParserPool pool) {
        super(pool);
        this.setURIComparator(new BasicURLComparator());
    }

    public void setURIComparator(URIComparator comparator) {
        if (comparator == null) {
            throw new IllegalArgumentException("URI comparator may not be null");
        } else {
            this.uriComparator = comparator;
        }
    }

    public URIComparator getURIComparator() {
        return this.uriComparator;
    }

    protected boolean isMessageSigned(SAMLMessageContext messageContext) {
        SAMLObject samlMessage = messageContext.getInboundSAMLMessage();
        return samlMessage instanceof SignableSAMLObject ? ((SignableSAMLObject)samlMessage).isSigned() : false;
    }

    protected abstract boolean isIntendedDestinationEndpointURIRequired(SAMLMessageContext var1);

    protected abstract String getIntendedDestinationEndpointURI(SAMLMessageContext var1) throws MessageDecodingException;

    protected String getActualReceiverEndpointURI(SAMLMessageContext messageContext) throws MessageDecodingException {
        InTransport inTransport = messageContext.getInboundMessageTransport();
        if (!(inTransport instanceof CustomHttpServletRequestAdapter)) {
            this.log.error("Message context InTransport instance was an unsupported type: {}", inTransport.getClass().getName());
            throw new MessageDecodingException("Message context InTransport instance was an unsupported type");
        } else {
            HttpServletRequest httpRequest = ((CustomHttpServletRequestAdapter)inTransport).getWrappedRequest();
            StringBuffer urlBuilder = httpRequest.getRequestURL();
            return urlBuilder.toString();
        }
    }

    protected boolean compareEndpointURIs(String messageDestination, String receiverEndpoint) throws MessageDecodingException {
        return this.getURIComparator().compare(messageDestination, receiverEndpoint);
    }

    protected void checkEndpointURI(SAMLMessageContext messageContext) throws SecurityException, MessageDecodingException {
        this.log.debug("Checking SAML message intended destination endpoint against receiver endpoint");
        String messageDestination = DatatypeHelper.safeTrimOrNullString(this.getIntendedDestinationEndpointURI(messageContext));
        boolean bindingRequires = this.isIntendedDestinationEndpointURIRequired(messageContext);
        if (messageDestination == null) {
            if (bindingRequires) {
                this.log.error("SAML message intended destination endpoint URI required by binding was empty");
                throw new SecurityException("SAML message intended destination (required by binding) was not present");
            } else {
                this.log.debug("SAML message intended destination endpoint in message was empty, not required by binding, skipping");
            }
        } else {
            String receiverEndpoint = DatatypeHelper.safeTrimOrNullString(this.getActualReceiverEndpointURI(messageContext));
            this.log.debug("Intended message destination endpoint: {}", messageDestination);
            this.log.debug("Actual message receiver endpoint: {}", receiverEndpoint);
            boolean matched = this.compareEndpointURIs(messageDestination, receiverEndpoint);
            if (!matched) {
                this.log.error("SAML message intended destination endpoint '{}' did not match the recipient endpoint '{}'", messageDestination, receiverEndpoint);
                throw new SecurityException("SAML message intended destination endpoint did not match recipient endpoint");
            } else {
                this.log.debug("SAML message intended destination endpoint matched recipient endpoint");
            }
        }
    }
}
