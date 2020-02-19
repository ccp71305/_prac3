package com.inttra.mercury.xlog.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.Size;
import java.math.BigDecimal;
import java.util.Date;

import static com.fasterxml.jackson.annotation.JsonFormat.Shape.STRING;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class XlogEventArchive {

    @JsonFormat(shape =STRING)
    private BigDecimal xlogEventArchiveId;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date xlogDate;

    @JsonFormat(shape = STRING)
    private BigDecimal xlogId;
    private Integer xlogEventTypeId;

    @JsonFormat(shape = STRING)
    private BigDecimal xlogEventId;
    private Integer xlogEventArchiveTypeId;

    @JsonFormat(shape = STRING)
    private BigDecimal archiveId;
    private Integer archiveSize;

    @Size(max = 255)
    private String name;
}
