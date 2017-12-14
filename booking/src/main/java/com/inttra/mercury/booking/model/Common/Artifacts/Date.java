package com.inttra.mercury.booking.model.Common.Artifacts;

import com.inttra.mercury.booking.model.Common.Types.DateFormat;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class Date {

    private String dateValue;

    private DateFormat dateFormat;

}
