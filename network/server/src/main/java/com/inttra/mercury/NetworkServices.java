package com.inttra.mercury;

import com.google.common.collect.Lists;
import com.google.inject.Injector;
import com.inttra.mercury.SoapSupport.AuthenicationSoapInInterceptor;
import com.inttra.mercury.SoapSupport.SoapBundle;
import com.inttra.mercury.alias.persistence.LocationAliasMapper;
import com.inttra.mercury.alias.persistence.LocationAliasReadOnlyMapper;
import com.inttra.mercury.alias.persistence.ParticipantAliasMapper;
import com.inttra.mercury.alias.persistence.ParticipantAliasReadOnlyMapper;
import com.inttra.mercury.alias.resource.LocationAliasResource;
import com.inttra.mercury.alias.resource.ParticipantAliasResource;
import com.inttra.mercury.carrierservice.persistence.CarrierServiceMapper;
import com.inttra.mercury.carrierservice.persistence.CountryToContinentMapper;
import com.inttra.mercury.carrierservice.resources.CarrierServiceAutocompleteResource;
import com.inttra.mercury.carrierservice.resources.CarrierServiceResource;
import com.inttra.mercury.carrierservice.resources.CountryContinentResource;
import com.inttra.mercury.carrierservice.resources.TradeLaneResource;
import com.inttra.mercury.compliance.resources.ComplianceResource;
import com.inttra.mercury.compliance.resources.ComplianceScreeningResource;
import com.inttra.mercury.configurationservice.persistence.aurora.UIConfigurationMapper;
import com.inttra.mercury.configurationservice.resources.UIConfigurationResource;
import com.inttra.mercury.connections.persistence.mapper.ConnectionsMapper;
import com.inttra.mercury.connections.resource.ConnectionsResource;
import com.inttra.mercury.containertype.persistence.mapper.aurora.ContainerTypeMapper;
import com.inttra.mercury.containertype.resources.ContainerTypeResource;
import com.inttra.mercury.database.MyCustomBatisModule;
import com.inttra.mercury.database.interceptor.AuroraDBLoadBalancingInterceptor;
import com.inttra.mercury.database.mapper.aurora.DatabaseHealthCheckMapper;
import com.inttra.mercury.dynamo.respository.module.DynamoDBModule;
import com.inttra.mercury.dynamodb.DynamoTableCommand;
import com.inttra.mercury.email.module.EmailSenderModule;
import com.inttra.mercury.emailservice.resource.BlacklistEmailResource;
import com.inttra.mercury.exception.InputValidationExceptionMapper;
import com.inttra.mercury.geography.persistence.mapper.aurora.CountryMapper;
import com.inttra.mercury.geography.persistence.mapper.aurora.CustomLocationMapper;
import com.inttra.mercury.geography.persistence.mapper.aurora.CustomLocationMapperReadOnly;
import com.inttra.mercury.geography.persistence.mapper.aurora.GeographyMapper;
import com.inttra.mercury.geography.persistence.mapper.aurora.LocationMapper;
import com.inttra.mercury.geography.persistence.mapper.aurora.PartnerCustomLocationMapper;
import com.inttra.mercury.geography.persistence.mapper.aurora.PartnerCustomLocationMapperReadOnly;
import com.inttra.mercury.geography.persistence.mapper.aurora.SubdivisionMapper;
import com.inttra.mercury.geography.resources.CountryResource;
import com.inttra.mercury.geography.resources.CustomLocationResource;
import com.inttra.mercury.geography.resources.GeographyResource;
import com.inttra.mercury.geography.resources.LocationResource;
import com.inttra.mercury.geography.resources.PartnerCustomLocationResource;
import com.inttra.mercury.geography.resources.SubdivisionResource;
import com.inttra.mercury.geography.services.LocalCacheModule;
import com.inttra.mercury.geography.utility.CountryMasterDataUpload;
import com.inttra.mercury.geography.utility.LocationMasterDataUpload;
import com.inttra.mercury.geography.utility.SubdivisionMasterDataUpload;
import com.inttra.mercury.globalcompany.persistence.GlobalCompanyMapper;
import com.inttra.mercury.globalcompany.persistence.GlobalCompanyReadOnlyMapper;
import com.inttra.mercury.globalcompany.persistence.InttraGlobalCompanyMapper;
import com.inttra.mercury.globalcompany.resource.GlobalCompanyResource;
import com.inttra.mercury.hscode.persistence.mapper.aurora.HSCodeMapper;
import com.inttra.mercury.hscode.resources.HSCodeResource;
import com.inttra.mercury.integrationprofile.persistence.mapper.aurora.IntegrationProfileMapper;
import com.inttra.mercury.integrationprofile.resources.IntegrationProfileResource;
import com.inttra.mercury.integrationprofileformat.persistence.mapper.aurora.IntegrationProfileFormatMapper;
import com.inttra.mercury.integrationprofileformat.resources.IntegrationProfileFormatResource;
import com.inttra.mercury.integrationprofileformat.resources.SubscriptionIPFResource;
import com.inttra.mercury.message.persistence.FormatMapper;
import com.inttra.mercury.message.resources.FormatResource;
import com.inttra.mercury.messageRegister.resources.MessageRegisterResource;
import com.inttra.mercury.module.JestModule;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.persistence.mapper.aurora.GLVParticipantMapper;
import com.inttra.mercury.networkparticipant.persistence.mapper.aurora.NetworkParticipantEntitlementsMapper;
import com.inttra.mercury.networkparticipant.persistence.mapper.aurora.NetworkParticipantMapper;
import com.inttra.mercury.networkparticipant.resources.CompanyResource;
import com.inttra.mercury.networkparticipant.resources.NetworkParticipantResource;
import com.inttra.mercury.networkparticipant.service.CompanyService;
import com.inttra.mercury.networkparticipant.service.provider.mercury.MercuryCompanyService;
import com.inttra.mercury.optionalvalidations.resource.OptionalValidationResource;
import com.inttra.mercury.packagetype.persistence.mapper.aurora.PackageTypeMapper;
import com.inttra.mercury.packagetype.resources.PackageTypeResource;
import com.inttra.mercury.partnerships.persistence.mapper.PartnershipMapper;
import com.inttra.mercury.partnerships.resource.PartnershipResource;
import com.inttra.mercury.registration.persistence.inttra.mapper.oracle.InttraCompanyMapper;
import com.inttra.mercury.registration.persistence.inttra.mapper.oracle.InttraUserMapper;
import com.inttra.mercury.registration.persistence.mercury.mapper.aurora.RegistrationMapper;
import com.inttra.mercury.registration.resources.CompanyRegistrationServiceResource;
import com.inttra.mercury.registration.resources.RegistrationResource;
import com.inttra.mercury.registration.service.InttraCompanyService;
import com.inttra.mercury.registration.service.MercuryCompanyAdapter;
import com.inttra.mercury.statuseventcode.persistence.mapper.aurora.StatusEventCodeMapper;
import com.inttra.mercury.statuseventcode.resource.StatusEventCodeResource;
import com.inttra.mercury.subscriptions.resources.SubscriptionsResource;
import com.inttra.mercury.txtracking.resources.TxTrackingResource;
import com.inttra.mercury.ums.resources.UMSServiceResource;
import com.inttra.mercury.user.persistence.mercury.LegacyUserMapper;
import com.inttra.mercury.user.persistence.mercury.LegacyUserReadOnlyMapper;
import com.inttra.mercury.user.persistence.mercury.UserMapper;
import com.inttra.mercury.user.resources.UserResource;
import com.inttra.mercury.user.service.InttraUserService;
import com.inttra.mercury.user.service.MercuryUserService;
import com.inttra.mercury.user.service.UserService;
import com.inttra.mercury.users.persistence.UserReadOnlyMapper;
import com.inttra.mercury.users.resources.UserServiceResource;
import com.inttra.mercury.xlog.persistence.mapper.XlogMapper;
import com.inttra.mercury.xlog.resources.XlogServiceResource;
import com.inttra.mercury.xlog.service.XlogService;
import io.dropwizard.servlets.tasks.Task;
import org.apache.cxf.interceptor.Interceptor;
import org.mybatis.guice.datasource.helper.JdbcHelper;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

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
        List<Class<?>> myBatisMapperClasses = new ArrayList<>(Arrays.asList(
                DatabaseHealthCheckMapper.class,
                IntegrationProfileMapper.class,
                IntegrationProfileFormatMapper.class,
                CountryMapper.class,
                SubdivisionMapper.class,
                LocationMapper.class,
                CustomLocationMapperReadOnly.class,
                PartnerCustomLocationMapperReadOnly.class,
                GeographyMapper.class,
                FormatMapper.class,
                UIConfigurationMapper.class,
                LocationAliasReadOnlyMapper.class,
                ParticipantAliasReadOnlyMapper.class,
                ConnectionsMapper.class,
                CarrierServiceMapper.class,
                CountryToContinentMapper.class,
                ContainerTypeMapper.class,
                PackageTypeMapper.class,
                PartnershipMapper.class,
                HSCodeMapper.class,
                GLVParticipantMapper.class,
                UserReadOnlyMapper.class,
                GlobalCompanyReadOnlyMapper.class,
                com.inttra.mercury.user.persistence.mercury.UserReadOnlyMapper.class,
                StatusEventCodeMapper.class));

        List<Class<?>> myBatisMappersWithOutLoadBalancing = Arrays.asList(ParticipantAliasMapper.class,
                CustomLocationMapper.class,
                PartnerCustomLocationMapper.class,
                LocationAliasMapper.class,
                RegistrationMapper.class,
                GlobalCompanyMapper.class,
                NetworkParticipantMapper.class,
                NetworkParticipantEntitlementsMapper.class,
                LegacyUserMapper.class,
                LegacyUserReadOnlyMapper.class,
                UserMapper.class);

        // Add mapper classes to XlogDB
        List<Class<?>> xlogDBMapperClasses = Arrays.asList(XlogMapper.class);

        // Add mapper classes to inttraDB
        List<Class<?>> inttraDBMapperClasses = Arrays.asList(InttraCompanyMapper.class,
                InttraUserMapper.class,
                InttraGlobalCompanyMapper.class,
                com.inttra.mercury.networkparticipant.persistence.inttra.mapper.oracle.InttraCompanyMapper.class,
                com.inttra.mercury.user.persistence.inttra.InttraUserMapper.class);

        List<Class<?>> resourceList = new ArrayList<>(Arrays.asList(
                NetworkParticipantResource.class,
                CountryResource.class,
                SubdivisionResource.class,
                LocationResource.class,
                CustomLocationResource.class,
                PartnerCustomLocationResource.class,
                GeographyResource.class,
                FormatResource.class,
                IntegrationProfileResource.class,
                IntegrationProfileFormatResource.class,
                SubscriptionsResource.class,
                TxTrackingResource.class,
                MessageRegisterResource.class,
                UIConfigurationResource.class,
                LocationAliasResource.class,
                ParticipantAliasResource.class,
                ConnectionsResource.class,
                CarrierServiceResource.class,
                CarrierServiceAutocompleteResource.class,
                ContainerTypeResource.class,
                TradeLaneResource.class,
                CountryContinentResource.class,
                PackageTypeResource.class,
                PartnershipResource.class,
                HSCodeResource.class,
                BlacklistEmailResource.class,
                SubscriptionIPFResource.class,
                OptionalValidationResource.class,
                UMSServiceResource.class,
                XlogServiceResource.class,
                RegistrationResource.class,
                UserServiceResource.class,
                GlobalCompanyResource.class,
                UserResource.class,
                ComplianceScreeningResource.class,
                CompanyResource.class,
                StatusEventCodeResource.class));

        List<Task> taskList = new ArrayList<>(Arrays.asList(
                new CountryMasterDataUpload(),
                new SubdivisionMasterDataUpload(),
                new LocationMasterDataUpload()));

        SoapBundle soapBundle = new SoapBundle();

        Collection myBatisInterceptorCollection = Arrays.asList(AuroraDBLoadBalancingInterceptor.class);

        List<Class<?>> soapServiceResourceList = Arrays.asList(CompanyRegistrationServiceResource.class, ComplianceResource.class);

        List<Class<?>> transactionalServicesForMercuryDB = Arrays.asList(MercuryCompanyAdapter.class,
                                                                        CompanyService.class,
                                                                        MercuryCompanyService.class,
                                                                        MercuryUserService.class);

        List<Class<?>> transactionalServiceForInttraDB = Arrays.asList(InttraCompanyService.class,
                com.inttra.mercury.networkparticipant.service.provider.inttra.InttraCompanyService.class,
                UserService.class, InttraUserService.class);

        List<String> emailTemplatesList = new ArrayList<>();
        emailTemplatesList.addAll(UserService.EMAIL_TEMPLATE_LIST);

        InttraServer<NetworkServicesConfig> server = InttraServer.<NetworkServicesConfig>builder()
                .configurationClass(NetworkServicesConfig.class)
                .command(new DynamoTableCommand())
                .resources(resourceList)
                .tasks(taskList)
                .moduleGenerator((c, e) -> new LocalCacheModule(c.getCustomLocationCacheConfig(),e))
                .moduleGenerator(JestModule::generator)
                // With loadbalancing
                .moduleGenerator((c, e) -> MyCustomBatisModule.builder()
                        .name("mySql-network")
                        .jdbcHelper(JdbcHelper.MySQL)
                        .dataSourceFactory(c.getDataSourceFactory())
                        .environment(e)
                        .mybatisMapperClasses(myBatisMapperClasses)
                        .interceptors(myBatisInterceptorCollection)
                        .build())
                // Without loadbalancing
                .moduleGenerator((c, e) -> MyCustomBatisModule.builder()
                        .name("mySql-network-wo-lb")
                        .jdbcHelper(JdbcHelper.MySQL)
                        .dataSourceFactory(c.getDataSourceFactory())
                        .environment(e)
                        .mybatisMapperClasses(myBatisMappersWithOutLoadBalancing)
                        .transactionalServiceClasses(transactionalServicesForMercuryDB)
                        .build())
                .moduleGenerator((c, e) -> MyCustomBatisModule.builder()
                        .name("oracle-xlog")
                        .jdbcHelper(JdbcHelper.Oracle_Service)
                        .dataSourceFactory(c.getXlogDatabase())
                        .environment(e)
                        .mybatisMapperClasses(xlogDBMapperClasses)
                        .transactionalServiceClasses(Collections.singletonList(XlogService.class))
                        .build())

                .moduleGenerator((c, e) -> MyCustomBatisModule.builder()
                        .name("oracle-inttradb")
                        .jdbcHelper(JdbcHelper.Oracle_Service)
                        .dataSourceFactory(c.getInttraDatabase())
                        .environment(e)
                        .mybatisMapperClasses(inttraDBMapperClasses)
                        .transactionalServiceClasses(transactionalServiceForInttraDB)
                        .build())

                .moduleGenerator((c, e) -> new DynamoDBModule(c.getDynamoDbConfig(), e))
                .moduleGenerator((c, e) -> new EmailSenderModule(null, e))
                .moduleGenerator((c, e) -> new EmailLoaderModule(emailTemplatesList))
                .moduleGenerator((c, e) -> new TxTrackingModule(c))
                .moduleGenerator((c, e) -> new ServiceDefinitionModule(c,e))
                .moduleGenerator((c, e) -> new SubscriptionModule(c))
                .exceptionMappers(Lists.newArrayList(new InputValidationExceptionMapper()))
                .bundle(soapBundle)
                .build();

        server.run(args);

        /**
         * Publishing soap end point happens after Inttraserver is started.
         */
        Injector injector = server.getInjector();
        if(injector != null) {
            Interceptor messageInInterceptor = injector.getInstance(AuthenicationSoapInInterceptor.class);
            for (Class<?> soapServiceResource : soapServiceResourceList) {
                Object soapServiceImplInstance = injector.getInstance(soapServiceResource);
                soapBundle.publishEndpoint(soapServiceImplInstance, messageInInterceptor);
            }
        }

    }
}
