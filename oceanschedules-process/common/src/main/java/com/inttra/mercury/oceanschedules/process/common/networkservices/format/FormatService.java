package com.inttra.mercury.oceanschedules.process.common.networkservices.format;


import com.inttra.mercury.oceanschedules.process.common.networkservices.format.model.Format;

public interface FormatService {
    String PATH_KEY = "formatServicePath";

    Format findFormat(String id);
}
