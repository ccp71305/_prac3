package com.inttra.mercury.networkparticipant.persistence.inttra.model;

import lombok.Builder;
import lombok.Data;
import org.hibernate.validator.constraints.NotEmpty;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Data
@Builder
public class ESRequestForAccessContact {
    @NotNull
    private Long requestForAccessId;

    @NotNull
    private Long contactId;

    @NotEmpty
    @Size(max = 80)
    private String firstName;

    @NotEmpty
    @Size(max = 80)
    private String lastName;

    @Size(max = 80)
    private String address1;

    @Size(max = 80)
    private String address2;

    @Size(max = 80)
    private String address3;

    @Size(max = 80)
    private String email;

    @Size(max = 50)
    private String city;

    @Size(max = 50)
    private String country;

    @Size(max =30)
    private String zip;

    @NotEmpty
    @Size(max = 40)
    private String phone;

    @NotEmpty
    @Size(max = 40)
    private String fax;

    @Size(max = 20)
    private String department;

    @Size(max = 20)
    private String position;

    @Size(max = 20)
    private String mobile;
}
