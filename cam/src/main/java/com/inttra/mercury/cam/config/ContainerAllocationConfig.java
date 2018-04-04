package com.inttra.mercury.cam.config;


import com.amazonaws.client.builder.AwsClientBuilder;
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
public class ContainerAllocationConfig extends ApplicationConfiguration {

    @NotBlank
    private String dynamoDBPrefix;

    /**
     * AWS services endpoint configuration.
     */
    private String serviceEndpoint;
    private String signingRegion;

    @Valid
    private DataSourceFactory redshiftDataSource;

    @Valid
    private DataSourceFactory auditDataSource;

    @Valid
    private BookingNoticePollerConfig bookingNoticePollerConfig;

    @NotNull
    private List<Integer> parentCompanyInttraIds;

    @NotNull
    private ElasticSearchConfig elasticSearchServiceConfig;
}
