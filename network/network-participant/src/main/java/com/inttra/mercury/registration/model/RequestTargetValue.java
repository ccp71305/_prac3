package com.inttra.mercury.registration.model;

import javax.xml.bind.annotation.XmlEnumValue;

public enum RequestTargetValue {

    @XmlEnumValue("Test")
    Test,
    @XmlEnumValue("Production")
    Production
}
