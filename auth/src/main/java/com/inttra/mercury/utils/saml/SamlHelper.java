package com.inttra.mercury.utils.saml;

import com.inttra.mercury.auth.model.SamlMessageDetail;

public class SamlHelper {

    public static String getKeyValueFromSamlMessageDetail(String key, SamlMessageDetail samlMessageDetail) {
        if (samlMessageDetail != null && samlMessageDetail.getDetails() != null) {
            return samlMessageDetail.getDetails().getOrDefault(key, null);
        }
        return null;
    }
}
