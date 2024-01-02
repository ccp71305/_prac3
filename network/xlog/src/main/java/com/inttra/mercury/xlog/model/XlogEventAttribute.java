package com.inttra.mercury.xlog.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.util.Date;

import static com.fasterxml.jackson.annotation.JsonFormat.Shape.STRING;

@NoArgsConstructor
@AllArgsConstructor
@Builder
@Data
public class XlogEventAttribute {

    @JsonFormat(shape = STRING)
    @NotNull
    private BigDecimal xlogEventAttributeId;

    @NotNull
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date xlogDate;

    @NotNull
    @JsonFormat(shape = STRING)
    private BigDecimal xlogId;

    @NotNull
    private Integer xlogEventTypeId;

    @NotNull
    private Integer xlogEventAttributeTypeId;

    @JsonFormat(shape = STRING)
    @NotNull
    private BigDecimal xlogEventId;

    @Size(max = 300)
    @NotNull
    private String value;
}
