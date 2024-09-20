package com.inttra.mercury.sso.saml.customsaml.decoder;

import org.opensaml.common.SAMLObject;
import org.opensaml.common.binding.SAMLMessageContext;
import org.opensaml.saml2.core.Assertion;
import org.opensaml.saml2.core.Issuer;
import org.opensaml.saml2.core.RequestAbstractType;
import org.opensaml.saml2.core.Response;
import org.opensaml.saml2.core.StatusResponseType;
import org.opensaml.saml2.metadata.EntityDescriptor;
import org.opensaml.saml2.metadata.RoleDescriptor;
import org.opensaml.saml2.metadata.provider.MetadataProvider;
import org.opensaml.saml2.metadata.provider.MetadataProviderException;
import org.opensaml.ws.message.MessageContext;
import org.opensaml.ws.message.decoder.MessageDecodingException;
import org.opensaml.xml.parse.ParserPool;
import org.opensaml.xml.security.SecurityException;
import org.opensaml.xml.util.DatatypeHelper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.xml.namespace.QName;
import java.util.Iterator;
import java.util.List;

public abstract class CustomBaseSAML2MessageDecoder extends CustomBaseSAMLMessageDecoder {
    private final Logger log = LoggerFactory.getLogger(CustomBaseSAML2MessageDecoder.class);

    public CustomBaseSAML2MessageDecoder() {
    }

    public CustomBaseSAML2MessageDecoder(ParserPool pool) {
        super(pool);
    }

    public void decode(MessageContext messageContext) throws MessageDecodingException, SecurityException {
        super.decode(messageContext);
        this.checkEndpointURI((SAMLMessageContext)messageContext);
    }

    protected void populateMessageContext(SAMLMessageContext messageContext) throws MessageDecodingException {
        this.populateMessageIdIssueInstantIssuer(messageContext);
        this.populateRelyingPartyMetadata(messageContext);
    }

    protected void populateMessageIdIssueInstantIssuer(SAMLMessageContext messageContext) throws MessageDecodingException {
        if (!(messageContext instanceof SAMLMessageContext)) {
            this.log.debug("Invalid message context type, this policy rule only support SAMLMessageContext");
        } else {
            SAMLObject samlMsg = messageContext.getInboundSAMLMessage();
            if (samlMsg == null) {
                this.log.error("Message context did not contain inbound SAML message");
                throw new MessageDecodingException("Message context did not contain inbound SAML message");
            } else {
                if (samlMsg instanceof RequestAbstractType) {
                    this.log.debug("Extracting ID, issuer and issue instant from request");
                    this.extractRequestInfo(messageContext, (RequestAbstractType)samlMsg);
                } else {
                    if (!(samlMsg instanceof StatusResponseType)) {
                        throw new MessageDecodingException("SAML 2 message was not a request or a response");
                    }

                    this.log.debug("Extracting ID, issuer and issue instant from status response");
                    this.extractResponseInfo(messageContext, (StatusResponseType)samlMsg);
                }

                if (messageContext.getInboundMessageIssuer() == null) {
                    this.log.warn("Issuer could not be extracted from SAML 2 message");
                }

            }
        }
    }

    protected void extractResponseInfo(SAMLMessageContext messageContext, StatusResponseType statusResponse) throws MessageDecodingException {
        messageContext.setInboundSAMLMessageId(statusResponse.getID());
        messageContext.setInboundSAMLMessageIssueInstant(statusResponse.getIssueInstant());
        String messageIssuer = null;
        if (statusResponse.getIssuer() != null) {
            messageIssuer = this.extractEntityId(statusResponse.getIssuer());
        } else if (statusResponse instanceof Response) {
            List<Assertion> assertions = ((Response)statusResponse).getAssertions();
            if (assertions != null && assertions.size() > 0) {
                this.log.info("Status response message had no issuer, attempting to extract issuer from enclosed Assertion(s)");
                Iterator i$ = assertions.iterator();

                while(i$.hasNext()) {
                    Assertion assertion = (Assertion)i$.next();
                    if (assertion != null && assertion.getIssuer() != null) {
                        String assertionIssuer = this.extractEntityId(assertion.getIssuer());
                        if (messageIssuer != null && !messageIssuer.equals(assertionIssuer)) {
                            throw new MessageDecodingException("SAML 2 assertions, within response " + statusResponse.getID() + " contain different issuer IDs");
                        }

                        messageIssuer = assertionIssuer;
                    }
                }
            }
        }

        messageContext.setInboundMessageIssuer(messageIssuer);
    }

    protected void extractRequestInfo(SAMLMessageContext messageContext, RequestAbstractType request) throws MessageDecodingException {
        messageContext.setInboundSAMLMessageId(request.getID());
        messageContext.setInboundSAMLMessageIssueInstant(request.getIssueInstant());
        messageContext.setInboundMessageIssuer(this.extractEntityId(request.getIssuer()));
    }

    protected String extractEntityId(Issuer issuer) throws MessageDecodingException {
        if (issuer != null) {
            if (issuer.getFormat() != null && !issuer.getFormat().equals("urn:oasis:names:tc:SAML:2.0:nameid-format:entity")) {
                throw new MessageDecodingException("SAML 2 Issuer is not of ENTITY format type");
            } else {
                return issuer.getValue();
            }
        } else {
            return null;
        }
    }

    protected void populateRelyingPartyMetadata(SAMLMessageContext messageContext) throws MessageDecodingException {
        MetadataProvider metadataProvider = messageContext.getMetadataProvider();

        try {
            if (metadataProvider != null) {
                EntityDescriptor relyingPartyMD = metadataProvider.getEntityDescriptor(messageContext.getInboundMessageIssuer());
                messageContext.setPeerEntityMetadata(relyingPartyMD);
                QName relyingPartyRole = messageContext.getPeerEntityRole();
                if (relyingPartyMD != null && relyingPartyRole != null) {
                    List<RoleDescriptor> roles = relyingPartyMD.getRoleDescriptors(relyingPartyRole, "urn:oasis:names:tc:SAML:2.0:protocol");
                    if (roles != null && roles.size() > 0) {
                        messageContext.setPeerEntityRoleMetadata((RoleDescriptor)roles.get(0));
                    }
                }
            }

        } catch (MetadataProviderException var6) {
            this.log.error("Error retrieving metadata for relying party " + messageContext.getInboundMessageIssuer(), var6);
            throw new MessageDecodingException("Error retrieving metadata for relying party " + messageContext.getInboundMessageIssuer(), var6);
        }
    }

    protected String getIntendedDestinationEndpointURI(SAMLMessageContext samlMsgCtx) throws MessageDecodingException {
        SAMLObject samlMessage = samlMsgCtx.getInboundSAMLMessage();
        String messageDestination = null;
        if (samlMessage instanceof RequestAbstractType) {
            RequestAbstractType request = (RequestAbstractType)samlMessage;
            messageDestination = DatatypeHelper.safeTrimOrNullString(request.getDestination());
        } else {
            if (!(samlMessage instanceof StatusResponseType)) {
                this.log.error("Invalid SAML message type encountered: {}", samlMessage.getElementQName().toString());
                throw new MessageDecodingException("Invalid SAML message type encountered");
            }

            StatusResponseType response = (StatusResponseType)samlMessage;
            messageDestination = DatatypeHelper.safeTrimOrNullString(response.getDestination());
        }

        return messageDestination;
    }
}
