package com.inttra.mercury.cam.config;


import com.inttra.mercury.config.ApplicationConfiguration;
import io.dropwizard.db.DataSourceFactory;
import lombok.Getter;
import lombok.Setter;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.util.List;

@Getter
@Setter
public class ContainerAllocationConfig extends ApplicationConfiguration {

    @Valid
    private String dynamoDBPrefix;

    @Valid
    private DataSourceFactory redshiftDataSource;

    @Valid
    private DataSourceFactory auditDataSource;

    @Valid
    private BookingNoticePollerConfig bookingNoticePollerConfig;

    @NotNull
    private List<Integer> parentCompanyInttraIds;

}
