package com.inttra.mercury.registration.model;

import lombok.Data;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import java.util.ArrayList;
import java.util.List;

@Data
@XmlAccessorType(XmlAccessType.FIELD)
public class RequestPayload {

    @XmlElement(name = "PartyGroup", required = true)
    @Size(min = 1, message = "Atleast one partygroup should be provided")
    @NotNull(message = "Atleast one partygroup should be provided")
    private List<ReqAccessCompany> partyGroup = new ArrayList<>();
}
