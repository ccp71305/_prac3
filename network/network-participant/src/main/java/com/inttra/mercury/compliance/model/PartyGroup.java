package com.inttra.mercury.compliance.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.Valid;
import javax.validation.constraints.Size;
import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@XmlAccessorType(XmlAccessType.FIELD)
public class PartyGroup {

    @XmlElement(name = "Party", namespace = Constants.XML_NAMESPACE_COMPLIANCE, required = true)
    @Size(min = 1, message = "At least one party is required.")
    @Valid
    private List<Party> partyList;
}
