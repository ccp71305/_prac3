package com.inttra.mercury.cam.core.service.external;

import com.inttra.mercury.cam.core.model.Seaport;
import org.apache.commons.lang3.StringUtils;

public class GeographyFormatter {
    private final Seaport seaport;

    public GeographyFormatter(Seaport seaport) {
        this.seaport = seaport;
    }

    public String getFormattedName() {
        String locationName = seaport.getLocationName();
        String subdivisionName = seaport.getSubdivisionName();
        String countryName = seaport.getCountryName();
        String unlocCode = seaport.getUnlocCode();
        return (StringUtils.isNotBlank(locationName) ? locationName.trim() : "")
                + (StringUtils.isNotBlank(subdivisionName) ? ", " + subdivisionName.trim() : "")
                + (StringUtils.isNotBlank(countryName) ? ", " + countryName.trim() : "")
                + (StringUtils.isNotBlank(unlocCode) ? " (" + unlocCode.trim() + ")" : "");
    }
}
