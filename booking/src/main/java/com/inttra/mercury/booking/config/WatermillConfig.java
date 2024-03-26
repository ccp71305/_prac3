package com.inttra.mercury.booking.config;

import lombok.Data;
import org.hibernate.validator.constraints.NotEmpty;

import javax.validation.constraints.NotNull;

@Data
public class WatermillConfig {


    @NotNull
    @NotEmpty
    private String   aperakWatermillSQS;


}
