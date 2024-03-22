package com.inttra.mercury.networkparticipant.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.google.common.base.Strings;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.stream.Collectors;
import java.util.stream.Stream;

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

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    Date lastModifiedDateUtc;

    String lastModifiedBy;

    @Override
    public String toString(){
        String fullName = Stream.of(Strings.nullToEmpty("Full Name : "),Strings.nullToEmpty(firstName),Strings.nullToEmpty(surname),Strings.nullToEmpty(" \n")).filter(name-> !Strings.isNullOrEmpty(name)).collect(Collectors.joining(" "));
        String Primarycontact = Stream.of(Strings.nullToEmpty("Phone : "),Strings.nullToEmpty(primaryPhone),Strings.nullToEmpty(" \n")).filter(phone->!Strings.isNullOrEmpty(phone)).collect(Collectors.joining(" "));
        String fax1 = Stream.of(Strings.nullToEmpty("Fax : "),Strings.nullToEmpty(fax),Strings.nullToEmpty(" \n")).filter(phone->!Strings.isNullOrEmpty(phone)).collect(Collectors.joining(" "));
        String emailTo = Stream.of(Strings.nullToEmpty("Email : "),Strings.nullToEmpty(emailAddress),Strings.nullToEmpty(" \n")).filter(phone->!Strings.isNullOrEmpty(phone)).collect(Collectors.joining(" "));

        return Stream.of(fullName,Primarycontact,fax1,emailTo)
                .filter(attribute -> !Strings.isNullOrEmpty(attribute))
                .collect(Collectors.joining(","));
    }
}
