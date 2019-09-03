package com.inttra.mercury.sso.services;

import com.google.inject.Inject;
import lombok.extern.slf4j.Slf4j;
import org.opensaml.common.binding.decoding.SAMLMessageDecoder;
import org.opensaml.saml2.binding.decoding.HTTPPostDecoder;
import org.opensaml.saml2.binding.decoding.HTTPRedirectDeflateDecoder;
import org.opensaml.xml.parse.ParserPool;

@Slf4j
public class DecoderService {

    private ParserPool parserPool;

    @Inject
    public DecoderService(ParserPool parserPool) {
        this.parserPool = parserPool;
    }

    public SAMLMessageDecoder getDecoder(String requestType) {
        switch (requestType) {
            case SSOService.REQUEST_TYPE_GET:
                return new HTTPRedirectDeflateDecoder(parserPool);

            case SSOService.REQUEST_TYPE_POST:
                return new HTTPPostDecoder(parserPool);

                default:
                    throw new RuntimeException("Invalid request type for decoders.");
        }
    }
}
