package com.inttra.mercury.booking.rapidreservation.persistence;

import com.inttra.mercury.booking.dynamodb.Audit;
import com.inttra.mercury.booking.rapidreservation.model.Condition;
import com.inttra.mercury.booking.rapidreservation.model.Operator;
import com.inttra.mercury.booking.rapidreservation.model.Range;
import com.inttra.mercury.booking.rapidreservation.model.RapidReservation;
import com.inttra.mercury.booking.rapidreservation.model.TargetType;
import com.inttra.mercury.booking.rapidreservation.model.ValueType;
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
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for {@link RapidReservationDao}.
 * Uses DynamoDB Local (embedded) via {@link BaseDynamoDbIT}.
 */
@DisplayName("RapidReservationDao Integration Tests")
@Tag("integration")
class RapidReservationDaoIT extends BaseDynamoDbIT {

    private static final String TABLE_NAME = "RapidReservation";

    private RapidReservationDao dao;
    private EnhancedDynamoRepository<RapidReservation, DefaultCompositeKey<String, String>> repository;

    @BeforeEach
    void setUp() {
        createTable(TABLE_NAME, RapidReservation.class);

        final DynamoRepositoryConfig repositoryConfig = DynamoRepositoryConfig.builder()
                .domainType(RapidReservation.class)
                .isFindAllUnpaginatedScanEnabled(false)
                .build();

        repository = new EnhancedDynamoRepository<>(
                dynamoDbClient,
                enhancedClient,
                TABLE_NAME,
                RapidReservation.class,
                repositoryConfig
        );

        dao = new RapidReservationDao(repository);
    }

    private RapidReservation buildReservation(String companyId, String name) {
        return RapidReservation.builder()
                .inttraCompanyId(companyId)
                .name(name)
                .prefix("PRE")
                .suffix("SUF")
                .lastUsedValue(0L)
                .paddingCharacter("0")
                .valueMaxLength(6)
                .build();
    }

    @Nested
    @DisplayName("Save Operations")
    class SaveOperations {

        @Test
        @DisplayName("should save and retrieve a rapid reservation")
        void shouldSaveAndRetrieve() {
            RapidReservation rr = buildReservation("COMPANY-1", "reservation-1");

            dao.save(rr);

            Optional<RapidReservation> found = dao.findByInttraCompanyId_Name("COMPANY-1", "reservation-1");
            assertThat(found).isPresent();
            assertThat(found.get().getVersion()).isEqualTo(1L);
            assertThat(found.get().getPrefix()).isEqualTo("PRE");
            assertThat(found.get().getSuffix()).isEqualTo("SUF");
        }

        @Test
        @DisplayName("should auto-increment version on save")
        void shouldAutoIncrementVersion() {
            RapidReservation rr = buildReservation("COMPANY-VER", "res-ver");

            dao.save(rr);

            // Read back to verify version was set by DynamoDB
            Optional<RapidReservation> found = dao.findByInttraCompanyId_Name("COMPANY-VER", "res-ver");
            assertThat(found).isPresent();
            assertThat(found.get().getVersion()).isEqualTo(1L);
        }
    }

    @Nested
    @DisplayName("Find Operations")
    class FindOperations {

        @Test
        @DisplayName("should find all reservations by company ID")
        void shouldFindByCompanyId() {
            dao.save(buildReservation("COMPANY-2", "res-a"));
            dao.save(buildReservation("COMPANY-2", "res-b"));
            dao.save(buildReservation("OTHER-CO", "res-c"));

            List<RapidReservation> results = dao.findByInttraCompanyId("COMPANY-2");

            assertThat(results).hasSize(2);
            assertThat(results).extracting(RapidReservation::getInttraCompanyId)
                    .containsOnly("COMPANY-2");
        }

        @Test
        @DisplayName("should return empty list for non-existent company")
        void shouldReturnEmptyForNonExistent() {
            List<RapidReservation> results = dao.findByInttraCompanyId("NON-EXISTENT");
            assertThat(results).isEmpty();
        }

        @Test
        @DisplayName("should find specific reservation by company ID and name")
        void shouldFindByCompanyIdAndName() {
            dao.save(buildReservation("COMPANY-3", "target-res"));
            dao.save(buildReservation("COMPANY-3", "other-res"));

            Optional<RapidReservation> result = dao.findByInttraCompanyId_Name("COMPANY-3", "target-res");

            assertThat(result).isPresent();
            assertThat(result.get().getName()).isEqualTo("target-res");
        }

        @Test
        @DisplayName("should return empty optional for non-existent name")
        void shouldReturnEmptyForNonExistentName() {
            Optional<RapidReservation> result = dao.findByInttraCompanyId_Name("COMPANY-X", "missing");
            assertThat(result).isEmpty();
        }
    }

    @Nested
    @DisplayName("Update Operations")
    class UpdateOperations {

        @Test
        @DisplayName("should update reservation with version increment")
        void shouldUpdateWithVersionIncrement() {
            dao.save(buildReservation("COMPANY-UPD", "res-upd"));

            // Read back to get the version from DynamoDB
            Optional<RapidReservation> savedOpt = dao.findByInttraCompanyId_Name("COMPANY-UPD", "res-upd");
            assertThat(savedOpt).isPresent();
            RapidReservation saved = savedOpt.get();
            assertThat(saved.getVersion()).isEqualTo(1L);

            saved.setPrefix("UPDATED-PRE");
            dao.update(saved);

            Optional<RapidReservation> found = dao.findByInttraCompanyId_Name("COMPANY-UPD", "res-upd");
            assertThat(found).isPresent();
            assertThat(found.get().getPrefix()).isEqualTo("UPDATED-PRE");
            assertThat(found.get().getVersion()).isEqualTo(2L);
        }
    }

    @Nested
    @DisplayName("Delete Operations")
    class DeleteOperations {

        @Test
        @DisplayName("should delete a single reservation")
        void shouldDeleteSingleReservation() {
            RapidReservation saved = dao.save(buildReservation("COMPANY-DEL", "res-del"));

            dao.delete(saved);

            Optional<RapidReservation> found = dao.findByInttraCompanyId_Name("COMPANY-DEL", "res-del");
            assertThat(found).isEmpty();
        }

        @Test
        @DisplayName("should not affect other reservations when deleting one")
        void shouldNotAffectOtherReservations() {
            RapidReservation toDelete = dao.save(buildReservation("COMPANY-DEL2", "del-me"));
            dao.save(buildReservation("COMPANY-DEL2", "keep-me"));

            dao.delete(toDelete);

            List<RapidReservation> remaining = dao.findByInttraCompanyId("COMPANY-DEL2");
            assertThat(remaining).hasSize(1);
            assertThat(remaining.get(0).getName()).isEqualTo("keep-me");
        }

        @Test
        @DisplayName("should batch delete multiple reservations")
        void shouldBatchDeleteMultipleReservations() {
            RapidReservation r1 = dao.save(buildReservation("COMPANY-BATCH", "batch-1"));
            RapidReservation r2 = dao.save(buildReservation("COMPANY-BATCH", "batch-2"));
            dao.save(buildReservation("COMPANY-BATCH", "batch-3"));

            dao.delete(List.of(r1, r2));

            List<RapidReservation> remaining = dao.findByInttraCompanyId("COMPANY-BATCH");
            assertThat(remaining).hasSize(1);
            assertThat(remaining.get(0).getName()).isEqualTo("batch-3");
        }
    }

    @Nested
    @DisplayName("Complex Attribute Converter Round-Trip")
    class ConverterRoundTripTests {

        @Test
        @DisplayName("should round-trip ConditionList as native DynamoDB List")
        void shouldRoundTripConditionList() {
            Condition c1 = Condition.builder()
                    .targetType(TargetType.PLACE_OF_RECEIPT)
                    .operator(Operator.IN)
                    .valueType(ValueType.UNLOC)
                    .values(Set.of("NLRTM", "DEHAM"))
                    .build();

            Condition c2 = Condition.builder()
                    .targetType(TargetType.BOOKER)
                    .operator(Operator.EQ)
                    .valueType(ValueType.INTTRA_COMPANY_ID)
                    .values(Set.of("COMPANY-ABC"))
                    .build();

            RapidReservation rr = buildReservation("COND-CO", "cond-res");
            rr.setConditionList(List.of(c1, c2));
            dao.save(rr);

            Optional<RapidReservation> found = dao.findByInttraCompanyId_Name("COND-CO", "cond-res");
            assertThat(found).isPresent();

            List<Condition> conditions = found.get().getConditionList();
            assertThat(conditions).hasSize(2);

            Condition foundC1 = conditions.stream()
                    .filter(c -> c.getTargetType() == TargetType.PLACE_OF_RECEIPT).findFirst().orElse(null);
            assertThat(foundC1).isNotNull();
            assertThat(foundC1.getOperator()).isEqualTo(Operator.IN);
            assertThat(foundC1.getValueType()).isEqualTo(ValueType.UNLOC);
            assertThat(foundC1.getValues()).containsExactlyInAnyOrder("NLRTM", "DEHAM");

            Condition foundC2 = conditions.stream()
                    .filter(c -> c.getTargetType() == TargetType.BOOKER).findFirst().orElse(null);
            assertThat(foundC2).isNotNull();
            assertThat(foundC2.getOperator()).isEqualTo(Operator.EQ);
            assertThat(foundC2.getValues()).containsExactly("COMPANY-ABC");
        }

        @Test
        @DisplayName("should round-trip Range as native DynamoDB Map")
        void shouldRoundTripRange() {
            Range range1 = Range.builder()
                    .startingValue(1000L)
                    .endingValue(9999L)
                    .replenishAt(8000L)
                    .build();

            Range range2 = Range.builder()
                    .startingValue(10000L)
                    .endingValue(99999L)
                    .replenishAt(50000L)
                    .build();

            RapidReservation rr = buildReservation("RANGE-CO", "range-res");
            rr.setRange1(range1);
            rr.setRange2(range2);
            dao.save(rr);

            Optional<RapidReservation> found = dao.findByInttraCompanyId_Name("RANGE-CO", "range-res");
            assertThat(found).isPresent();

            assertThat(found.get().getRange1()).isNotNull();
            assertThat(found.get().getRange1().getStartingValue()).isEqualTo(1000L);
            assertThat(found.get().getRange1().getEndingValue()).isEqualTo(9999L);
            assertThat(found.get().getRange1().getReplenishAt()).isEqualTo(8000L);

            assertThat(found.get().getRange2()).isNotNull();
            assertThat(found.get().getRange2().getStartingValue()).isEqualTo(10000L);
            assertThat(found.get().getRange2().getEndingValue()).isEqualTo(99999L);
            assertThat(found.get().getRange2().getReplenishAt()).isEqualTo(50000L);
        }

        @Test
        @DisplayName("should round-trip Audit as native DynamoDB Map")
        void shouldRoundTripAudit() {
            Audit audit = Audit.builder()
                    .createdBy("rr-user")
                    .createdById("rr-uid")
                    .createdByType("API")
                    .createdByFullName("RR Test User")
                    .createdByChannel("WEB")
                    .createdDateUtc(OffsetDateTime.of(2026, 3, 19, 12, 0, 0, 0, ZoneOffset.UTC))
                    .build();

            RapidReservation rr = buildReservation("AUDIT-CO", "audit-res");
            rr.setAudit(audit);
            dao.save(rr);

            Optional<RapidReservation> found = dao.findByInttraCompanyId_Name("AUDIT-CO", "audit-res");
            assertThat(found).isPresent();
            assertThat(found.get().getAudit()).isNotNull();
            assertThat(found.get().getAudit().getCreatedBy()).isEqualTo("rr-user");
            assertThat(found.get().getAudit().getCreatedById()).isEqualTo("rr-uid");
            assertThat(found.get().getAudit().getCreatedByType()).isEqualTo("API");
            assertThat(found.get().getAudit().getCreatedByFullName()).isEqualTo("RR Test User");
            assertThat(found.get().getAudit().getCreatedByChannel()).isEqualTo("WEB");
        }

        @Test
        @DisplayName("should round-trip all complex attributes together")
        void shouldRoundTripAllComplexAttributesTogether() {
            Audit audit = Audit.builder()
                    .createdBy("combo-user")
                    .createdDateUtc(OffsetDateTime.of(2026, 3, 19, 15, 0, 0, 0, ZoneOffset.UTC))
                    .build();

            Condition condition = Condition.builder()
                    .targetType(TargetType.BOOKERS_LOCATION)
                    .operator(Operator.STARTS_WITH)
                    .valueType(ValueType.COUNTRY_CODE)
                    .values(Set.of("US", "GB"))
                    .build();

            Range range = Range.builder()
                    .startingValue(100L)
                    .endingValue(999L)
                    .replenishAt(800L)
                    .build();

            RapidReservation rr = buildReservation("ALL-CO", "all-res");
            rr.setAudit(audit);
            rr.setConditionList(List.of(condition));
            rr.setRange1(range);
            dao.save(rr);

            Optional<RapidReservation> found = dao.findByInttraCompanyId_Name("ALL-CO", "all-res");
            assertThat(found).isPresent();
            RapidReservation result = found.get();
            assertThat(result.getAudit().getCreatedBy()).isEqualTo("combo-user");
            assertThat(result.getConditionList()).hasSize(1);
            assertThat(result.getConditionList().get(0).getTargetType()).isEqualTo(TargetType.BOOKERS_LOCATION);
            assertThat(result.getRange1().getStartingValue()).isEqualTo(100L);
            assertThat(result.getRange1().getEndingValue()).isEqualTo(999L);
        }

        @Test
        @DisplayName("should handle null complex attributes gracefully")
        void shouldHandleNullComplexAttributes() {
            RapidReservation rr = buildReservation("NULL-CO", "null-res");
            // Don't set conditionList, range, audit (leave null)
            rr.setConditionList(null);
            rr.setRange1(null);
            rr.setRange2(null);
            rr.setAudit(null);
            dao.save(rr);

            Optional<RapidReservation> found = dao.findByInttraCompanyId_Name("NULL-CO", "null-res");
            assertThat(found).isPresent();
            assertThat(found.get().getConditionList()).isNull();
            assertThat(found.get().getRange1()).isNull();
            assertThat(found.get().getRange2()).isNull();
            assertThat(found.get().getAudit()).isNull();
        }
    }
}
