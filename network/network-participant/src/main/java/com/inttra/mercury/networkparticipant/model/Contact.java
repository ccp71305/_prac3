package com.inttra.mercury.networkparticipant.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.google.common.base.Strings;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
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

    @NotBlank(message = "First name cannot be Empty")
    @Size(min = 1,max = 70,message = "First name should not be grater than 70 Character")
    String firstName;

    @NotBlank(message = "Last name cannot be Empty")
    @Size(min = 1,max = 70,message = "Last name should not be grater than 70 Character")
    String surname;

    @NotBlank(message = "Email cannot be Empty")
    @Size(min = 1,max = 256,message = "Email should not be grater than 256 Character")
    String emailAddress;

    @NotBlank(message = "Primary Phone cannot be Blank")
    @Size(max = 256,message = "PrimaryPhone Cannot be grater than 256 Character")
    String primaryPhone;

    String mobilePhone;

    @Size(max = 256,message = "Fax Cannot be grater than 256 Character")
    String fax;

    String position;

    String department;

    String preferredLanguage;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    Date lastModifiedDateUtc;

    String lastModifiedBy;

    @Override
    public String toString(){
        String fullName = Stream.of("Full Name : ",Strings.nullToEmpty(firstName),Strings.nullToEmpty(surname)," \n").filter(name-> !Strings.isNullOrEmpty(name)).collect(Collectors.joining(" "));
        String primaryContact  = Stream.of("Phone : ",Strings.nullToEmpty(primaryPhone)," \n").filter(phone->!Strings.isNullOrEmpty(phone)).collect(Collectors.joining(" "));
        String faxStr = Stream.of("Fax : ",Strings.nullToEmpty(fax)," \n").filter(phone->!Strings.isNullOrEmpty(phone)).collect(Collectors.joining(" "));
        String emailTo = Stream.of("Email : ",Strings.nullToEmpty(emailAddress)," \n").filter(phone->!Strings.isNullOrEmpty(phone)).collect(Collectors.joining(" "));

        return Stream.of(fullName,primaryContact,faxStr,emailTo)
                .filter(attribute -> !Strings.isNullOrEmpty(attribute))
                .collect(Collectors.joining(","));
    }
}
