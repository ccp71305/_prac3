package com.inttra.mercury.registration.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class RequestPayload {

    @JsonProperty(required = true)
    private List<ReqAccessCompany> partyGroup = new ArrayList<>();
}
