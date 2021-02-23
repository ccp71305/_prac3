package com.inttra.mercury.networkparticipant.model.company;

import com.inttra.mercury.networkparticipant.model.NetworkFunctionCodeType;
import lombok.Getter;

public enum CompanyRole {
    Shipper(NetworkFunctionCodeType.Shipper, "Shipper"),
    Freight_Forwarder(NetworkFunctionCodeType.Forwarder, ""),
    Preferred_Partner(NetworkFunctionCodeType.PreferredPartner, ""),
    Consignee(NetworkFunctionCodeType.Consignee, ""),
    Custom_House_Broker(NetworkFunctionCodeType.CustomsBroker, ""),
    Notify_Party(NetworkFunctionCodeType.NotifyParty, ""),
    Carrier_NVO(NetworkFunctionCodeType.Carrier_NVO, ""),
    Carrier_VO(NetworkFunctionCodeType.Carrier_VO, "");


    @Getter
    private NetworkFunctionCodeType networkFunctionCodeType;

    @Getter
    private String legacyCompanyRole;

    private CompanyRole(NetworkFunctionCodeType networkFunctionCodeType, String legacyCompanyRole) {
        this.networkFunctionCodeType = networkFunctionCodeType;
        this.legacyCompanyRole = legacyCompanyRole;
    }
}
