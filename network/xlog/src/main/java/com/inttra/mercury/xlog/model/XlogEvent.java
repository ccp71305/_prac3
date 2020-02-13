package com.inttra.mercury.xlog.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class XlogEvent {

    @JsonSerialize(using = BigDecimalSerializer.class)
    private BigDecimal xlogEventId;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date logDate;

    @JsonSerialize(using = BigDecimalSerializer.class)
    private BigDecimal xlogId;
    private Integer eventTypeId;
    private Integer eventStatusId;
    private Integer detailCount;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date startDate;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date endDate;

    private List<XlogEventDetail> xlogEventDetailList;
    private List<XlogEventArchive> xlogEventArchiveList;
    private List<XlogEventAttribute> xlogEventAttributeList;

}
