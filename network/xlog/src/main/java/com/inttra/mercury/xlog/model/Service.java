package com.inttra.mercury.xlog.model;

import lombok.Getter;

import java.util.Arrays;

public enum Service {
    Booking(1),
    SI(2),
    WebBL(3),
    Schedules(4),
    BL(5),
    TT(6),
    Admin(7),
    FS(10),
    Eagle(11),
    Unknown(100),
    Booking2(20),
    BL_Link_1(21),
    //ICM(22), // Commented for ICM shutdown (QC 696).
    OSWebService(24), //Added new Service for OceanSchedules Webservices
    COPLoadUtility(25),	//Added for COP Load Utility
    Billing(23),
    EDIFlow(27),
    EIPP_LINK(26),       //Added for EIPP
    SO_LINK (12),	   // Added for SO Link 1.6 -- change from 30 to 112
    SO(30),
    Registration(31),
    Attachment(55);

    @Getter
    private int code;

    private Service(int code) {
        this.code = code;
    }

    public static Service resolve(int code) {
        return Arrays.stream(Service.values()).filter(service -> service.code == code)
                .findFirst().orElseThrow(() ->new RuntimeException("Invalid service code: " + code));
    }

    public static Service resolve(String strValue) {
        Service service = valueOf(Service.class,strValue);
        if (service == null) {
            throw  new RuntimeException("Invalid service string: " + strValue);
        }
        return service;
    }
}
