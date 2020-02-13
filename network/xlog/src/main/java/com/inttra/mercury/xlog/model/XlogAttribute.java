package com.inttra.mercury.xlog.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Date;

@AllArgsConstructor
@NoArgsConstructor
public class XlogAttribute {

    @Getter
    @Setter
    @JsonSerialize(using = BigDecimalSerializer.class)
    private BigDecimal attributeId;

    @Getter
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date logDate;

    @Getter
    @JsonSerialize(using = BigDecimalSerializer.class)
    private BigDecimal xlogId;

    @Getter
    private Integer attributeTypeId;

    @Getter
    private String attributeValue;

    @Getter
    private boolean updated = false;

    public void setLogDate(Date logDate) {
        this.logDate = logDate;
        setUpdated();
    }

    public void setAttributeTypeId(Integer attributeTypeId) {
        this.attributeTypeId = attributeTypeId;
        setUpdated();
    }

    public void setAttributeValue(String attributeValue) {
        this.attributeValue = attributeValue;
        setUpdated();
    }

    public void setXlogId(BigDecimal xlogId) {
        this.xlogId = xlogId;
        setUpdated();
    }

    private void setUpdated() {
        this.updated = true;
    }
}
