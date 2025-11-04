package com.inttra.mercury.base;

import com.google.inject.Guice;
import com.google.inject.Injector;
import com.google.inject.Module;
import com.inttra.mercury.db.migration.ConnectionSettings;
import com.inttra.mercury.db.migration.DbMigrationRunner;
import com.inttra.mercury.db.migration.MigrationOptions;
import com.inttra.mercury.db.migration.ServiceName;
import com.inttra.mercury.dynamo.DynamoDBModule;
import com.inttra.mercury.dynamo.DynamoDbConfig;
import com.inttra.mercury.dynamo.ServerSupport;
import com.inttra.mercury.testing.TestConfiguration;
import org.apache.ibatis.transaction.jdbc.JdbcTransactionFactory;
import org.junit.rules.ExternalResource;
import org.mybatis.guice.MyBatisModule;
import org.mybatis.guice.datasource.helper.JdbcHelper;

import javax.sql.DataSource;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;

/**
 * JUnit rule for integration tests that provides MySQL and DynamoDB instances.
 * 
 * <p>
 * Supports two modes:
 * <ul>
 * <li><b>Isolated</b> - Each test class gets fresh database instances
 * (default)</li>
 * <li><b>Shared</b> - Database instances shared across test classes for
 * performance</li>
 * </ul>
 * 
 * <p>
 * Usage:
 * 
 * <pre>
 * // Basic usage (isolated mode)
 * &#64;ClassRule
 * public static GuiceDatabaseRule rule = new GuiceDatabaseRule(mappers, modules);
 * 
 * // With shared databases for performance
 * &#64;ClassRule
 * public static GuiceDatabaseRule rule = new GuiceDatabaseRule(
 *         new DatabaseConfig(mappers, modules, services, true),
 *         new DynamoConfig(true, tables));
 * </pre>
 */
public class GuiceDatabaseRule extends ExternalResource {

    private static final String DEFAULT_ENVIRONMENT = "development";
    private static final String DEFAULT_MIGRATION_TYPE = "test";
    private static final String DEFAULT_SIGNING_REGION = "us-west-2";

    // Configuration
    private final DatabaseConfig databaseConfig;
    private final DynamoConfig dynamoConfig;

    // Runtime state
    private Injector injector;
    private final DbMigrationRunner migrationRunner = new DbMigrationRunner();

    // Isolated mode instances
    private EmbeddedMySqlLauncher isolatedMySql;
    private TestConfiguration isolatedTestConfig;
    private ServerSupport isolatedDynamo;

    // Shared mode static instances
    private static volatile EmbeddedMySqlLauncher sharedMySql;
    private static volatile TestConfiguration sharedTestConfig;
    private static volatile ServerSupport sharedDynamo;
    private static volatile boolean mysqlMigrationCompleted = false;
    private static volatile int mysqlReferenceCount = 0;
    private static volatile int dynamoReferenceCount = 0;
    private static final Object mysqlLock = new Object();
    private static final Object dynamoLock = new Object();

    // ========================================================================================
    // CONSTRUCTORS
    // ========================================================================================

    /**
     * Basic constructor - MySQL only, isolated mode.
     */
    public GuiceDatabaseRule(Collection<Class<?>> mappers, Collection<Module> modules) {
        this(mappers, modules, ServiceName.ALL_SERVICES.toArray(new String[0]));
    }

    /**
     * MySQL only with specific services, isolated mode.
     */
    public GuiceDatabaseRule(Collection<Class<?>> mappers, Collection<Module> modules, String... serviceNames) {
        this.databaseConfig = new DatabaseConfig(mappers, modules, Arrays.asList(serviceNames), false);
        this.dynamoConfig = new DynamoConfig(false, List.of());
    }

    /**
     * MySQL only with specific services, isolated mode.
     */
    public GuiceDatabaseRule(boolean startDynamo, List<Class<?>> dynamoTables, Collection<Class<?>> mappers,
            Collection<Module> modules, String... serviceNames) {
        this.databaseConfig = new DatabaseConfig(mappers, modules, Arrays.asList(serviceNames), false);
        this.dynamoConfig = new DynamoConfig(startDynamo, dynamoTables);
    }

    /**
     * Full configuration constructor.
     */
    public GuiceDatabaseRule(DatabaseConfig databaseConfig, DynamoConfig dynamoConfig) {
        this.databaseConfig = databaseConfig;
        this.dynamoConfig = dynamoConfig;
    }

    // ========================================================================================
    // JUNIT RULE LIFECYCLE
    // ========================================================================================

    @Override
    protected void before() throws Throwable {
        setupMySQL();
        setupDynamoDB();
        createGuiceInjector();
    }

    @Override
    protected void after() {
        cleanupMySQL();
        cleanupDynamoDB();
    }

    // ========================================================================================
    // DATABASE SETUP
    // ========================================================================================

    private void setupMySQL() throws Exception {
        if (databaseConfig.useSharedDatabase()) {
            setupSharedMySQL();
        } else {
            setupIsolatedMySQL();
        }
    }

    private void setupDynamoDB() throws Exception {
        if (dynamoConfig.enabled()) {
            if (databaseConfig.useSharedDatabase()) {
                setupSharedDynamoDB();
            } else {
                setupIsolatedDynamoDB();
            }
        }
    }

    private void setupIsolatedMySQL() {
        isolatedMySql = new EmbeddedMySqlLauncher();
        isolatedMySql.start();

        isolatedTestConfig = new TestConfiguration();
        isolatedTestConfig.setEmbedded(true);
        isolatedTestConfig.setDataSourceFactory(isolatedMySql.getDataSourceFactory());

        runMigration(isolatedTestConfig);
    }

    private void setupSharedMySQL() {
        synchronized (mysqlLock) {
            if (sharedMySql == null) {
                sharedMySql = new EmbeddedMySqlLauncher();
                sharedMySql.start();

                sharedTestConfig = new TestConfiguration();
                sharedTestConfig.setEmbedded(true);
                sharedTestConfig.setDataSourceFactory(sharedMySql.getDataSourceFactory());

                mysqlReferenceCount = 1;
            } else {
                mysqlReferenceCount++;
            }

            // Run migration only once for shared instance
            if (!mysqlMigrationCompleted) {
                runMigration(sharedTestConfig);
                mysqlMigrationCompleted = true;
            }
        }
    }

    private void setupIsolatedDynamoDB() {
        isolatedDynamo = new ServerSupport();
        DynamoDbConfig config = createDynamoConfig(isolatedDynamo.getDynamoServerPort());

        try {
            @SuppressWarnings({ "unchecked", "rawtypes" })
            List<Class> tables = (List<Class>) (List<?>) dynamoConfig.tables();
            isolatedDynamo.start(tables, config);
        } catch (Exception e) {
            throw new RuntimeException("Failed to start isolated DynamoDB", e);
        }
    }

    private void setupSharedDynamoDB() {
        synchronized (dynamoLock) {
            if (sharedDynamo == null) {
                sharedDynamo = new ServerSupport();
                DynamoDbConfig config = createDynamoConfig(sharedDynamo.getDynamoServerPort());

                try {
                    @SuppressWarnings({ "unchecked", "rawtypes" })
                    List<Class> tables = (List<Class>) (List<?>) dynamoConfig.tables();
                    sharedDynamo.start(tables, config);
                    dynamoReferenceCount = 1;
                } catch (Exception e) {
                    throw new RuntimeException("Failed to start shared DynamoDB", e);
                }
            } else {
                dynamoReferenceCount++;
            }
        }
    }

    // ========================================================================================
    // DATABASE CLEANUP
    // ========================================================================================

    private void cleanupMySQL() {
        if (databaseConfig.useSharedDatabase()) {
            synchronized (mysqlLock) {
                mysqlReferenceCount--;
                // Shared MySQL cleaned up by shutdown hook
            }
        } else {
            closeQuietly(isolatedMySql, "isolated MySQL");
            isolatedMySql = null;
            isolatedTestConfig = null;
        }
    }

    private void cleanupDynamoDB() {
        if (dynamoConfig.enabled()) {
            if (databaseConfig.useSharedDatabase()) {
                synchronized (dynamoLock) {
                    dynamoReferenceCount--;
                    // Shared DynamoDB cleaned up by shutdown hook
                }
            } else {
                stopDynamoQuietly(isolatedDynamo, "isolated DynamoDB");
                isolatedDynamo = null;
            }
        }
    }

    // ========================================================================================
    // GUICE CONFIGURATION
    // ========================================================================================

    private void createGuiceInjector() {
        TestConfiguration config = databaseConfig.useSharedDatabase() ? sharedTestConfig : isolatedTestConfig;
        DataSource dataSource = config.getDataSourceFactory().getDataSource();

        Collection<Module> modules = new ArrayList<>(databaseConfig.modules());
        modules.add(createMyBatisModule(dataSource));

        if (dynamoConfig.enabled()) {
            modules.add(createDynamoDBModule());
        }

        injector = Guice.createInjector(modules);
    }

    private MyBatisModule createMyBatisModule(DataSource dataSource) {
        return new MyBatisModule() {
            @Override
            protected void initialize() {
                environmentId(DEFAULT_ENVIRONMENT);
                install(JdbcHelper.MySQL);
                bind(DataSource.class).toInstance(dataSource);
                bindTransactionFactoryType(JdbcTransactionFactory.class);
                addMapperClasses(databaseConfig.mappers());
            }
        };
    }

    private DynamoDBModule createDynamoDBModule() {
        int port = databaseConfig.useSharedDatabase()
                ? sharedDynamo.getDynamoServerPort()
                : isolatedDynamo.getDynamoServerPort();
        return new DynamoDBModule(createDynamoConfig(port));
    }

    // ========================================================================================
    // HELPER METHODS
    // ========================================================================================

    private void runMigration(TestConfiguration config) {
        MyPooledDataSourceFactory factory = config.getDataSourceFactory();
        ConnectionSettings settings = new ConnectionSettings(
                factory.getUrl(),
                factory.getUserName(),
                factory.getPassword(),
                false);

        migrationRunner.migrate(settings, new MigrationOptions(
                DEFAULT_MIGRATION_TYPE,
                null,
                new LinkedHashSet<>(databaseConfig.services())));
    }

    private DynamoDbConfig createDynamoConfig(int port) {
        return DynamoDbConfig.builder()
                .regionEndpoint("http://localhost:" + port)
                .environment(DEFAULT_ENVIRONMENT)
                .signingRegion(DEFAULT_SIGNING_REGION)
                .build();
    }

    private void closeQuietly(AutoCloseable resource, String name) {
        if (resource != null) {
            try {
                resource.close();
            } catch (Exception e) {
                System.err.println("Error shutting down " + name + ": " + e.getMessage());
            }
        }
    }

    /**
     * Safely stops DynamoDB ServerSupport with logging.
     */
    private void stopDynamoQuietly(ServerSupport dynamo, String name) {
        if (dynamo != null) {
            try {
                dynamo.stop();
            } catch (Exception e) {
                System.err.println("Error shutting down " + name + ": " + e.getMessage());
            }
        }
    }

    /**
     * Static method for shutdown hook to clean shared resources.
     */
    private static void closeQuietlyStatic(AutoCloseable resource, String name) {
        if (resource != null) {
            try {
                resource.close();
                System.out.println("Successfully shut down " + name);
            } catch (Exception e) {
                System.err.println("Error shutting down " + name + ": " + e.getMessage());
            }
        }
    }

    /**
     * Static method for shutdown hook to stop shared DynamoDB.
     */
    private static void stopDynamoQuietlyStatic(ServerSupport dynamo, String name) {
        if (dynamo != null) {
            try {
                dynamo.stop();
                System.out.println("Successfully shut down " + name);
            } catch (Exception e) {
                System.err.println("Error shutting down " + name + ": " + e.getMessage());
            }
        }
    }

    // ========================================================================================
    // PUBLIC API
    // ========================================================================================

    public <T> T getInstance(Class<T> type) {
        return injector.getInstance(type);
    }

    // ========================================================================================
    // SHUTDOWN HOOK
    // ========================================================================================

    static {
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            closeQuietlyStatic(sharedMySql, "shared MySQL");
            stopDynamoQuietlyStatic(sharedDynamo, "shared DynamoDB");
        }));
    }
}