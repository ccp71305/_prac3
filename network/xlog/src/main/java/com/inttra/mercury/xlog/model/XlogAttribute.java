package com.inttra.mercury.xlog.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.util.Date;

import static com.fasterxml.jackson.annotation.JsonFormat.Shape.STRING;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class XlogAttribute {

    @NotNull
    @JsonFormat(shape = STRING)
    private BigDecimal attributeId;

    @NotNull
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date logDate;

    @NotNull
    @JsonFormat(shape = STRING)
    private BigDecimal xlogId;

    @NotNull
    private Integer attributeTypeId;

    @NotNull
    @Size(max = 200)
    private String attributeValue;
}
