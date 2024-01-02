package com.inttra.mercury.xlog.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.util.Date;

import static com.fasterxml.jackson.annotation.JsonFormat.Shape.STRING;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class XlogEventArchive {

    @JsonFormat(shape =STRING)
    @NotNull
    private BigDecimal xlogEventArchiveId;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    @NotNull
    private Date xlogDate;

    @JsonFormat(shape = STRING)
    @NotNull
    private BigDecimal xlogId;

    @NotNull
    private Integer xlogEventTypeId;

    @NotNull
    @JsonFormat(shape = STRING)
    private BigDecimal xlogEventId;

    @NotNull
    private Integer xlogEventArchiveTypeId;

    @JsonFormat(shape = STRING)
    @NotNull
    private BigDecimal archiveId;

    @NotNull
    private Integer archiveSize;

    @Size(max = 255)
    private String name;
}
