package com.inttra.mercury.booking.template.persistence;

import com.inttra.mercury.booking.template.model.TemplateSummary;
import com.inttra.mercury.cloudsdk.database.api.id.DefaultCompositeKey;
import com.inttra.mercury.cloudsdk.database.config.DynamoRepositoryConfig;
import com.inttra.mercury.cloudsdk.database.impl.EnhancedDynamoRepository;
import com.inttra.mercury.test.dynamodb.BaseDynamoDbIT;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.Date;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for {@link TemplateSummaryDao}.
 * Uses DynamoDB Local (embedded) via {@link BaseDynamoDbIT}.
 */
@DisplayName("TemplateSummaryDao Integration Tests")
@Tag("integration")
class TemplateSummaryDaoIT extends BaseDynamoDbIT {

    private static final String TABLE_NAME = "Template";

    private TemplateSummaryDao dao;
    private EnhancedDynamoRepository<TemplateSummary, DefaultCompositeKey<String, String>> repository;

    @BeforeEach
    void setUp() {
        createTable(TABLE_NAME, TemplateSummary.class);

        final DynamoRepositoryConfig repositoryConfig = DynamoRepositoryConfig.builder()
                .domainType(TemplateSummary.class)
                .isFindAllUnpaginatedScanEnabled(false)
                .build();

        repository = new EnhancedDynamoRepository<>(
                dynamoDbClient,
                enhancedClient,
                TABLE_NAME,
                TemplateSummary.class,
                repositoryConfig
        );

        dao = new TemplateSummaryDao(repository);
    }

    private TemplateSummary buildTemplate(Integer companyId, String name) {
        TemplateSummary ts = new TemplateSummary();
        ts.setHashKey(String.valueOf(companyId));
        ts.setSortKey(TemplateSummary.calcSortKey(name));
        ts.setName(name);
        ts.setExpiresOn(new Date(System.currentTimeMillis() + 86400000L));
        ts.setFormatVersion("1.0");
        return ts;
    }

    private TemplateSummary buildTemplate(Integer companyId, String name, Integer carrierId, String portCode) {
        TemplateSummary ts = buildTemplate(companyId, name);
        ts.setCarrierId(carrierId);
        ts.setPortOfDischargeLocationCode(portCode);
        return ts;
    }

    @Nested
    @DisplayName("Save Operations")
    class SaveOperations {

        @Test
        @DisplayName("should save and retrieve a template")
        void shouldSaveAndRetrieve() {
            TemplateSummary ts = buildTemplate(100, "my-template");

            TemplateSummary saved = dao.save(ts);
            assertThat(saved).isNotNull();

            Optional<TemplateSummary> found = dao.findByCompanyIdAndName(100, "my-template");
            assertThat(found).isPresent();
            assertThat(found.get().getName()).isEqualTo("my-template");
            assertThat(found.get().getFormatVersion()).isEqualTo("1.0");
        }
    }

    @Nested
    @DisplayName("Find by Company ID")
    class FindByCompanyIdTests {

        @Test
        @DisplayName("should find all templates for a company")
        void shouldFindAllForCompany() {
            dao.save(buildTemplate(200, "template-a"));
            dao.save(buildTemplate(200, "template-b"));
            dao.save(buildTemplate(999, "template-c"));

            List<TemplateSummary> results = dao.findByCompanyId(200);

            assertThat(results).hasSize(2);
            assertThat(results).extracting(TemplateSummary::getName)
                    .containsExactlyInAnyOrder("template-a", "template-b");
        }

        @Test
        @DisplayName("should return empty list for non-existent company")
        void shouldReturnEmptyForNonExistent() {
            List<TemplateSummary> results = dao.findByCompanyId(12345);
            assertThat(results).isEmpty();
        }
    }

    @Nested
    @DisplayName("Find by Company ID and Carrier ID")
    class FindByCompanyIdAndCarrierIdTests {

        @Test
        @DisplayName("should filter templates by carrier ID")
        void shouldFilterByCarrierId() {
            dao.save(buildTemplate(300, "tmpl-carrier1", 10, "USLAX"));
            dao.save(buildTemplate(300, "tmpl-carrier2", 20, "USLAX"));
            dao.save(buildTemplate(300, "tmpl-carrier3", 10, "USNYC"));

            List<TemplateSummary> results = dao.findByCompanyIdAndCarrierId(300, 10);

            assertThat(results).hasSize(2);
            assertThat(results).extracting(TemplateSummary::getCarrierId)
                    .containsOnly(10);
        }

        @Test
        @DisplayName("should return empty when no matching carrier")
        void shouldReturnEmptyWhenNoMatchingCarrier() {
            dao.save(buildTemplate(301, "tmpl-x", 50, "USLAX"));

            List<TemplateSummary> results = dao.findByCompanyIdAndCarrierId(301, 99);
            assertThat(results).isEmpty();
        }
    }

    @Nested
    @DisplayName("Find by Company ID and Port of Discharge")
    class FindByCompanyIdAndPortTests {

        @Test
        @DisplayName("should filter templates by port of discharge")
        void shouldFilterByPort() {
            dao.save(buildTemplate(400, "tmpl-port1", 10, "USLAX"));
            dao.save(buildTemplate(400, "tmpl-port2", 20, "SGSIN"));
            dao.save(buildTemplate(400, "tmpl-port3", 30, "USLAX"));

            List<TemplateSummary> results = dao.findByCompanyIdAndPortOfDischargeLocationCode(400, "USLAX");

            assertThat(results).hasSize(2);
            assertThat(results).extracting(TemplateSummary::getPortOfDischargeLocationCode)
                    .containsOnly("USLAX");
        }
    }

    @Nested
    @DisplayName("Find by Company ID and Name")
    class FindByCompanyIdAndNameTests {

        @Test
        @DisplayName("should find specific template by name")
        void shouldFindByName() {
            dao.save(buildTemplate(500, "exact-match"));
            dao.save(buildTemplate(500, "other-name"));

            Optional<TemplateSummary> result = dao.findByCompanyIdAndName(500, "exact-match");

            assertThat(result).isPresent();
            assertThat(result.get().getName()).isEqualTo("exact-match");
        }

        @Test
        @DisplayName("should return empty for non-existent name")
        void shouldReturnEmptyForNonExistentName() {
            Optional<TemplateSummary> result = dao.findByCompanyIdAndName(500, "missing");
            assertThat(result).isEmpty();
        }
    }

    @Nested
    @DisplayName("Delete Operations")
    class DeleteOperations {

        @Test
        @DisplayName("should delete template by company ID and name")
        void shouldDeleteByCompanyIdAndName() {
            dao.save(buildTemplate(600, "to-delete"));

            dao.delete(600, "to-delete");

            Optional<TemplateSummary> found = dao.findByCompanyIdAndName(600, "to-delete");
            assertThat(found).isEmpty();
        }

        @Test
        @DisplayName("should not affect other templates when deleting one")
        void shouldNotAffectOtherTemplates() {
            dao.save(buildTemplate(700, "keep-me"));
            dao.save(buildTemplate(700, "delete-me"));

            dao.delete(700, "delete-me");

            List<TemplateSummary> remaining = dao.findByCompanyId(700);
            assertThat(remaining).hasSize(1);
            assertThat(remaining.get(0).getName()).isEqualTo("keep-me");
        }
    }
}
