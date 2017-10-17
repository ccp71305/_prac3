package com.inttra.mercury.cam.bookingnotice.model;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class Party {
    private String partyType;
    private String partnerAlias;
}
