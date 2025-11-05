package com.inttra.mercury.auth.config;

import com.inttra.mercury.AuthServiceConfig;
import com.inttra.mercury.auth.model.SamlMessageDetail;
import com.inttra.mercury.auth.model.TokenWrapper;
import com.inttra.mercury.cloudsdk.aws.config.AwsCredentialsProviderWrapper;
import com.inttra.mercury.cloudsdk.aws.config.AwsRegionWrapper;
import com.inttra.mercury.cloudsdk.database.command.DynamoDbAdminCommand;
import com.inttra.mercury.cloudsdk.database.config.DynamoDbClientConfig;
import com.inttra.mercury.cloudsdk.database.util.DynamoDbAdminUtil;
import com.inttra.mercury.cloudsdk.database.util.EntityTableMetadata;
import com.inttra.mercury.sso.common.model.SSOMessageDetail;
import com.inttra.mercury.sso.oauth.model.OAuthMetadata;
import com.inttra.mercury.sso.saml.model.SAMLMetadata;
import io.dropwizard.core.setup.Bootstrap;
import lombok.extern.slf4j.Slf4j;
import net.sourceforge.argparse4j.inf.Namespace;
import software.amazon.awssdk.auth.credentials.DefaultCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.regions.providers.DefaultAwsRegionProviderChain;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;

import java.net.URI;
import java.util.List;

/**
 * DynamoDB admin command for Auth service using cloud-sdk-aws wrappers.
 * <p>
 * This command extends {@link DynamoDbAdminCommand} and creates/manages the following DynamoDB tables:
 * <ul>
 *   <li><strong>TokenWrapper</strong> - Token storage with TTL support</li>
 *   <li><strong>SAMLMetadata</strong> - SAML IdP metadata with GSI for provider queries</li>
 *   <li><strong>OAuthMetadata</strong> - OAuth/OIDC provider metadata with GSI</li>
 *   <li><strong>SSOMessageDetail</strong> - SSO message state tracking with TTL</li>
 *   <li><strong>SamlMessageDetail</strong> - SAML-specific message details with TTL</li>
 * </ul>
 * <p>
 * Unlike the legacy {@link DynamoTableCommand} which directly uses AWS SDK classes,
 * this command leverages the cloud-sdk-aws wrapper infrastructure for:
 * <ul>
 *   <li>Automatic table metadata extraction from entity annotations</li>
 *   <li>Automatic GSI creation and management</li>
 *   <li>Automatic TTL configuration</li>
 *   <li>Automatic Stream configuration</li>
 *   <li>Consistent error handling and logging</li>
 *   <li>Table name prefix management</li>
 * </ul>
 *
 * <h3>Configuration</h3>
 * The command reads configuration from {@link AuthServiceConfig} which includes:
 * <ul>
 *   <li>DynamoDB region and endpoint</li>
 *   <li>Table name environment prefix</li>
 *   <li>Provisioned throughput settings</li>
 *   <li>Credentials configuration</li>
 * </ul>
 *
 * @see DynamoDbAdminCommand
 * @see DynamoTableCommand
 */
@Slf4j
public final class AuthDynamoDbAdminCommand extends DynamoDbAdminCommand<AuthServiceConfig> {

    /** List of entity classes representing Auth DynamoDB tables. */
    private static final List<Class<?>> ENTITY_CLASSES = List.of(
        TokenWrapper.class,
        SAMLMetadata.class,
        OAuthMetadata.class,
        SSOMessageDetail.class,
        SamlMessageDetail.class
    );

    /**
     * Test-only override for the DynamoDB client. When supplied (typically via integration tests)
     * the lifecycle of the client is managed externally and will not be closed here.
     */
    private DynamoDbClient overrideClient;

    /** Default constructor. */
    public AuthDynamoDbAdminCommand() {
        super(ENTITY_CLASSES, createDefaultClientConfig());
        log.info("AuthDynamoDbAdminCommand initialized with {} entity classes", ENTITY_CLASSES.size());
    }

    /**
     * Inject an externally managed DynamoDB client. Intended for integration tests, so table
     * creation visibility matches later assertions executed with the same instance.
     *
     * @param client externally managed client (must not be null)
     */
    public void setOverrideClient(final DynamoDbClient client) {
        if (client == null) {
            throw new IllegalArgumentException("client must not be null");
        }
        this.overrideClient = client;
    }

    /**
     * Creates a default DynamoDB client configuration with a dynamically resolved region.
     * Falls back to us-east-1 if resolution fails.
     */
    private static DynamoDbClientConfig createDefaultClientConfig() {
        final String regionValue = resolveRegion();
        return DynamoDbClientConfig.builder()
            .region(AwsRegionWrapper.of(regionValue))
            .credentialsProvider(AwsCredentialsProviderWrapper.of(DefaultCredentialsProvider.create()))
            .build();
    }

    /** Resolve AWS region using default provider chain, falling back to us-east-1. */
    private static String resolveRegion() {
        try {
            final DefaultAwsRegionProviderChain regionProvider = new DefaultAwsRegionProviderChain();
            final Region resolved = regionProvider.getRegion();
            if (resolved != null) {
                return resolved.id();
            }
        } catch (final Exception e) {
            log.warn("Could not resolve AWS region from default provider chain; falling back.", e);
        }
        return "us-east-1"; // TODO get default from AuthServiceConfig
    }

    @Override
    protected DynamoDbClient createDynamoDbClient(final AuthServiceConfig configuration) {
        // Use override if provided (test scenario)
        if (overrideClient != null) {
            log.debug("Using injected override DynamoDbClient");
            return overrideClient; // lifecycle managed externally
        }

        final AuthDynamoConfig dynamoConfig = configuration.getDynamoDbConfig();
        if (dynamoConfig == null) {
            throw new IllegalArgumentException("dynamoDbConfig must not be null in configuration");
        }
        final String region = dynamoConfig.getRegion();
        final String endpointOverride = dynamoConfig.getEndpointOverride();

        var builder = DynamoDbClient.builder();
        if (region != null && !region.isBlank()) {
            builder = builder.region(Region.of(region));
        }
        if (endpointOverride != null && !endpointOverride.isBlank()) {
            try {
                final URI endpointUri = URI.create(endpointOverride);
                builder = builder.endpointOverride(endpointUri);
            } catch (final IllegalArgumentException e) {
                log.error("Invalid endpoint override URI: {}. Using default AWS endpoint.", endpointOverride, e);
            }
        }
        log.info("Creating DynamoDB client (region={}, endpointOverride={})", region, endpointOverride);
        return builder.build();
    }

    @Override
    protected void run(final Bootstrap<AuthServiceConfig> bootstrap,
                       final Namespace namespace,
                       final AuthServiceConfig configuration) {
        final AuthDynamoConfig dynamoConfig = configuration.getDynamoDbConfig();
        if (dynamoConfig == null) {
            throw new IllegalArgumentException("dynamoDbConfig must not be null");
        }
        final String tablePrefix = dynamoConfig.getEnvironment();
        if (tablePrefix == null || tablePrefix.isBlank()) {
            throw new IllegalArgumentException("environment (table prefix) must not be blank");
        }

        log.info("Starting DynamoDB administration for Auth service (prefix={})", tablePrefix);
        final boolean createdInternally = (overrideClient == null);
        final DynamoDbClient client = createdInternally ? createDynamoDbClient(configuration) : overrideClient;

        try {
            for (final Class<?> entityClass : ENTITY_CLASSES) {
                final EntityTableMetadata original = EntityTableMetadata.fromEntityClass(entityClass);
                final String tableName = tablePrefix + "_" + original.getTableName();

                final EntityTableMetadata metadata = new EntityTableMetadata(
                    tableName,
                    original.getKeySchema(),
                    original.getAttributeDefinitions(),
                    original.getProvisionedThroughput(),
                    original.getGlobalSecondaryIndexes(),
                    original.getTtlAttributeName().orElse(null),
                    original.getStreamViewType().orElse(null),
                    original.isOnDemandMode()
                );

                log.info("Ensuring table exists: {}", metadata.getTableName());
                createTableWithGsisIfNotExists(client, metadata);

                // TTL
                metadata.getTtlAttributeName().ifPresent(ttlAttr -> {
                    log.info("Enabling TTL on attribute '{}' for table '{}'", ttlAttr, metadata.getTableName());
                    DynamoDbAdminUtil.enableTimeToLive(client, metadata.getTableName(), ttlAttr);
                });

                // Streams
                metadata.getStreamViewType().ifPresent(viewType -> {
                    log.info("Enabling Streams (viewType={}) for table '{}'", viewType, metadata.getTableName());
                    DynamoDbAdminUtil.enableStreams(client, metadata.getTableName(), viewType);
                });
            }
            log.info("DynamoDB administration completed successfully for prefix '{}'", tablePrefix);
        } catch (final Exception e) {
            log.error("Failed to complete DynamoDB administration (prefix={})", tablePrefix, e);
            throw new RuntimeException("DynamoDB administration failed", e);
        } finally {
            if (createdInternally && client != null) {
                client.close();
            }
        }
    }
}
