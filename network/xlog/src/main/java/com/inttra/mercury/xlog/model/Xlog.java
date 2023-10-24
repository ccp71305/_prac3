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

@NoArgsConstructor
@AllArgsConstructor
@Data
@Builder
public class Xlog {

    @JsonFormat(shape = STRING)
    @NotNull
    private BigDecimal id;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    @NotNull
    private Date logDate;

    @JsonFormat(shape = STRING)
    @NotNull
    private BigDecimal overallId;

    @JsonFormat(shape = STRING)
    private BigDecimal parentId;

    @NotNull
    private Integer statusId;

    @NotNull
    private Integer typeId;

    @NotNull
    private Integer actorDirectionId;

    @NotNull
    private Integer actorId;

    @NotNull
    private Integer interfaceId;

    @NotNull
    private Integer transactionDirectionId;

    @NotNull
    private Integer serviceId;
    private Integer customerCompanyId;

    @Size(max = 80)
    private String customerCompanyName;
    @Size(max = 80)
    private String carrierCompanyName;
    private Integer carrierCompanyId;
    private Integer tpId;
    private Integer envelopeId;
    private Integer formatId;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date interfaceDate;

    @JsonFormat(shape = STRING)
    private BigDecimal revisionId;

    @JsonFormat(shape = STRING)
    private BigDecimal transactionId;

    @JsonFormat(shape = STRING)
    private BigDecimal archiveId;

    @Size(max = 255)
    private String archiveName;
    private Integer archiveSize;
    private Integer channelId;
    private Integer transactionOwnerCompanyId;

    @Size(max = 80)
    private String transactionOwnerCompanyName;

}
