package com.inttra.mercury.cam.bookingnotice.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Party {
    private String partyType;
    private String partyName;
    private Integer inttraCompanyId;
}
