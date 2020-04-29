package com.inttra.mercury.registration.model;

import javax.xml.bind.annotation.XmlEnumValue;

public enum RequestActionIndicatorValue {

    @XmlEnumValue("Original")
    Original,
    @XmlEnumValue("Resubmission")
    Resubmission;
}
