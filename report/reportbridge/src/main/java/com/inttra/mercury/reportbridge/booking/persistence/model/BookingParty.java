package com.inttra.mercury.reportbridge.booking.persistence.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class BookingParty {
    private long partyId;
    private long versionId;
    private Date partitionDate;
    private String partyType;
    private String inttraCompanyId;
    private String name;
    private String scac;
    private String cityName;
    private String subDivision;
    private String countryName;
    private String countryCode;
    private String bookingId;
}
