package com.inttra.mercury.commercialentity.model;

import java.util.Date;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;

import lombok.Data;
@Data
public class CommercialEntity {

    private Integer id;
    private String companyLegalName;
    private String enterpriseId;
    private String taxId;
    private String status;
    private String additionalInfo;
    private String createdBy;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date createdOn;
    private String updatedBy;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date updatedOn;
    private List<CommercialEntityAddress> addresses;
    private List<CommercialEntityContact> contacts;
    private List<NetworkParticipant> networkParticipants;
    private List<CommercialEntityContract> contracts;

    
}
