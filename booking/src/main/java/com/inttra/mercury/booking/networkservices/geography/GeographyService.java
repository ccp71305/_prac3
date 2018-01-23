package com.inttra.mercury.booking.networkservices.geography;


import com.inttra.mercury.booking.networkservices.geography.model.Geography;

import java.util.List;
import java.util.Optional;

public interface GeographyService {
    String PATH_KEY = "geographyServicePath";

    Optional<Geography> getByLocationCode(String code);

    List<Geography> getByLocationCodes(List<String> codes);

}
