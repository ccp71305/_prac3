package com.inttra.inttra.xlog.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@Data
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
    private String customerCompanyName;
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
    private String archiveName;
    private Integer archiveSize;
    private Integer channelId;
    private Integer transactionOwnerCompanyId;
    private String transactionOwnerCompanyName;


    // Other fields.
    private XlogStatus xlogStatus = XlogStatus.Processing; // Default value
    private XlogEventStatus xlogEventHighestStatus = XlogEventStatus.Success; // default value.

    private List<XlogEntity> xlogEntityList;
    private List<XlogAttribute> xlogAttributeList;
    private List<XlogEvent> xlogEventList;
    private XlogTransaction xlogTransaction;
    private XlogRevision xlogRevision;

}
