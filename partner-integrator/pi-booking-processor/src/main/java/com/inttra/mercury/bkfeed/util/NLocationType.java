package com.inttra.mercury.bkfeed.util;

import com.inttra.mercury.common.exception.EException;


public enum NLocationType { //implements ITnxEnum { JPV

    AmsFirstUsPortVisitedAms(8),

    TransportStageStartLocation(10),

    PaymentLocation(12),

    BookingOffice(6),

    //PreferredTransshipmentPort(4),

    AmsLastForeignNonUsPortVisitedAms(9),

    PlaceOfDelivery(2),

    RequestedTransshipmentPort(5),

    AmsForeignPlacePortOfAcceptancePortAms(7),

    ProhibitedTransshipmentPort(3),

    TransportStageEndLocation(11),

    PlaceOfReceipt(1),

    FinalPortofAMSDocumentation(13),

    OriginOfGoods(14),

    PlaceOfIssue(15);

    Integer fLocationTypeId = null;

    String fDescription = null;

    String fEdifactCode = null;

    String fXMLCode = null;

    /* JPV
    @AEnumTable(table = "BK_LOCATION_TYPE", primaryKey = "LOCATION_TYPE_ID", columns = {

    @AEnumColumn(column = "EDIFACT_CODE", method = "setEdifactCode"),

    @AEnumColumn(column = "DESCRIPTION", method = "setDescription"),

    @AEnumColumn(column = "XML_CODE", method = "setXMLCode")

    }) */
    // Constructors
    // default constuctor
    private NLocationType(Integer key) {
        fLocationTypeId = key;
    }

    public static NLocationType resolve(Integer code) {
        if (code == null)
            return null;
        NLocationType[] all = values();
        for (NLocationType each : all) {
            if (each.getCode() == code)
                return each;
        }
        throw new RuntimeException("NLocationType : Invalid Code:" + code);
    }

    public static NLocationType resolve(String name) throws EException {
        if (name == null)
            return null;
        try {
            NLocationType f = valueOf(NLocationType.class, name);
            if (f == null)
                throw new EException("Unable to resolve NLocationType " + name);
            return f;
        } catch (IllegalArgumentException e) {
            throw new EException("Unable to resolve NLocationType " + name);
        }
    }

    public static NLocationType resolveEdifactCode(String edifactCode) {
        if (edifactCode == null)
            return null;
        NLocationType[] all = values();
        for (NLocationType each : all) {
            if (each.getEdifactCode().equals(edifactCode))
                return each;
        }
        //throw new ERuntime("NLocationType : Invalid Edifact Code:" + edifactCode);
        return null;
    }

    public static NLocationType resolveXMLCode(String xmlCode) {
        if (xmlCode == null)
            return null;
        NLocationType[] all = values();
        for (NLocationType each : all) {
            if (each.getXMLCode().equals(xmlCode))
                return each;
        }
        return null;
    }

    public String getDescription() {
        return fDescription;
    }

    private void setDescription(String str) {

        fDescription = str;

    }

    public String getEdifactCode() {
        return fEdifactCode;
    }

    private void setEdifactCode(String str) {

        fEdifactCode = str;

    }

    public String getXMLCode() {
        return fXMLCode;
    }

    public void setXMLCode(String code) {
        fXMLCode = code;
    }

    public int getCode() {
        return fLocationTypeId;
    }

    public String getName() {
        return name();
    }


}