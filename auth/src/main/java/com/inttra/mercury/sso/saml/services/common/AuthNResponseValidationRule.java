package com.inttra.mercury.sso.saml.services.common;

import com.google.inject.Inject;
import com.inttra.mercury.auth.model.SamlMessageDetail;
import com.inttra.mercury.auth.persistence.SamlMessageDetailDao;
import com.inttra.mercury.sso.saml.services.sp.SpService;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.opensaml.common.binding.SAMLMessageContext;
import org.opensaml.saml2.core.AuthnRequest;
import org.opensaml.saml2.core.Response;
import org.opensaml.saml2.core.StatusCode;
import org.opensaml.ws.message.MessageContext;
import org.opensaml.ws.security.SecurityPolicyException;
import org.opensaml.ws.security.SecurityPolicyRule;

@Slf4j
public class AuthNResponseValidationRule implements SecurityPolicyRule {

    private SamlMessageDetailDao samlMessageDetailDao;

    @Getter
    @Setter
    private boolean isRuleRequired;

    @Inject
    public AuthNResponseValidationRule(SamlMessageDetailDao samlMessageDetailDao) {
        this.samlMessageDetailDao = samlMessageDetailDao;
        this.isRuleRequired = true;
    }

    @Override
    public void evaluate(MessageContext messageContext) throws SecurityPolicyException {
        if (!isRuleRequired) {
            log.debug("AuthNResponseValidationRule is turned off");
            return;
        }

        if (!(messageContext instanceof SAMLMessageContext)) {
            this.log.debug("Invalid message context type, this policy rule only supports SAMLMessageContext");
        } else {
            SAMLMessageContext samlMsgCtx = (SAMLMessageContext)messageContext;
            if (samlMsgCtx.getInboundSAMLMessage() != null && samlMsgCtx.getInboundSAMLMessage() instanceof Response ) {
                String relayState = samlMsgCtx.getRelayState();
                Response response = (Response) samlMsgCtx.getInboundSAMLMessage();
                if (StatusCode.SUCCESS_URI.equalsIgnoreCase(response.getStatus().getStatusCode().getValue())) {
                    SamlMessageDetail messageDetail = samlMessageDetailDao.getSamlMessageDetail(response.getInResponseTo());
                    if (messageDetail == null && AuthnRequest.DEFAULT_ELEMENT_LOCAL_NAME.equalsIgnoreCase(messageDetail.messageType)) {
                        throw new SecurityPolicyException(String.format("Message was rejected because 'inResponseTo' Id %s did not match any AuthNRequest id stored.", response.getInResponseTo()));
                    }

                    String relayStateFromAuthNRequest = messageDetail.details.getOrDefault(SpService.KEY_RELAY_STATE, null);
                    if (StringUtils.isNotEmpty(relayStateFromAuthNRequest) && !relayStateFromAuthNRequest.equalsIgnoreCase(relayState)) {
                        throw new SecurityPolicyException(String.format("Message was rejected because the given relaystate did not match from the AuthNRequest. RelayState provided: %s " , relayState));
                    }

                    String destinationUrlFromRequest = messageDetail.details.getOrDefault(SpService.KEY_DESTINATION_URL, null);
                    if (StringUtils.isNotEmpty(destinationUrlFromRequest)) {
                        samlMsgCtx.setRelayState(destinationUrlFromRequest);
                    }
                }
            }
        }
    }
}
