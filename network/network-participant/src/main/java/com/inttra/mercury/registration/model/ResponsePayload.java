package com.inttra.mercury.registration.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class ResponsePayload {

    @JsonProperty(value = "ReqAccessResult")
    private List<ReqAccessResult> reqAccessResult = new ArrayList<>();

}
