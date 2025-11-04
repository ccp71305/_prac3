package com.inttra.mercury.referencedata.base;

import com.inttra.mercury.base.DatabaseConfig;
import com.inttra.mercury.base.DynamoConfig;
import com.inttra.mercury.base.GuiceDatabaseRule;
import com.inttra.mercury.base.IntegrationTest;
import com.inttra.mercury.containertype.persistence.mapper.aurora.ContainerTypeMapper;
import com.inttra.mercury.db.migration.ServiceName;
import com.inttra.mercury.dgs.persistence.mapper.aurora.DGSMapper;
import com.inttra.mercury.hscode.persistence.mapper.aurora.HSCodeMapper;
import com.inttra.mercury.packagetype.persistence.mapper.aurora.DGSPackageTypeMapper;
import com.inttra.mercury.packagetype.persistence.mapper.aurora.PackageTypeMapper;
import com.inttra.mercury.statuseventcode.persistence.mapper.aurora.StatusEventCodeMapper;
import org.junit.ClassRule;
import org.junit.experimental.categories.Category;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Base class for Reference Data module integration tests.
 * 
 * <p>
 * Uses the shared GuiceDatabaseRule that automatically optimizes database
 * instances across test classes for improved performance. The rule handles
 * database lifecycle management transparently.
 * </p>
 * 
 * <p>
 * All reference data integration test classes should extend this base class to
 * inherit the shared database infrastructure and ensure consistent test
 * configuration across the module.
 * </p>
 */
@Category(IntegrationTest.class)
public abstract class ReferenceDataIntegrationTestBase {

    /**
     * Static list of all MyBatis mapper classes required for reference data
     * integration tests.
     * This includes all core reference data mappers for container types, DGS,
     * HS codes, package types, and status event codes.
     */
    private static final List<Class<?>> MAPPER_CLASSES = Arrays.asList(
            // Container type mappers
            ContainerTypeMapper.class,

            // DGS (Dangerous Goods) mappers
            DGSMapper.class,

            // HS Code mappers
            HSCodeMapper.class,

            // Package type mappers
            PackageTypeMapper.class,
            DGSPackageTypeMapper.class,

            // Status event code mappers
            StatusEventCodeMapper.class);

    /**
     * Static list of service names required for database migration in reference
     * data tests.
     * Currently includes only the REFERENCE_DATA service for schema setup.
     */
    private static final List<String> SERVICE_NAMES = Arrays.asList(
            ServiceName.REFERENCE_DATA);

    /**
     * Shared database rule that handles database setup and teardown for all
     * reference data integration tests.
     * Uses the complete set of mappers required across all reference data test
     * classes to ensure a single database instance can service all tests in this
     * module.
     * The sharedDatabase flag is set to true for optimal performance across test
     * classes.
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