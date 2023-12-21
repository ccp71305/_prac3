package com.inttra.mercury.providers.ebl.wavebl.common;

import com.google.common.base.Strings;

public class Constants {

    public static final String WAVE_BL_CONNECTION_URL = "connectionURL";
    public static final String WAVE_BL_CONNECTION_URL_QUERY_PARAMS_FORMAT = "%s?thirdParty=INTTRA&thirdPartyId=%s&countryCode=%s&thirdPartyToken=%s&thirdPartyUserIdentifier=%s";
    public static final String WAVE_BL_ERROR_TRANSLATION_RESOURCE = "ebl/wavebl/wavebl_error_mapping.json";

    public static final String WAVE_BL_CONFIG_INTEGRATION_TYPE = "integrationType";

    public static final String WAVE_BL_CARRIER_CUSTOM_NAME_KEY_PATTERN = "carrier_custom_name_%s";
    public static final int WAVE_BL_SERVER_ERROR_CODE = 9999;

    public static final String WAVE_BL_ATTRIBUTE_NAME_PROVIDER_ID = "providerId";
    public static final String WAVE_BL_ATTRIBUTE_VALUE_PROVIDER_ID = "WaveBL";

    public static String prepErrorMessage(String errorMessage) {
        // Some error text contains multiple spaces
        return Strings.nullToEmpty(errorMessage).replaceAll("\\s+", " ");
    }
}
