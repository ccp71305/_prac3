package com.inttra.mercury.xlog.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.Size;
import java.math.BigDecimal;
import java.util.Date;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class XlogAttribute {

    @JsonSerialize(using = BigDecimalSerializer.class)
    private BigDecimal attributeId;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date logDate;

    @JsonSerialize(using = BigDecimalSerializer.class)
    private BigDecimal xlogId;

    private Integer attributeTypeId;

    @Size(max = 200)
    private String attributeValue;
}
