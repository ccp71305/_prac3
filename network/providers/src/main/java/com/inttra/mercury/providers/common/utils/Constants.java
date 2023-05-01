package com.inttra.mercury.providers.common.utils;

import com.inttra.mercury.providers.common.model.ProviderType;

public class Constants {
    public static String PROVIDER_IDENTIFIER_FORMAT = "%s_%s";

    public static String EBL_PROVIDER_WAVE_BL_IDENTIFIER = String.format(PROVIDER_IDENTIFIER_FORMAT, ProviderType.EBillOfLadingProvider.name(), "WaveBL");
}
