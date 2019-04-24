package com.inttra.mercury.cam.core.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Bucket {
    private String key;
    private Long count;
}
