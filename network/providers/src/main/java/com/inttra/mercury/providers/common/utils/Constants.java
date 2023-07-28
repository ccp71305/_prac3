package com.inttra.mercury.providers.common.utils;

import com.inttra.mercury.providers.common.model.ProviderIdentifierType;
import com.inttra.mercury.providers.common.model.ProviderType;
import com.inttra.mercury.providers.common.model.RequestType;

public class Constants {
    public static String PROVIDER_IDENTIFIER_FORMAT = "%s|%s|%s";
    public static String REQUEST_TYPE_PATTERN = "%s-%s-%s-Request";
    public static String RESPONSE_TYPE_PATTERN = "%s-%s-%s-Response";

    public static final String EBL_WAVE_BL_REGISTER_SERVICE = String.format(PROVIDER_IDENTIFIER_FORMAT, ProviderType.EBillOfLadingProvider.name(), ProviderIdentifierType.WaveBL.name(), RequestType.Register.name());
    public static final String EBL_WAVE_BL_CONNECTION_SERVICE = String.format(PROVIDER_IDENTIFIER_FORMAT, ProviderType.EBillOfLadingProvider.name(), ProviderIdentifierType.WaveBL.name(), RequestType.Connect.name());

    public static final String WAVE_BL_REGISTER_REQUEST = String.format(REQUEST_TYPE_PATTERN, ProviderType.EBillOfLadingProvider.name(), ProviderIdentifierType.WaveBL, RequestType.Register.name());
    public static final String WAVE_BL_CONNECT_REQUEST = String.format(REQUEST_TYPE_PATTERN, ProviderType.EBillOfLadingProvider.name(), ProviderIdentifierType.WaveBL, RequestType.Connect.name());

    public static final String WAVE_BL_REGISTER_RESPONSE = String.format(RESPONSE_TYPE_PATTERN, ProviderType.EBillOfLadingProvider.name(), ProviderIdentifierType.WaveBL, RequestType.Register.name());
    public static final String WAVE_BL_CONNECT_RESPONSE = String.format(RESPONSE_TYPE_PATTERN, ProviderType.EBillOfLadingProvider.name(), ProviderIdentifierType.WaveBL, RequestType.Connect.name());

    public static final String WAVE_BL_INTEGRATION_RESPONSE = String.format(RESPONSE_TYPE_PATTERN, ProviderType.EBillOfLadingProvider.name(), ProviderIdentifierType.WaveBL, "Integration");

    public static final String PRINCIPAL_TYPE_USER = "User";


}
