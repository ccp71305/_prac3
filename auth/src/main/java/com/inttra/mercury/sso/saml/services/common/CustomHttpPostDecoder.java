package com.inttra.mercury.sso.saml.services.common;

import com.google.common.base.Strings;
import com.inttra.mercury.sso.saml.customsaml.decoder.CustomBaseSAML2MessageDecoder;
import org.apache.commons.io.IOUtils;
import org.opensaml.common.SAMLObject;
import org.opensaml.common.binding.SAMLMessageContext;
import org.opensaml.common.xml.SAMLConstants;
import org.opensaml.saml2.binding.decoding.BaseSAML2MessageDecoder;
import org.opensaml.ws.message.MessageContext;
import org.opensaml.ws.message.decoder.MessageDecodingException;
import org.opensaml.ws.transport.http.HTTPInTransport;
import org.opensaml.xml.parse.ParserPool;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URLDecoder;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Base64;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CustomHttpPostDecoder extends CustomBaseSAML2MessageDecoder {

    private final Logger log = LoggerFactory.getLogger(CustomHttpPostDecoder.class);
    private final Charset CHARSET_UTF8 = Charset.forName("UTF-8");
    private final String PARAMETER_SPLIT_CHARACTER_AMPERSAND = "&";
    private final String PARAMETER_SPLIT_CHARACTER_EQUALTO = "=";

    private final String SAMLREQUEST = "SAMLRequest";
    private final String SAMLRESPONSE = "SAMLResponse";
    private final String RELAYSTATE = "RelayState";

    private final String DEFAULT_SAML_SCHEME = "https:";
    private final String HTTP_REGEX = "http:";

    private Map<String, String> parameters = new HashMap<>();

    public CustomHttpPostDecoder(ParserPool parserPool) {
        super(parserPool);
    }
    /**
     * Determine whether the binding implemented by the decoder requires the presence within the message
     * of information indicating the intended message destination endpoint URI.
     *
     * @param samlMsgCtx current SAML message context
     * @return true if the intended message destination endpoint is required, false if not
     */
    @Override
    protected boolean isIntendedDestinationEndpointURIRequired(SAMLMessageContext samlMsgCtx) {
        return isMessageSigned(samlMsgCtx);
    }

    /**
     * Gets the SAML binding URI supported by this decoder.
     *
     * @return SAML binding URI supported by this decoder
     */
    @Override
    public String getBindingURI() {
        return SAMLConstants.SAML2_POST_BINDING_URI;
    }

    /**
     * Decodes a message, updating the message context. Security policy evaluation is handled outside this method.
     *
     * @param messageContext current message context
     * @throws MessageDecodingException thrown if there is a problem decoding the message
     */
    @Override
    protected void doDecode(MessageContext messageContext) throws MessageDecodingException {
        if (!(messageContext instanceof SAMLMessageContext)) {
            log.error("Invalid message context type, this decoder only support SAMLMessageContext");
            throw new MessageDecodingException(
                    "Invalid message context type, this decoder only support SAMLMessageContext");
        }

        if (!(messageContext.getInboundMessageTransport() instanceof HTTPInTransport)) {
            log.error("Invalid inbound message transport type, this decoder only support HTTPInTransport");
            throw new MessageDecodingException(
                    "Invalid inbound message transport type, this decoder only support HTTPInTransport");
        }

        SAMLMessageContext samlMsgCtx = (SAMLMessageContext) messageContext;
        HTTPInTransport inTransport = (HTTPInTransport) samlMsgCtx.getInboundMessageTransport();
        if (!inTransport.getHTTPMethod().equalsIgnoreCase("POST")) {
            throw new MessageDecodingException("This message decoder only supports the HTTP POST method");
        }

        log.debug("Load post parameters");
        loadParameters(inTransport.getIncomingStream());

        String relayState = getRelayState();
        samlMsgCtx.setRelayState(relayState);
        log.debug("Decoded SAML relay state of: {}", relayState);

        InputStream base64DecodedMessage = getBase64DecodedMessage();
        SAMLObject inboundMessage = (SAMLObject) unmarshallMessage(base64DecodedMessage);
        samlMsgCtx.setInboundMessage(inboundMessage);
        samlMsgCtx.setInboundSAMLMessage(inboundMessage);
        log.debug("Decoded SAML message");

        populateMessageContext(samlMsgCtx);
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
        actualUrl = actualUrl.replaceFirst(HTTP_REGEX, DEFAULT_SAML_SCHEME);
        log.info("Actual Url received: " + actualUrl);
        return actualUrl;
    }

    private String getRelayState() {
        return parameters.getOrDefault(RELAYSTATE, null);
    }

    private InputStream getBase64DecodedMessage() throws MessageDecodingException {
        String encodedMessage = parameters.getOrDefault(SAMLREQUEST, null);
        if(Strings.isNullOrEmpty(encodedMessage)) {
            encodedMessage = parameters.getOrDefault(SAMLRESPONSE, null);
        }
        if(Strings.isNullOrEmpty(encodedMessage)) {
            log.error("Request did not contain either a SAMLRequest or "
                    + "SAMLResponse paramter.  Invalid request for SAML 2 HTTP POST binding.");
            throw new MessageDecodingException("No SAML message present in request");
        }

        log.debug("Base64 decoding SAML message:\n{}", encodedMessage);
        try {
            String urlDecodedMessage = URLDecoder.decode(encodedMessage, StandardCharsets.UTF_8.toString());
            byte[] decodedBytes = Base64.getDecoder().decode(urlDecodedMessage.getBytes());
            if(decodedBytes == null){
                log.error("Unable to Base64 decode SAML message");
                throw new MessageDecodingException("Unable to Base64 decode SAML message");
            }

            log.trace("Decoded SAML message:\n{}", new String(decodedBytes));
            return new ByteArrayInputStream(decodedBytes);
        } catch (Exception ex) {
            throw new RuntimeException("Exception while decoding saml message.", ex);
        }
    }

    private void loadParameters(InputStream inputStream) {
        try {
            if(inputStream != null) {
                String parameterString = IOUtils.toString(inputStream , CHARSET_UTF8);
                List<String> parameterList = splitString(parameterString, PARAMETER_SPLIT_CHARACTER_AMPERSAND);
                for (String parameter : parameterList) {
                    List<String> keyValues = splitString(parameter, PARAMETER_SPLIT_CHARACTER_EQUALTO);
                    if(keyValues.size() == 2) {
                        parameters.put(keyValues.get(0), keyValues.get(1));
                    }
                }
            }
        } catch (IOException e) {
            throw new RuntimeException("Error while parsing HttpRequest InputStream: " , e);
        }
    }

    private List<String> splitString(String stringToSplit, String splitCharacter) {
        if(Strings.isNullOrEmpty(stringToSplit)) {
            return Collections.emptyList();
        }
        String[] splitArr = stringToSplit.split(splitCharacter);
        if(splitArr != null && splitArr.length > 0) {
            return Arrays.asList(splitArr);
        }
        return Collections.emptyList();
    }
}
