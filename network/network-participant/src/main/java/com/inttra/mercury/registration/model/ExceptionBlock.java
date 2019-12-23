package com.inttra.mercury.registration.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class ExceptionBlock {

    @JsonProperty(value = "Exception", required = true)
    private List<ExceptionType> exception = new ArrayList<>();
}
