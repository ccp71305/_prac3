package com.inttra.mercury.connections.model.carrierconnections;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class CarrierConnectionRequestExport {
    @JsonProperty("Account Name")
    private String accountName;

    @JsonProperty("Company ID")
    private Integer companyId;

    @JsonProperty("Request Status")
    private String requestStatus;

    @JsonProperty("Last Updated")
    @JsonFormat(pattern = "MM/dd/yyyy HH:mm:ss", timezone = "UTC")
    private Date lastUpdated;

    @JsonProperty("Days Pending")
    private Long daysPending;

    @JsonProperty("Govt TaxID")
    private String govtTaxId;

    @JsonProperty("Country Name")
    private String countryName;

    @JsonProperty("State/Province")
    private String subDivision;

    @JsonProperty("Address")
    private String address;

    @JsonProperty("City")
    private String cityName;

    @JsonProperty("Postal Code")
    private String postalCode;

    @JsonProperty("Carrier")
    private String carrierName;

    @JsonProperty("Requested Products")
    private List<String> requestProducts;

    @JsonProperty("Booking Number")
    private String bookingNumber;

    @JsonProperty("B/L Number")
    private String blNumber;

    @JsonProperty("Customer Number")
    private String customerNumber;

    @JsonProperty("Contract Number")
    private String contractNumber;

    @JsonProperty("TEU Volume")
    private String annualVolume;

    @JsonProperty("Shared Alias")
    private String sharedAlias;

    @JsonProperty("Company Alias")
    private String companyAlias;

    @JsonProperty("Contact Email")
    private String contactEmail;
}
