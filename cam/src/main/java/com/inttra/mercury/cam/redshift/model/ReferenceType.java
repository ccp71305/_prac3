package com.inttra.mercury.cam.redshift.model;

public enum ReferenceType {
    TariffNumber(1, "TariffNumber", "Tariff Number"),
    BookingAgentReference(2, "BookingAgentReference", "AllocationBooking Agent Reference"),
    CarrierBookingNumber(3, "CarrierBookingNumber", "Carrier AllocationBooking Reference"),
    CarrierSourceBookingNumber(4, "CarrierSourceBookingNumber", "Carrier Source AllocationBooking Number"),
    LocalBookingNumber(5, "LocalBookingNumber", "Local AllocationBooking Number"),
    CarrierContractNumber(6, "CarrierContractNumber", "Contract Number"),
    ContractPartyReference(8, "ContractPartyReference", "Contract Party Reference"),
    BillOfLanding(9, "BillOfLanding", "Bill of Lading"),
    ConsigneeReference(10, "ShipperReferenceNumber", "Consignee Reference"),
    FFReferenceNumber(11, "FFReferenceNumber", "Forwarders Reference"),
    ShipperReferenceNumber(12, "ShipperReferenceNumber", "Shippers Reference"),
    PurchaseOrder(13, "PurchaseOrder", "Purchase Order"),
    VehicleIdentifiactionNumber(14, "VehicleIdentifiactionNumber", "Vehicle Identification Number"),
    ReleaseNumber(15, "ReleaseNumber", "Release Number"),
    ExportReference(16, "ExportReference", "Export Reference"),
    UniqueConsignmentReference(19, "UniqueConsignmentReference", "Unique Consignment Reference"),
    CargoControlNumber(20, "CargoControlNumber", "Cargo Control Number"),
    NvoccSCAC(22, "NvoccSCAC", "NVOCCSCAC"),
    ExportersReferenceNumber(24, "ExportersReferenceNumber", "Exporters Reference Number"),
    LinkedInvoiceNumber(25, "LinkedInvoiceNumber", "Linked Invoice Number"),
    GovernmentReferenceNumber(27, "GovernmentReferenceNumber", "Government Reference Number"),
    ConsigneeOrderReference(33, "ConsigneeOrderReference", "Consignee Order Reference"),
    TransactionReferenceNumberITN(34, "TransactionReferenceNumberITN", "Transaction Reference Number (ITN Number)"),
    SamsungExtendedInformation(45, "SamsungExtendedInformation", "Samsung Extended Information"),
    Unknown(-1, "Unknown", "Unknown");

    private final int id;
    private final String code;
    private final String description;

    ReferenceType(int id, String code, String description) {
        this.id = id;
        this.code = code;
        this.description = description;
    }

    public static ReferenceType getById(int id) {
        for (ReferenceType bookingReference : values()) {
            if (bookingReference.getId() == id) {
                return bookingReference;
            }
        }

        return Unknown;
    }


    public int getId() {
        return id;
    }

    public String getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }
}
