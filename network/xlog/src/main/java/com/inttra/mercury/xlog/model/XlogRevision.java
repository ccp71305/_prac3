package com.inttra.mercury.xlog.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;

import static com.fasterxml.jackson.annotation.JsonFormat.Shape.STRING;

@NoArgsConstructor
@AllArgsConstructor
@Data
@Builder
public class XlogRevision {

    @JsonFormat(shape = STRING)
    private BigDecimal xlogRevisionId;

    @JsonFormat(shape = STRING)
    private BigDecimal xlogTransactionId;
    private String revisionId;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date createdDate;
}
