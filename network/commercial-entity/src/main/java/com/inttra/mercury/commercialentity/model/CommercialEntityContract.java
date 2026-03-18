package com.inttra.mercury.commercialentity.model;

import java.util.Date;

import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.Data;
@Data
public class CommercialEntityContract {

    private Integer id;
    private String contractNumber;
    private String contractName;
    private Date startDate;
    private Date endDate;
    private String contractStatus;
    private String createdBy;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date createdOn;
    private String updatedBy;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date updatedOn;


}
