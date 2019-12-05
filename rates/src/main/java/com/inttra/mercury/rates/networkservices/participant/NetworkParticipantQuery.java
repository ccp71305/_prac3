package com.inttra.mercury.rates.networkservices.participant;

import com.google.common.collect.ImmutableBiMap;

import java.util.Map;

public class NetworkParticipantQuery {
    private static final String NETWORK_FUNCTION_CODE = "networkFunctionCode";
    private static final String CARRIER_VO = "Carrier_VO";
    private static final String CARRIER_NVO = "Carrier_NVO";
    private static final String SCAC_CODE = "scacCode";
    private static final String INTTRA_COMPANY_ID = "inttraCompanyId";
    public static final String NETWORK_PARTICIPANT_ID = "networkParticipantId";

    public static Map<String, String> carrierVO() {
        return ImmutableBiMap.of(NETWORK_FUNCTION_CODE, CARRIER_VO);
    }

    public static Map<String, String> carrierNVO() {
        return ImmutableBiMap.of(NETWORK_FUNCTION_CODE, CARRIER_NVO);
    }

    public static Map<String, String> scacCode(String scacCode) {
        return ImmutableBiMap.of(SCAC_CODE, scacCode);
    }

    public static Map<String, String> inttraCompanyId(String inttraCompanyId) {
        return ImmutableBiMap.of(INTTRA_COMPANY_ID, inttraCompanyId);
    }

    public static Map<String, String> networkParticipantId(Integer id) {
        return ImmutableBiMap.of(NETWORK_PARTICIPANT_ID, id.toString());
    }
}
