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

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class XlogEventDetail {

    @JsonFormat(shape = STRING)
    @NotNull
    private BigDecimal xlogEventDetailId;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    @NotNull
    private Date xlogDate;

    @JsonFormat(shape = STRING)
    @NotNull
    private BigDecimal xlogId;

    @NotNull
    private Integer xlogEventTypeId;

    @JsonFormat(shape = STRING)
    @NotNull
    private BigDecimal xlogEventId;

    @JsonFormat(shape = STRING)
    @NotNull
    private BigDecimal xlogCodeId;

    @Size(max = 4000)
    @NotNull
    private String comments;

    @Size(max = 2000)
    private String tokenValues;
}
