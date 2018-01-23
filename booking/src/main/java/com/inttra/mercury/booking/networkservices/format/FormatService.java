package com.inttra.mercury.booking.networkservices.format;


import com.inttra.mercury.booking.networkservices.format.model.Format;

public interface FormatService {
    String PATH_KEY = "formatServicePath";

    Format findFormat(String id);
}
