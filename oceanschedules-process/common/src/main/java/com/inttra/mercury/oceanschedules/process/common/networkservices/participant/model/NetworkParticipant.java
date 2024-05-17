package com.inttra.mercury.oceanschedules.process.common.networkservices.participant.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.Size;
import java.io.Serializable;
import java.util.Date;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NetworkParticipant implements Serializable {

    private int id;

    @Size(max = 35)
    private String type;

    @Size(max = 35)
    private String globalId;

    @Size(max = 70)
    private String name;

    @Size(max = 35)
    private String name1;

    @Size(max = 35)
    private String name2;

    private List<Identifier> identifier;

    @Size(max = 35)
    private String status;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date statusDateUtc;

    @Size(max = 35)
    private String statusBy;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date createdDateUtc;

    @Size(max = 35)
    private String createdBy;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date lastModifiedDateUtc;

    @Size(max = 35)
    private String lastModifiedBy;

}
