package com.inttra.mercury.cam.bookingNotice.model;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class Container {
    private String containerISOCode;
    private int count;
}
