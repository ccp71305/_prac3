package com.inttra.mercury.networkparticipant.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * Represents Contact Information of a Network Participant
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties({"networkParticipantId"})
public class Contact {
    int id;

    int networkParticipantId;

    String firstName;

    String surname;

    String emailAddress;

    String primaryPhone;

    String mobilePhone;

    String fax;

    String position;

    String department;

    String preferredLanguage;

    Date lastModifiedDateUtc;

    String lastModifiedBy;
}
