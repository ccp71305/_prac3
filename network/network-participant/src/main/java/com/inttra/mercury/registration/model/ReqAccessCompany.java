package com.inttra.mercury.registration.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.NotEmpty;
import org.joda.time.DateTime;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
@XmlAccessorType(XmlAccessType.FIELD)
@NoArgsConstructor
public class ReqAccessCompany {

    @XmlElement(required = true)
    @NotEmpty(message = "ExternalReferenceId is empty or null.")
    private String externalReferenceId;

    @XmlElement(required = true)
    @NotEmpty(message = "Sales force Account Creation Status is required")
    @AcceptedValues(acceptedValues = {"Successfully created", "Rejected"}, message = "Sales force Account Creation Status value can be either 'Successfully created' or 'Rejected' only")
    private String salesForceAccountCreationStatus;

    @XmlElement(required = true)
    @NotEmpty(message = "CompanyName is required.")
    private String companyName;

    @XmlElement(required = true)
    @NotEmpty(message = "Primary Business Function is required.")
    private String primaryBusinessFunction;

    private String governmentId;

    @XmlElement(required = true)
    @NotNull(message = "Address group is required")
    @Valid
    private RegAccessAddress addressInformation;

    @XmlElement(required = true)
    @NotNull(message = "Contact group is required")
    @Valid
    private RegAccessContact contactInformation;

    @XmlElement(required = true)
    @NotNull(message = "Date Or Time is required.")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private DateTime dateOrTime;

    private String carrier;

    @XmlElement(required = true)
    @NotEmpty(message = "Approve inttra UserName is required")
    private String approveINTTRAUserName;

    private Long approverId;
}

