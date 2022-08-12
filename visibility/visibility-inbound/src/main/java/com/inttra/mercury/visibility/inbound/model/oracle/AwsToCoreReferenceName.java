package com.inttra.mercury.visibility.inbound.model.oracle;

import java.util.Arrays;
import java.util.Map;
import java.util.stream.Collectors;

public enum AwsToCoreReferenceName {
    BillOfLadingNumber("Bill of Lading Reference"),
    ShipperReferenceNumber("Shipper's Reference"),
    ConsigneeReferenceNumber("Consignee's Reference"),
    ContractPartyReferenceNumber("Contract Party Reference"),
    FreightForwarderRefNumber("Forwarder's Reference"),
    PurchaseOrderNumber("Purchase Order");
    public static final Map<String, String> CORE_TO_AWS = Arrays.stream(AwsToCoreReferenceName.values())
            .collect(Collectors.toMap(AwsToCoreReferenceName::getCoreReference, AwsToCoreReferenceName::name));
    private final String coreReference;

    AwsToCoreReferenceName(String coreReference) {
        this.coreReference = coreReference;
    }

    public String getCoreReference() {
        return coreReference;
    }

    public static String getAwsReferenceName(String coreReference) {
        return CORE_TO_AWS.get(coreReference);
    }

}
