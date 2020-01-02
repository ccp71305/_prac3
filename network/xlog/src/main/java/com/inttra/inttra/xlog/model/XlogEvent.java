package com.inttra.inttra.xlog.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class XlogEvent {

    private BigDecimal xlogEventId;
    private Date logDate;
    private BigDecimal xlogId;
    private Integer eventTypeId;
    private Integer eventStatusId;
    private Integer detailCount;
    private Date startDate;
    private Date endDate;

}
