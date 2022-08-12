package com.inttra.mercury.visibility.inbound.model.core;

import java.util.Arrays;
import java.util.Map;
import java.util.stream.Collectors;

public enum NetworkServiceToCoreReferenceName {
    BillOfLadingNumber("Bill of Lading Reference"),
    ShipperReferenceNumber("Shipper's Reference"),
    ConsigneeReferenceNumber("Consignee's Reference"),
    ContractPartyReferenceNumber("Contract Party Reference"),
    FreightForwarderRefNumber("Forwarder's Reference"),
    PurchaseOrderNumber("Purchase Order");
    public static final Map<String, String> CORE_TO_AWS = Arrays.stream(NetworkServiceToCoreReferenceName.values())
            .collect(Collectors.toMap(NetworkServiceToCoreReferenceName::getCoreReference, NetworkServiceToCoreReferenceName::name));
    private final String coreReference;

    NetworkServiceToCoreReferenceName(String coreReference) {
        this.coreReference = coreReference;
    }

    public String getCoreReference() {
        return coreReference;
    }

    public static String getAwsReferenceName(String coreReference) {
        return CORE_TO_AWS.get(coreReference);
    }

}
