package com.inttra.mercury;

import com.inttra.mercury.alias.persistence.LocationAliasInttraMapper;
import com.inttra.mercury.alias.persistence.LocationAliasMapper;
import com.inttra.mercury.alias.persistence.LocationAliasReadOnlyMapper;
import com.inttra.mercury.alias.persistence.ParticipantAliasInttraMapper;
import com.inttra.mercury.alias.persistence.ParticipantAliasMapper;
import com.inttra.mercury.alias.persistence.ParticipantAliasReadOnlyMapper;
import com.inttra.mercury.alias.persistence.SharedAliasInttraMapper;
import com.inttra.mercury.alias.resource.LocationAliasResource;
import com.inttra.mercury.alias.resource.ParticipantAliasResource;
import com.inttra.mercury.alias.service.LocationAliasInttraService;
import com.inttra.mercury.alias.service.LocationAliasMercuryService;
import com.inttra.mercury.alias.service.LocationAliasService;
import com.inttra.mercury.alias.service.ParticipantAliasInttraService;
import com.inttra.mercury.alias.service.ParticipantAliasMercuryService;
import com.inttra.mercury.alias.service.ParticipantAliasService;
import com.inttra.mercury.alliancepartner.persistance.AlliancePartnerImportFileMapper;
import com.inttra.mercury.alliancepartner.persistance.AlliancePartnerMapper;
import com.inttra.mercury.alliancepartner.persistance.AlliancePartnerStagingDetailMapper;
import com.inttra.mercury.alliancepartner.resources.AlliancePartnerImportResource;
import com.inttra.mercury.alliancepartner.resources.AlliancePartnerResource;
import com.inttra.mercury.alliancepartner.services.AlliancePartnerImportService;
import com.inttra.mercury.alliancepartner.services.AlliancePartnerService;
import com.inttra.mercury.audittrail.persistance.mapper.AuditTrailMapper;
import com.inttra.mercury.audittrail.persistance.mapper.AuditTrailReadOnlyMapper;
import com.inttra.mercury.audittrail.resource.AuditTrailResource;
import com.inttra.mercury.carrierservice.persistence.CarrierServiceMapper;
import com.inttra.mercury.carrierservice.persistence.CountryToContinentMapper;
import com.inttra.mercury.carrierservice.resources.CarrierServiceAutocompleteResource;
import com.inttra.mercury.carrierservice.resources.CarrierServiceResource;
import com.inttra.mercury.carrierservice.resources.CountryContinentResource;
import com.inttra.mercury.carrierservice.resources.TradeLaneResource;
import com.inttra.mercury.commercialentity.model.CommercialEntity;
import com.inttra.mercury.commercialentity.persistance.CommercialEntityImportFileMapper;
import com.inttra.mercury.commercialentity.persistance.CommercialEntityMapper;
import com.inttra.mercury.commercialentity.persistance.CommercialEntityStagingDetailMapper;
import com.inttra.mercury.commercialentity.resources.CommercialEntityImportResource;
import com.inttra.mercury.commercialentity.resources.CommercialEntityResource;
import com.inttra.mercury.commercialentity.services.CommercialEntityImportService;
import com.inttra.mercury.commercialentity.services.CommercialEntityService;
import com.inttra.mercury.compliance.resources.ComplianceScreeningResource;
import com.inttra.mercury.configurationservice.persistence.aurora.UIConfigurationMapper;
import com.inttra.mercury.configurationservice.resources.UIConfigurationResource;
import com.inttra.mercury.connections.persistence.ConnectionRuleDao;
import com.inttra.mercury.connections.persistence.mapper.AuditTrailInttraMapper;
import com.inttra.mercury.connections.persistence.mapper.CarrierConnectionMapper;
import com.inttra.mercury.connections.persistence.mapper.ConnectionInttraMapper;
import com.inttra.mercury.connections.persistence.mapper.ConnectionInttraMigrationMapper;
import com.inttra.mercury.connections.persistence.mapper.ConnectionNotificationMapper;
import com.inttra.mercury.connections.persistence.mapper.ConnectionRuleInttraMapper;
import com.inttra.mercury.connections.persistence.mapper.ConnectionRuleMapper;
import com.inttra.mercury.connections.persistence.mapper.ConnectionsMapper;
import com.inttra.mercury.connections.resource.CarrierConnectionsResource;
import com.inttra.mercury.connections.resource.ConnectionRulesResource;
import com.inttra.mercury.connections.resource.ConnectionsResource;
import com.inttra.mercury.connections.resource.CustomerConnectionsResource;
import com.inttra.mercury.connections.service.CarrierConnectionRequestsMigrationService;
import com.inttra.mercury.connections.service.ConnectionInttraService;
import com.inttra.mercury.connections.service.ConnectionRulesMigrationService;
import com.inttra.mercury.connections.service.ConnectionRulesService;
import com.inttra.mercury.connections.service.ConnectionService;
import com.inttra.mercury.containertype.persistence.mapper.aurora.ContainerTypeMapper;
import com.inttra.mercury.containertype.resources.ContainerTypeResource;
import com.inttra.mercury.database.MyCustomBatisModule;
import com.inttra.mercury.database.mapper.aurora.DatabaseHealthCheckMapper;
import com.inttra.mercury.dgs.persistence.mapper.aurora.DGSMapper;
import com.inttra.mercury.dgs.resources.DGSResource;
import com.inttra.mercury.config.NetworkDynamoModule;
import com.inttra.mercury.domainwhitelist.persistence.DomainWhitelistMapper;
import com.inttra.mercury.domainwhitelist.resource.DomainWhitelistResource;
import com.inttra.mercury.dynamodb.NetworkDynamoDbAdminCommand;
import com.inttra.mercury.eblproviders.persistence.mapper.CarrierEBLProviderConnectionMapper;
import com.inttra.mercury.eblproviders.persistence.mapper.CarrierEBLProviderConnectionReadMapper;
import com.inttra.mercury.eblproviders.persistence.mapper.EBLProviderMapper;
import com.inttra.mercury.eblproviders.resource.CarrierEBLProviderConnectionResource;
import com.inttra.mercury.eblproviders.resource.CarrierEBLProviderResource;
import com.inttra.mercury.eblproviders.resource.EBLProviderResource;
import com.inttra.mercury.eblproviders.service.CarrierEBLProviderConnectionService;
import com.inttra.mercury.eblproviders.service.EBLProviderService;
import com.inttra.mercury.emailservice.resource.BlacklistEmailResource;
import com.inttra.mercury.excel.module.ExcelModule;
import com.inttra.mercury.exception.NetworkServiceExceptionMapper;
import com.inttra.mercury.externalservice.module.ExternalServiceModule;
import com.inttra.mercury.externalservice.divisions.resource.DivisionsResource;
import com.inttra.mercury.externalservice.eori.persistance.mapper.EORIValidationResultMapper;
import com.inttra.mercury.externalservice.eori.resource.EORIServiceResource;
import com.inttra.mercury.geography.persistence.mapper.aurora.CountryMapper;
import com.inttra.mercury.geography.persistence.mapper.aurora.CountryMapperReadOnly;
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
import com.inttra.mercury.integrationprofileformat.persistence.mapper.IntegrationProfileFormatInttraMapper;
import com.inttra.mercury.integrationprofileformat.persistence.mapper.aurora.IntegrationProfileFormatMapper;
import com.inttra.mercury.integrationprofileformat.persistence.mapper.aurora.IntegrationProfileFormatReadOnlyMapper;
import com.inttra.mercury.integrationprofileformat.resources.IntegrationProfileFormatResource;
import com.inttra.mercury.integrationprofileformat.resources.SubscriptionIPFResource;
import com.inttra.mercury.manage.geography.persistence.mapper.GeographyFileDetailsMapper;
import com.inttra.mercury.manage.geography.persistence.mapper.GeographyManagementMapper;
import com.inttra.mercury.manage.geography.persistence.mapper.GeographyStagingAuditMapper;
import com.inttra.mercury.manage.geography.persistence.mapper.GeographyStagingMapper;
import com.inttra.mercury.manage.geography.resources.GeographyManagementResource;
import com.inttra.mercury.message.persistence.FormatMapper;
import com.inttra.mercury.message.resources.FormatResource;
import com.inttra.mercury.messageRegister.resources.MessageRegisterResource;
import com.inttra.mercury.module.persistence.mapper.aurora.ModuleReadOnlyMapper;
import com.inttra.mercury.module.resources.ModuleResource;
import com.inttra.mercury.monitoring.persistence.StatusMapper;
import com.inttra.mercury.monitoring.service.StatusService;
import com.inttra.mercury.monitoring.resources.StatusResource;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.persistence.mapper.aurora.GLVParticipantMapper;
import com.inttra.mercury.networkparticipant.persistence.mapper.aurora.NetworkParticipantEntitlementsMapper;
import com.inttra.mercury.networkparticipant.persistence.mapper.aurora.NetworkParticipantEntitlementsReadOnlyMapper;
import com.inttra.mercury.networkparticipant.persistence.mapper.aurora.NetworkParticipantMapper;
import com.inttra.mercury.networkparticipant.persistence.mapper.aurora.NetworkParticipantReadOnlyMapper;
import com.inttra.mercury.networkparticipant.resources.CompanyResource;
import com.inttra.mercury.networkparticipant.resources.NetworkParticipantResource;
import com.inttra.mercury.networkparticipant.service.CompanyService;
import com.inttra.mercury.networkparticipant.service.provider.mercury.MercuryCompanyService;
import com.inttra.mercury.optionalvalidations.persistance.mapper.OptionalValidationDefinitionMapper;
import com.inttra.mercury.optionalvalidations.resource.OptionalValidationResource;
import com.inttra.mercury.packagetype.persistence.mapper.aurora.DGSPackageTypeMapper;
import com.inttra.mercury.packagetype.persistence.mapper.aurora.PackageTypeMapper;
import com.inttra.mercury.packagetype.resources.PackageTypeResource;
import com.inttra.mercury.partnerships.persistence.mapper.PartnershipInttraMapper;
import com.inttra.mercury.partnerships.persistence.mapper.PartnershipMapper;
import com.inttra.mercury.partnerships.resource.PartnershipResource;
import com.inttra.mercury.partnerships.service.PartnershipInttraService;
import com.inttra.mercury.partnerships.service.PartnershipService;
import com.inttra.mercury.paymentterms.persistence.PaymentTermsMapper;
import com.inttra.mercury.paymentterms.resources.PaymentTermsResource;
import com.inttra.mercury.participantaddon.persistence.ParticipantAddOnsMapper;
import com.inttra.mercury.participantaddon.resources.ParticipantAddOnsResource;
import com.inttra.mercury.participantaddon.service.ParticipantAddOnsService;
import com.inttra.mercury.providers.common.persistance.ProviderConfigurationMapper;
import com.inttra.mercury.providers.common.persistance.ProviderInvocationMapper;
import com.inttra.mercury.providers.common.resource.ProviderConfigurationResource;
import com.inttra.mercury.providers.common.resource.ProviderResource;
import com.inttra.mercury.providers.ebl.wavebl.common.resource.WaveBLResource;
import com.inttra.mercury.rewards.persistence.mapper.RewardsMapper;
import com.inttra.mercury.rewards.persistence.mapper.RewardsReadOnlyMapper;
import com.inttra.mercury.rewards.resource.RewardsResource;
import com.inttra.mercury.rewards.service.RewardsService;
import com.inttra.mercury.statuseventcode.persistence.mapper.aurora.StatusEventCodeMapper;
import com.inttra.mercury.statuseventcode.resource.StatusEventCodeResource;
import com.inttra.mercury.subscriptions.persistence.CustomizationConfigurationMapper;
import com.inttra.mercury.subscriptions.resources.SubscriptionsResource;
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
import org.mybatis.guice.datasource.helper.JdbcHelper;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static com.inttra.mercury.controller.StandardExceptionMappers.ILLEGAL_ARGUMENT_EXCEPTION_MAPPER;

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
                List<Class<?>> myBatisMappersForReadOnlyConnection = new ArrayList<>(Arrays.asList(
                                DatabaseHealthCheckMapper.class,
                                IntegrationProfileFormatReadOnlyMapper.class,
                                CustomLocationMapperReadOnly.class,
                                PartnerCustomLocationMapperReadOnly.class,
                                LocationAliasReadOnlyMapper.class,
                                ParticipantAliasReadOnlyMapper.class,
                                CarrierServiceMapper.class,
                                CountryToContinentMapper.class,
                                ContainerTypeMapper.class,
                                PackageTypeMapper.class,
                                HSCodeMapper.class,
                                UserReadOnlyMapper.class,
                                GlobalCompanyReadOnlyMapper.class,
                                com.inttra.mercury.user.persistence.mercury.UserReadOnlyMapper.class,
                                StatusEventCodeMapper.class,
                                RewardsReadOnlyMapper.class,
                                OptionalValidationDefinitionMapper.class,
                                ModuleReadOnlyMapper.class,
                                CountryMapperReadOnly.class,
                                NetworkParticipantReadOnlyMapper.class,
                                DGSMapper.class,
                                DGSPackageTypeMapper.class,
                                NetworkParticipantEntitlementsReadOnlyMapper.class,
                                AuditTrailReadOnlyMapper.class,
                                CarrierEBLProviderConnectionReadMapper.class));

                List<Class<?>> myBatisMappersForPrimaryConnection = Arrays.asList(ParticipantAliasMapper.class,
                                GLVParticipantMapper.class,
                                ConnectionsMapper.class,
                                PartnershipMapper.class,
                                GeographyMapper.class,
                                GeographyManagementMapper.class,
                                FormatMapper.class,
                                UIConfigurationMapper.class,
                                CountryMapper.class,
                                SubdivisionMapper.class,
                                LocationMapper.class,
                                CustomLocationMapper.class,
                                IntegrationProfileMapper.class,
                                PartnerCustomLocationMapper.class,
                                LocationAliasMapper.class,
                                GlobalCompanyMapper.class,
                                NetworkParticipantMapper.class,
                                NetworkParticipantEntitlementsMapper.class,
                                LegacyUserMapper.class,
                                LegacyUserReadOnlyMapper.class,
                                RewardsMapper.class,
                                UserMapper.class,
                                ConnectionsMapper.class,
                                IntegrationProfileFormatMapper.class,
                                ConnectionRuleMapper.class,
                                CarrierConnectionMapper.class,
                                CustomizationConfigurationMapper.class,
                                ConnectionNotificationMapper.class,
                                ProviderConfigurationMapper.class,
                                ProviderInvocationMapper.class,
                                GeographyStagingMapper.class,
                                GeographyFileDetailsMapper.class,
                                GeographyStagingAuditMapper.class,
                                AuditTrailMapper.class,
                                DomainWhitelistMapper.class,
                                PaymentTermsMapper.class,
                                EORIValidationResultMapper.class,
                                CarrierEBLProviderConnectionMapper.class,
                                EBLProviderMapper.class, StatusMapper.class,ParticipantAddOnsMapper.class,CommercialEntityMapper.class,
                                AlliancePartnerMapper.class,
                                AlliancePartnerImportFileMapper.class,
                                AlliancePartnerStagingDetailMapper.class,
                                CommercialEntityImportFileMapper.class,
                                CommercialEntityStagingDetailMapper.class);

                // Add mapper classes to XlogDB
                List<Class<?>> xlogDBMapperClasses = Arrays.asList(XlogMapper.class);

                // Add mapper classes to inttraDB
                List<Class<?>> inttraDBMapperClasses = Arrays.asList(
                                InttraGlobalCompanyMapper.class,
                                InttraGlobalCompanyMapper.class,
                                ParticipantAliasInttraMapper.class,
                                LocationAliasInttraMapper.class,
                                ConnectionInttraMapper.class,
                                SharedAliasInttraMapper.class,
                                IntegrationProfileFormatInttraMapper.class,
                                com.inttra.mercury.networkparticipant.persistence.inttra.mapper.oracle.InttraCompanyMapper.class,
                                com.inttra.mercury.user.persistence.inttra.InttraUserMapper.class,
                                AuditTrailInttraMapper.class,
                                PartnershipInttraMapper.class,
                                ConnectionRuleInttraMapper.class,
                                ConnectionInttraMigrationMapper.class);

                List<Class<?>> resourceList = new ArrayList<>(Arrays.asList(
                                NetworkParticipantResource.class,
                                CountryResource.class,
                                SubdivisionResource.class,
                                LocationResource.class,
                                CustomLocationResource.class,
                                PartnerCustomLocationResource.class,
                                GeographyResource.class,
                                GeographyManagementResource.class,
                                FormatResource.class,
                                IntegrationProfileResource.class,
                                IntegrationProfileFormatResource.class,
                                SubscriptionsResource.class,
                                MessageRegisterResource.class,
                                UIConfigurationResource.class,
                                LocationAliasResource.class,
                                ParticipantAliasResource.class,
                                CarrierEBLProviderConnectionResource.class,
                                CarrierEBLProviderResource.class,
                                EBLProviderResource.class,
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
                                UserServiceResource.class,
                                GlobalCompanyResource.class,
                                UserResource.class,
                                ComplianceScreeningResource.class,
                                CompanyResource.class,
                                StatusEventCodeResource.class,
                                RewardsResource.class,
                                ModuleResource.class,
                                CustomerConnectionsResource.class,
                                ConnectionRulesResource.class,
                                CarrierConnectionsResource.class,
                                DGSResource.class,
                                ProviderConfigurationResource.class,
                                ProviderResource.class,
                                WaveBLResource.class,
                                AuditTrailResource.class,
                                DomainWhitelistResource.class,
                                PaymentTermsResource.class,
                                DivisionsResource.class,
                                EORIServiceResource.class,
                                StatusResource.class,
                                ParticipantAddOnsResource.class,
                                CommercialEntityResource.class,
                                AlliancePartnerResource.class,
                                CommercialEntityImportResource.class,
                                AlliancePartnerImportResource.class));

                List<Task> taskList = new ArrayList<>(Arrays.asList(
                                new CountryMasterDataUpload(),
                                new SubdivisionMasterDataUpload(),
                                new LocationMasterDataUpload()));

                // Collection myBatisInterceptorCollection =
                // Arrays.asList(AuroraDBLoadBalancingInterceptor.class);
                // Interception is no longer used (Moving away from MariaDB drivers)

                List<Class<?>> transactionalServicesForMercuryDB = Arrays.asList(CompanyService.class,
                                MercuryCompanyService.class,
                                MercuryUserService.class,
                                RewardsService.class,
                                ParticipantAliasService.class,
                                LocationAliasService.class,
                                ParticipantAliasMercuryService.class,
                                LocationAliasMercuryService.class,
                                PartnershipService.class,
                                ConnectionService.class,
                                ConnectionRulesService.class,
                                ConnectionRuleDao.class,
                                ConnectionRulesMigrationService.class,
                                CarrierConnectionRequestsMigrationService.class, 
                                CarrierEBLProviderConnectionService.class,
                                EBLProviderService.class,
                                StatusService.class,
                                ParticipantAddOnsService.class,
                                CommercialEntityService.class,
                                AlliancePartnerService.class,
                                CommercialEntityImportService.class,
                                AlliancePartnerImportService.class);

                List<Class<?>> transactionalServiceForInttraDB = Arrays.asList(
                                com.inttra.mercury.networkparticipant.service.provider.inttra.InttraCompanyService.class,
                                UserService.class, InttraUserService.class, ParticipantAliasInttraService.class,
                                LocationAliasInttraService.class,
                                PartnershipInttraService.class,
                                ConnectionInttraService.class);

                

                InttraServer<NetworkServicesConfig> server = InttraServer.<NetworkServicesConfig>builder()
                                .configurationClass(NetworkServicesConfig.class)
                                .command(new NetworkDynamoDbAdminCommand())
                                .exceptionMappers(Arrays.asList(ILLEGAL_ARGUMENT_EXCEPTION_MAPPER))
                                .resources(resourceList)
                                .tasks(taskList)
                                .moduleGenerator((c, e) -> new LocalCacheModule(c.getCustomLocationCacheConfig(), e))
                                // With ReadOnly Connection
                                .moduleGenerator((c, e) -> MyCustomBatisModule.builder()
                                                .name("mySql-aurora-network-readonly")
                                                .jdbcHelper(JdbcHelper.MySQL)
                                                .dataSourceFactory(c.getReadOnlyDatabase())
                                                .environment(e)
                                                .mybatisMapperClasses(myBatisMappersForReadOnlyConnection)
                                                .build())
                                // With Primary Connection
                                .moduleGenerator((c, e) -> MyCustomBatisModule.builder()
                                                .name("mySql-aurora-network-primary")
                                                .jdbcHelper(JdbcHelper.MySQL)
                                                .dataSourceFactory(c.getDatabase())
                                                .environment(e)
                                                .mybatisMapperClasses(myBatisMappersForPrimaryConnection)
                                                .transactionalServiceClasses(transactionalServicesForMercuryDB)
                                                .build())
                                .moduleGenerator((c, e) -> MyCustomBatisModule.builder()
                                                .name("oracle-xlog")
                                                .jdbcHelper(JdbcHelper.Oracle_Service)
                                                .dataSourceFactory(c.getXlogDatabase())
                                                .environment(e)
                                                .mybatisMapperClasses(xlogDBMapperClasses)
                                                .transactionalServiceClasses(
                                                                Collections.singletonList(XlogService.class))
                                                .build())

                                .moduleGenerator((c, e) -> MyCustomBatisModule.builder()
                                                .name("oracle-inttradb")
                                                .jdbcHelper(JdbcHelper.Oracle_Service)
                                                .dataSourceFactory(c.getInttraDatabase())
                                                .environment(e)
                                                .mybatisMapperClasses(inttraDBMapperClasses)
                                                .transactionalServiceClasses(transactionalServiceForInttraDB)
                                                .build())

                                .moduleGenerator((c, e) -> new ServerModule(c, e))
                                .moduleGenerator((c, e) -> new NetworkDynamoModule(c, e))
                                .moduleGenerator((c, e) -> new NetworkEmailSenderModule(c, e))
                                .moduleGenerator((c, e) -> new ServiceDefinitionModule(c, e))
                                .moduleGenerator((c, e) -> new SubscriptionModule(c))
                                .moduleGenerator((c, e) -> new NetworkParticipantModule(c, e))
                                .moduleGenerator((c, e) -> new CarrierConnectionsModule(c, e))
                                .moduleGenerator((c, e) -> new ProviderModule(c, e))
                                .moduleGenerator((c, e) -> new ExcelModule(c.getExcelConfiguration(), e))
                                .moduleGenerator((c, e) -> new GeographyModule(c, e))
                                .moduleGenerator((c, e) -> new ExternalServiceModule(c.getExternalService(), e))
                                .moduleGenerator((c, e) -> new MonitoringModule(c, e))
                                .moduleGenerator((c, e) -> new CommercialEntityModule(c, e))
                                .moduleGenerator((c, e) -> new AlliancePartnerModule(c, e))
                                .exceptionMappers(NetworkServiceExceptionMapper.getExceptionMappers())
                                .postSetupHook(CarrierConnectionsModule::startConnectionNotificationServiceListener)
                                .postSetupHook((c, e, i) -> ExcelModule
                                                .startTempFilePurgeProcessor(c.getExcelConfiguration(), e, i))
                                .build();

                server.run(args);
        }
}
