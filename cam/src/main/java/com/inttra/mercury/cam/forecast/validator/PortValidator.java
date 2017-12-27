package com.inttra.mercury.cam.forecast.validator;

import com.inttra.mercury.cam.core.model.Geography;
import com.inttra.mercury.cam.core.model.LocationFunction;

import java.util.List;

public class PortValidator {

    public boolean isSeaPort(Geography geography) {
        List<LocationFunction> functions = geography.getFunctions();

        return functions != null &&
                functions.stream()
                        .map(LocationFunction::getFunctionCode)
                        .anyMatch(LocationFunction.Code.SEAPORT::equals);

    }
}
