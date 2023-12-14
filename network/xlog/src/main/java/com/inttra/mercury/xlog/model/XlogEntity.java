package com.inttra.mercury.xlog.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.Date;

import static com.fasterxml.jackson.annotation.JsonFormat.Shape.STRING;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class XlogEntity {

    @JsonFormat(shape = STRING)
    @NotNull
    private BigDecimal xlogEntityId;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    @NotNull
    private Date logDate;

    @JsonFormat(shape = STRING)
    @NotNull
    private BigDecimal xlogId;

    @NotNull
    private Integer entityTypeId;

    @NotNull
    private Integer entityId;
}
