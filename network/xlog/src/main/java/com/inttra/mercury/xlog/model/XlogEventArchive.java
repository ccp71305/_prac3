package com.inttra.mercury.xlog.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.Size;
import java.math.BigDecimal;
import java.util.Date;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class XlogEventArchive {

    @JsonSerialize(using = BigDecimalSerializer.class)
    private BigDecimal xlogEventArchiveId;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date xlogDate;

    @JsonSerialize(using = BigDecimalSerializer.class)
    private BigDecimal xlogId;
    private Integer xlogEventTypeId;

    @JsonSerialize(using = BigDecimalSerializer.class)
    private BigDecimal xlogEventId;
    private Integer xlogEventArchiveTypeId;

    @JsonSerialize(using = BigDecimalSerializer.class)
    private BigDecimal archiveId;
    private Integer archiveSize;

    @Size(max = 255)
    private String name;
}
