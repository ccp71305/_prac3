package com.inttra.mercury.bkfeed.util;


//import com.inttra.mercury.common.exception.ERuntime;
//import com.inttra.common.annotations.AEnumColumn;
//import com.inttra.common.annotations.AEnumTable;
//import com.inttra.mercury.shared.data.tnx.ITnxEnum;

import com.inttra.mercury.common.exception.EException;

public enum NChargeType { //JPV implements ITnxEnum {

    BasicFreight(2),

    DestinationPortCharges(4),

    OriginPortCharges(6),

    DestinationHaulageCharges(3),

    AllCharges(7),

    OriginHaulageCharges(5),

    AdditionalCharges(1);

    Integer fChargeTypeId = null;

    String fDescription = null;

    String fEdifactCode = null;

    String fXMLCode = null;

    /* JPV
    @AEnumTable(table = "BK_CHARGE_TYPE", primaryKey = "CHARGE_TYPE_ID", columns = {

    @AEnumColumn(column = "EDIFACT_CODE", method = "setEdifactCode"),

    @AEnumColumn(column = "DESCRIPTION", method = "setDescription"),

    @AEnumColumn(column = "XML_CODE", method = "setXMLCode")

    }

    ) */
    // Constructors
    // default constuctor
    private NChargeType(Integer key) {
        fChargeTypeId = key;
    }

    public static NChargeType resolve(Integer code) {
        if (code == null)
            return null;
        NChargeType[] all = values();
        for (NChargeType each : all) {
            if (each.getCode() == code)
                return each;
        }
        throw new RuntimeException("NChargeType : Invalid Code:" + code);
    }

    public static NChargeType resolve(String name) throws EException {
        if (name == null)
            return null;
        try {
            NChargeType f = valueOf(NChargeType.class, name);
            if (f == null)
                throw new EException("Unable to resolve NChargeType " + name);
            return f;
        } catch (IllegalArgumentException e) {
            throw new EException("Unable to resolve NChargeType " + name);
        }
    }

    public static NChargeType resolveEdifactCode(String edifactCode) {
        if (edifactCode == null)
            return null;
        NChargeType[] all = values();
        for (NChargeType each : all) {
            if (each.getEdifactCode().equals(edifactCode))
                return each;
        }
        return null;
        //throw new ERuntime("NChargeType : Invalid Edifact Code:" + edifactCode);
    }

    public static NChargeType resolveXMLCode(String xmlCode) {
        if (xmlCode == null)
            return null;
        NChargeType[] all = values();
        for (NChargeType each : all) {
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

    public int getCode() {
        return fChargeTypeId;
    }

    public String getXMLCode() {
        return fXMLCode;
    }

    public void setXMLCode(String code) {
        fXMLCode = code;
    }

    public String getName() {
        return name();
    }

}