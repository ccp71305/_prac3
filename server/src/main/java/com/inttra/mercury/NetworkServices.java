package com.inttra.mercury;

import com.google.inject.Guice;
import com.google.inject.Injector;
import com.google.inject.Scopes;
import com.inttra.mercury.config.NetworkServicesConfiguration;
import com.inttra.mercury.connectors.db.ITransact;
import com.inttra.mercury.geography.persistence.mapper.aurora.CountryMapper;
import com.inttra.mercury.geography.persistence.mapper.aurora.LocationMapper;
import com.inttra.mercury.geography.persistence.mapper.aurora.SubdivisionMapper;
import com.inttra.mercury.health.AppHealthCheck;
import com.inttra.mercury.health.PersistenceDBHealthCheck;
import com.inttra.mercury.integrationprofile.resources.IntegrationProfileResource;
import com.inttra.mercury.integrationprofileformat.resources.IntegrationProfileFormatResource;
import com.inttra.mercury.message.resources.FormatResource;
import com.inttra.mercury.integrationprofileformat.persistence.mapper.aurora.IntegrationProfileFormatMapper;
import com.inttra.mercury.integrationprofile.persistence.mapper.aurora.IntegrationProfileMapper;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.persistence.mapper.aurora.NetworkParticipantMapper;
import com.inttra.mercury.networkparticipant.resources.NetworkParticipantResource;
import com.inttra.mercury.geography.resources.CountryResource;
import com.inttra.mercury.geography.resources.LocationResource;
import com.inttra.mercury.resources.NetworkServicesResource;
import com.inttra.mercury.geography.resources.SubdivisionResource;
import io.dropwizard.Application;
import io.dropwizard.jdbi.DBIFactory;
import io.dropwizard.setup.Environment;
import org.apache.ibatis.transaction.jdbc.JdbcTransactionFactory;
import org.eclipse.jetty.servlets.CrossOriginFilter;
import org.mybatis.guice.MyBatisModule;
import org.mybatis.guice.datasource.helper.JdbcHelper;
import org.skife.jdbi.v2.DBI;

import javax.servlet.DispatcherType;
import javax.servlet.FilterRegistration;
import javax.sql.DataSource;
import java.util.Arrays;
import java.util.EnumSet;

/**
 * Represents a DropWizard web service that operates on
 * {@link NetworkParticipant} resources.
 */
public class NetworkServices extends Application<NetworkServicesConfiguration> {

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
        final DBIFactory factory = new DBIFactory();
        final DBI dbi = factory.build(environment, configuration.getDataSourceFactory(), "mysql");

        final AuroraDataSourceProvider dataSourceProvider = new AuroraDataSourceProvider(environment,
                configuration.getDataSourceFactory(), "mysql");

        final Injector injector = Guice.createInjector(
                new AppInjector(configuration, dbi),
                new MyBatisModule() {
                    @Override
                    protected void initialize() {
                        environmentId("development");
                        install(JdbcHelper.MySQL);
                        bind(DataSource.class).toProvider(dataSourceProvider).in(Scopes.SINGLETON);
                        bindTransactionFactoryType(JdbcTransactionFactory.class);
                        addMapperClasses(Arrays.asList(
                              IntegrationProfileMapper.class,
                              IntegrationProfileFormatMapper.class,
                              NetworkParticipantMapper.class,
                              CountryMapper.class,
                              SubdivisionMapper.class,
                              LocationMapper.class
                        ));
                    }
                }
        );

        NetworkParticipantResource networkParticipantWebServiceResource = injector.getInstance(NetworkParticipantResource.class);
        NetworkServicesResource networkServicesResource = injector.getInstance(NetworkServicesResource.class);

        CountryResource countryWebServiceResource = injector.getInstance(CountryResource.class);
        LocationResource locationWebServiceResource = injector.getInstance(LocationResource.class);
        SubdivisionResource subdivisionWebServiceResource = injector.getInstance(SubdivisionResource.class);

        FormatResource formatResource = injector.getInstance(FormatResource.class);

        IntegrationProfileResource integrationProfileResource = injector.getInstance(IntegrationProfileResource.class);
        IntegrationProfileFormatResource integrationProfileFormatResource = injector.getInstance(IntegrationProfileFormatResource.class);

        FilterRegistration.Dynamic filter = environment.servlets().addFilter("CORSFilter", CrossOriginFilter.class);
        filter.addMappingForUrlPatterns(EnumSet.of(DispatcherType.REQUEST), false, environment.getApplicationContext().getContextPath() + "*");
        filter.setInitParameter("allowedOrigins", "*");
        filter.setInitParameter("allowedHeaders", "X-Requested-With,Content-Type,Accept,Origin");
        filter.setInitParameter("allowedMethods", "OPTIONS,GET,PUT,POST,DELETE,HEAD");

        environment.jersey().register(networkServicesResource);
        environment.jersey().register(networkParticipantWebServiceResource);

        environment.jersey().register(countryWebServiceResource);
        environment.jersey().register(locationWebServiceResource);
        environment.jersey().register(subdivisionWebServiceResource);
        environment.jersey().register(formatResource);

        environment.jersey().register(integrationProfileResource);
        environment.jersey().register(integrationProfileFormatResource);

        ITransact dbTransaction = injector.getInstance(ITransact.class);

        environment.healthChecks().register("Basic functionality", new AppHealthCheck());
        environment.healthChecks().register("Persistence DB connectivity", new PersistenceDBHealthCheck(dbTransaction));

    }
}
