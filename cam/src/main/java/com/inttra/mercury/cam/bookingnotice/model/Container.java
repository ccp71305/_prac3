package com.inttra.mercury.cam.bookingnotice.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Container {
    private String containerISOCode;
    private int count;
}
