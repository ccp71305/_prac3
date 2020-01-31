package com.inttra.inttra.xlog.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class XlogTransaction {

    private BigDecimal xlogTransactionId;
    private Integer serviceId;
    private String transactionId;
    private Date createdDate;
}
