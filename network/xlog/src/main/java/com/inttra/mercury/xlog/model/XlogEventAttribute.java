package com.inttra.mercury.xlog.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.Size;
import java.math.BigDecimal;
import java.util.Date;

@NoArgsConstructor
@AllArgsConstructor
@Builder
@Data
public class XlogEventAttribute {

    @JsonSerialize(using = BigDecimalSerializer.class)
    private BigDecimal xlogEventAttributeId;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date xlogDate;

    @JsonSerialize(using = BigDecimalSerializer.class)
    private BigDecimal xlogId;
    private Integer xlogEventTypeId;
    private Integer xlogEventAttributeTypeId;

    @JsonSerialize(using = BigDecimalSerializer.class)
    private BigDecimal xlogEventId;

    @Size(max = 300)
    private String value;
}
