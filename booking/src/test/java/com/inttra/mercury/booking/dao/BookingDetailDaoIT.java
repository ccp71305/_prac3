package com.inttra.mercury.booking.dao;

import com.inttra.mercury.booking.dynamodb.Audit;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Common.Artifacts.Address;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.LocationAdditionalInfo;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationIdentifierType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationType;
import com.inttra.mercury.booking.networkservices.geography.model.Country;
import com.inttra.mercury.booking.networkservices.geography.model.CountryIdentifier;
import com.inttra.mercury.booking.networkservices.geography.model.CountryIdentifierType;
import com.inttra.mercury.booking.networkservices.geography.model.Geography;
import com.inttra.mercury.booking.networkservices.referencedata.model.ContainerType;
import com.inttra.mercury.booking.outbound.model.EnrichedAttributes;
import com.inttra.mercury.booking.outbound.model.MultiVersionAttributes;
import com.inttra.mercury.booking.util.MetaData;
import com.inttra.mercury.booking.networkservices.referencedata.model.PackageType;
import com.inttra.mercury.cloudsdk.database.api.id.DefaultCompositeKey;
import com.inttra.mercury.cloudsdk.database.config.DynamoRepositoryConfig;
import com.inttra.mercury.cloudsdk.database.impl.EnhancedDynamoRepository;
import com.inttra.mercury.test.dynamodb.BaseDynamoDbIT;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;
import software.amazon.awssdk.services.dynamodb.model.GetItemRequest;
import software.amazon.awssdk.services.dynamodb.model.GetItemResponse;
import software.amazon.awssdk.services.dynamodb.model.GlobalSecondaryIndex;
import software.amazon.awssdk.services.dynamodb.model.ScalarAttributeType;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for {@link BookingDetailDao}.
 * Uses DynamoDB Local (embedded) via {@link BaseDynamoDbIT}.
 *
 * <p>Note: These tests do NOT exercise the ContractAttributeConverter (payload is null).
 * The focus is on CRUD operations, GSI queries, and the DAO's query logic.</p>
 */
@DisplayName("BookingDetailDao Integration Tests")
@Tag("integration")
class BookingDetailDaoIT extends BaseDynamoDbIT {

    private static final String TABLE_NAME = "BookingDetail";

    private BookingDetailDao dao;
    private EnhancedDynamoRepository<BookingDetail, DefaultCompositeKey<String, String>> repository;

    @BeforeEach
    void setUp() {
        // GSI 1: carrierId (PK) + carrierReferenceNumber (SK)
        final GlobalSecondaryIndex carrierIdGsi = createGsi(
                BookingDetail.CARRIER_ID_CARRIER_REFERENCE_NUMBER_INDEX,
                "carrierId", "carrierReferenceNumber");

        // GSI 2: bookerId (PK) + shipmentId (SK)
        final GlobalSecondaryIndex bookerIdGsi = createGsi(
                BookingDetail.BOOKER_ID_SHIPMENT_ID_INDEX,
                "bookerId", "shipmentId");

        // GSI 3: inttraReferenceNumber (PK only)
        final GlobalSecondaryIndex inttraRefGsi = createGsi(
                BookingDetail.INTTRA_REFERENCE_NUMBER_INDEX,
                "inttraReferenceNumber", null);

        // GSI 4: carrierScac (PK) + carrierReferenceNumber (SK)
        final GlobalSecondaryIndex carrierScacGsi = createGsi(
                BookingDetail.CARRIER_SCAC_CARRIER_REFERENCE_NUMBER_INDEX,
                "carrierScac", "carrierReferenceNumber");

        createTableWithGsi(
                TABLE_NAME,
                "bookingId", ScalarAttributeType.S,
                "sequenceNumber", ScalarAttributeType.S,
                List.of(carrierIdGsi, bookerIdGsi, inttraRefGsi, carrierScacGsi)
        );

        final DynamoRepositoryConfig repositoryConfig = DynamoRepositoryConfig.builder()
                .domainType(BookingDetail.class)
                .isFindAllUnpaginatedScanEnabled(false)
                .build();

        repository = new EnhancedDynamoRepository<>(
                dynamoDbClient,
                enhancedClient,
                TABLE_NAME,
                BookingDetail.class,
                repositoryConfig
        );

        dao = new BookingDetailDao(repository);
    }

    private String randomId() {
        return UUID.randomUUID().toString();
    }

    private Date futureExpiresOn() {
        long now = System.currentTimeMillis();
        Date d = new Date(now + 86400000L);
        // drop ms precision like model does
        d.setTime((d.getTime() / 1000) * 1000);
        return d;
    }

    /**
     * Builds a sequence number in the format used by the application:
     * "m_{epochMs}_{state}_{inttraRefNum}"
     */
    private String buildSequenceNumber(BookingState state, String inttraRef) {
        return String.format("m_%d_%s_%s", System.currentTimeMillis(), state.name(), inttraRef != null ? inttraRef : "");
    }

    private BookingDetail buildBookingDetail(String bookingId, String seqNum) {
        return BookingDetail.builder()
                .bookingId(bookingId)
                .sequenceNumber(seqNum)
                .expiresOn(futureExpiresOn())
                .build();
    }

    @Nested
    @DisplayName("Save and Find by BookingId")
    class SaveAndFindByBookingIdTests {

        @Test
        @DisplayName("should save and find by booking ID")
        void shouldSaveAndFindByBookingId() {
            String bookingId = randomId();
            String seq = buildSequenceNumber(BookingState.REQUEST, "REF-001");

            BookingDetail detail = buildBookingDetail(bookingId, seq);
            detail.setInttraReferenceNumber("REF-001");
            detail.setState(BookingState.REQUEST);

            dao.save(detail);

            List<BookingDetail> results = dao.findByBookingId(bookingId);
            assertThat(results).hasSize(1);
            assertThat(results.get(0).getBookingId()).isEqualTo(bookingId);
            assertThat(results.get(0).getSequenceNumber()).isEqualTo(seq);
        }

        @Test
        @DisplayName("should find multiple sequence numbers for same booking ID")
        void shouldFindMultipleSequenceNumbers() {
            String bookingId = randomId();

            dao.save(buildBookingDetail(bookingId, buildSequenceNumber(BookingState.REQUEST, "R1")));
            dao.save(buildBookingDetail(bookingId, buildSequenceNumber(BookingState.CONFIRM, "R1")));

            List<BookingDetail> results = dao.findByBookingId(bookingId);
            assertThat(results).hasSize(2);
        }

        @Test
        @DisplayName("should return empty for non-existent booking ID")
        void shouldReturnEmptyForNonExistent() {
            List<BookingDetail> results = dao.findByBookingId("non-existent");
            assertThat(results).isEmpty();
        }

        @Test
        @DisplayName("should return empty for null or empty booking ID")
        void shouldReturnEmptyForNullOrEmpty() {
            assertThat(dao.findByBookingId(null)).isEmpty();
            assertThat(dao.findByBookingId("")).isEmpty();
        }
    }

    @Nested
    @DisplayName("Find by Booking ID and Sequence Number (Composite Key)")
    class FindByCompositeKeyTests {

        @Test
        @DisplayName("should find specific record by composite key")
        void shouldFindByCompositeKey() {
            String bookingId = randomId();
            String seq = buildSequenceNumber(BookingState.REQUEST, "R2");

            BookingDetail detail = buildBookingDetail(bookingId, seq);
            detail.setCarrierId("CARRIER-CK");
            dao.save(detail);

            BookingDetail found = dao.findByBookingIdSequenceNumber(bookingId, seq);
            assertThat(found).isNotNull();
            assertThat(found.getBookingId()).isEqualTo(bookingId);
            assertThat(found.getCarrierId()).isEqualTo("CARRIER-CK");
        }

        @Test
        @DisplayName("should return null for non-existent composite key")
        void shouldReturnNullForNonExistent() {
            BookingDetail found = dao.findByBookingIdSequenceNumber("missing", "missing-seq");
            assertThat(found).isNull();
        }
    }

    @Nested
    @DisplayName("Find by INTTRA Reference Number (GSI)")
    class FindByInttraRefTests {

        @Test
        @DisplayName("should find by INTTRA reference number via GSI")
        void shouldFindByInttraRef() {
            String bookingId = randomId();
            String inttraRef = "INTTRA-" + randomId();
            String seq = buildSequenceNumber(BookingState.REQUEST, inttraRef);

            BookingDetail detail = buildBookingDetail(bookingId, seq);
            detail.setInttraReferenceNumber(inttraRef);
            dao.save(detail);

            List<BookingDetail> results = dao.findByInttraReferenceNumber(inttraRef);
            assertThat(results).isNotEmpty();
            assertThat(results.get(0).getInttraReferenceNumber()).isEqualTo(inttraRef);
        }

        @Test
        @DisplayName("should return empty for non-existent INTTRA ref")
        void shouldReturnEmptyForNonExistent() {
            List<BookingDetail> results = dao.findByInttraReferenceNumber("NO-SUCH-REF");
            assertThat(results).isEmpty();
        }
    }

    @Nested
    @DisplayName("Find by Carrier ID and Carrier Reference Number (GSI)")
    class FindByCarrierIdTests {

        @Test
        @DisplayName("should find by carrier ID and carrier reference number")
        void shouldFindByCarrierIdAndRef() {
            String bookingId = randomId();
            String seq = buildSequenceNumber(BookingState.CONFIRM, "R3");

            BookingDetail detail = buildBookingDetail(bookingId, seq);
            detail.setCarrierId("CARRIER-100");
            detail.setCarrierReferenceNumber("CRN-200");
            detail.setInttraReferenceNumber("IRN-" + randomId());
            dao.save(detail);

            List<BookingDetail> results = dao.findByCarrierIdAndCarrierReferenceNumber("CARRIER-100", "CRN-200");
            assertThat(results).isNotEmpty();
            assertThat(results.get(0).getCarrierId()).isEqualTo("CARRIER-100");
            assertThat(results.get(0).getCarrierReferenceNumber()).isEqualTo("CRN-200");
        }

        @Test
        @DisplayName("should return empty for non-matching carrier")
        void shouldReturnEmptyForNonMatching() {
            List<BookingDetail> results = dao.findByCarrierIdAndCarrierReferenceNumber("NO-CARRIER", "NO-REF");
            assertThat(results).isEmpty();
        }
    }

    @Nested
    @DisplayName("Find by Booker ID and Shipment ID (GSI)")
    class FindByBookerIdTests {

        @Test
        @DisplayName("should find by booker ID and shipment ID")
        void shouldFindByBookerIdAndShipmentId() {
            String bookingId = randomId();
            String seq = buildSequenceNumber(BookingState.REQUEST, "R4");

            BookingDetail detail = buildBookingDetail(bookingId, seq);
            detail.setBookerId("BOOKER-300");
            detail.setShipmentId("SHIP-400");
            detail.setInttraReferenceNumber("IRN-" + randomId());
            dao.save(detail);

            List<BookingDetail> results = dao.findBySubmitterIdAndShipmentId("BOOKER-300", "SHIP-400");
            assertThat(results).isNotEmpty();
            assertThat(results.get(0).getBookerId()).isEqualTo("BOOKER-300");
            assertThat(results.get(0).getShipmentId()).isEqualTo("SHIP-400");
        }

        @Test
        @DisplayName("should return empty for non-matching booker")
        void shouldReturnEmptyForNonMatching() {
            List<BookingDetail> results = dao.findBySubmitterIdAndShipmentId("NO-BOOKER", "NO-SHIP");
            assertThat(results).isEmpty();
        }
    }

    @Nested
    @DisplayName("Find by Carrier SCAC and Carrier Reference Number (GSI)")
    class FindByCarrierScacTests {

        @Test
        @DisplayName("should find by carrier SCAC and carrier reference number")
        void shouldFindByCarrierScacAndRef() {
            String bookingId = randomId();
            String seq = buildSequenceNumber(BookingState.CONFIRM, "R5");

            BookingDetail detail = buildBookingDetail(bookingId, seq);
            detail.setCarrierScac("MSCU");
            detail.setCarrierReferenceNumber("CRN-SCAC-500");
            detail.setInttraReferenceNumber("IRN-" + randomId());
            dao.save(detail);

            List<BookingDetail> results = dao.findByCarrierScacAndCarrierReferenceNumber("MSCU", "CRN-SCAC-500");
            assertThat(results).isNotEmpty();
            assertThat(results.get(0).getCarrierScac()).isEqualTo("MSCU");
            assertThat(results.get(0).getCarrierReferenceNumber()).isEqualTo("CRN-SCAC-500");
        }

        @Test
        @DisplayName("should return empty for non-matching SCAC")
        void shouldReturnEmptyForNonMatching() {
            List<BookingDetail> results = dao.findByCarrierScacAndCarrierReferenceNumber("ZZZZ", "NO-REF");
            assertThat(results).isEmpty();
        }
    }

    @Nested
    @DisplayName("Find by Multiple Booking IDs")
    class FindByBookingIdsTests {

        @Test
        @DisplayName("should find records across multiple booking IDs")
        void shouldFindAcrossMultipleBookingIds() {
            String bid1 = randomId();
            String bid2 = randomId();

            dao.save(buildBookingDetail(bid1, buildSequenceNumber(BookingState.REQUEST, "R6")));
            dao.save(buildBookingDetail(bid2, buildSequenceNumber(BookingState.CONFIRM, "R7")));

            List<BookingDetail> results = dao.findByBookingIds(Set.of(bid1, bid2));
            assertThat(results).hasSize(2);

            Set<String> foundIds = Set.of(results.get(0).getBookingId(), results.get(1).getBookingId());
            assertThat(foundIds).containsExactlyInAnyOrder(bid1, bid2);
        }

        @Test
        @DisplayName("should return empty for null or empty set")
        void shouldReturnEmptyForNullOrEmptySet() {
            assertThat(dao.findByBookingIds(null)).isEmpty();
            assertThat(dao.findByBookingIds(Set.of())).isEmpty();
        }
    }

    @Nested
    @DisplayName("Delete Operations")
    class DeleteOperationTests {

        @Test
        @DisplayName("should delete by composite key")
        void shouldDeleteByCompositeKey() {
            String bookingId = randomId();
            String seq = buildSequenceNumber(BookingState.REQUEST, "DEL-1");

            dao.save(buildBookingDetail(bookingId, seq));

            dao.delete(bookingId, seq);

            BookingDetail found = dao.findByBookingIdSequenceNumber(bookingId, seq);
            assertThat(found).isNull();
        }

        @Test
        @DisplayName("should not affect other records when deleting")
        void shouldNotAffectOtherRecords() {
            String bookingId = randomId();
            String seq1 = buildSequenceNumber(BookingState.REQUEST, "KEEP");
            String seq2 = buildSequenceNumber(BookingState.CANCEL, "DELETE");

            dao.save(buildBookingDetail(bookingId, seq1));
            dao.save(buildBookingDetail(bookingId, seq2));

            dao.delete(bookingId, seq2);

            List<BookingDetail> remaining = dao.findByBookingId(bookingId);
            assertThat(remaining).hasSize(1);
            assertThat(remaining.get(0).getSequenceNumber()).isEqualTo(seq1);
        }
    }

    @Nested
    @DisplayName("Find Latest Carrier and Customer Versions")
    class FindLatestCarrierAndCustomerVersionsTests {

        @Test
        @DisplayName("should return latest carrier and customer versions")
        void shouldReturnLatestCarrierAndCustomerVersions() throws InterruptedException {
            String bookingId = randomId();
            String inttraRef = "INTTRA-" + randomId();

            // Customer version (REQUEST is NOT a carrier status)
            BookingDetail request = buildBookingDetail(bookingId, buildSequenceNumber(BookingState.REQUEST, inttraRef));
            request.setInttraReferenceNumber(inttraRef);
            dao.save(request);

            // Small delay to ensure different sequence numbers
            Thread.sleep(10);

            // Carrier version (CONFIRM IS a carrier status)
            BookingDetail confirm = buildBookingDetail(bookingId, buildSequenceNumber(BookingState.CONFIRM, inttraRef));
            confirm.setInttraReferenceNumber(inttraRef);
            dao.save(confirm);

            List<BookingDetail> results = dao.findLatestCarrierAndCustomerVersions(inttraRef);
            assertThat(results).hasSize(2);

            // One should be carrier status, one customer
            boolean hasCarrier = results.stream()
                .anyMatch(bd -> bd.getSequenceNumber().contains("CONFIRM"));
            boolean hasCustomer = results.stream()
                .anyMatch(bd -> bd.getSequenceNumber().contains("REQUEST"));
            assertThat(hasCarrier).isTrue();
            assertThat(hasCustomer).isTrue();
        }

        @Test
        @DisplayName("should return empty for non-existent reference number")
        void shouldReturnEmptyForNonExistent() {
            List<BookingDetail> results = dao.findLatestCarrierAndCustomerVersions("NON-EXISTENT-REF");
            assertThat(results).isEmpty();
        }

        @Test
        @DisplayName("should return empty for null or empty reference number")
        void shouldReturnEmptyForNullOrEmpty() {
            assertThat(dao.findLatestCarrierAndCustomerVersions(null)).isEmpty();
            assertThat(dao.findLatestCarrierAndCustomerVersions("")).isEmpty();
        }
    }

    @Nested
    @DisplayName("Update Operations")
    class UpdateOperationTests {

        @Test
        @DisplayName("should update and increment version")
        void shouldUpdateWithVersionIncrement() {
            String bookingId = randomId();
            String seq = buildSequenceNumber(BookingState.REQUEST, "UPD-1");

            BookingDetail detail = buildBookingDetail(bookingId, seq);
            detail.setCarrierName("Original Carrier");
            dao.save(detail);

            // Read back to get the version set by DynamoDB (putItem doesn't update the local bean)
            BookingDetail saved = dao.findByBookingIdSequenceNumber(bookingId, seq);
            assertThat(saved).isNotNull();
            assertThat(saved.getVersion()).isEqualTo(1);

            saved.setCarrierName("Updated Carrier");
            dao.update(saved);

            BookingDetail found = dao.findByBookingIdSequenceNumber(bookingId, seq);
            assertThat(found).isNotNull();
            assertThat(found.getCarrierName()).isEqualTo("Updated Carrier");
            assertThat(found.getVersion()).isEqualTo(2);
        }
    }

    @Nested
    @DisplayName("Key Generation Pattern")
    class KeyGenerationTests {

        /**
         * Verifies the calcBookingId() pattern from BookingService:
         * 32-char hex UUID without dashes. This replaced @DynamoDBAutoGeneratedKey from SDK 1.x.
         */
        @Test
        @DisplayName("should persist with service-generated UUID key (replaces @DynamoDBAutoGeneratedKey)")
        void shouldPersistWithServiceGeneratedUuidKey() {
            // Replicate what BookingService.calcBookingId() does
            String bookingId = UUID.randomUUID().toString().replaceAll("\\-", "");
            assertThat(bookingId).hasSize(32).matches("[a-f0-9]{32}");

            String inttraRef = "INTTRA-" + randomId();
            String seq = buildSequenceNumber(BookingState.REQUEST, inttraRef);

            BookingDetail detail = buildBookingDetail(bookingId, seq);
            detail.setInttraReferenceNumber(inttraRef);
            detail.setState(BookingState.REQUEST);
            dao.save(detail);

            BookingDetail found = dao.findByBookingIdSequenceNumber(bookingId, seq);
            assertThat(found).isNotNull();
            assertThat(found.getBookingId()).isEqualTo(bookingId);
            assertThat(found.getVersion()).isEqualTo(1);
        }

        @Test
        @DisplayName("should persist multiple records with different generated keys")
        void shouldPersistMultipleRecordsWithDifferentGeneratedKeys() {
            String key1 = UUID.randomUUID().toString().replaceAll("\\-", "");
            String key2 = UUID.randomUUID().toString().replaceAll("\\-", "");
            assertThat(key1).isNotEqualTo(key2);

            dao.save(buildBookingDetail(key1, buildSequenceNumber(BookingState.REQUEST, "R-A")));
            dao.save(buildBookingDetail(key2, buildSequenceNumber(BookingState.REQUEST, "R-B")));

            assertThat(dao.findByBookingId(key1)).hasSize(1);
            assertThat(dao.findByBookingId(key2)).hasSize(1);
        }
    }

    @Nested
    @DisplayName("Complex Attribute Converter Round-Trip")
    class ConverterRoundTripTests {

        @Test
        @DisplayName("should round-trip Audit as native DynamoDB Map")
        void shouldRoundTripAudit() {
            String bookingId = UUID.randomUUID().toString().replaceAll("\\-", "");
            String seq = buildSequenceNumber(BookingState.REQUEST, "AUD-1");

            Audit audit = Audit.builder()
                    .createdBy("test-user")
                    .createdById("user-123")
                    .createdByType("API")
                    .createdByFullName("Test User Full")
                    .createdByChannel("WEB")
                    .createdDateUtc(OffsetDateTime.of(2026, 3, 19, 10, 30, 0, 0, ZoneOffset.UTC))
                    .lastModifiedBy("modifier")
                    .lastModifiedDateUtc(OffsetDateTime.of(2026, 3, 19, 11, 0, 0, 0, ZoneOffset.UTC))
                    .build();

            BookingDetail detail = buildBookingDetail(bookingId, seq);
            detail.setAudit(audit);
            dao.save(detail);

            BookingDetail found = dao.findByBookingIdSequenceNumber(bookingId, seq);
            assertThat(found).isNotNull();
            assertThat(found.getAudit()).isNotNull();
            assertThat(found.getAudit().getCreatedBy()).isEqualTo("test-user");
            assertThat(found.getAudit().getCreatedById()).isEqualTo("user-123");
            assertThat(found.getAudit().getCreatedByType()).isEqualTo("API");
            assertThat(found.getAudit().getCreatedByFullName()).isEqualTo("Test User Full");
            assertThat(found.getAudit().getCreatedByChannel()).isEqualTo("WEB");
            assertThat(found.getAudit().getLastModifiedBy()).isEqualTo("modifier");
        }

        @Test
        @DisplayName("should round-trip MetaData as native DynamoDB Map")
        void shouldRoundTripMetaData() {
            String bookingId = UUID.randomUUID().toString().replaceAll("\\-", "");
            String seq = buildSequenceNumber(BookingState.CONFIRM, "META-1");

            Map<String, String> projections = new HashMap<>();
            projections.put("MessageType", "BookingRequest");
            projections.put("ReleaseVersion", "3.0");

            MetaData metaData = MetaData.builder()
                    .messageId("MSG-001")
                    .workflowId("WF-001")
                    .rootWorkflowId("ROOT-WF-001")
                    .parentWorkflowId("PARENT-WF-001")
                    .bucket("test-bucket")
                    .fileName("test-file.xml")
                    .component("booking-inbound")
                    .exitStatus(MetaData.EXIT_STATUS_SUCCESS)
                    .timestamp(LocalDateTime.of(2026, 3, 19, 10, 30, 0))
                    .projections(projections)
                    .build();

            BookingDetail detail = buildBookingDetail(bookingId, seq);
            detail.setMetaData(metaData);
            dao.save(detail);

            BookingDetail found = dao.findByBookingIdSequenceNumber(bookingId, seq);
            assertThat(found).isNotNull();
            assertThat(found.getMetaData()).isNotNull();
            assertThat(found.getMetaData().getMessageId()).isEqualTo("MSG-001");
            assertThat(found.getMetaData().getWorkflowId()).isEqualTo("WF-001");
            assertThat(found.getMetaData().getRootWorkflowId()).isEqualTo("ROOT-WF-001");
            assertThat(found.getMetaData().getBucket()).isEqualTo("test-bucket");
            assertThat(found.getMetaData().getFileName()).isEqualTo("test-file.xml");
            assertThat(found.getMetaData().getComponent()).isEqualTo("booking-inbound");
            assertThat(found.getMetaData().getExitStatus()).isEqualTo("success");
            assertThat(found.getMetaData().getProjections()).containsEntry("MessageType", "BookingRequest");
            assertThat(found.getMetaData().getProjections()).containsEntry("ReleaseVersion", "3.0");
        }

        @Test
        @DisplayName("should round-trip EnrichedAttributes with nested TransactionParty and MultiVersionAttributes")
        void shouldRoundTripEnrichedAttributesWithNestedData() {
            String bookingId = UUID.randomUUID().toString().replaceAll("\\-", "");
            String seq = buildSequenceNumber(BookingState.REQUEST, "EA-1");

            // Build a TransactionParty with nested Address and Contact
            Address address = Address.builder()
                    .street01("123 Ocean Blvd")
                    .city("Rotterdam")
                    .state("South Holland")
                    .postalCode("3011")
                    .build();

            TransactionParty booker = new TransactionParty();
            booker.setPartyRole("Booker");
            booker.setPartyINTTRACompanyId("INTTRA-C-001");
            booker.setPartyName("Acme Shipping Co");
            booker.setAddress(address);

            TransactionParty carrier = new TransactionParty();
            carrier.setPartyRole("Carrier");
            carrier.setPartyINTTRACompanyId("INTTRA-C-002");
            carrier.setPartyName("Maersk Line");

            // Build LocationAdditionalInfo
            LocationAdditionalInfo locationInfo = LocationAdditionalInfo.builder()
                    .locationType(LocationType.PlaceOfReceipt)
                    .identifierValue("NLRTM")
                    .build();

            // Build ContainerType
            ContainerType containerType = ContainerType.builder()
                    .id(1)
                    .typeCode("22G1")
                    .groupCode("20GP")
                    .description("20ft General Purpose")
                    .build();

            // Build MultiVersionAttributes with partyMap
            Map<String, List<TransactionParty>> partyMap = new HashMap<>();
            partyMap.put("Booker", List.of(booker));
            partyMap.put("Carrier", List.of(carrier));

            MultiVersionAttributes multiVersionAttrs = MultiVersionAttributes.builder()
                    .partyMap(partyMap)
                    .build();

            EnrichedAttributes enrichedAttributes = EnrichedAttributes.builder()
                    .bookingWithMigratedParties(true)
                    .transactionPartyList(new ArrayList<>(List.of(booker, carrier)))
                    .transactionLocationInfoList(new ArrayList<>(List.of(locationInfo)))
                    .containerTypeList(new ArrayList<>(List.of(containerType)))
                    .multiVersionAttributes(multiVersionAttrs)
                    .build();

            BookingDetail detail = buildBookingDetail(bookingId, seq);
            detail.setEnrichedAttributes(enrichedAttributes);
            dao.save(detail);

            BookingDetail found = dao.findByBookingIdSequenceNumber(bookingId, seq);
            assertThat(found).isNotNull();
            assertThat(found.getEnrichedAttributes()).isNotNull();

            EnrichedAttributes ea = found.getEnrichedAttributes();
            assertThat(ea.isBookingWithMigratedParties()).isTrue();

            // Verify transaction party list
            assertThat(ea.getTransactionPartyList()).hasSize(2);
            TransactionParty foundBooker = ea.getTransactionPartyList().stream()
                    .filter(p -> "Booker".equals(p.getPartyRole())).findFirst().orElse(null);
            assertThat(foundBooker).isNotNull();
            assertThat(foundBooker.getPartyINTTRACompanyId()).isEqualTo("INTTRA-C-001");
            assertThat(foundBooker.getPartyName()).isEqualTo("Acme Shipping Co");
            assertThat(foundBooker.getAddress()).isNotNull();
            assertThat(foundBooker.getAddress().getStreet01()).isEqualTo("123 Ocean Blvd");
            assertThat(foundBooker.getAddress().getCity()).isEqualTo("Rotterdam");

            // Verify location info
            assertThat(ea.getTransactionLocationInfoList()).hasSize(1);
            assertThat(ea.getTransactionLocationInfoList().get(0).getIdentifierValue()).isEqualTo("NLRTM");

            // Verify container types
            assertThat(ea.getContainerTypeList()).hasSize(1);
            assertThat(ea.getContainerTypeList().get(0).getTypeCode()).isEqualTo("22G1");

            // Verify multi-version attributes
            assertThat(ea.getMultiVersionAttributes()).isNotNull();
            assertThat(ea.getMultiVersionAttributes().getPartyMap()).containsKey("Booker");
            assertThat(ea.getMultiVersionAttributes().getPartyMap().get("Booker")).hasSize(1);
        }

        @Test
        @DisplayName("should round-trip all complex attributes together")
        void shouldRoundTripAllComplexAttributesTogether() {
            String bookingId = UUID.randomUUID().toString().replaceAll("\\-", "");
            String inttraRef = "INTTRA-" + randomId();
            String seq = buildSequenceNumber(BookingState.REQUEST, inttraRef);

            Audit audit = Audit.builder()
                    .createdBy("combined-user")
                    .createdById("u-99")
                    .createdByType("API")
                    .createdDateUtc(OffsetDateTime.of(2026, 3, 19, 14, 0, 0, 0, ZoneOffset.UTC))
                    .build();

            MetaData metaData = MetaData.builder()
                    .messageId("COMBO-MSG")
                    .workflowId("COMBO-WF")
                    .component("booking")
                    .exitStatus(MetaData.EXIT_STATUS_SUCCESS)
                    .build();

            TransactionParty party = new TransactionParty();
            party.setPartyRole("Shipper");
            party.setPartyINTTRACompanyId("INTTRA-SHIPPER-001");
            party.setPartyName("Global Shipper Ltd");

            EnrichedAttributes enrichedAttributes = EnrichedAttributes.builder()
                    .bookingWithMigratedParties(false)
                    .transactionPartyList(new ArrayList<>(List.of(party)))
                    .build();

            BookingDetail detail = buildBookingDetail(bookingId, seq);
            detail.setInttraReferenceNumber(inttraRef);
            detail.setState(BookingState.REQUEST);
            detail.setAudit(audit);
            detail.setMetaData(metaData);
            detail.setEnrichedAttributes(enrichedAttributes);
            detail.setCarrierId("CARRIER-COMBO");
            detail.setBookerId("BOOKER-COMBO");
            dao.save(detail);

            BookingDetail found = dao.findByBookingIdSequenceNumber(bookingId, seq);
            assertThat(found).isNotNull();
            assertThat(found.getBookingId()).isEqualTo(bookingId);
            assertThat(found.getInttraReferenceNumber()).isEqualTo(inttraRef);
            assertThat(found.getAudit().getCreatedBy()).isEqualTo("combined-user");
            assertThat(found.getMetaData().getMessageId()).isEqualTo("COMBO-MSG");
            assertThat(found.getEnrichedAttributes().getTransactionPartyList()).hasSize(1);
            assertThat(found.getEnrichedAttributes().getTransactionPartyList().get(0).getPartyName())
                    .isEqualTo("Global Shipper Ltd");
        }

        @Test
        @DisplayName("should handle null complex attributes gracefully")
        void shouldHandleNullComplexAttributes() {
            String bookingId = UUID.randomUUID().toString().replaceAll("\\-", "");
            String seq = buildSequenceNumber(BookingState.REQUEST, "NULL-1");

            BookingDetail detail = buildBookingDetail(bookingId, seq);
            // Don't set audit, metaData, or enrichedAttributes (they remain null)
            dao.save(detail);

            BookingDetail found = dao.findByBookingIdSequenceNumber(bookingId, seq);
            assertThat(found).isNotNull();
            assertThat(found.getAudit()).isNull();
            assertThat(found.getMetaData()).isNull();
            assertThat(found.getEnrichedAttributes()).isNull();
        }

        @Test
        @DisplayName("should round-trip production-realistic EnrichedAttributes with deep nesting")
        void shouldRoundTripProductionRealisticEnrichedAttributes() {
            String bookingId = UUID.randomUUID().toString().replaceAll("\\-", "");
            String seq = buildSequenceNumber(BookingState.REQUEST, "PROD-EA-1");

            // Build Country with identifiers (mirrors production: BOSNIA AND HERZEGOVINA)
            CountryIdentifier iso2BA = CountryIdentifier.builder()
                    .id(5542).type(CountryIdentifierType.ISOAlpha2).value("BA").build();
            CountryIdentifier iso3BA = CountryIdentifier.builder()
                    .id(5543).type(CountryIdentifierType.ISOAlpha3).value("BIH").build();
            Country bosniaCountry = Country.builder()
                    .id(1860).standardName("BOSNIA AND HERZEGOVINA").status("active")
                    .identifiers(List.of(iso2BA, iso3BA))
                    .build();

            // Build Geography (mirrors production: Gracanica)
            Geography bosniaGeog = Geography.builder()
                    .countryCode("BA").countryId(1860).countryName("BOSNIA AND HERZEGOVINA")
                    .locationId(210918).locationName("Gracanica")
                    .subdivisionName("Federacija Bosne i Hercegovine").unLocode("BAC6G")
                    .build();

            // Build Country + Geography for Germany
            CountryIdentifier iso2DE = CountryIdentifier.builder()
                    .id(5659).type(CountryIdentifierType.ISOAlpha2).value("DE").build();
            CountryIdentifier iso3DE = CountryIdentifier.builder()
                    .id(5660).type(CountryIdentifierType.ISOAlpha3).value("DEU").build();
            Country germanyCountry = Country.builder()
                    .id(1899).standardName("GERMANY").status("active")
                    .identifiers(List.of(iso2DE, iso3DE))
                    .build();

            Geography germanyGeog = Geography.builder()
                    .countryCode("DE").countryId(1899).countryName("GERMANY")
                    .locationId(231257).locationName("Neupetershain")
                    .subdivisionName("Brandenburg").unLocode("DEN22")
                    .build();

            // Build 4 LocationAdditionalInfo entries (mirrors production)
            LocationAdditionalInfo placeOfDelivery = LocationAdditionalInfo.builder()
                    .locationType(LocationType.PlaceOfDelivery)
                    .locationIdentifierType(LocationIdentifierType.UNLOC)
                    .identifierValue("BAC6G").countryIdentifierValue("BA")
                    .country(bosniaCountry).geography(bosniaGeog)
                    .build();

            LocationAdditionalInfo placeOfReceipt = LocationAdditionalInfo.builder()
                    .locationType(LocationType.PlaceOfReceipt)
                    .locationIdentifierType(LocationIdentifierType.UNLOC)
                    .identifierValue("DEN22").countryIdentifierValue("DE")
                    .country(germanyCountry).geography(germanyGeog)
                    .build();

            LocationAdditionalInfo placeOfLoad = LocationAdditionalInfo.builder()
                    .locationType(LocationType.PlaceOfLoad)
                    .locationIdentifierType(LocationIdentifierType.UNLOC)
                    .identifierValue("DEN22").countryIdentifierValue("DE")
                    .country(germanyCountry).geography(germanyGeog)
                    .build();

            LocationAdditionalInfo placeOfDischarge = LocationAdditionalInfo.builder()
                    .locationType(LocationType.PlaceOfDischarge)
                    .locationIdentifierType(LocationIdentifierType.UNLOC)
                    .identifierValue("BAC6G").countryIdentifierValue("BA")
                    .country(bosniaCountry).geography(bosniaGeog)
                    .build();

            // Build TransactionParty entries (mirrors production: Shipper, Carrier, Booker)
            Address shipperAddress = Address.builder()
                    .unstructuredAddress01("6195 Barfield Road")
                    .city("30328").state("Atlanta").build();

            TransactionParty shipper = new TransactionParty();
            shipper.setPartyRole("Shipper");
            shipper.setPartyId("666666");
            shipper.setPartyINTTRACompanyId("666666");
            shipper.setPartyName1("Shipper One Alpha");
            shipper.setAddress(shipperAddress);

            Address carrierAddress = Address.builder()
                    .unstructuredAddress01("Ballindamm1 25")
                    .city("HAMBURG").state("HAMBURG").postalCode("D-20095").build();

            TransactionParty carrierParty = new TransactionParty();
            carrierParty.setPartyRole("Carrier");
            carrierParty.setPartyId("800103");
            carrierParty.setPartyINTTRACompanyId("800103");
            carrierParty.setPartyName1("HAPAG-LLOYD");
            // Note: partyScac is @JsonIgnore on TransactionParty — not persisted
            // in enrichedAttributes. It's set by enrichment logic at runtime.
            carrierParty.setAddress(carrierAddress);

            TransactionParty booker = new TransactionParty();
            booker.setPartyRole("Booker");
            booker.setPartyId("666666");
            booker.setPartyINTTRACompanyId("666666");
            booker.setPartyName1("Shipper One Alpha");
            booker.setAddress(shipperAddress);

            // Build ContainerType (mirrors production: 20 Dry Bulk)
            ContainerType containerType = ContainerType.builder()
                    .id(93).typeCode("22B0").groupCode("22BU")
                    .description("Dry bulk containers")
                    .shortDescription("20 Dry Bulk (22B0)")
                    .length(20.0).width(8.0).height(8.5)
                    .teu(1.0).oogFlag(false)
                    .statusCode(com.inttra.mercury.booking.networkservices.Status.Active)
                    .build();

            // Build MultiVersionAttributes with partyMap
            Map<String, List<TransactionParty>> partyMap = new HashMap<>();
            partyMap.put("Shipper", List.of(shipper));
            partyMap.put("Carrier", List.of(carrierParty));
            partyMap.put("Booker", List.of(booker));

            MultiVersionAttributes multiVersionAttrs = MultiVersionAttributes.builder()
                    .partyMap(partyMap)
                    .build();

            // Assemble full EnrichedAttributes (mirrors production structure)
            EnrichedAttributes enrichedAttributes = EnrichedAttributes.builder()
                    .bookingWithMigratedParties(true)
                    .containerTypeList(new ArrayList<>(List.of(containerType)))
                    .packageTypeList(new ArrayList<>())
                    .transactionLocationInfoList(new ArrayList<>(List.of(
                            placeOfDelivery, placeOfReceipt, placeOfLoad, placeOfDischarge)))
                    .transactionPartyList(new ArrayList<>(List.of(shipper, carrierParty, booker)))
                    .multiVersionAttributes(multiVersionAttrs)
                    .build();

            BookingDetail detail = buildBookingDetail(bookingId, seq);
            detail.setEnrichedAttributes(enrichedAttributes);
            dao.save(detail);

            BookingDetail found = dao.findByBookingIdSequenceNumber(bookingId, seq);
            assertThat(found).isNotNull();
            assertThat(found.getEnrichedAttributes()).isNotNull();

            EnrichedAttributes ea = found.getEnrichedAttributes();

            // Verify top-level flag
            assertThat(ea.isBookingWithMigratedParties()).isTrue();

            // Verify 4 location entries with nested Country + Geography
            assertThat(ea.getTransactionLocationInfoList()).hasSize(4);
            LocationAdditionalInfo foundDelivery = ea.getTransactionLocationInfoList().stream()
                    .filter(l -> l.getLocationType() == LocationType.PlaceOfDelivery).findFirst().orElse(null);
            assertThat(foundDelivery).isNotNull();
            assertThat(foundDelivery.getIdentifierValue()).isEqualTo("BAC6G");
            assertThat(foundDelivery.getCountry()).isNotNull();
            assertThat(foundDelivery.getCountry().getStandardName()).isEqualTo("BOSNIA AND HERZEGOVINA");
            assertThat(foundDelivery.getCountry().getIdentifiers()).hasSize(2);
            assertThat(foundDelivery.getGeography()).isNotNull();
            assertThat(foundDelivery.getGeography().getLocationName()).isEqualTo("Gracanica");
            assertThat(foundDelivery.getGeography().getUnLocode()).isEqualTo("BAC6G");

            // Verify 3 transaction parties with nested Address
            assertThat(ea.getTransactionPartyList()).hasSize(3);
            TransactionParty foundCarrier = ea.getTransactionPartyList().stream()
                    .filter(p -> "Carrier".equals(p.getPartyRole())).findFirst().orElse(null);
            assertThat(foundCarrier).isNotNull();
            assertThat(foundCarrier.getPartyINTTRACompanyId()).isEqualTo("800103");
            // partyScac is @JsonIgnore — not persisted in enrichedAttributes Map
            assertThat(foundCarrier.getAddress().getCity()).isEqualTo("HAMBURG");

            // Verify container types
            assertThat(ea.getContainerTypeList()).hasSize(1);
            assertThat(ea.getContainerTypeList().get(0).getTypeCode()).isEqualTo("22B0");
            assertThat(ea.getContainerTypeList().get(0).getGroupCode()).isEqualTo("22BU");
            assertThat(ea.getContainerTypeList().get(0).getTeu()).isEqualTo(1.0);

            // Verify MultiVersionAttributes partyMap
            assertThat(ea.getMultiVersionAttributes()).isNotNull();
            assertThat(ea.getMultiVersionAttributes().getPartyMap()).hasSize(3);
            assertThat(ea.getMultiVersionAttributes().getPartyMap()).containsKeys("Shipper", "Carrier", "Booker");
            assertThat(ea.getMultiVersionAttributes().getPartyMap().get("Carrier")).hasSize(1);
            assertThat(ea.getMultiVersionAttributes().getPartyMap().get("Carrier").get(0)
                    .getPartyINTTRACompanyId()).isEqualTo("800103");
        }
    }

    /**
     * End-to-end verification that every date field in a complete BookingDetail is
     * stored in DynamoDB in the format expected by all consumers (visibility,
     * watermill-publisher, booking outbound, transformer). Uses the raw DynamoDB
     * Local client to inspect the stored item bytes — bypassing the SDK v2 read
     * path so we are not asserting a self-consistent round-trip.
     *
     * <p>The format expectations are <strong>frozen against pre-AWS-upgrade
     * production</strong>: any drift here means a regression that will surface
     * either as a visibility crash (DynamoDB-side) or an ETL parse failure
     * (REST-API-side, validated separately in
     * {@link com.inttra.mercury.booking.dynamodb.converter.BookingDetailDateFormatCompatibilityTest}).
     */
    @Nested
    @DisplayName("Raw DynamoDB Stored Date Format Verification")
    class RawDynamoDbDateFormatTests {

        private Map<String, AttributeValue> getRawItem(String bookingId, String sequenceNumber) {
            GetItemResponse response = dynamoDbClient.getItem(GetItemRequest.builder()
                    .tableName(TABLE_NAME)
                    .key(Map.of(
                            "bookingId", AttributeValue.builder().s(bookingId).build(),
                            "sequenceNumber", AttributeValue.builder().s(sequenceNumber).build()))
                    .build());
            assertThat(response.hasItem()).isTrue();
            return response.item();
        }

        @Test
        @DisplayName("Audit dates stored with literal Z (visibility-compatible ISO_DATE_TIME)")
        void auditDatesStoredWithZ() {
            String bookingId = UUID.randomUUID().toString().replaceAll("\\-", "");
            String seq = buildSequenceNumber(BookingState.REQUEST, "DATE-AUD-1");

            Audit audit = Audit.builder()
                    .createdBy("test-user")
                    .createdById("CU2100")
                    .createdDateUtc(OffsetDateTime.of(2026, 5, 5, 15, 19, 27, 210972723, ZoneOffset.UTC))
                    .lastModifiedBy("test-user")
                    .lastModifiedDateUtc(OffsetDateTime.of(2026, 5, 6, 12, 47, 47, 44_000_000, ZoneOffset.UTC))
                    .build();
            BookingDetail detail = buildBookingDetail(bookingId, seq);
            detail.setAudit(audit);
            dao.save(detail);

            Map<String, AttributeValue> rawItem = getRawItem(bookingId, seq);
            Map<String, AttributeValue> auditMap = rawItem.get("audit").m();

            String created = auditMap.get("createdDateUtc").s();
            String modified = auditMap.get("lastModifiedDateUtc").s();

            // ISO_DATE_TIME preserves nanosecond precision and emits literal Z for UTC
            assertThat(created).isEqualTo("2026-05-05T15:19:27.210972723Z");
            assertThat(modified).isEqualTo("2026-05-06T12:47:47.044Z");
            // Negative checks — these are the formats that would break visibility / break ETL respectively
            assertThat(created).doesNotEndWith("+0000");
            assertThat(created).doesNotContain(" ");
        }

        @Test
        @DisplayName("MetaData.timestamp stored with ISO T-separator (NOT space-separator from @JsonFormat)")
        void metaDataTimestampStoredWithTSeparator() {
            String bookingId = UUID.randomUUID().toString().replaceAll("\\-", "");
            String seq = buildSequenceNumber(BookingState.REQUEST, "DATE-META-1");

            MetaData metaData = MetaData.builder()
                    .messageId("MSG-001")
                    .timestamp(LocalDateTime.of(2020, 4, 14, 10, 21, 53, 780_000_000))
                    .build();
            BookingDetail detail = buildBookingDetail(bookingId, seq);
            detail.setMetaData(metaData);
            dao.save(detail);

            Map<String, AttributeValue> rawItem = getRawItem(bookingId, seq);
            String storedTs = rawItem.get("metaData").m().get("timestamp").s();

            assertThat(storedTs).contains("T").doesNotContain(" ");
            assertThat(storedTs).startsWith("2020-04-14T10:21:53");
        }

        @Test
        @DisplayName("ContainerType / PackageType.lastModifiedDateUtc stored with literal Z")
        void enrichedAttributesDatesStoredWithLiteralZ() {
            String bookingId = UUID.randomUUID().toString().replaceAll("\\-", "");
            String seq = buildSequenceNumber(BookingState.REQUEST, "DATE-EA-1");

            // 2018-02-27T16:59:38.000Z — matches actual production reference data
            Date refDate = new Date(1519750778000L);
            ContainerType containerType = ContainerType.builder()
                    .id(93).typeCode("22B0").teu(1.0)
                    .lastModifiedDateUtc(refDate).build();
            PackageType packageType = PackageType.builder()
                    .id(10).standardName("BOX")
                    .lastModifiedDateUtc(refDate).build();
            EnrichedAttributes enriched = EnrichedAttributes.builder()
                    .containerTypeList(new ArrayList<>(List.of(containerType)))
                    .packageTypeList(new ArrayList<>(List.of(packageType)))
                    .transactionPartyList(new ArrayList<>())
                    .transactionLocationInfoList(new ArrayList<>())
                    .build();
            BookingDetail detail = buildBookingDetail(bookingId, seq);
            detail.setEnrichedAttributes(enriched);
            dao.save(detail);

            Map<String, AttributeValue> rawItem = getRawItem(bookingId, seq);
            Map<String, AttributeValue> ea = rawItem.get("enrichedAttributes").m();

            String containerDate = ea.get("containerTypeList").l().get(0).m().get("lastModifiedDateUtc").s();
            String packageDate = ea.get("packageTypeList").l().get(0).m().get("lastModifiedDateUtc").s();

            assertThat(containerDate).isEqualTo("2018-02-27T16:59:38.000Z");
            assertThat(packageDate).isEqualTo("2018-02-27T16:59:38.000Z");
        }

        @Test
        @DisplayName("complete BookingDetail with all date fields stored in production-compatible formats")
        void completeBookingDetailDatesAllProductionFormat() {
            String bookingId = UUID.randomUUID().toString().replaceAll("\\-", "");
            String seq = buildSequenceNumber(BookingState.REQUEST, "DATE-FULL-1");

            // Audit
            Audit audit = Audit.builder()
                    .createdBy("Shana Woolfork")
                    .createdById("CU2100")
                    .createdDateUtc(OffsetDateTime.of(2026, 5, 5, 15, 19, 27, 210972723, ZoneOffset.UTC))
                    .lastModifiedBy("System")
                    .lastModifiedDateUtc(OffsetDateTime.of(2026, 5, 6, 12, 47, 47, 44_000_000, ZoneOffset.UTC))
                    .build();
            // MetaData
            MetaData metaData = MetaData.builder()
                    .messageId("MSG-FULL-1")
                    .timestamp(LocalDateTime.of(2020, 4, 14, 10, 21, 53, 780_000_000))
                    .build();
            // EnrichedAttributes with reference-data dates
            Date refDate = new Date(1519750778000L);
            ContainerType containerType = ContainerType.builder()
                    .id(93).typeCode("22B0").teu(1.0)
                    .lastModifiedDateUtc(refDate).build();
            PackageType packageType = PackageType.builder()
                    .id(10).standardName("BOX")
                    .lastModifiedDateUtc(refDate).build();
            EnrichedAttributes enriched = EnrichedAttributes.builder()
                    .containerTypeList(new ArrayList<>(List.of(containerType)))
                    .packageTypeList(new ArrayList<>(List.of(packageType)))
                    .transactionPartyList(new ArrayList<>())
                    .transactionLocationInfoList(new ArrayList<>())
                    .build();

            BookingDetail detail = buildBookingDetail(bookingId, seq);
            detail.setAudit(audit);
            detail.setMetaData(metaData);
            detail.setEnrichedAttributes(enriched);
            dao.save(detail);

            Map<String, AttributeValue> rawItem = getRawItem(bookingId, seq);

            // === Audit ===
            Map<String, AttributeValue> auditMap = rawItem.get("audit").m();
            assertThat(auditMap.get("createdDateUtc").s()).isEqualTo("2026-05-05T15:19:27.210972723Z");
            assertThat(auditMap.get("lastModifiedDateUtc").s()).isEqualTo("2026-05-06T12:47:47.044Z");

            // === MetaData ===
            String tsStored = rawItem.get("metaData").m().get("timestamp").s();
            assertThat(tsStored).contains("T").doesNotContain(" ");
            assertThat(tsStored).startsWith("2020-04-14T10:21:53");

            // === EnrichedAttributes ===
            Map<String, AttributeValue> ea = rawItem.get("enrichedAttributes").m();
            assertThat(ea.get("containerTypeList").l().get(0).m().get("lastModifiedDateUtc").s())
                    .isEqualTo("2018-02-27T16:59:38.000Z");
            assertThat(ea.get("packageTypeList").l().get(0).m().get("lastModifiedDateUtc").s())
                    .isEqualTo("2018-02-27T16:59:38.000Z");

            // === Negative checks — none of the visibility-breaking or ETL-breaking patterns ===
            assertThat(auditMap.get("createdDateUtc").s()).doesNotEndWith("+0000");
            assertThat(auditMap.get("lastModifiedDateUtc").s()).doesNotEndWith("+0000");
        }
    }
}
