package com.inttra.mercury.booking.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Size;

@Data
@AllArgsConstructor
@NoArgsConstructor

@JsonIgnoreProperties(ignoreUnknown = true)
public class CancelRequest {

    @JsonIgnore
    public static final String ERROR_999990 = "999990";

    @JsonProperty
    @Valid
    @Size(max = 1024 , message = ERROR_999990)
    private String generalComments = null;
}
