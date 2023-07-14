package com.inttra.mercury.booking.outbound.custom.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class SpecialCharCustomization {
    
    String fromSpecialChar;

    String toChar;
}
