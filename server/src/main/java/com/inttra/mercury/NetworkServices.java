package com.inttra.mercury;

import com.codahale.metrics.health.HealthCheck;
import com.inttra.mercury.auth.persistence.mapper.aurora.ClientMapper;
import com.inttra.mercury.auth.persistence.mapper.aurora.TokenMapper;
import com.inttra.mercury.auth.resources.AuthResource;
import com.inttra.mercury.auth.resources.ClientResource;
import com.inttra.mercury.database.mapper.aurora.DatabaseHealthCheckMapper;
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
import com.inttra.mercury.health.DatabaseHealthCheck;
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
import com.inttra.mercury.txtracking.resources.TxTrackingResource;
import io.dropwizard.servlets.tasks.Task;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;

/**
 * Represents a DropWizard web service that operates on
 * {@link NetworkParticipant} resources.
 */
public class NetworkServices {

    public static final String HEALTH_CHECK_BASIC_FUNCTIONALITY = "Basic functionality";
    public static final String DATABASE_HEALTH_CHECK = "Database Health Check";

    /**
     * Main entry point to the service application.
     *
     * @param args program argument, passed along as-is to the service.
     * @throws Exception if something goes wrong.
     */
    public static void main(final String[] args) throws Exception {
        List<Class<?>> myBatisMapperClasses = Arrays.asList(
                DatabaseHealthCheckMapper.class,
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
        resourceList.add(AuthResource.class);
        resourceList.add(TxTrackingResource.class);

        HashMap<String, Class<? extends HealthCheck>> healthCheckMap = new HashMap<>();
        healthCheckMap.put(HEALTH_CHECK_BASIC_FUNCTIONALITY, AppHealthCheck.class);
        healthCheckMap.put(DATABASE_HEALTH_CHECK, DatabaseHealthCheck.class);

        List<Task> taskList = new ArrayList<>();
        taskList.add(new CountryMasterDataUpload());
        taskList.add(new SubdivisionMasterDataUpload());
        taskList.add(new LocationMasterDataUpload());

        InttraServer<NetworkServicesConfig> server = InttraServer.<NetworkServicesConfig>builder()
                .configClass(NetworkServicesConfig.class)
                .resourceList(resourceList)
                .taskList(taskList)
                .healthCheckMap(healthCheckMap)
                .myBatisMapperClasses(myBatisMapperClasses)
                .build();

        server.run(args);
    }

}