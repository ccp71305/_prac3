package com.inttra.inttra.xlog.model;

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

    private BigDecimal xlogRevisionId;
    private BigDecimal xlogTransactionId;
    private String revisionId;
    private Date createdDate;
}
