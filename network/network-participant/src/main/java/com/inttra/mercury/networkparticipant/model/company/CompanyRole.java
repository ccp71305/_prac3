package com.inttra.mercury.networkparticipant.model.company;

import com.inttra.mercury.networkparticipant.model.NetworkFunctionCodeType;
import lombok.Getter;

public enum CompanyRole {
    Shipper(NetworkFunctionCodeType.Shipper, "Shipper"),
    Freight_Forwarder(NetworkFunctionCodeType.Forwarder, "ExportForwarder"),
    Preferred_Partner(NetworkFunctionCodeType.PreferredPartner, "PreferredPartner"),
    Consignee(NetworkFunctionCodeType.Consignee, "Consignee"),
    Custom_House_Broker(NetworkFunctionCodeType.CustomsBroker, "Customshouse Broker"),
    Notify_Party(NetworkFunctionCodeType.NotifyParty, "NotifyParty"),
    Carrier_NVO(NetworkFunctionCodeType.Carrier_NVO, "Carrier"),
    Carrier_VO(NetworkFunctionCodeType.Carrier_VO, "Carrier");


    @Getter
    private NetworkFunctionCodeType networkFunctionCodeType;

    @Getter
    private String legacyCompanyRole;

    private CompanyRole(NetworkFunctionCodeType networkFunctionCodeType, String legacyCompanyRole) {
        this.networkFunctionCodeType = networkFunctionCodeType;
        this.legacyCompanyRole = legacyCompanyRole;
    }
}
