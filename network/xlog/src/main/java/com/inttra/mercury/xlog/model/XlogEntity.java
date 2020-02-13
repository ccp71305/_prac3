package com.inttra.mercury.xlog.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class XlogEntity {

    @JsonSerialize(using = BigDecimalSerializer.class)
    private BigDecimal xlogEntityId;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date logDate;

    @JsonSerialize(using = BigDecimalSerializer.class)
    private BigDecimal xlogId;
    private Integer entityTypeId;
    private Integer entityId;
}
