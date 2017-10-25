package com.inttra.mercury.cam.redshift.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PartyRecord {
    private Integer partyTypeId;
    private Integer companyId;
    private String companyName;
}
