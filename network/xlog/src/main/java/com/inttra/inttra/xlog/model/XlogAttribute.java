package com.inttra.inttra.xlog.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class XlogAttribute {

    private BigDecimal attributeId;
    private Date logDate;
    private BigDecimal xlogId;
    private Integer attributeTypeId;
    private String attributeValue;
}
