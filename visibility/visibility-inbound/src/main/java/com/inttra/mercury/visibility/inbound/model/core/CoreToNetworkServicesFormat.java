package com.inttra.mercury.visibility.inbound.model.core;

import com.google.common.base.Strings;

public enum CoreToNetworkServicesFormat {
    _315_4010_OUT_LEGGETT(48),
    _315_4010_OUT_GOODYEAR(48),
    _IFTSTA_D99B_OUT_HEINEKEN(143),
    _IFTSTA_D99B_OUT_USAID(143),
    _O_TT_IFTSTA_D99B_V_1_0(143),
    _O_TT_315_4010_V_1_0(48),
    _O_TT_XML_V_1_0(53),
    _O_TT_FLAT_TRANS(144),
    _O_TT_FLAT_V_1_0(144),
    _O_TT_IFTSTA_D96A_BMW(143),
    _O_TT_XML_BENQ(53),
    _O_TT_315_4010_UPS(48),
    _O_TT_315_4010_EXP(48),
    _O_TT_315_4010_BP(48),
    _O_TT_315_TRUTRACK_V_1_0(48),
    _315_4010_OUT_PIER1(48),
    _315_4010_OUT_MONSANTO(48),
    _315_4010_OUT_STAPLES(48),
    _315_4010_OUT_APL(48),
    _STATUS_XML_OUT_OCS(53),
    _STATUS_XML_OUT_AGILITY(53),
    _STATUS_XML_OUT_DESC(53);

    private final Integer networkServicesFormatId;

    CoreToNetworkServicesFormat(Integer networkServicesFormatId) {
        this.networkServicesFormatId = networkServicesFormatId;
    }

    public Integer getNetworkServicesFormatId() {
        return this.networkServicesFormatId;
    }

    public static Integer getNetworkServicesFormatIdByOracleFormatCode(String oracleFormatCode) {
        if (Strings.isNullOrEmpty(oracleFormatCode)) {
            throw new IllegalArgumentException("oracleFormatCode cannot be null");
        }
        if (!oracleFormatCode.startsWith("_")) {
            oracleFormatCode = "_" + oracleFormatCode;
        }
        return CoreToNetworkServicesFormat.valueOf(oracleFormatCode).networkServicesFormatId;
    }

}
