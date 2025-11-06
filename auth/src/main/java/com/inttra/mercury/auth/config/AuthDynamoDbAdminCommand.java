package com.inttra.mercury.auth.config;

import com.inttra.mercury.AuthServiceConfig;
import com.inttra.mercury.auth.model.SamlMessageDetail;
import com.inttra.mercury.auth.model.TokenWrapper;
import com.inttra.mercury.cloudsdk.database.command.DynamoDbAdminCommand;
import com.inttra.mercury.cloudsdk.database.config.BaseDynamoDbConfig;
import com.inttra.mercury.cloudsdk.database.config.DynamoDbClientConfig;
import com.inttra.mercury.sso.common.model.SSOMessageDetail;
import com.inttra.mercury.sso.oauth.model.OAuthMetadata;
import com.inttra.mercury.sso.saml.model.SAMLMetadata;
import lombok.extern.slf4j.Slf4j;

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
 */
@Slf4j
public class AuthDynamoDbAdminCommand extends DynamoDbAdminCommand<AuthServiceConfig> {

    /** List of entity classes representing Auth DynamoDB tables. */
    private static final List<Class<?>> ENTITY_CLASSES = List.of(
        TokenWrapper.class,
        SAMLMetadata.class,
        OAuthMetadata.class,
        SSOMessageDetail.class,
        SamlMessageDetail.class
    );

    /** Default constructor. */
    public AuthDynamoDbAdminCommand() {
        super(ENTITY_CLASSES);
        log.info("AuthDynamoDbAdminCommand initialized with {} entity classes", ENTITY_CLASSES.size());
    }

    @Override
    protected DynamoDbClientConfig resolveClientConfig(final AuthServiceConfig configuration) {
        if (configuration == null) {
            throw new IllegalArgumentException("configuration must not be null");
        }
        
        final BaseDynamoDbConfig dynamoConfig = configuration.getDynamoDbConfig();
        if (dynamoConfig == null) {
            throw new IllegalArgumentException("dynamoDbConfig must not be null");
        }

        return dynamoConfig.toClientConfigBuilder()
            .consistentRead(false)
            .build();
    }
}
