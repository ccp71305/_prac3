package com.inttra.mercury.connections.model.carrierconnections;

import com.fasterxml.jackson.annotation.JsonAnyGetter;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.annotation.JsonUnwrapped;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonPropertyOrder({
    "accountName", "companyId", "requestStatus", "companyReasons", "customerComments", "carrierComments", "lastUpdated", "daysPending", "carrierName",
        "requestProducts", "bookingNumber", "blNumber", "customerNumber", "contractNumber", "annualVolume", "govtTaxId", "address", "cityName", "postalCode",
        "subDivision", "countryName", "sharedAlias", "companyAlias", "requestorFirstName", "requestorLastName", "requestorContactNumber", "contactEmail"
})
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

    @JsonProperty("Requestor's First Name")
    private String requestorFirstName;

    @JsonProperty("Requestor's Last Name")
    private String requestorLastName;

    @JsonProperty("Requestor's Contact Number")
    private String requestorContactNumber;

    @JsonProperty("Contact Email")
    private String contactEmail;

    @JsonProperty("Reasons")
    private String companyReasons;

    @JsonProperty("Customer comments")
    private String customerComments;

    @JsonProperty("Carrier comments")
    private String carrierComments;

    @JsonUnwrapped
    private Map<String, String> customFields;

    @JsonAnyGetter
    public Map<String, String> getCustomFields() {
        return this.customFields;
    }
}
