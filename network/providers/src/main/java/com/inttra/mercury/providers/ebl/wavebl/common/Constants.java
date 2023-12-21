package com.inttra.mercury.providers.ebl.wavebl.common;

import com.google.common.base.Strings;

public class Constants {

    public static final String WAVE_BL_CONNECTION_URL = "connectionURL";
    public static final String WAVE_BL_CONNECTION_URL_QUERY_PARAMS_FORMAT = "https://%s/integration/integrate3rdPartyToMyBusinessUnit?thirdParty=INTTRA&thirdPartyId=%s&countryCode=%s&thirdPartyToken=%s&thirdPartyUserIdentifier=%s";
    public static final String WAVE_BL_ERROR_TRANSLATION_RESOURCE = "ebl/wavebl/wavebl_error_mapping.json";
    public static final String ORG_DOMAIN = "orgDomain";

    public static final String WAVE_BL_CONFIG_INTEGRATION_TYPE = "integrationType";

    public static final String WAVE_BL_CARRIER_CUSTOM_NAME_KEY_PATTERN = "carrier_custom_name_%s";
    public static final int WAVE_BL_SERVER_ERROR_CODE = 9999;

    public static final String WAVE_BL_ATTRIBUTE_NAME_PROVIDER_ID = "providerId";
    public static final String WAVE_BL_ATTRIBUTE_VALUE_PROVIDER_ID = "WaveBL";

    public static final String BUSINESS_UNIT_KEY = "businessKey";
    public static final String ERROR_CODE_KEY = "errorCode";
    public static final String REQUEST_TOKEN_KEY = "requestToken";
    public static final String ORGANIZATION_DOMAIN_KEY = "organizationDomain";

    public static String prepErrorMessage(String errorMessage) {
        // Some error text contains multiple spaces
        return Strings.nullToEmpty(errorMessage).replaceAll("\\s+", " ");
    }
}
