package com.inttra.mercury.reportbridge.booking.persistence.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class BookingParty {
    private long partyId;
    private long versionId;
    private String partyType;
    private String inttraCompanyId;
    private String name;
    private String scac;
    private String cityname;
    private String subdivision;
    private String countryName;
}
