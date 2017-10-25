package com.inttra.mercury.cam.bookingnotice.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Reference {
    private String type;
    private String value;
}
