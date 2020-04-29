package com.inttra.mercury.registration.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@XmlAccessorType(XmlAccessType.FIELD)
@AllArgsConstructor
@Builder
public class ExceptionBlock {

    @XmlElement(name = "Exception", required = true)
    private List<ExceptionType> exception = new ArrayList<>();
}
