package com.inttra.mercury.networkparticipant.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import jakarta.validation.constraints.Size;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InttraAddress {

    private Long addressId;
    @Size(max=40,message = "AddressLine1 size must be between 1 and 40")
    private String addressLine1;
    @Size(max=40,message = "AddressLine2 size must be between 0 and 40")
    private String addressLine2;
    @Size(max=40,message = "AddressLine3 size must be between 0 and 40")
    private String addressLine3;
    private String country;
    private String state;
    private String city;
    @Size(max=40,message = "Postal Code size must be between 1 and 17")
    private String postalCode;
    private Integer geoArea;

}
