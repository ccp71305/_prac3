package com.inttra.mercury.sso.saml.services.common;

import com.inttra.mercury.sso.saml.customsaml.decoder.CustomHTTPRedirectDeflateDecoder;
import lombok.extern.slf4j.Slf4j;
import org.opensaml.common.binding.SAMLMessageContext;
import org.opensaml.saml2.binding.decoding.HTTPRedirectDeflateDecoder;
import org.opensaml.ws.message.decoder.MessageDecodingException;
import org.opensaml.xml.parse.ParserPool;

/**
 * Custom decoder for HTTP Get
 */
@Slf4j
public class CustomHttpGetDecoder extends CustomHTTPRedirectDeflateDecoder {

    private final String DEFAULT_SAML_SCHEME = "https:";
    private final String HTTP_REGEX = "http:";

    public CustomHttpGetDecoder(ParserPool pool) {
        super(pool);
    }

    /**
     * Override the method to receive the ActualRecieverEndpointURI method. Replace the url scheme to https
     * @param messageContext
     * @return
     * @throws MessageDecodingException
     */

    @Override
    protected String getActualReceiverEndpointURI(SAMLMessageContext messageContext) throws MessageDecodingException {
        String actualUrl = super.getActualReceiverEndpointURI(messageContext);
        String updatedUrl = actualUrl.replaceFirst(HTTP_REGEX, DEFAULT_SAML_SCHEME);
        log.info(String.format("Url: Actual %s, updated %s", actualUrl, updatedUrl));
        return updatedUrl;
    }

}
