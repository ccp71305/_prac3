package com.inttra.mercury.networkparticipant.model;

import com.inttra.mercury.util.CollectionSupport;
import lombok.Getter;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 *
 */
public enum NetworkFunctionCodeType {
    Carrier_VO("Carrier VO"),
    Shipper("Shipper"),
    Forwarder("Forwarder"),
    Carrier_NVO("Carrier NVO"),
    NotifyParty("Notify Party"),
    Consignee("Consignee"),
    Requestor("Requestor"),
    Agent("Agent"),
    UltimateConsignee("Ultimate Consignee"),
    OriginalShipper("Original Shipper"),
    Supplier("Supplier"),
    Manufacturer("Manufacturer"),
    CustomsBroker("Customs Broker"),
    ContractParty("Contract Party"),
    NotifyParty2("Notify Party2"),
    AlliancePartner("Alliance Partner"),
    PreferredPartner("Preferred Partner"),
    EBillOfLadingProvider("EBill Of Lading Provider");

    @Getter
    private String displayValue;

    private NetworkFunctionCodeType(String displayValue){
        this.displayValue = displayValue;
    }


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

    public static String getValue(String item) {
        switch (item) {
            case "Carrier_VO":
                return NetworkFunctionCodeType.Carrier_VO.displayValue;
            case "Carrier_NVO":
                return NetworkFunctionCodeType.Carrier_NVO.displayValue;
            case "NotifyParty":
                return NetworkFunctionCodeType.NotifyParty.displayValue;
            case "UltimateConsignee":
                return NetworkFunctionCodeType.UltimateConsignee.displayValue;
            case "OriginalShipper":
                return NetworkFunctionCodeType.OriginalShipper.displayValue;
            case "CustomsBroker":
                return NetworkFunctionCodeType.CustomsBroker.displayValue;
            case "ContractParty":
                return NetworkFunctionCodeType.ContractParty.displayValue;
            case "NotifyParty2":
                return NetworkFunctionCodeType.NotifyParty2.displayValue;
            case "AlliancePartner":
                return NetworkFunctionCodeType.AlliancePartner.displayValue;
            case "PreferredPartner":
                return NetworkFunctionCodeType.PreferredPartner.displayValue;
            case "EBillOfLadingProvider":
                return NetworkFunctionCodeType.EBillOfLadingProvider.displayValue;
            default:
                return item;
        }
    }

    /**
     * Returns a list of all NetworkFunctionCodeType enum names for validation purposes
     * @return List of all valid function code names
     */
    public static List<String> getAllNetworkFunctionCodes() {
        return Arrays.stream(NetworkFunctionCodeType.values())
                .map(Enum::name)
                .collect(Collectors.toList());
    }

    /**
     * Validates if the provided function code is a valid NetworkFunctionCodeType
     * @param functionCode the function code to validate
     * @return true if valid, false otherwise
     */
    public static boolean isValidFunctionCode(String functionCode) {
        return Arrays.stream(NetworkFunctionCodeType.values())
                .anyMatch(type -> type.name().equals(functionCode));
    }
}
