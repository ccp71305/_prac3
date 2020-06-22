package com.inttra.mercury.shippinginstruction.model.request.types;

import java.util.HashMap;
import java.util.Map;

public enum SIBillOfLadingClauseType {
    Clause_1("01","Shippers Load and Count"),
    Clause_2("02","Shippers Load, Stowage and Count"),
    Clause_3("03","Laden on Board"),
    Clause_4("04","Laden on Board Vessel"),
    Clause_5("05","Vessel Not Responsible for Freezing"),
    Clause_6("06","Container(s) Sealed by Shipper"),
    Clause_7("07","On Deck at Shippers Risk"),
    Clause_8("08","Short-Shipped"),
    Clause_9("09","Sea Waybill"),
    Clause_10("10","This Shipment is Effected under a Sea Waybill"),
    Clause_11("11","Memo Bill of Lading Only"),
    Clause_12("12","Refrigerated Cargo"),
    Clause_13("13","Cool Cargo"),
    Clause_14("14","Freeze Cargo"),
    Clause_15("15","Inland Transportation Arranged as Agents Only with such Arranged Transportation Being Solely for Account and Risk of Cargo"),
    Clause_16("16","Sea-Air Cargo"),
    Clause_17("17","Freight Prepaid"),
    Clause_18("18","Freight Collect"),
    Clause_19("19","Freight as Agreed"),
    Clause_20("20","No Shippers Export Declaration Required (Section 30.39)"),
    Clause_21("21","Carrier Reserves the Right to Place Container(s) in Heated Warehouse at a Set Cost"),
    Clause_22("22","On Board Rail"),
    Clause_23("23","On Board Truck"),
    Clause_24("24","On Board Vessel"),
    Clause_25("25","Received For Shipment"),
    Clause_26("26","On Board Container"),
    Clause_27("27","Emergency Response Statement"),
    Clause_28("28","International Maritime Organization Certification"),
    Clause_29("29","Destination Control Statements"),
    Clause_30("30","Producing Country of Origin"),
    Clause_31("31","Laden on Board Named Vessel"),
    Clause_32("32","Age of Vessel"),
    Clause_33("33","Certification Statements"),
    Clause_34("34","Destination Country"),
    Clause_35("35","Title Passage Clause"),
    Clause_36("36","Container Safety Act"),
    Clause_37("37","General Agreement on Tariff and Trade (GATT)"),
    Clause_38("38","Prior Damage Remarks"),
    Clause_39("39","Caribbean Basin Initiative (CBI)"),
    Clause_40("40","Custom"),
    Clause_41("41","Container Packing Certificate"),
    Clause_42("42","Disclaimer"),
    Clause_43("43","Delivery Order Liability Clause"),
    Clause_44("44","General System of Preferences (GSP)"),
    Clause_45("45","Israeli Free Trade Agreement"),
    Clause_46("46","North American Free Trade Agreement (NAFTA)");

    private static final Map<String, SIBillOfLadingClauseType> CLAUSE_BY_ID = new HashMap<>();
    static {
        for (SIBillOfLadingClauseType blClauseType : values()) {
            CLAUSE_BY_ID.put(blClauseType.id, blClauseType);
        }
    }

    private String id;
    private String description;

    SIBillOfLadingClauseType(String id, String description) {
        this.id = id;
        this.description = description;
    }

    public static SIBillOfLadingClauseType getById(String id) {
        return CLAUSE_BY_ID.get(id);
    }

    public String getDescription() {
        return this.description;
    }
}
