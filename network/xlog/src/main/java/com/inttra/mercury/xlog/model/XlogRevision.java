package com.inttra.mercury.xlog.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;

@NoArgsConstructor
@AllArgsConstructor
@Data
@Builder
public class XlogRevision {

    @JsonSerialize(using = BigDecimalSerializer.class)
    private BigDecimal xlogRevisionId;

    @JsonSerialize(using = BigDecimalSerializer.class)
    private BigDecimal xlogTransactionId;
    private String revisionId;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date createdDate;
}
