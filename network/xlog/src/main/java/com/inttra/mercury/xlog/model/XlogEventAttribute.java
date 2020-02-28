package com.inttra.mercury.xlog.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.math.BigDecimal;
import java.util.Date;

import static com.fasterxml.jackson.annotation.JsonFormat.Shape.STRING;

@NoArgsConstructor
@AllArgsConstructor
@Builder
@Data
public class XlogEventAttribute {

    @JsonFormat(shape = STRING)
    private BigDecimal xlogEventAttributeId;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date xlogDate;

    @JsonFormat(shape = STRING)
    private BigDecimal xlogId;
    private Integer xlogEventTypeId;
    private Integer xlogEventAttributeTypeId;

    @JsonFormat(shape = STRING)
    private BigDecimal xlogEventId;

    @Size(max = 300)
    @NotNull
    private String value;
}
