package com.inttra.mercury.emailservice.persistence;

import com.inttra.mercury.cloudsdk.database.api.id.DefaultPartitionKey;
import com.inttra.mercury.cloudsdk.database.config.DynamoRepositoryConfig;
import com.inttra.mercury.cloudsdk.database.impl.EnhancedDynamoRepository;
import com.inttra.mercury.emailservice.model.BlacklistEmail;
import com.inttra.mercury.test.dynamodb.BaseDynamoDbIT;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("BlacklistEmailDao Integration Tests")
@Tag("integration")
class BlacklistEmailDaoIT extends BaseDynamoDbIT {

    private static final String TABLE_NAME = "blacklisted_email";

    private BlacklistEmailDao dao;
    private DynamoDbTable<BlacklistEmail> table;

    @BeforeEach
    void setUp() {
        // Use BaseDynamoDbIT helper to create table from annotated bean
        table = createTable(TABLE_NAME, BlacklistEmail.class);

        final DynamoRepositoryConfig repositoryConfig = DynamoRepositoryConfig.builder()
                .domainType(BlacklistEmail.class)
                .isFindAllUnpaginatedScanEnabled(false)
                .build();

        final EnhancedDynamoRepository<BlacklistEmail, DefaultPartitionKey<String>> repository =
                new EnhancedDynamoRepository<>(dynamoDbClient, enhancedClient, TABLE_NAME, BlacklistEmail.class, repositoryConfig);

        dao = new BlacklistEmailDao(repository);
    }

    @Nested
    class CrudOperations {

        @Test
        void shouldSaveAndFindByEmailAddress() {
            final BlacklistEmail b = createTestEntry("user1@example.com");
            final BlacklistEmail saved = dao.save(b);

            assertThat(saved).isNotNull();

            final Optional<BlacklistEmail> found = dao.findByEmailAddress("user1@example.com");
            assertThat(found).isPresent();
            assertThat(found.get().getEmailAddress()).isEqualTo("user1@example.com");
        }

        @Test
        void shouldFindByEmailAddresses() {
            dao.save(createTestEntry("a1@example.com"));
            dao.save(createTestEntry("a2@example.com"));

            final List<String> emails = new ArrayList<>();
            emails.add("a1@example.com");
            emails.add("a2@example.com");

            final List<BlacklistEmail> results = dao.findByEmailAddresses(emails);
            assertThat(results).hasSize(2);
        }

        @Test
        void shouldGetByEmailAddressUsingQuerySpec() {
            dao.save(createTestEntry("qs@example.com"));

            final BlacklistEmail res = dao.getByEmailAddress("qs@example.com");
            assertThat(res).isNotNull();
            assertThat(res.getEmailAddress()).isEqualTo("qs@example.com");
        }

        @Test
        void shouldDeleteAndExists() {
            dao.save(createTestEntry("exists@example.com"));
            assertThat(dao.exists("exists@example.com")).isTrue();

            dao.deleteByEmailAddress("exists@example.com");
            assertThat(dao.exists("exists@example.com")).isFalse();
        }

        @Test
        void shouldDeleteEntity() {
            final BlacklistEmail e = createTestEntry("delobj@example.com");
            dao.save(e);
            assertThat(dao.findByEmailAddress("delobj@example.com")).isPresent();

            dao.delete(e);
            assertThat(dao.findByEmailAddress("delobj@example.com")).isEmpty();
        }
    }

    @Nested
    class ScanTests {

        @Test
        void shouldScanAllWithExclusiveStartKey() {
            // create 7 entries
            for (int i = 0; i < 7; i++) {
                dao.save(createTestEntry("scan" + i + "@example.com"));
            }

            final List<BlacklistEmail> first = dao.scanAll(5, null);
            assertThat(first).hasSize(5);

            final String last = first.get(first.size() - 1).getEmailAddress();
            final List<BlacklistEmail> second = dao.scanAll(5, last);
            // remaining should be 2
            assertThat(second.size()).isEqualTo(2);
        }
    }

    private BlacklistEmail createTestEntry(final String email) {
        return BlacklistEmail.builder()
                .emailAddress(email)
                .type("Test")
                .subType("S")
                .build();
    }
}
