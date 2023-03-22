package com.inttra.mercury.networkparticipant.model;

import com.inttra.mercury.util.CollectionSupport;

import java.util.Arrays;
import java.util.List;

/**
 *
 */
public enum NetworkFunctionCodeType {
    Carrier_VO,
    Shipper,
    Forwarder,
    Carrier_NVO,
    NotifyParty,
    Consignee,
    Requestor,
    Agent,
    UltimateConsignee,
    OriginalShipper,
    Supplier,
    Manufacturer,
    CustomsBroker,
    ContractParty,
    NotifyParty2,
    AlliancePartner,
    PreferredPartner,
    EBillOfLadingProvider;


    private static final List<NetworkFunctionCodeType> CARRIER_FUNCTION_CODE_TYPES = Arrays.asList(Carrier_VO, Carrier_NVO);

    private static final List<NetworkFunctionCodeType> CUSTOMER_FUNCTION_CODE_TYPES = Arrays.asList(Shipper, Forwarder, NotifyParty,
                                                                            Consignee, Requestor, Agent, UltimateConsignee,
                                                                            OriginalShipper, Supplier, Manufacturer, CustomsBroker,
                                                                            ContractParty, NotifyParty2, AlliancePartner,
                                                                            PreferredPartner);

    public static boolean isCarrierFunctionCode(NetworkFunctionCodeType functionCodeType) {
        return CollectionSupport.collectionHas(CARRIER_FUNCTION_CODE_TYPES, functionCodeType);
    }

    public static boolean isCustomerFunctionCode(NetworkFunctionCodeType functionCodeType) {
        return CollectionSupport.collectionHas(CUSTOMER_FUNCTION_CODE_TYPES, functionCodeType);
    }
}
