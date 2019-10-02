package com.inttra.mercury.booking.model;

import com.fasterxml.jackson.annotation.JsonIgnore;

public interface SOContract {
    @JsonIgnore
    String getXmlPayload();
}