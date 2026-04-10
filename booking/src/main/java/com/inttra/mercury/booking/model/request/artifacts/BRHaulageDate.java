package com.inttra.mercury.booking.model.request.artifacts;

import com.inttra.mercury.booking.model.Common.Artifacts.Date;
import com.inttra.mercury.booking.model.request.types.BRHaulageDateType;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class BRHaulageDate extends Date {

    private BRHaulageDateType haulageDateType;
}
