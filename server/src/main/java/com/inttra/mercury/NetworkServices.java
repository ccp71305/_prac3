package com.inttra.mercury;

import com.codahale.metrics.health.HealthCheck;
import com.google.inject.*;
import com.inttra.mercury.config.NetworkServicesConfiguration;
import com.inttra.mercury.geography.persistence.mapper.aurora.CountryMapper;
import com.inttra.mercury.geography.persistence.mapper.aurora.LocationMapper;
import com.inttra.mercury.geography.persistence.mapper.aurora.SubdivisionMapper;
import com.inttra.mercury.geography.resources.CountryResource;
import com.inttra.mercury.geography.resources.LocationResource;
import com.inttra.mercury.geography.resources.SubdivisionResource;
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
import com.inttra.mercury.resources.NetworkServicesResource;
import io.dropwizard.setup.Environment;
import org.apache.ibatis.transaction.jdbc.JdbcTransactionFactory;
import org.mybatis.guice.datasource.helper.JdbcHelper;

import javax.sql.DataSource;
import java.util.*;

/**
 * Represents a DropWizard web service that operates on
 * {@link NetworkParticipant} resources.
 */
public class NetworkServices extends InttraServer<NetworkServicesConfiguration> {

    /**
     * Main entry point to the service application.
     *
     * @param args program argument, passed along as-is to the service.
     * @throws Exception if something goes wrong.
     */
    public static void main(final String[] args) throws Exception {
        new NetworkServices().run(args);
    }

    /**
     * Starts the instance of the service.
     *
     * @param configuration Unused.
     * @param environment Operating environment in which the jersey web service is registered.
     * @throws Exception if something goes wrong.
     */
    public void run(
          NetworkServicesConfiguration configuration,
          Environment environment) throws Exception {

        setEnvironment(environment);

        List<Class<?>> myBatisMapperClasses = Arrays.asList(
              IntegrationProfileMapper.class,
              IntegrationProfileFormatMapper.class,
              NetworkParticipantMapper.class,
              CountryMapper.class,
              SubdivisionMapper.class,
              LocationMapper.class,
              FormatMapper.class);

        MyBatisConfigModule myBatisConfigModule = new MyBatisConfigModule(myBatisMapperClasses, getAuroraDataSourceProvider(configuration));

        List<Module> guiceModules = new ArrayList<>();
        guiceModules.add(myBatisConfigModule);

        registerGuiceModules(guiceModules);

        /*
         * Register Resources
         */
        List<Class> resourceList = new ArrayList<>();

        resourceList.add(NetworkServicesResource.class);
        resourceList.add(NetworkParticipantResource.class);
        resourceList.add(CountryResource.class);
        resourceList.add(SubdivisionResource.class);
        resourceList.add(LocationResource.class);
        resourceList.add(FormatResource.class);
        resourceList.add(IntegrationProfileResource.class);
        resourceList.add(IntegrationProfileFormatResource.class);

        /*
         * Register Health Checks
         */
        HashMap<String, HealthCheck> healthCheckMap = new HashMap<>();
        healthCheckMap.put("Basic functionality", new AppHealthCheck());

        registerCORSFilter();
        registerResources(resourceList);
        registerHealthChecks(healthCheckMap);
        //TODO: Persistence Health Check
    }




}
