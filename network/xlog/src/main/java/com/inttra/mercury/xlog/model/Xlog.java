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

@NoArgsConstructor
@AllArgsConstructor
@Data
@Builder
public class Xlog {

    @JsonSerialize(using = BigDecimalSerializer.class)
    private BigDecimal id;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date logDate;

    @JsonSerialize(using = BigDecimalSerializer.class)
    private BigDecimal overallId;

    @JsonSerialize(using = BigDecimalSerializer.class)
    private BigDecimal parentId;
    private Integer statusId;
    private Integer typeId;
    private Integer actorDirectionId;
    private Integer actorId;
    private Integer interfaceId;
    private Integer transactionDirectionId;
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

    @JsonSerialize(using = BigDecimalSerializer.class)
    private BigDecimal revisionId;

    @JsonSerialize(using = BigDecimalSerializer.class)
    private BigDecimal transactionId;

    @JsonSerialize(using = BigDecimalSerializer.class)
    private BigDecimal archiveId;

    @Size(max = 255)
    private String archiveName;
    private Integer archiveSize;
    private Integer channelId;
    private Integer transactionOwnerCompanyId;

    @Size(max = 80)
    private String transactionOwnerCompanyName;

}
