package com.inttra.mercury.globalcompany.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class GlobalCompany {

    private int id;

    @NotNull
    @Size(max = 35)
    private String globalCompanyName;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date lastModifiedDate;

    @Size(max = 35)
    private String lastModifiedBy;

    private String companyName;

    private int companyId;

    private String address;

    private String city;

    private String country;

}
