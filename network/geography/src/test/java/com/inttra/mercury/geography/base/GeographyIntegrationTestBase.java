package com.inttra.mercury.geography.base;

import com.inttra.mercury.alias.persistence.LocationAliasInttraMapper;
import com.inttra.mercury.alias.persistence.LocationAliasMapper;
import com.inttra.mercury.alias.persistence.LocationAliasReadOnlyMapper;
import com.inttra.mercury.base.DatabaseConfig;
import com.inttra.mercury.base.DynamoConfig;
import com.inttra.mercury.base.GuiceDatabaseRule;
import com.inttra.mercury.base.IntegrationTest;
import com.inttra.mercury.carrierservice.TestDataMapper;
import com.inttra.mercury.carrierservice.persistence.CarrierServiceMapper;
import com.inttra.mercury.carrierservice.persistence.CountryToContinentMapper;
import com.inttra.mercury.db.migration.ServiceName;
import com.inttra.mercury.geography.persistence.mapper.aurora.CountryMapper;
import com.inttra.mercury.geography.persistence.mapper.aurora.CountryMapperReadOnly;
import com.inttra.mercury.geography.persistence.mapper.aurora.CustomLocationMapper;
import com.inttra.mercury.geography.persistence.mapper.aurora.CustomLocationMapperReadOnly;
import com.inttra.mercury.geography.persistence.mapper.aurora.GeographyMapper;
import com.inttra.mercury.geography.persistence.mapper.aurora.LocationMapper;
import com.inttra.mercury.geography.persistence.mapper.aurora.PartnerCustomLocationMapper;
import com.inttra.mercury.geography.persistence.mapper.aurora.PartnerCustomLocationMapperReadOnly;
import com.inttra.mercury.geography.persistence.mapper.aurora.SubdivisionMapper;
import com.inttra.mercury.manage.geography.persistence.mapper.GeographyFileDetailsMapper;
import com.inttra.mercury.manage.geography.persistence.mapper.GeographyManagementMapper;
import com.inttra.mercury.manage.geography.persistence.mapper.GeographyStagingAuditMapper;
import com.inttra.mercury.manage.geography.persistence.mapper.GeographyStagingMapper;
import org.junit.ClassRule;
import org.junit.experimental.categories.Category;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Base class for Geography module integration tests.
 * 
 * <p>
 * Uses the enhanced GuiceDatabaseRule that automatically shares database
 * instances
 * across test classes for optimal performance. The rule handles reference
 * counting
 * and lifecycle management transparently.
 * </p>
 * 
 * <p>
 * All geography integration test classes should extend this base class to
 * inherit
 * the shared database infrastructure.
 * </p>
 */
@Category(IntegrationTest.class)
public abstract class GeographyIntegrationTestBase {

    /**
     * Static list of all MyBatis mapper classes required for geography integration
     * tests.
     * This includes geography core mappers, custom location mappers, management
     * mappers,
     * location alias mappers, carrier service mappers, and test data mappers.
     */
    private static final List<Class<?>> MAPPER_CLASSES = Arrays.asList(
            // Geography core mappers
            CountryMapper.class,
            CountryMapperReadOnly.class,
            LocationMapper.class,
            GeographyMapper.class,
            SubdivisionMapper.class,

            // Custom location mappers
            CustomLocationMapper.class,
            CustomLocationMapperReadOnly.class,
            PartnerCustomLocationMapper.class,
            PartnerCustomLocationMapperReadOnly.class,

            // Geography management mappers
            GeographyManagementMapper.class,
            GeographyStagingMapper.class,
            GeographyFileDetailsMapper.class,
            GeographyStagingAuditMapper.class,

            // Location alias mappers
            LocationAliasMapper.class,
            LocationAliasReadOnlyMapper.class,
            LocationAliasInttraMapper.class,

            // Carrier service mappers
            CarrierServiceMapper.class,
            CountryToContinentMapper.class,

            // Test data mappers
            TestDataMapper.class);

    /**
     * Static list of service names required for database migration in geography
     * tests.
     * These services represent the different modules that need database schema
     * setup.
     */
    private static final List<String> SERVICE_NAMES = Arrays.asList(
            ServiceName.NETWORK_PARTICIPANT,
            ServiceName.GEOGRAPHY,
            ServiceName.CONFIG_SERVICE);

    /**
     * Shared database rule that automatically handles database sharing across test
     * classes.
     * The enhanced GuiceDatabaseRule includes reference counting and will reuse the
     * same
     * database instance when multiple test classes use the same configuration.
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
     * @param clazz the class type to get an instance of
     * @param <T>   the type of the instance
     * @return an instance of the requested type
     */
    protected static <T> T getInstance(Class<T> clazz) {
        return databaseRule.getInstance(clazz);
    }

}