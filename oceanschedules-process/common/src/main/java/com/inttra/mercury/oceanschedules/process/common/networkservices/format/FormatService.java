package com.inttra.mercury.oceanschedules.process.common.networkservices.format;


import com.inttra.mercury.oceanschedules.process.common.networkservices.format.model.Format;

import java.util.Optional;

public interface FormatService {
    Optional<Format> findFormat(String id);
}
