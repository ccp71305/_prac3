package com.inttra.mercury;

import com.codahale.metrics.health.HealthCheck;
import com.inttra.mercury.authentication.model.Token;
import com.inttra.mercury.authentication.persistence.mapper.aurora.ClientMapper;
import com.inttra.mercury.authentication.persistence.mapper.aurora.TokenMapper;
import com.inttra.mercury.authentication.resources.AuthenticationResource;
import com.inttra.mercury.authentication.resources.ClientResource;
import com.inttra.mercury.config.ApplicationConfiguration;
import com.inttra.mercury.geography.persistence.mapper.aurora.CountryMapper;
import com.inttra.mercury.geography.persistence.mapper.aurora.GeographyMapper;
import com.inttra.mercury.geography.persistence.mapper.aurora.LocationMapper;
import com.inttra.mercury.geography.persistence.mapper.aurora.SubdivisionMapper;
import com.inttra.mercury.geography.resources.CountryResource;
import com.inttra.mercury.geography.resources.GeographyResource;
import com.inttra.mercury.geography.resources.LocationResource;
import com.inttra.mercury.geography.resources.SubdivisionResource;
import com.inttra.mercury.geography.utility.CountryMasterDataUpload;
import com.inttra.mercury.geography.utility.LocationMasterDataUpload;
import com.inttra.mercury.geography.utility.SubdivisionMasterDataUpload;
import com.inttra.mercury.health.AppHealthCheck;
import com.inttra.mercury.integrationprofile.persistence.mapper.aurora.IntegrationProfileMapper;
import com.inttra.mercury.integrationprofile.resources.IntegrationProfileResource;
import com.inttra.mercury.integrationprofileformat.persistence.mapper.aurora.IntegrationProfileFormatMapper;
import com.inttra.mercury.integrationprofileformat.resources.IntegrationProfileFormatResource;
import com.inttra.mercury.message.persistence.FormatMapper;
import com.inttra.mercury.message.resources.FormatResource;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.persistence.mapper.aurora.NetworkParticipantMapper;
import com.inttra.mercury.networkparticipant.resources.NetworkParticipantResource;
import com.inttra.mercury.subscriptions.persistence.mapper.SubscriptionsMapper;
import com.inttra.mercury.subscriptions.resources.SubscriptionsResource;
import io.dropwizard.servlets.tasks.Task;

import java.util.*;

/**
 * Represents a DropWizard web service that operates on
 * {@link NetworkParticipant} resources.
 */
public class NetworkServices {

    /**
     * Main entry point to the service application.
     *
     * @param args program argument, passed along as-is to the service.
     * @throws Exception if something goes wrong.
     */
    public static void main(final String[] args) throws Exception {
        List<Class<?>> myBatisMapperClasses = Arrays.asList(
                IntegrationProfileMapper.class,
                IntegrationProfileFormatMapper.class,
                NetworkParticipantMapper.class,
                CountryMapper.class,
                SubdivisionMapper.class,
                LocationMapper.class,
                GeographyMapper.class,
                FormatMapper.class,
                SubscriptionsMapper.class,
                ClientMapper.class,
                TokenMapper.class);

        List<Class> resourceList = new ArrayList<>();

        resourceList.add(NetworkParticipantResource.class);
        resourceList.add(CountryResource.class);
        resourceList.add(SubdivisionResource.class);
        resourceList.add(LocationResource.class);
        resourceList.add(GeographyResource.class);
        resourceList.add(FormatResource.class);
        resourceList.add(IntegrationProfileResource.class);
        resourceList.add(IntegrationProfileFormatResource.class);
        resourceList.add(SubscriptionsResource.class);
        resourceList.add(ClientResource.class);
        resourceList.add(AuthenticationResource.class);

        HashMap<String, HealthCheck> healthCheckMap = new HashMap<>();
        healthCheckMap.put("Basic functionality", new AppHealthCheck());

        List<Task> taskList = new ArrayList<>();
        taskList.add(new CountryMasterDataUpload());
        taskList.add(new SubdivisionMasterDataUpload());
        taskList.add(new LocationMasterDataUpload());

        InttraServer<ApplicationConfiguration> server = InttraServer.<ApplicationConfiguration>builder()
                .configClass(ApplicationConfiguration.class)
                .resourceList(resourceList)
                .taskList(taskList)
                .healthCheckMap(healthCheckMap)
                .myBatisMapperClasses(myBatisMapperClasses)
                .build();

        server.run(args);
    }

}
