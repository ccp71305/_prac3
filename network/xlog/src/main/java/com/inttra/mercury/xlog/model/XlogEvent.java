package com.inttra.mercury.xlog.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

import static com.fasterxml.jackson.annotation.JsonFormat.Shape.STRING;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class XlogEvent {

    @JsonFormat(shape = STRING)
    private BigDecimal xlogEventId;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date logDate;

    @JsonFormat(shape = STRING)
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
