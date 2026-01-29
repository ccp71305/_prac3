package com.inttra.mercury.networkparticipant.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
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

    /**
     * Returns the enum name for JSON serialization
     * @return the enum constant name
     */
    @JsonValue
    public String toValue() {
        return this.name();
    }

    /**
     * Creates enum from string value for JSON deserialization (case-insensitive with trimming)
     * @param value the string value to convert
     * @return the corresponding enum constant
     * @throws IllegalArgumentException if value is not a valid function code
     */
    @JsonCreator
    public static NetworkFunctionCodeType fromValue(String value) {
        if (value == null) {
            throw new IllegalArgumentException("Function code cannot be null");
        }
        String trimmedValue = value.trim();
        return Arrays.stream(NetworkFunctionCodeType.values())
                .filter(type -> type.name().equalsIgnoreCase(trimmedValue))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Invalid function code: " + value));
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
     * Performs case-insensitive comparison after trimming leading/trailing spaces
     * @param functionCode the function code to validate
     * @return true if valid, false otherwise
     */
    public static boolean isValidFunctionCode(String functionCode) {
        if (functionCode == null) {
            return false;
        }
        String trimmedCode = functionCode.trim();
        return Arrays.stream(NetworkFunctionCodeType.values())
                .anyMatch(type -> type.name().equalsIgnoreCase(trimmedCode));
    }

    /**
     * Gets the properly cased NetworkFunctionCodeType enum constant for a given function code
     * Performs case-insensitive lookup after trimming leading/trailing spaces
     * @param functionCode the function code to look up
     * @return the properly cased enum name, or null if not found
     */
    public static String getFunctionCodeCaseInsensitive(String functionCode) {
        if (functionCode == null) {
            return null;
        }
        String trimmedCode = functionCode.trim();
        return Arrays.stream(NetworkFunctionCodeType.values())
                .filter(type -> type.name().equalsIgnoreCase(trimmedCode))
                .map(NetworkFunctionCodeType::name)
                .findFirst()
                .orElse(null);
    }
}
