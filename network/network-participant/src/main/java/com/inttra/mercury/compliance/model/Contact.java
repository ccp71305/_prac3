package com.inttra.mercury.compliance.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@XmlAccessorType(XmlAccessType.FIELD)
public class Contact {

    @XmlElement(name = "Type")
    private ContactType type;

    @XmlElement(name = "Name")
    private String name;

    @XmlElement(name = "Coordinates")
    private List<Coordinate> coordinateList;
}
