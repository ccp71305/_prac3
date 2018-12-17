package com.inttra.mercury.cam.redshift.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ContainerRecord {
    private String containerISOCode;
    private Integer containerCount;
}
