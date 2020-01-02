package com.inttra.inttra.xlog.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class XlogRevision {

    private Integer xlogRevisionId;
    private Integer xlogTransactionId;
    private Integer revisionId;
    private Date createdDate;
}
