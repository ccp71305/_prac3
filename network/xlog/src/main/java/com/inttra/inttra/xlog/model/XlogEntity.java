package com.inttra.inttra.xlog.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class XlogEntity {

    private BigDecimal xlogEntityId;
    private Date logDate;
    private BigDecimal xlogId;
    private Integer entityTypeId;
    private Integer entityId;
}
