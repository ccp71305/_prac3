package com.inttra.mercury.base;

import com.inttra.mercury.alias.persistence.ParticipantAliasMapper;
import com.inttra.mercury.alias.persistence.ParticipantAliasReadOnlyMapper;
import com.inttra.mercury.audittrail.persistance.mapper.AuditTrailMapper;
import com.inttra.mercury.audittrail.persistance.mapper.AuditTrailReadOnlyMapper;
import com.inttra.mercury.connections.persistence.mapper.CarrierConnectionMapper;
import com.inttra.mercury.connections.persistence.ConnectionsDaoTest;
import com.inttra.mercury.rewards.service.RewardsServiceTest;
import com.inttra.mercury.connections.persistence.mapper.ConnectionInttraMapper;
import com.inttra.mercury.connections.persistence.mapper.ConnectionInttraMigrationMapper;
import com.inttra.mercury.connections.persistence.mapper.ConnectionNotificationMapper;
import com.inttra.mercury.connections.persistence.mapper.ConnectionRuleInttraMapper;
import com.inttra.mercury.connections.persistence.mapper.ConnectionRuleMapper;
import com.inttra.mercury.connections.persistence.mapper.ConnectionsMapper;
import com.inttra.mercury.db.migration.ServiceName;
import com.inttra.mercury.eblproviders.persistence.mapper.CarrierEBLProviderConnectionMapper;
import com.inttra.mercury.eblproviders.persistence.mapper.CarrierEBLProviderConnectionReadMapper;
import com.inttra.mercury.eblproviders.persistence.mapper.EBLProviderMapper;
import com.inttra.mercury.geography.persistence.mapper.aurora.CountryMapper;
import com.inttra.mercury.geography.persistence.mapper.aurora.CountryMapperReadOnly;
import com.inttra.mercury.globalcompany.persistence.GlobalCompanyMapper;
import com.inttra.mercury.integrationprofile.persistence.mapper.aurora.IntegrationProfileMapper;
import com.inttra.mercury.integrationprofileformat.persistence.mapper.IntegrationProfileFormatInttraMapper;
import com.inttra.mercury.integrationprofileformat.persistence.mapper.aurora.IntegrationProfileFormatMapper;
import com.inttra.mercury.integrationprofileformat.persistence.mapper.aurora.IntegrationProfileFormatReadOnlyMapper;
import com.inttra.mercury.message.persistence.FormatMapper;
import com.inttra.mercury.module.persistence.mapper.aurora.ModuleReadOnlyMapper;
import com.inttra.mercury.networkparticipant.persistence.inttra.mapper.oracle.InttraCompanyMapper;
import com.inttra.mercury.networkparticipant.persistence.mapper.aurora.GLVParticipantMapper;
import com.inttra.mercury.networkparticipant.persistence.mapper.aurora.NetworkParticipantEntitlementsMapper;
import com.inttra.mercury.networkparticipant.persistence.mapper.aurora.NetworkParticipantEntitlementsReadOnlyMapper;
import com.inttra.mercury.networkparticipant.persistence.mapper.aurora.NetworkParticipantMapper;
import com.inttra.mercury.networkparticipant.persistence.mapper.aurora.NetworkParticipantReadOnlyMapper;
import com.inttra.mercury.partnerships.persistence.mapper.PartnershipInttraMapper;
import com.inttra.mercury.partnerships.persistence.mapper.PartnershipMapper;
import com.inttra.mercury.rewards.persistence.mapper.RewardsMapper;
import com.inttra.mercury.rewards.persistence.mapper.RewardsReadOnlyMapper;
import org.junit.ClassRule;
import org.junit.experimental.categories.Category;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Base class for Network Participant module integration tests.
 * 
 * <p>
 * Uses the enhanced GuiceDatabaseRule that automatically shares database
 * instances across test classes for optimal performance. The rule handles
 * reference counting and lifecycle management transparently.
 * </p>
 * 
 * <p>
 * All network participant integration test classes should extend this base
 * class
 * to inherit the shared database infrastructure and ensure consistent test
 * environment setup.
 * </p>
 * 
 * <p>
 * This base class includes all commonly used mappers across the network
 * participant module including:
 * <ul>
 * <li>Network participant core mappers</li>
 * <li>Connection management mappers</li>
 * <li>Integration profile mappers</li>
 * <li>Partnership mappers</li>
 * <li>Rewards and compliance mappers</li>
 * <li>Alias and format mappers</li>
 * </ul>
 * </p>
 */
@Category(IntegrationTest.class)
public abstract class NetworkParticipantIntegrationTestBase {

    /**
     * Static list of all MyBatis mapper classes required for network participant
     * integration tests.
     * This comprehensive list includes all mappers used across the various
     * submodules within network-participant.
     */
    private static final List<Class<?>> MAPPER_CLASSES = Arrays.asList(
            // Network participant core mappers
            NetworkParticipantMapper.class,
            NetworkParticipantReadOnlyMapper.class,
            NetworkParticipantEntitlementsMapper.class,
            NetworkParticipantEntitlementsReadOnlyMapper.class,
            GLVParticipantMapper.class,
            InttraCompanyMapper.class,

            // Connection management mappers
            ConnectionsMapper.class,
            ConnectionRuleMapper.class,
            ConnectionRuleInttraMapper.class,
            ConnectionNotificationMapper.class,
            ConnectionInttraMapper.class,
            ConnectionInttraMigrationMapper.class,
            CarrierConnectionMapper.class,
            ConnectionsDaoTest.TestDataMapper.class,
            RewardsServiceTest.TestDataMapper.class,

            // Geography mappers // Todo Remove by removing direct geography dependencies
            CountryMapper.class,
            CountryMapperReadOnly.class,

            // Integration profile mappers
            IntegrationProfileMapper.class,
            IntegrationProfileFormatMapper.class,
            IntegrationProfileFormatReadOnlyMapper.class,
            IntegrationProfileFormatInttraMapper.class,

            // Partnership mappers
            PartnershipMapper.class,
            PartnershipInttraMapper.class,
                            
            //Participant mappers
            ParticipantAliasReadOnlyMapper.class,
            ParticipantAliasMapper.class,
                    

            // Rewards mappers
            RewardsMapper.class,
            RewardsReadOnlyMapper.class,

            // Alias and format mappers
            ParticipantAliasMapper.class,
            FormatMapper.class,

            // Module mappers
            ModuleReadOnlyMapper.class,

            // Global company mapper
            GlobalCompanyMapper.class, 
                                        
            EBLProviderMapper.class,
            AuditTrailMapper.class,
            AuditTrailReadOnlyMapper.class, 
            CarrierEBLProviderConnectionMapper.class,
            CarrierEBLProviderConnectionReadMapper.class
                                            
        );

    /**
     * Static list of service names required for database migration in network
     * participant tests.
     * These services represent the different modules that need database schema
     * setup.
     */
    private static final List<String> SERVICE_NAMES = Arrays.asList(
            ServiceName.NETWORK_PARTICIPANT,
            ServiceName.GEOGRAPHY,
            ServiceName.CONFIG_SERVICE,
            ServiceName.INTEGRATION_PROFILE);

    /**
     * Shared database rule that automatically handles database sharing across test
     * classes.
     * The enhanced GuiceDatabaseRule includes reference counting and will reuse the
     * same database instance when multiple test classes use the same configuration.
     * 
     * <p>
     * Configuration includes:
     * <ul>
     * <li>All network participant mappers</li>
     * <li>Required service migrations</li>
     * <li>MySQL database setup</li>
     * <li>DynamoDB disabled for performance</li>
     * </ul>
     * </p>
     */
    @ClassRule
    public static final GuiceDatabaseRule databaseRule = new GuiceDatabaseRule(
            new DatabaseConfig(
                    MAPPER_CLASSES,
                    Collections.emptyList(),
                    SERVICE_NAMES,
                    true),
            new DynamoConfig(false, Collections.emptyList()));

    /**
     * Helper method to get a DAO or service instance from the database rule.
     * 
     * <p>
     * This method provides convenient access to any class that has been
     * configured in the Guice dependency injection framework within the
     * database rule context.
     * </p>
     * 
     * @param clazz the class type to get an instance of
     * @param <T>   the type of the instance
     * @return an instance of the requested type
     */
    protected static <T> T getInstance(Class<T> clazz) {
        return databaseRule.getInstance(clazz);
    }
}