package com.inttra.mercury.base;

import com.amazonaws.services.dynamodbv2.local.main.ServerRunner;
import com.amazonaws.services.dynamodbv2.local.server.DynamoDBProxyServer;
import com.google.inject.Guice;
import com.google.inject.Injector;
import com.google.inject.Module;
import com.inttra.mercury.db.migration.ConnectionSettings;
import com.inttra.mercury.db.migration.DbMigrationRunner;
import com.inttra.mercury.db.migration.MigrationOptions;
import com.inttra.mercury.test.dynamodb.BaseDynamoDbIT;
import com.inttra.mercury.test.dynamodb.config.DynamoDbTestConfig;
import org.apache.ibatis.transaction.jdbc.JdbcTransactionFactory;
import org.junit.jupiter.api.AfterAll;
import org.mybatis.guice.MyBatisModule;
import org.mybatis.guice.datasource.helper.JdbcHelper;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedClient;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;

import javax.sql.DataSource;
import java.net.ServerSocket;
import java.net.URI;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Base class for integration tests that require both MyBatis/MySQL (via Guice) and DynamoDB testing.
 * 
 * <p>This class combines the MyBatis/MySQL/Guice infrastructure from the legacy integration-test-commons
 * library with the DynamoDB testing capabilities from dynamo-integration-test library.</p>
 *
 * <ul>
 *   <li><b>Extends:</b> {@link BaseDynamoDbIT} - Provides AWS SDK 2.x DynamoDB Local testing</li>
 *   <li><b>Provides:</b> Static setup methods for MySQL, MyBatis mappers, and Guice dependency injection</li>
 * </ul>
 * 
 * <h3>Usage with JUnit 4 (via Vintage Engine):</h3>
 *
 * <pre>{@code
 * @Category(IntegrationTest.class)
 * public class MyIntegrationTest extends BaseMyBatisDynamoIT {
 *     
 *     @BeforeClass
 *     public static void setupTestEnvironment() {
 *         setupMyBatisAndGuice(
 *             Arrays.asList(UserMapper.class, ClientMapper.class),  // MyBatis mappers
 *             Arrays.asList(),  // Additional Guice modules (optional)
 *             ServiceName.AUTH, ServiceName.NETWORK_PARTICIPANT
 *         );
 *     }
 *     
 *     @AfterClass
 *     public static void teardownTestEnvironment() {
 *         teardownMyBatis();
 *     }
 *     
 *     @Before
 *     public void setupTest() {
 *         // Create DynamoDB tables using inherited methods
 *         createTable("token", TokenWrapper.class);
 *         
 *         // Create repositories manually for DynamoDB DAOs
 *         // See RegistrationDaoIT for the pattern
 *     }
 *     
 *     @Test
 *     public void testMyFeature() {
 *         // Get MyBatis DAOs from Guice injector
 *         UserDao userDao = getInstance(UserDao.class);
 *         
 *         // Use DynamoDB via inherited dynamoDbClient or enhancedClient
 *         // Your test logic here
 *     }
 * }
 * }</pre>
 * 
 * <h3>Key Features:</h3>
 * <ul>
 *   <li><b>MySQL:</b> Embedded MySQL server for MyBatis operations</li>
 *   <li><b>DynamoDB:</b> AWS SDK 2.x DynamoDB Local testing via {@link BaseDynamoDbIT}</li>
 *   <li><b>MyBatis:</b> Support for MyBatis mappers and SQL operations</li>
 *   <li><b>Guice:</b> Dependency injection for MyBatis DAOs and services</li>
 *   <li><b>Database Migrations:</b> Automatic schema setup via DbMigrationRunner</li>
 * </ul>
 * 
 *
 * @see BaseDynamoDbIT
 */
public abstract class BaseMyBatisDynamoIT extends BaseDynamoDbIT {

    private static EmbeddedMySqlLauncher mySqlLauncher;
    private static Injector injector;
    private static DbMigrationRunner migrationRunner;
    
    // Static DynamoDB infrastructure (since we're using JUnit 4 / Vintage)
    private static DynamoDBProxyServer dynamoDbServer;
    private static DynamoDbClient staticDynamoDbClient;
    private static DynamoDbEnhancedClient staticEnhancedClient;
    private static DynamoDbTestConfig staticTestConfig;
    
    private static final String REGION = "us-east-1";
    private static final String ACCESS_KEY = "AKIAIOSFODNN7EXAMPLE";
    private static final String SECRET_KEY = "wJalrXUtnFEMI/K7MDENG/bPxRfiCYEXAMPLEKEY";

    /**
     * Initializes DynamoDB Local server and clients for JUnit 4 tests.
     * 
     * <p>This method must be called before using any DynamoDB functionality.
     * It starts an embedded DynamoDB Local server and creates the clients.</p>
     * 
     * <p><b>Important:</b> Call this method from {@code @BeforeClass} (JUnit 4), 
     * along with or before {@link #setupMyBatisAndGuice}.</p>
     */
    protected static void startDynamoDb() {
        try {
            // Find an available port
            final int port;
            try (final ServerSocket socket = new ServerSocket(0)) {
                port = socket.getLocalPort();
            }
            
            // Configure and start DynamoDB Local
            // Note: native libs are in auth/native-libs (copied by maven-dependency-plugin)
            System.setProperty("sqlite4java.library.path", "native-libs");
            
            final String[] localArgs = {"-inMemory", "-port", String.valueOf(port)};
            dynamoDbServer = ServerRunner.createServerFromCommandLineArgs(localArgs);
            dynamoDbServer.start();
            
            final String endpoint = "http://localhost:" + port;
            System.out.println("DynamoDB Local started at: " + endpoint);
            
            // Create DynamoDB client with configuration for local testing
            staticDynamoDbClient = DynamoDbClient.builder()
                    .endpointOverride(URI.create(endpoint))
                    .region(Region.of(REGION))
                    .credentialsProvider(StaticCredentialsProvider.create(
                            AwsBasicCredentials.create(ACCESS_KEY, SECRET_KEY)))
                    .overrideConfiguration(builder -> builder
                            .putHeader("Accept-Encoding", "identity"))
                    .build();
            
            // Create Enhanced client
            staticEnhancedClient = DynamoDbEnhancedClient.builder()
                    .dynamoDbClient(staticDynamoDbClient)
                    .build();
            
            // Create test config
            staticTestConfig = DynamoDbTestConfig.builder()
                    .endpointUrl(endpoint)
                    .region(REGION)
                    .accessKey(ACCESS_KEY)
                    .secretKey(SECRET_KEY)
                    .build();
                    
            System.out.println("DynamoDB clients initialized successfully");
            
        } catch (final Exception e) {
            throw new RuntimeException("Failed to start DynamoDB Local", e);
        }
    }
    
    /**
     * Stops DynamoDB Local server and closes clients.
     * 
     * <p><b>Important:</b> Call this method from {@code @AfterClass} (JUnit 4).</p>
     */
    protected static void stopDynamoDb() {
        if (staticDynamoDbClient != null) {
            try {
                staticDynamoDbClient.close();
            } catch (final Exception e) {
                System.err.println("Error closing DynamoDB client: " + e.getMessage());
            } finally {
                staticDynamoDbClient = null;
            }
        }
        
        if (dynamoDbServer != null) {
            try {
                dynamoDbServer.stop();
            } catch (final Exception e) {
                System.err.println("Error stopping DynamoDB Local: " + e.getMessage());
            } finally {
                dynamoDbServer = null;
            }
        }
        
        staticEnhancedClient = null;
        staticTestConfig = null;
    }
    
    /**
     * Initializes the instance DynamoDB clients from static clients.
     * 
     * <p>This method should be called in {@code @Before} (JUnit 4) to set up the
     * instance fields inherited from {@link BaseDynamoDbIT}.</p>
     */
    protected void initializeDynamoDbClients() {
        if (staticDynamoDbClient == null || staticEnhancedClient == null || staticTestConfig == null) {
            throw new IllegalStateException(
                    "DynamoDB not initialized. Call startDynamoDb() in @BeforeClass first.");
        }
        setupDynamoDb(staticDynamoDbClient, staticEnhancedClient, staticTestConfig);
    }

    /**
     * Sets up MyBatis, MySQL, and Guice infrastructure for integration tests.
     * 
     * <p>This method:</p>
     * <ol>
     *   <li>Starts an embedded MySQL server</li>
     *   <li>Runs database migrations for specified services</li>
     *   <li>Creates a Guice injector with MyBatis module for SQL operations</li>
     * </ol>
     * 
     * <p><b>Important:</b> Call this method from {@code @BeforeClass} (JUnit 4).</p>
     * 
     * <p><b>DynamoDB Setup:</b> DynamoDB repositories are NOT created by this method.
     * You must create them manually in your test setup. See class-level Javadoc for the pattern.</p>
     * 
     * @param mybatisMappers List of MyBatis mapper interfaces (e.g., UserMapper.class, ClientMapper.class)
     * @param additionalModules List of additional Guice modules to include (optional, can be empty)
     * @param serviceNames Service names for database migrations (e.g., ServiceName.AUTH, ServiceName.NETWORK_PARTICIPANT)
     */
    protected static void setupMyBatisAndGuice(
            final List<Class<?>> mybatisMappers,
            final List<Module> additionalModules,
            final String... serviceNames) {
        
        try {
            // Start embedded MySQL server
            mySqlLauncher = new EmbeddedMySqlLauncher();
            mySqlLauncher.start();

            // Get connection details
            final MyPooledDataSourceFactory dataSourceFactory = mySqlLauncher.getDataSourceFactory();
            final String url = dataSourceFactory.getUrl();
            final String user = dataSourceFactory.getUserName();
            final String password = dataSourceFactory.getPassword();

            // Run database migrations
            if (serviceNames != null && serviceNames.length > 0) {
                final ConnectionSettings connectionSettings = new ConnectionSettings(url, user, password, false);
                final List<String> services = Arrays.asList(serviceNames);
                migrationRunner = new DbMigrationRunner();
                migrationRunner.migrate(connectionSettings, 
                        new MigrationOptions("test", null, new java.util.LinkedHashSet<>(services)));
            }

            // Create Guice injector with MyBatis module
            final DataSource dataSource = dataSourceFactory.getDataSource();
            final List<Module> allModules = new ArrayList<>();
            
            if (additionalModules != null) {
                allModules.addAll(additionalModules);
            }
            
            // Add MyBatis module
            allModules.add(new MyBatisModule() {
                @Override
                protected void initialize() {
                    environmentId("development");
                    install(JdbcHelper.MySQL);

                    bind(DataSource.class).toInstance(dataSource);
                    bindTransactionFactoryType(JdbcTransactionFactory.class);

                    if (mybatisMappers != null && !mybatisMappers.isEmpty()) {
                        addMapperClasses(mybatisMappers);
                    }
                }
            });

            // Note: DynamoDB entities are handled by the BaseDynamoDbIT infrastructure
            // Individual repositories should be created in test setup using EnhancedDynamoRepository
            //   1. Create table in @BeforeEach with createTable() or createTableWithGsi()
            //   2. Get table reference: enhancedClient.table(tableName, TableSchema.fromBean(Entity.class))
            //   3. Create repository: new EnhancedDynamoRepository(dynamoDbClient, enhancedClient, tableName, Entity.class, config)
            //   4. Pass repository to DAO constructor

            injector = Guice.createInjector(allModules);

        } catch (final Exception e) {
            throw new RuntimeException("Failed to setup MyBatis and Guice", e);
        }
    }

    /**
     * Tears down MyBatis, MySQL, and DynamoDB infrastructure.
     * 
     * <p>This method stops the embedded MySQL server and DynamoDB Local, and releases resources.</p>
     * 
     * <p><b>Important:</b> Call this method from {@code @AfterAll} (JUnit 5) or {@code @AfterClass} (JUnit 4).</p>
     */
    @AfterAll
    protected static void teardownMyBatis() {
        // Stop DynamoDB
        stopDynamoDb();
        
        // Stop MySQL
        if (mySqlLauncher != null) {
            try {
                mySqlLauncher.close();
            } catch (final Exception e) {
                // Log error but don't fail the test
                System.err.println("Error stopping embedded MySQL server: " + e.getMessage());
            } finally {
                mySqlLauncher = null;
            }
        }
        injector = null;
        migrationRunner = null;
    }

    /**
     * Retrieves a Guice-managed instance of the specified class.
     * 
     * <p>Use this method to get DAOs, services, or other components managed by Guice.</p>
     * 
     * @param <T> The type of instance to retrieve
     * @param clazz The class of the instance to retrieve
     * @return The Guice-managed instance
     * @throws IllegalStateException if Guice has not been initialized via {@link #setupMyBatisAndGuice}
     */
    protected static <T> T getInstance(final Class<T> clazz) {
        if (injector == null) {
            throw new IllegalStateException(
                    "Guice injector not initialized. Call setupMyBatisAndGuice() in @BeforeAll/@BeforeClass first.");
        }
        return injector.getInstance(clazz);
    }
}
