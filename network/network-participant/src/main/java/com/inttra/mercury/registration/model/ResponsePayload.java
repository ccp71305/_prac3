package com.inttra.mercury.registration.model;

import lombok.Data;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import java.util.ArrayList;
import java.util.List;

@Data
@XmlAccessorType(XmlAccessType.FIELD)
public class ResponsePayload {

    @XmlElement(name = "ReqAccessResult")
    private List<ReqAccessResult> reqAccessResult = new ArrayList<>();

}
