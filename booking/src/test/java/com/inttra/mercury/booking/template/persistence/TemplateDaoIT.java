package com.inttra.mercury.booking.template.persistence;

import com.inttra.mercury.booking.template.model.Template;
import com.inttra.mercury.cloudsdk.database.api.id.DefaultCompositeKey;
import com.inttra.mercury.cloudsdk.database.config.DynamoRepositoryConfig;
import com.inttra.mercury.cloudsdk.database.impl.EnhancedDynamoRepository;
import com.inttra.mercury.test.dynamodb.BaseDynamoDbIT;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Date;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Integration tests for {@link TemplateDao}.
 * Uses DynamoDB Local (embedded) via {@link BaseDynamoDbIT}.
 *
 * <p>Note: Template and TemplateSummary share the same DynamoDB table "Template".
 * TemplateSummaryDaoIT covers TemplateSummary-specific queries (findByCompanyId,
 * findByCompanyIdAndCarrierId, etc.). This test focuses on Template-specific operations.</p>
 */
@DisplayName("TemplateDao Integration Tests")
@Tag("integration")
class TemplateDaoIT extends BaseDynamoDbIT {

    private static final String TABLE_NAME = "Template";

    private TemplateDao dao;
    private EnhancedDynamoRepository<Template, DefaultCompositeKey<String, String>> repository;

    @BeforeEach
    void setUp() {
        createTable(TABLE_NAME, Template.class);

        final DynamoRepositoryConfig repositoryConfig = DynamoRepositoryConfig.builder()
                .domainType(Template.class)
                .isFindAllUnpaginatedScanEnabled(false)
                .build();

        repository = new EnhancedDynamoRepository<>(
                dynamoDbClient,
                enhancedClient,
                TABLE_NAME,
                Template.class,
                repositoryConfig
        );

        dao = new TemplateDao(repository);
    }

    private Template buildTemplate(Integer companyId, String name, String data) {
        Template t = new Template();
        t.setHashKey(String.valueOf(companyId));
        t.setSortKey(Template.calcSortKey(name));
        t.setName(name);
        t.setData(data);
        t.setFormatVersion("2.0");
        t.setExpiresOn(Template.calcExpiresOn(OffsetDateTime.now(ZoneOffset.UTC)));
        return t;
    }

    private Template buildTemplate(Integer companyId, String name) {
        return buildTemplate(companyId, name, "{\"bookingType\":\"FCL\"}");
    }

    @Nested
    @DisplayName("Save Operations")
    class SaveOperations {

        @Test
        @DisplayName("should save and retrieve a template")
        void shouldSaveAndRetrieve() {
            Template template = buildTemplate(100, "my-booking-template");

            Template saved = dao.save(template);
            assertThat(saved).isNotNull();

            Optional<Template> found = dao.findByCompanyIdAndName(100, "my-booking-template");
            assertThat(found).isPresent();
            assertThat(found.get().getName()).isEqualTo("my-booking-template");
            assertThat(found.get().getData()).isEqualTo("{\"bookingType\":\"FCL\"}");
            assertThat(found.get().getFormatVersion()).isEqualTo("2.0");
        }

        @Test
        @DisplayName("should overwrite existing template on save")
        void shouldOverwriteOnSave() {
            Template original = buildTemplate(101, "overwrite-test", "original-data");
            dao.save(original);

            Template updated = buildTemplate(101, "overwrite-test", "updated-data");
            dao.save(updated);

            Optional<Template> found = dao.findByCompanyIdAndName(101, "overwrite-test");
            assertThat(found).isPresent();
            assertThat(found.get().getData()).isEqualTo("updated-data");
        }

        @Test
        @DisplayName("should save template with large data payload")
        void shouldSaveLargeDataPayload() {
            String largeData = "x".repeat(50000);
            Template template = buildTemplate(102, "large-template", largeData);

            dao.save(template);

            Optional<Template> found = dao.findByCompanyIdAndName(102, "large-template");
            assertThat(found).isPresent();
            assertThat(found.get().getData()).hasSize(50000);
        }
    }

    @Nested
    @DisplayName("FindByCompanyIdAndName Operations")
    class FindByCompanyIdAndNameOperations {

        @Test
        @DisplayName("should find template by company ID and name")
        void shouldFindByCompanyIdAndName() {
            dao.save(buildTemplate(200, "template-alpha"));
            dao.save(buildTemplate(200, "template-beta"));

            Optional<Template> found = dao.findByCompanyIdAndName(200, "template-alpha");
            assertThat(found).isPresent();
            assertThat(found.get().getName()).isEqualTo("template-alpha");
        }

        @Test
        @DisplayName("should return empty for non-existent template name")
        void shouldReturnEmptyForNonExistent() {
            Optional<Template> found = dao.findByCompanyIdAndName(999, "non-existent");
            assertThat(found).isEmpty();
        }

        @Test
        @DisplayName("should not find template from different company")
        void shouldNotFindFromDifferentCompany() {
            dao.save(buildTemplate(300, "shared-name"));

            Optional<Template> found = dao.findByCompanyIdAndName(301, "shared-name");
            assertThat(found).isEmpty();
        }
    }

    @Nested
    @DisplayName("Sort Key Calculation")
    class SortKeyTests {

        @Test
        @DisplayName("should use t_ prefix for sort key")
        void shouldUseTPrefix() {
            String sortKey = Template.calcSortKey("my-template");
            assertThat(sortKey).isEqualTo("t_my-template");
        }

        @Test
        @DisplayName("should store template with correct sort key format")
        void shouldStoreWithCorrectSortKey() {
            Template template = buildTemplate(400, "key-format-test");
            dao.save(template);

            Optional<Template> found = dao.findByCompanyIdAndName(400, "key-format-test");
            assertThat(found).isPresent();
            assertThat(found.get().getSortKey()).isEqualTo("t_key-format-test");
        }
    }

    @Nested
    @DisplayName("Delete Operations")
    class DeleteOperations {

        @Test
        @DisplayName("should delete template by company ID and name")
        void shouldDeleteByCompanyIdAndName() {
            dao.save(buildTemplate(500, "to-delete"));

            dao.delete(500, "to-delete");

            Optional<Template> found = dao.findByCompanyIdAndName(500, "to-delete");
            assertThat(found).isEmpty();
        }

        @Test
        @DisplayName("should not affect other templates when deleting one")
        void shouldNotAffectOtherTemplates() {
            dao.save(buildTemplate(600, "keep-me"));
            dao.save(buildTemplate(600, "delete-me"));

            dao.delete(600, "delete-me");

            assertThat(dao.findByCompanyIdAndName(600, "keep-me")).isPresent();
            assertThat(dao.findByCompanyIdAndName(600, "delete-me")).isEmpty();
        }

        @Test
        @DisplayName("should throw when deleting non-existent template")
        void shouldThrowOnDeleteNonExistent() {
            // deleteById performs a findById first and throws if not found
            assertThatThrownBy(() -> dao.delete(999, "non-existent"))
                    .isInstanceOf(IllegalArgumentException.class);
        }
    }

    @Nested
    @DisplayName("TTL / ExpiresOn Handling")
    class TtlHandling {

        @Test
        @DisplayName("should persist expiresOn correctly")
        void shouldPersistExpiresOn() {
            OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
            Date expectedExpiry = Template.calcExpiresOn(now);

            Template template = buildTemplate(700, "ttl-test");
            template.setExpiresOn(expectedExpiry);
            dao.save(template);

            Optional<Template> found = dao.findByCompanyIdAndName(700, "ttl-test");
            assertThat(found).isPresent();
            assertThat(found.get().getExpiresOn()).isNotNull();
            // DateEpochSecondAttributeConverter truncates to seconds
            assertThat(found.get().getExpiresOn().getTime() / 1000)
                    .isEqualTo(expectedExpiry.getTime() / 1000);
        }

        @Test
        @DisplayName("should calculate expiresOn as 366 days from now")
        void shouldCalculateExpiresOn366DaysFromNow() {
            OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
            Date expiresOn = Template.calcExpiresOn(now);

            // Should be ~366 days in the future (within 1 second tolerance)
            long expectedMillis = Date.from(now.plusDays(366).toInstant()).getTime();
            assertThat(expiresOn.getTime() / 1000).isEqualTo(expectedMillis / 1000);
        }
    }
}
