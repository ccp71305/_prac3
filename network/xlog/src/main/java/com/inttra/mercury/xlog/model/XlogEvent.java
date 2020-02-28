package com.inttra.mercury.xlog.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

import static com.fasterxml.jackson.annotation.JsonFormat.Shape.STRING;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class XlogEvent {

    @JsonFormat(shape = STRING)
    @NotNull
    private BigDecimal xlogEventId;

    @NotNull
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date logDate;

    @NotNull
    @JsonFormat(shape = STRING)
    private BigDecimal xlogId;

    @NotNull
    private Integer eventTypeId;

    @NotNull
    private Integer eventStatusId;

    @NotNull
    private Integer detailCount;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    @NotNull
    private Date startDate;

    @NotNull
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date endDate;

    private List<XlogEventDetail> xlogEventDetailList;
    private List<XlogEventArchive> xlogEventArchiveList;
    private List<XlogEventAttribute> xlogEventAttributeList;

}
