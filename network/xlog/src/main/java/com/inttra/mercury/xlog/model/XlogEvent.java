package com.inttra.mercury.xlog.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static com.fasterxml.jackson.annotation.JsonFormat.Shape.STRING;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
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


    @JsonIgnore
    public void addXlogEventDetail(XlogEventDetail xlogEventDetail) {
        if (xlogEventDetailList == null) {
            xlogEventDetailList = new ArrayList<>();
        }
        xlogEventDetailList.add(xlogEventDetail);
    }

    @JsonIgnore
    public void addXlogEventArchive(XlogEventArchive xlogEventArchive) {
        if (xlogEventArchiveList == null) {
            xlogEventArchiveList = new ArrayList<>();
        }
        xlogEventArchiveList.add(xlogEventArchive);
    }

    @JsonIgnore
    public void addXlogEventAttribute(XlogEventAttribute xlogEventAttribute) {
        if (xlogEventAttributeList == null) {
            xlogEventAttributeList = new ArrayList<>();
        }
        xlogEventAttributeList.add(xlogEventAttribute);
    }

}
