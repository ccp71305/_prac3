package com.inttra.mercury.booking.inbound.decline;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.inttra.mercury.booking.util.StringListPattern;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.Valid;
import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class WebDecline {

    @JsonIgnore
    public static final String ERROR_999990 = "999990";

    @Valid
    @StringListPattern(max = 1024 , message = ERROR_999990)
    private List<String> generalComments = new ArrayList<>();
}
