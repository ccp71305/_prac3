package com.inttra.mercury.cam.core.service.message;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.atlantida.helper.ErrorString;
import com.inttra.mercury.cam.core.tenant.TenantContext;
import lombok.extern.slf4j.Slf4j;

import java.util.ResourceBundle;

@Singleton
@Slf4j
public class ErrorMessagesService {
    private final ResourceBundle defaultMessages;
    private final ResourceBundle shipperMessages;

    @Inject
    public ErrorMessagesService() {
        defaultMessages = ResourceBundle.getBundle("errormessages");
        shipperMessages = ResourceBundle.getBundle("errormessages_shipper");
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
}
