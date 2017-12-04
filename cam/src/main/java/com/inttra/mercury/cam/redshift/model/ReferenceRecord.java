package com.inttra.mercury.cam.redshift.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ReferenceRecord {
    private String referenceNumber;
    private Integer referenceTypeId;
    private String referenceTypeDescription;
}
