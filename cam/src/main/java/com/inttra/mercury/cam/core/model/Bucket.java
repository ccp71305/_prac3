package com.inttra.mercury.cam.core.model;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class Bucket {
    private final String key;
    private final Long count;
}
