package com.inttra.mercury.cam.bookingNotice.model;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class Party {
    private String partyType;
    private String partnerAlias;
}
