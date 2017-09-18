package com.inttra.mercury.cam.config;


import com.inttra.mercury.config.ApplicationConfiguration;
import lombok.Getter;
import lombok.Setter;

import javax.validation.Valid;

public class ContainerAllocationConfig extends ApplicationConfiguration {


    @Valid
    @Getter
    @Setter
    private String dynamoDBPrefix;

}
