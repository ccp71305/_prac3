package com.inttra.mercury.cam.forecast.validator;

import com.inttra.mercury.cam.core.model.Geography;
import com.inttra.mercury.cam.core.model.LocationFunction;

public class PortValidator {

    public boolean isSeaPort(Geography geography) {
        return geography.getFunctions().stream().map(LocationFunction::getFunctionCode)
                .anyMatch(code -> code.equals(LocationFunction.Code.SEAPORT));
    }
}
