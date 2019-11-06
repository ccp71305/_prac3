package com.inttra.mercury.sso.saml.services.common;

import com.google.inject.Inject;
import com.inttra.mercury.auth.model.SamlMessageDetail;
import com.inttra.mercury.utils.misc.JsonHelper;
import com.inttra.mercury.utils.saml.Constants;
import com.inttra.mercury.utils.saml.SamlHelper;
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

import java.util.List;

@Slf4j
public class AuthNResponseValidationRule implements SecurityPolicyRule {

    private SamlMessageStorageService samlMessageStorageService;

    @Getter
    @Setter
    private boolean isRuleRequired;

    @Inject
    public AuthNResponseValidationRule(SamlMessageStorageService samlMessageStorageService) {
        this.samlMessageStorageService = samlMessageStorageService;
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
                    String messageId = response.getInResponseTo();
                    String recipientEntityId = response.getIssuer().getValue();
                    List<SamlMessageDetail> messageDetailList = samlMessageStorageService.getAllSamlMessageDetailsForMessageId(messageId);
                    log.info(JsonHelper.toJson(messageDetailList));
                    SamlMessageDetail messageDetail = samlMessageStorageService.getSamlMessageDetail(messageId, recipientEntityId);
                    log.info(JsonHelper.toJson(messageDetail));
                    if (messageDetail != null && AuthnRequest.DEFAULT_ELEMENT_LOCAL_NAME.equalsIgnoreCase(messageDetail.getMessageType())) {
                        throw new SecurityPolicyException(String.format("Message was rejected because 'inResponseTo' Id %s did not match any AuthNRequest id stored.", response.getInResponseTo()));
                    }

                    String relayStateFromAuthNRequest = SamlHelper.getKeyValueFromSamlMessageDetail(Constants.KEY_RELAY_STATE, messageDetail);
                    if (StringUtils.isNotEmpty(relayStateFromAuthNRequest) && !relayStateFromAuthNRequest.equalsIgnoreCase(relayState)) {
                        throw new SecurityPolicyException(String.format("Message was rejected because the given relaystate did not match from the AuthNRequest. RelayState provided: %s " , relayState));
                    }

                    String destinationUrlFromRequest = SamlHelper.getKeyValueFromSamlMessageDetail(Constants.KEY_DESTINATION_URL, messageDetail);
                    if (StringUtils.isNotEmpty(destinationUrlFromRequest)) {
                        samlMsgCtx.setRelayState(destinationUrlFromRequest);
                    }
                }
            }
        }
    }
}
