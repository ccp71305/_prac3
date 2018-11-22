package com.inttra.mercury.cam.core.service.message;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.cam.core.InttraSecurityContext;
import com.inttra.mercury.cam.core.model.NetworkParticipant;
import com.inttra.mercury.cam.core.model.NetworkParticipantFunction;
import com.inttra.mercury.cam.core.service.external.CachingCompanyToParticipantResolver;
import com.inttra.mercury.cam.core.tenant.TenantContext;
import lombok.extern.slf4j.Slf4j;

import java.util.Optional;
import java.util.ResourceBundle;

@Singleton
@Slf4j
public class ErrorMessagesService {
    private final ResourceBundle defaultMessages;
    private final ResourceBundle shipperMessages;
    private final InttraSecurityContext inttraSecurityContext;
    private final CachingCompanyToParticipantResolver participantServiceClient;

    @Inject
    public ErrorMessagesService(InttraSecurityContext inttraSecurityContext, CachingCompanyToParticipantResolver participantServiceClient) {
        this.inttraSecurityContext = inttraSecurityContext;
        this.participantServiceClient = participantServiceClient;
        defaultMessages = ResourceBundle.getBundle("errormessages");
        shipperMessages = ResourceBundle.getBundle("errormessages_shipper");
    }

    @Deprecated
    public String formatError(ErrorString errorString) {
        String messageByKey = getMessageByKey(errorString.getErrorMessageKey());
        return String.format(messageByKey, errorString.getPayload());
    }

    /**
     * Use tenant context
     * {@link com.inttra.mercury.cam.core.tenant.TenantContext}
     */
    @Deprecated
    public String getMessageByKey(String key) {
        if (isCurrentUserShipper() && shipperMessages.containsKey(key)) {
            return shipperMessages.getString(key);
        } else if (defaultMessages.containsKey(key)) {
            return defaultMessages.getString(key);
        } else {
            return key;
        }
    }

    public String formatError(TenantContext tenantContext, ErrorString errorString) {
        String messageByKey = getMessageByKey(tenantContext, errorString.getErrorMessageKey());
        return String.format(messageByKey, errorString.getPayload());
    }

    public String getMessageByKey(TenantContext tenantContext, String key) {
        if (tenantContext.isShipper() && shipperMessages.containsKey(key)) {
            return shipperMessages.getString(key);
        } else if (defaultMessages.containsKey(key)) {
            return defaultMessages.getString(key);
        } else {
            return key;
        }
    }

    private boolean isCurrentUserShipper() {
        Optional<Integer> optionalCompanyId = inttraSecurityContext.tryGetCompanyId();
        if (optionalCompanyId.isPresent()) {
            Integer companyId = optionalCompanyId.get();
            Optional<NetworkParticipant> networkParticipantByInttraCompanyId =
                    participantServiceClient.getNetworkParticipantByInttraCompanyId(companyId);
            if (networkParticipantByInttraCompanyId.isPresent()) {
                return isShipper(networkParticipantByInttraCompanyId.get());
            }
        }
        return false;
    }

    private boolean isShipper(NetworkParticipant networkParticipant) {
        if (networkParticipant.getNetworkFunction() != null) {
            return networkParticipant.getNetworkFunction().stream()
                    .anyMatch(function -> NetworkParticipantFunction.SHIPPER.equals(function.getFunctionCode()));
        }
        return false;
    }
}
