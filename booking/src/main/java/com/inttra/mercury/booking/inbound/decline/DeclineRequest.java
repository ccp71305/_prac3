package com.inttra.mercury.booking.inbound.decline;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Size;
import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class DeclineRequest {

    @JsonIgnore
    public static final String ERROR_999990 = "999990";

    @Valid
    @Size(max = 1024 , message = ERROR_999990)
    private String generalComments = null;
}
