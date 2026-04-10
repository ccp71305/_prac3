package com.inttra.mercury.booking.inbound.confirmation.artifacts;

import com.inttra.mercury.booking.model.Common.Artifacts.Date;
import com.inttra.mercury.booking.inbound.confirmation.types.BCHaulageDateType;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class BCHaulageDate extends Date {
    private BCHaulageDateType haulageDateType;
}
