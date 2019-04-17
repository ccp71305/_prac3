package com.inttra.mercury.bkfeed.util;

import com.inttra.mercury.common.exception.EException;


public enum NTransportStageType { //implements ITnxEnum {

    MainCarriage(2),

    OnCarriage(3),

    PreCarriage(1);

    Integer fTransportStageTypeId = null;

    String fDescription = null;

    String fEdifactCode = null;

    String fXMLCode = null;

    /* JPV
    @AEnumTable(table = "BK_TRANSPORT_STAGE_TYPE", primaryKey = "TRANSPORT_STAGE_TYPE_ID", columns = {

    @AEnumColumn(column = "EDIFACT_CODE", method = "setEdifactCode"),

    @AEnumColumn(column = "DESCRIPTION", method = "setDescription"),

    @AEnumColumn(column = "XML_CODE", method = "setXMLCode")

    })
    */
    // Constructors
    // default constuctor
    private NTransportStageType(Integer key) {
        fTransportStageTypeId = key;
    }

    public static NTransportStageType resolve(Integer code) {
        if (code == null)
            return null;
        NTransportStageType[] all = values();
        for (NTransportStageType each : all) {
            if (each.getCode() == code)
                return each;
        }
        throw new RuntimeException("NTransportStageType : Invalid Code:" + code);
    }

    public static NTransportStageType resolve(String name) throws EException {
        if (name == null)
            return null;
        try {
            NTransportStageType f = valueOf(NTransportStageType.class, name);
            if (f == null)
                throw new EException("Unable to resolve NTransportStageType "
                        + name);
            return f;
        } catch (IllegalArgumentException e) {
            throw new EException("Unable to resolve NTransportStageType "
                    + name);
        }
    }

    public static NTransportStageType resolveEdifactCode(String edifactCode) {
        if (edifactCode == null)
            return null;
        NTransportStageType[] all = values();
        for (NTransportStageType each : all) {
            if (each.getEdifactCode().equals(edifactCode))
                return each;
        }
        return null;
        //throw new ERuntime("NTransportStageType : Invalid Edifact Code:" + edifactCode);
    }

    public static NTransportStageType resolveXMLCode(String xmlCode) {
        if (xmlCode == null)
            return null;
        NTransportStageType[] all = values();
        for (NTransportStageType each : all) {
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

    public int getCode() {
        return fTransportStageTypeId;
    }

    public String getName() {
        return name();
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


}