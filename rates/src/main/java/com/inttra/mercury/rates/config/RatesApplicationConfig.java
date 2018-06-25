package com.inttra.mercury.rates.config;

import com.inttra.mercury.config.ApplicationConfiguration;
import io.dropwizard.db.DataSourceFactory;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.validator.constraints.NotBlank;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.util.List;

@Getter
@Setter
public class RatesApplicationConfig extends ApplicationConfiguration{


    @NotBlank
    private String dynamoDBPrefix;
}
