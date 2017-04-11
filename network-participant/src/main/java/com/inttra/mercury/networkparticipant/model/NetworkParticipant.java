package com.inttra.mercury.networkparticipant.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.inttra.mercury.model.Identifier;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.Size;
import java.util.Date;


/**
 * NetworkParticipant
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class NetworkParticipant {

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

    private Address address;

    private Identifier<NetworkParticipantIdentifierType> identifier;

    @Size(max = 35)
    private String status;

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
