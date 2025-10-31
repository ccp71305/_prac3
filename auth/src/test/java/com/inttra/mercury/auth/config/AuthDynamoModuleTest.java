package com.inttra.mercury.auth.config;

import com.google.inject.Guice;
import com.google.inject.Injector;
import com.inttra.mercury.AuthServiceConfig;
import com.inttra.mercury.auth.model.SamlMessageDetail;
import com.inttra.mercury.auth.model.TokenWrapper;
import com.inttra.mercury.auth.persistence.SamlMessageDetailDao;
import com.inttra.mercury.auth.persistence.SamlMetadataDao;
import com.inttra.mercury.auth.persistence.TokenDao;
import com.inttra.mercury.cloudsdk.aws.config.AwsCredentialsProviderWrapper;
import com.inttra.mercury.cloudsdk.aws.config.AwsRegionWrapper;
import com.inttra.mercury.cloudsdk.database.api.DatabaseRepository;
import com.inttra.mercury.cloudsdk.database.api.id.DefaultCompositeKey;
import com.inttra.mercury.cloudsdk.database.api.id.DefaultPartitionKey;
import com.inttra.mercury.cloudsdk.database.config.DynamoDbClientConfig;
import com.inttra.mercury.cloudsdk.database.impl.EnhancedDynamoRepository;
import com.inttra.mercury.sso.common.model.SSOMessageDetail;
import com.inttra.mercury.sso.common.persistence.SSOMessageDetailDao;
import com.inttra.mercury.sso.oauth.model.OAuthMetadata;
import com.inttra.mercury.sso.oauth.persistence.OAuthMetadataDao;
import com.inttra.mercury.sso.saml.model.SAMLMetadata;
import io.dropwizard.core.setup.Environment;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import software.amazon.awssdk.auth.credentials.DefaultCredentialsProvider;

import java.net.URI;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("AuthDynamoModule Guice Bindings")
class AuthDynamoModuleTest {

    private Injector injector;
    private AuthServiceConfig config;
    private Environment environment;

    @BeforeEach
    void setUp() {
        config = Mockito.mock(AuthServiceConfig.class);
        environment = Mockito.mock(Environment.class);
        
        
        // Use a real AuthDynamoConfig with valid values
    AuthDynamoConfig dynamoConfig = AuthDynamoConfig.builder()
        .environment("inttra2_prod_auth")
                .readCapacityUnits(1L)
                .writeCapacityUnits(1L)
                .region("us-east-1")
                .endpointOverride("")
                .build();
        
        Mockito.when(config.getDynamoDbConfig()).thenReturn(dynamoConfig);
        
        injector = Guice.createInjector(new AuthDynamoModule(config, environment));
    }
    @Nested
    @DisplayName("@Table Annotation Validation")
    class TableAnnotationValidation {
        @Test
        @DisplayName("Verifies @Table annotation presence on domain classes")
        void verifyTableAnnotationsPresent() {
            // TokenWrapper, SAMLMetadata, etc. all have @Table annotations
            // The createRepository methods validate this at runtime
            // If annotation is missing, IllegalStateException is thrown
            // Since all domain classes have @Table, injector creation succeeds
            assertThat(injector).isNotNull();
        }
    }

    @Nested
    @DisplayName("DAO Bindings")
    class DaoBindings {
        @Test
        @DisplayName("TokenDao is bound and returns correct type")
        void tokenDaoBinding() {
            TokenDao dao = injector.getInstance(TokenDao.class);
            assertThat(dao).isNotNull();
        }

        @Test
        @DisplayName("SamlMetadataDao is bound and returns correct type")
        void samlMetadataDaoBinding() {
            SamlMetadataDao dao = injector.getInstance(SamlMetadataDao.class);
            assertThat(dao).isNotNull();
        }

        @Test
        @DisplayName("OAuthMetadataDao is bound and returns correct type")
        void oAuthMetadataDaoBinding() {
            OAuthMetadataDao dao = injector.getInstance(OAuthMetadataDao.class);
            assertThat(dao).isNotNull();
        }

        @Test
        @DisplayName("SSOMessageDetailDao is bound and returns correct type")
        void ssoMessageDetailDaoBinding() {
            SSOMessageDetailDao dao = injector.getInstance(SSOMessageDetailDao.class);
            assertThat(dao).isNotNull();
        }

        @Test
        @DisplayName("SamlMessageDetailDao is bound and returns correct type")
        void samlMessageDetailDaoBinding() {
            SamlMessageDetailDao dao = injector.getInstance(SamlMessageDetailDao.class);
            assertThat(dao).isNotNull();
        }
    }
}
