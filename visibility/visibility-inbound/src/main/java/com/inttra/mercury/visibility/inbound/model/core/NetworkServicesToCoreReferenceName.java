package com.inttra.mercury.visibility.inbound.model.core;

import java.util.Arrays;
import java.util.Map;
import java.util.stream.Collectors;

public enum NetworkServicesToCoreReferenceName {
    BillOfLadingNumber("Bill of Lading Reference"),
    ShipperReferenceNumber("Shipper's Reference"),
    ConsigneeReferenceNumber("Consignee's Reference"),
    ContractPartyReferenceNumber("Contract Party Reference"),
    FreightForwarderRefNumber("Forwarder's Reference"),
    PurchaseOrderNumber("Purchase Order");
    public static final Map<String, String> CORE_TO_NETWORK_SERVICES = Arrays.stream(NetworkServicesToCoreReferenceName.values())
            .collect(Collectors.toMap(NetworkServicesToCoreReferenceName::getCoreReference, NetworkServicesToCoreReferenceName::name));
    private final String coreReference;

    NetworkServicesToCoreReferenceName(String coreReference) {
        this.coreReference = coreReference;
    }

    public String getCoreReference() {
        return coreReference;
    }

    public static String getNetworkServicesReferenceName(String coreReference) {
        return CORE_TO_NETWORK_SERVICES.get(coreReference);
    }

}
