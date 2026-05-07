package com.inttra.mercury.booking.dynamodb.converter;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.inttra.mercury.booking.dynamodb.Audit;
import com.inttra.mercury.booking.dynamodb.OffsetDateTimeTypeConverter;
import com.inttra.mercury.booking.networkservices.referencedata.model.ContainerType;
import com.inttra.mercury.booking.networkservices.referencedata.model.PackageType;
import com.inttra.mercury.booking.outbound.model.EnrichedAttributes;
import com.inttra.mercury.booking.util.Json;
import com.inttra.mercury.booking.util.MetaData;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNoException;

/**
 * Cross-converter regression test that validates date field formats across a
 * <strong>complete</strong> BookingDetail-shaped payload (Audit + MetaData +
 * EnrichedAttributes with nested ContainerType / PackageType).
 * <p>
 * For every date field this test verifies BOTH:
 * <ul>
 *   <li><b>DynamoDB storage format</b> — the literal string value stored in DynamoDB
 *       must match pre-AWS-upgrade production format so the visibility module
 *       (SDK v1 OffsetDateTimeTypeConverter from booking:2.1.8.M) can parse it
 *       <em>without</em> the +0000 normalization step that was added during the
 *       AWS SDK v2 upgrade.</li>
 *   <li><b>REST API serialization format</b> — what Jackson writes when serializing
 *       the same object via Dropwizard / outbound pipeline. This format is
 *       controlled by {@code @JsonFormat} on the field and consumed by the Redshift
 *       ETL Glue job (and the booking outbound / transformer pipeline). It must
 *       remain compatible with {@code unix_timestamp(col, "yyyy-MM-dd'T'HH:mm:ss.SSSZ")}.</li>
 * </ul>
 *
 * The two formats are intentionally <strong>different</strong>: that is the whole
 * point of the dual-mapper fix. Any change that re-couples them (e.g. removing
 * {@code DYNAMO_OBJECT_MAPPER} or changing {@code @JsonFormat} on Audit) will
 * fail this test.
 *
 * <h3>Field × consumer matrix</h3>
 * <pre>
 *  field                                 │ DynamoDB         │ REST API         │ Visibility│ ETL
 * ───────────────────────────────────────┼──────────────────┼──────────────────┼───────────┼─────
 *  Audit.createdDateUtc                  │ Z (ISO_DATE_TIME)│ +0000 (SSSZ)     │ ✅         │ ✅
 *  Audit.lastModifiedDateUtc             │ Z (ISO_DATE_TIME)│ +0000 (SSSZ)     │ ✅         │ ✅
 *  MetaData.timestamp                    │ T-separator ISO  │ space-sep "SS"   │ ✅         │ N/A
 *  ContainerType.lastModifiedDateUtc     │ T...000Z literal │ T...000Z literal │ ✅         │ N/A
 *  PackageType.lastModifiedDateUtc       │ T...000Z literal │ T...000Z literal │ ✅         │ N/A
 * </pre>
 */
@DisplayName("BookingDetail — full-payload date format compatibility (DynamoDB + REST API)")
class BookingDetailDateFormatCompatibilityTest {

    /** Same as the {@code com.inttra.mercury.booking.dynamodb} converter in {@code booking:2.1.8.M}: no +0000 normalization. */
    private static OffsetDateTime visibilityOldUnconvert(String value) {
        try {
            return OffsetDateTime.parse(value, DateTimeFormatter.ISO_OFFSET_DATE_TIME);
        } catch (Exception e) {
            return OffsetDateTime.of(LocalDate.parse(value, DateTimeFormatter.ISO_DATE),
                    LocalTime.MIDNIGHT, ZoneOffset.UTC);
        }
    }

    /**
     * Equivalent of Spark / Glue ETL parser: {@code unix_timestamp(col, "yyyy-MM-dd'T'HH:mm:ss.SSSZ")}.
     * The {@code Z} pattern letter (unquoted) is RFC 822 — it accepts {@code +0000}
     * but NOT a literal {@code Z} suffix.
     */
    private static java.text.SimpleDateFormat etlParser() {
        java.text.SimpleDateFormat fmt = new java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSZ");
        fmt.setLenient(false);
        return fmt;
    }

    private AuditAttributeConverter auditConverter;
    private MetaDataConverter metaDataConverter;
    private EnrichedAttributesConverter enrichedAttributesConverter;

    @BeforeEach
    void setUp() {
        auditConverter = new AuditAttributeConverter();
        metaDataConverter = new MetaDataConverter();
        enrichedAttributesConverter = new EnrichedAttributesConverter();
    }

    private Audit fullAudit() {
        return Audit.builder()
                .createdBy("Shana Woolfork")
                .createdById("CU2100")
                .createdByType("USER")
                .createdByFullName("Shana Woolfork")
                .createdByChannel("WEB")
                .createdDateUtc(OffsetDateTime.of(2026, 5, 5, 15, 19, 27, 210972723, ZoneOffset.UTC))
                .lastModifiedBy("System")
                .lastModifiedDateUtc(OffsetDateTime.of(2026, 5, 6, 12, 47, 47, 44000000, ZoneOffset.UTC))
                .build();
    }

    private MetaData fullMetaData() {
        return MetaData.builder()
                .messageId("MSG-001")
                .workflowId("WF-001")
                .rootWorkflowId("ROOT-WF-001")
                .parentWorkflowId("PARENT-WF-001")
                .bucket("inttra-test-bucket")
                .fileName("test-file.xml")
                .component("booking-inbound")
                .exitStatus(MetaData.EXIT_STATUS_SUCCESS)
                .timestamp(LocalDateTime.of(2020, 4, 14, 10, 21, 53, 780_000_000))
                .projection("MessageType", "BookingRequest")
                .projection("ReleaseVersion", "3.0")
                .build();
    }

    private EnrichedAttributes fullEnrichedAttributes() {
        // 2018-02-27T16:59:38.000Z — actual production lastModifiedDateUtc from reference data.
        Date refDate = new Date(1519750778000L);
        ContainerType containerType = ContainerType.builder()
                .id(93).typeCode("22B0").groupCode("22BU")
                .description("Dry bulk containers")
                .shortDescription("20 Dry Bulk (22B0)")
                .length(20.0).width(8.0).height(8.5)
                .teu(1.0).oogFlag(false)
                .lastModifiedDateUtc(refDate)
                .lastModifiedBy("ref-data-loader")
                .build();
        PackageType packageType = PackageType.builder()
                .id(10).standardName("BOX").shortName("BX")
                .lastModifiedDateUtc(refDate)
                .lastModifiedBy("ref-data-loader")
                .build();
        return EnrichedAttributes.builder()
                .bookingWithMigratedParties(true)
                .containerTypeList(new ArrayList<>(List.of(containerType)))
                .packageTypeList(new ArrayList<>(List.of(packageType)))
                .transactionPartyList(new ArrayList<>())
                .transactionLocationInfoList(new ArrayList<>())
                .build();
    }

    @Nested
    @DisplayName("DynamoDB storage format — must match pre-AWS-upgrade production")
    class DynamoDbStorageFormat {

        @Test
        @DisplayName("Audit dates: createdDateUtc and lastModifiedDateUtc end with literal Z")
        void auditDatesEndWithZ() {
            AttributeValue av = auditConverter.transformFrom(fullAudit());
            Map<String, AttributeValue> map = av.m();

            // ISO_DATE_TIME preserves nanosecond precision when present
            assertThat(map.get("createdDateUtc").s()).isEqualTo("2026-05-05T15:19:27.210972723Z");
            // ISO_DATE_TIME truncates trailing zeros from nanos to leave the smallest unit (millis here)
            assertThat(map.get("lastModifiedDateUtc").s()).isEqualTo("2026-05-06T12:47:47.044Z");
        }

        @Test
        @DisplayName("MetaData.timestamp uses ISO T-separator (NOT space-separator like @JsonFormat)")
        void metaDataTimestampUsesTSeparator() {
            AttributeValue av = metaDataConverter.transformFrom(fullMetaData());
            String stored = av.m().get("timestamp").s();

            assertThat(stored).contains("T").doesNotContain(" ");
            // Pre-upgrade production format example: "2020-04-14T10:21:53.78"
            assertThat(stored).startsWith("2020-04-14T10:21:53");
            // Sanity: must be parseable by ISO_LOCAL_DATE_TIME (what visibility's SDK v1 path expects)
            assertThatNoException().isThrownBy(() ->
                    LocalDateTime.parse(stored, DateTimeFormatter.ISO_LOCAL_DATE_TIME));
        }

        @Test
        @DisplayName("ContainerType.lastModifiedDateUtc and PackageType.lastModifiedDateUtc use literal Z")
        void enrichedAttributesDatesUseLiteralZ() {
            AttributeValue av = enrichedAttributesConverter.transformFrom(fullEnrichedAttributes());

            String containerDate = av.m().get("containerTypeList").l().get(0).m()
                    .get("lastModifiedDateUtc").s();
            String packageDate = av.m().get("packageTypeList").l().get(0).m()
                    .get("lastModifiedDateUtc").s();

            // 'Z' literal pattern (yyyy-MM-dd'T'HH:mm:ss.SSS'Z') always emits a trailing Z
            assertThat(containerDate).isEqualTo("2018-02-27T16:59:38.000Z");
            assertThat(packageDate).isEqualTo("2018-02-27T16:59:38.000Z");
        }

        @Test
        @DisplayName("no date field in any converter ends with +0000 (would break visibility)")
        void noFieldEndsWithPlusZero() {
            AttributeValue audit = auditConverter.transformFrom(fullAudit());
            AttributeValue meta = metaDataConverter.transformFrom(fullMetaData());
            AttributeValue enriched = enrichedAttributesConverter.transformFrom(fullEnrichedAttributes());

            assertThat(audit.m().get("createdDateUtc").s()).doesNotEndWith("+0000");
            assertThat(audit.m().get("lastModifiedDateUtc").s()).doesNotEndWith("+0000");
            assertThat(meta.m().get("timestamp").s()).doesNotEndWith("+0000");
            assertThat(enriched.m().get("containerTypeList").l().get(0).m()
                    .get("lastModifiedDateUtc").s()).doesNotEndWith("+0000");
            assertThat(enriched.m().get("packageTypeList").l().get(0).m()
                    .get("lastModifiedDateUtc").s()).doesNotEndWith("+0000");
        }
    }

    @Nested
    @DisplayName("REST API serialization format — must remain compatible with ETL and outbound")
    class RestApiSerializationFormat {

        @Test
        @DisplayName("Audit dates serialize as +0000 (SSSZ) for ETL Glue / Redshift compatibility")
        void auditRestApiUsesPlusZero() {
            // Json.toJsonString uses booking's shared ObjectMapper which respects @JsonFormat
            String json = Json.toJsonString(fullAudit());

            // Audit fields use @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSZ") which emits +0000 for UTC
            assertThat(json).contains("\"createdDateUtc\":\"2026-05-05T15:19:27.210+0000\"");
            assertThat(json).contains("\"lastModifiedDateUtc\":\"2026-05-06T12:47:47.044+0000\"");
        }

        @Test
        @DisplayName("Audit REST API output is parseable by ETL unix_timestamp(\"...SSSZ\")")
        void auditRestApiParseableByEtl() {
            String json = Json.toJsonString(fullAudit());

            // Extract the createdDateUtc string
            String created = json.replaceAll("(?s).*\"createdDateUtc\":\"([^\"]+)\".*", "$1");
            String modified = json.replaceAll("(?s).*\"lastModifiedDateUtc\":\"([^\"]+)\".*", "$1");

            // ETL Glue parser equivalent
            assertThatNoException().isThrownBy(() -> etlParser().parse(created));
            assertThatNoException().isThrownBy(() -> etlParser().parse(modified));
        }

        @Test
        @DisplayName("MetaData REST API output uses space-separator (legacy SQS / transformer compatibility)")
        void metaDataRestApiUsesSpaceSeparator() {
            String json = Json.toJsonString(fullMetaData());

            // MetaData uses @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss.SS") at field level for SQS
            // The Json.DATE_FORMATTER is "yyyy-MM-dd HH:mm:ss.SS"; field value 780ms → "78"
            assertThat(json).contains("\"timestamp\":\"2020-04-14 10:21:53.78\"");
        }

        @Test
        @DisplayName("ContainerType / PackageType REST API output uses literal Z (matches DynamoDB)")
        void enrichedAttributesRestApiUsesLiteralZ() {
            String json = Json.toJsonString(fullEnrichedAttributes());

            // 'Z' literal pattern — yyyy-MM-dd'T'HH:mm:ss.SSS'Z'
            assertThat(json).contains("\"lastModifiedDateUtc\":\"2018-02-27T16:59:38.000Z\"");
            assertThat(json).doesNotContain("+0000");
            assertThat(json).doesNotContain("2018-02-27 16:59:38");  // never the legacy space format
        }

        @Test
        @DisplayName("DynamoDB and REST API formats for Audit are decoupled (Z vs +0000)")
        void auditDynamoAndRestApiAreDecoupled() {
            Audit audit = fullAudit();

            String dynamoCreated = auditConverter.transformFrom(audit).m().get("createdDateUtc").s();
            String restCreated = Json.toJsonString(audit)
                    .replaceAll("(?s).*\"createdDateUtc\":\"([^\"]+)\".*", "$1");

            assertThat(dynamoCreated).endsWith("Z");
            assertThat(restCreated).endsWith("+0000");
            assertThat(dynamoCreated).isNotEqualTo(restCreated);
        }
    }

    @Nested
    @DisplayName("Visibility (SDK v1 booking:2.1.8.M) read simulation — must parse all stored dates")
    class VisibilitySdkV1ReadSimulation {

        @Test
        @DisplayName("visibility old converter parses Audit.createdDateUtc and lastModifiedDateUtc from DynamoDB")
        void visibilityParsesAuditDates() {
            Audit audit = fullAudit();
            Map<String, AttributeValue> map = auditConverter.transformFrom(audit).m();

            String created = map.get("createdDateUtc").s();
            String modified = map.get("lastModifiedDateUtc").s();

            assertThatNoException().isThrownBy(() -> visibilityOldUnconvert(created));
            assertThatNoException().isThrownBy(() -> visibilityOldUnconvert(modified));

            assertThat(visibilityOldUnconvert(created).toInstant())
                    .isEqualTo(audit.getCreatedDateUtc().toInstant());
            assertThat(visibilityOldUnconvert(modified).toInstant())
                    .isEqualTo(audit.getLastModifiedDateUtc().toInstant());
        }

        @Test
        @DisplayName("visibility old converter would FAIL on +0000 — confirms the fix is necessary")
        void visibilityFailsOnPlusZero() {
            // This is the bug we are guarding against. If somebody re-couples the
            // mappers, Audit dates revert to +0000 and visibility crashes.
            String plusZeroFormat = "2026-05-06T12:47:47.044+0000";

            org.junit.jupiter.api.Assertions.assertThrows(Exception.class,
                    () -> visibilityOldUnconvert(plusZeroFormat));
        }

        @Test
        @DisplayName("ContainerType / PackageType dates are parseable by Joda-style ISO 8601 parser")
        void enrichedAttributesParseableByVisibility() {
            AttributeValue av = enrichedAttributesConverter.transformFrom(fullEnrichedAttributes());

            String containerDate = av.m().get("containerTypeList").l().get(0).m()
                    .get("lastModifiedDateUtc").s();
            String packageDate = av.m().get("packageTypeList").l().get(0).m()
                    .get("lastModifiedDateUtc").s();

            // Joda time DateUtils.parseISO8601Date() requires T-separator and Z (or numeric offset).
            // OffsetDateTime.parse with ISO_OFFSET_DATE_TIME is functionally equivalent here.
            assertThatNoException().isThrownBy(() ->
                    OffsetDateTime.parse(containerDate, DateTimeFormatter.ISO_OFFSET_DATE_TIME));
            assertThatNoException().isThrownBy(() ->
                    OffsetDateTime.parse(packageDate, DateTimeFormatter.ISO_OFFSET_DATE_TIME));
        }

        @Test
        @DisplayName("MetaData.timestamp is parseable by ISO_LOCAL_DATE_TIME (visibility / Jackson default)")
        void metaDataTimestampParseableByVisibility() {
            String stored = metaDataConverter.transformFrom(fullMetaData()).m().get("timestamp").s();

            assertThatNoException().isThrownBy(() ->
                    LocalDateTime.parse(stored, DateTimeFormatter.ISO_LOCAL_DATE_TIME));
        }
    }

    @Nested
    @DisplayName("Backward-compatibility read path — handles QA records written during interim periods")
    class BackwardCompatibilityRead {

        @Test
        @DisplayName("Audit converter reads +0000 records (Stage 1 + Stage 3 QA backlog)")
        void auditReadsPlusZeroBacklog() {
            Map<String, AttributeValue> qaMap = Map.of(
                    "createdBy", AttributeValue.builder().s("user").build(),
                    "createdDateUtc", AttributeValue.builder().s("2026-05-06T12:47:47.044+0000").build(),
                    "lastModifiedDateUtc", AttributeValue.builder().s("2026-05-06T12:48:00.123+0000").build()
            );
            Audit result = auditConverter.transformTo(AttributeValue.builder().m(qaMap).build());

            assertThat(result.getCreatedDateUtc()).isNotNull();
            assertThat(result.getLastModifiedDateUtc()).isNotNull();
            assertThat(result.getCreatedDateUtc().toInstant().toEpochMilli())
                    .isEqualTo(OffsetDateTime.parse("2026-05-06T12:47:47.044Z").toInstant().toEpochMilli());
        }

        @Test
        @DisplayName("Audit converter reads Z records with nanosecond precision (production)")
        void auditReadsProductionZRecords() {
            Map<String, AttributeValue> prodMap = Map.of(
                    "createdBy", AttributeValue.builder().s("user").build(),
                    "createdDateUtc", AttributeValue.builder().s("2026-05-05T15:19:27.210972723Z").build()
            );
            Audit result = auditConverter.transformTo(AttributeValue.builder().m(prodMap).build());

            assertThat(result.getCreatedDateUtc().getNano()).isEqualTo(210972723);
        }

        @Test
        @DisplayName("EnrichedAttributes converter reads space-format dates (Stage 1 backlog)")
        void enrichedAttributesReadsSpaceFormatBacklog() {
            // Records written 2026-03-27 → 2026-04-22 stored space-separator format
            Map<String, AttributeValue> containerMap = Map.of(
                    "typeCode", AttributeValue.builder().s("22G1").build(),
                    "id", AttributeValue.builder().n("42").build(),
                    "teu", AttributeValue.builder().n("1.0").build(),
                    "lastModifiedDateUtc", AttributeValue.builder().s("2018-02-27 16:59:38").build()
            );
            Map<String, AttributeValue> enrichedMap = Map.of(
                    "bookingWithMigratedParties", AttributeValue.builder().bool(false).build(),
                    "containerTypeList", AttributeValue.builder().l(List.of(
                            AttributeValue.builder().m(containerMap).build())).build(),
                    "transactionPartyList", AttributeValue.builder().l(List.of()).build(),
                    "transactionLocationInfoList", AttributeValue.builder().l(List.of()).build(),
                    "packageTypeList", AttributeValue.builder().l(List.of()).build()
            );
            EnrichedAttributes result = enrichedAttributesConverter.transformTo(
                    AttributeValue.builder().m(enrichedMap).build());

            assertThat(result.getContainerTypeList().get(0).getLastModifiedDateUtc()).isNotNull();
        }

        @Test
        @DisplayName("MetaData converter reads space-separator timestamps (interim Stage 1 backlog)")
        void metaDataReadsSpaceFormatBacklog() {
            Map<String, AttributeValue> qaMap = Map.of(
                    "messageId", AttributeValue.builder().s("msg-001").build(),
                    "timestamp", AttributeValue.builder().s("2020-04-14 10:21:53.78").build()
            );
            MetaData result = metaDataConverter.transformTo(AttributeValue.builder().m(qaMap).build());

            assertThat(result.getTimestamp()).isNotNull();
            assertThat(result.getTimestamp().getYear()).isEqualTo(2020);
        }
    }

    @Nested
    @DisplayName("Watermill / outbound interop — Jackson default behavior on a fresh ObjectMapper")
    class WatermillOutboundInterop {

        /** Plain Jackson with JavaTimeModule — what watermill-publisher and outbound transformer use. */
        private ObjectMapper plainOutboundMapper() {
            ObjectMapper mapper = new ObjectMapper();
            JavaTimeModule module = new JavaTimeModule();
            module.addDeserializer(OffsetDateTime.class, new OffsetDateTimeTypeConverter());
            mapper.registerModule(module);
            mapper.configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false);
            mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
            return mapper;
        }

        @Test
        @DisplayName("watermill-style mapper deserializes Audit produced from DynamoDB JSON (Z format)")
        void watermillCanDeserializeFromDynamoFormat() throws Exception {
            ObjectMapper mapper = plainOutboundMapper();

            // Simulate watermill receiving a DynamoDB-stream-style Audit JSON
            String dynamoJson = "{"
                    + "\"createdBy\":\"user\","
                    + "\"createdDateUtc\":\"2026-05-05T15:19:27.210972723Z\","
                    + "\"lastModifiedDateUtc\":\"2026-05-06T12:47:47.044Z\""
                    + "}";

            Audit deserialized = mapper.readValue(dynamoJson, Audit.class);
            assertThat(deserialized.getCreatedDateUtc()).isNotNull();
            assertThat(deserialized.getCreatedDateUtc().getNano()).isEqualTo(210972723);
        }

        @Test
        @DisplayName("watermill-style mapper deserializes Audit produced from REST API JSON (+0000 format)")
        void watermillCanDeserializeFromRestApiFormat() throws Exception {
            ObjectMapper mapper = plainOutboundMapper();

            String restJson = "{"
                    + "\"createdBy\":\"user\","
                    + "\"createdDateUtc\":\"2026-05-05T15:19:27.210+0000\","
                    + "\"lastModifiedDateUtc\":\"2026-05-06T12:47:47.044+0000\""
                    + "}";

            Audit deserialized = mapper.readValue(restJson, Audit.class);
            assertThat(deserialized.getCreatedDateUtc()).isNotNull();
            // OffsetDateTimeTypeConverter normalizes +0000 → +00:00
            assertThat(deserialized.getCreatedDateUtc().toInstant().toEpochMilli())
                    .isEqualTo(OffsetDateTime.parse("2026-05-05T15:19:27.210Z").toInstant().toEpochMilli());
        }
    }

    @Nested
    @DisplayName("Full booking payload round-trip — write all 3 converters, read back, compare")
    class FullPayloadRoundTrip {

        @Test
        @DisplayName("complete BookingDetail payload round-trips with all dates preserved at instant precision")
        void fullPayloadRoundTrip() {
            Audit originalAudit = fullAudit();
            MetaData originalMeta = fullMetaData();
            EnrichedAttributes originalEnriched = fullEnrichedAttributes();

            // WRITE all three components to DynamoDB-shaped AttributeValues
            AttributeValue auditAv = auditConverter.transformFrom(originalAudit);
            AttributeValue metaAv = metaDataConverter.transformFrom(originalMeta);
            AttributeValue enrichedAv = enrichedAttributesConverter.transformFrom(originalEnriched);

            // Assert the literal stored format every time, in one place — this is the
            // single most important regression check in the file.
            assertThat(auditAv.m().get("createdDateUtc").s()).isEqualTo("2026-05-05T15:19:27.210972723Z");
            assertThat(auditAv.m().get("lastModifiedDateUtc").s()).isEqualTo("2026-05-06T12:47:47.044Z");
            assertThat(metaAv.m().get("timestamp").s()).startsWith("2020-04-14T10:21:53").contains("T");
            assertThat(enrichedAv.m().get("containerTypeList").l().get(0).m()
                    .get("lastModifiedDateUtc").s()).isEqualTo("2018-02-27T16:59:38.000Z");
            assertThat(enrichedAv.m().get("packageTypeList").l().get(0).m()
                    .get("lastModifiedDateUtc").s()).isEqualTo("2018-02-27T16:59:38.000Z");

            // READ back
            Audit restoredAudit = auditConverter.transformTo(auditAv);
            MetaData restoredMeta = metaDataConverter.transformTo(metaAv);
            EnrichedAttributes restoredEnriched = enrichedAttributesConverter.transformTo(enrichedAv);

            // Compare — Audit OffsetDateTime: instant precision (ISO_DATE_TIME preserves nanos)
            assertThat(restoredAudit.getCreatedDateUtc().toInstant())
                    .isEqualTo(originalAudit.getCreatedDateUtc().toInstant());
            assertThat(restoredAudit.getLastModifiedDateUtc().toInstant())
                    .isEqualTo(originalAudit.getLastModifiedDateUtc().toInstant());
            // MetaData.timestamp is LocalDateTime; the SS pattern in @JsonFormat would lose precision
            // but the DynamoDB MixIn uses the JSR-310 default which preserves all digits
            assertThat(restoredMeta.getTimestamp()).isEqualTo(originalMeta.getTimestamp());
            // ContainerType / PackageType Date — millisecond precision after format round-trip
            assertThat(restoredEnriched.getContainerTypeList().get(0).getLastModifiedDateUtc())
                    .isCloseTo(originalEnriched.getContainerTypeList().get(0).getLastModifiedDateUtc(), 1000L);
            assertThat(restoredEnriched.getPackageTypeList().get(0).getLastModifiedDateUtc())
                    .isCloseTo(originalEnriched.getPackageTypeList().get(0).getLastModifiedDateUtc(), 1000L);
        }
    }
}
