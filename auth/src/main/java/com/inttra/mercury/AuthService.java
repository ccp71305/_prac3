package com.inttra.mercury;

import com.inttra.mercury.auth.config.DynamoTableCommand;
import com.inttra.mercury.auth.config.LocalCacheModule;
import com.inttra.mercury.auth.config.RPSModule;
import com.inttra.mercury.auth.config.SSOModule;
import com.inttra.mercury.auth.persistence.mapper.aurora.RolesMapper;
import com.inttra.mercury.auth.persistence.mapper.aurora.UserProfilePreferencesMapper;
import com.inttra.mercury.auth.resources.AuthConnectResource;
import com.inttra.mercury.auth.resources.AuthResource;
import com.inttra.mercury.clients.persistence.mapper.aurora.ClientMapper;
import com.inttra.mercury.clients.persistence.mapper.aurora.ClientMapperReadOnly;
import com.inttra.mercury.clients.resources.ClientResource;
import com.inttra.mercury.database.MyCustomBatisModule;
import com.inttra.mercury.database.interceptor.AuroraDBLoadBalancingInterceptor;
import com.inttra.mercury.database.mapper.aurora.DatabaseHealthCheckMapper;
import com.inttra.mercury.dynamo.respository.module.DynamoDBModule;
import com.inttra.mercury.email.module.EmailSenderModule;
import com.inttra.mercury.entitlements.persistence.mapper.aurora.EntitlementsMapper;
import com.inttra.mercury.legalagreement.persistence.mapper.aurora.LegalAgreementMapper;
import com.inttra.mercury.legalagreement.resources.LegalAgreementResource;
import com.inttra.mercury.menus.resources.MenuResource;
import com.inttra.mercury.sso.cache.SSOCacheModule;
import com.inttra.mercury.sso.common.persistence.mapper.UrlDetailMapper;
import com.inttra.mercury.sso.common.persistence.mapper.UrlDetailMapperReadOnly;
import com.inttra.mercury.sso.common.resources.SSOResource;
import com.inttra.mercury.sso.oauth.resources.OAuthMetadataResource;
import com.inttra.mercury.sso.oauth.resources.OAuthResource;
import com.inttra.mercury.sso.saml.resources.IdpServiceResource;
import com.inttra.mercury.sso.saml.resources.MetadataResource;
import com.inttra.mercury.sso.saml.resources.SpServiceResource;
import com.inttra.mercury.users.persistence.mapper.aurora.UserMapper;
import com.inttra.mercury.users.persistence.mapper.aurora.UserMapperReadOnly;
import com.inttra.mercury.users.persistence.mapper.oracle.InttraUserMapper;
import com.inttra.mercury.users.providers.ptui.persistence.PTUIUserDao;
import com.inttra.mercury.users.providers.ptui.persistence.mapper.aurora.PTUIUserMapper;
import com.inttra.mercury.users.providers.ptui.persistence.mapper.aurora.PTUIUserMapperReadOnly;
import com.inttra.mercury.users.resources.UserLegalAgreementResource;
import com.inttra.mercury.users.resources.UserOfacResource;
import com.inttra.mercury.users.resources.UserPasswordResource;
import com.inttra.mercury.users.resources.UserProfilePreferenceResource;
import com.inttra.mercury.users.resources.UserResource;
import com.inttra.mercury.users.resources.UserRolesResource;
import org.mybatis.guice.datasource.helper.JdbcHelper;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;

public class AuthService {
    /**
     * Main entry point to the service application.
     *
     * @param args program argument, passed along as-is to the service.
     * @throws Exception if something goes wrong.
     */
    public static void main(final String[] args) throws Exception {
        List<Class<?>> myBatisMapperClassesWithLoadBalancing = new ArrayList<>(Arrays.asList(
                DatabaseHealthCheckMapper.class,
                ClientMapperReadOnly.class,
                UserMapperReadOnly.class,
                EntitlementsMapper.class,
                RolesMapper.class,
                PTUIUserMapperReadOnly.class,
                LegalAgreementMapper.class,
                UserProfilePreferencesMapper.class,
                UrlDetailMapperReadOnly.class));

        List<Class<?>> myBatisMapperClassesWithNoLoadBalancing = Arrays.asList(
                ClientMapper.class,
                UserMapper.class,
                PTUIUserMapper.class,
                UrlDetailMapper.class
        );

        List<Class<?>> classesWithTransactionalAnnotations = Arrays.asList(
                PTUIUserDao.class
        );

        List<Class<?>> resourceList = new ArrayList<>(Arrays.asList(
                ClientResource.class,
                UserResource.class,
                UserPasswordResource.class,
                UserLegalAgreementResource.class,
                UserRolesResource.class,
                UserOfacResource.class,
                AuthResource.class,
                LegalAgreementResource.class,
                UserProfilePreferenceResource.class,
                MenuResource.class,
                AuthConnectResource.class,
                IdpServiceResource.class,
                SpServiceResource.class,
                MetadataResource.class,
                SSOResource.class,
                OAuthMetadataResource.class,
                OAuthResource.class));

        Collection myBatisInterceptorCollection = Arrays.asList(AuroraDBLoadBalancingInterceptor.class);

        List<Class<?>> inttraDBMapperClasses = Arrays.asList(InttraUserMapper.class);

        InttraServer<AuthServiceConfig> server = InttraServer.<AuthServiceConfig>builder()
                .configurationClass(AuthServiceConfig.class)
                .resources(resourceList)
                .command(new DynamoTableCommand())
                .moduleGenerator((c, e) -> MyCustomBatisModule.builder()
                                           .name("mysql-auth-with-lb")
                                           .jdbcHelper(JdbcHelper.MySQL)
                                           .dataSourceFactory(c.getDataSourceFactory())
                                           .environment(e)
                                           .mybatisMapperClasses(myBatisMapperClassesWithLoadBalancing)
                                           .interceptors(myBatisInterceptorCollection)
                                           .build())
                .moduleGenerator((c, e) -> MyCustomBatisModule.builder()
                        .name("mysql-auth-wo-lb")
                        .jdbcHelper(JdbcHelper.MySQL)
                        .dataSourceFactory(c.getDataSourceFactory())
                        .environment(e)
                        .mybatisMapperClasses(myBatisMapperClassesWithNoLoadBalancing)
                        .transactionalServiceClasses(classesWithTransactionalAnnotations)
                        .build())
                .moduleGenerator((c, e) -> MyCustomBatisModule.builder()
                        .name("oracle-inttra")
                        .jdbcHelper(JdbcHelper.Oracle_Service)
                        .dataSourceFactory(c.getInttraDataSourceFactory())
                        .environment(e)
                        .mybatisMapperClasses(inttraDBMapperClasses)
                        .build())
                .moduleGenerator((c,e) -> new AuthApplicationModule(c, e))
                .moduleGenerator((c, e) -> new EmailSenderModule(null, e))
                .moduleGenerator((c, e) -> new DynamoDBModule(c.getDynamoDbConfig(), e))
                .moduleGenerator((c, e) -> new SSOModule(c, e)) // Add SSOModule.
                .moduleGenerator((c, e) -> new RPSModule(c, e))
                .moduleGenerator((c, e) -> new LocalCacheModule(e))
                .moduleGenerator((c, e) -> new SSOCacheModule(e))
                .build();

        server.run(args);
    }
}
