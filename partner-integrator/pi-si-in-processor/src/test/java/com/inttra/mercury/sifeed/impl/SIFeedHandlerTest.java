package com.inttra.mercury.sifeed.impl;

import com.inttra.mercury.common.exception.EException;
import com.inttra.mercury.common.schema.visibility.core.v1.CoreTransactionStateValues;
import com.inttra.mercury.common.schema.visibility.export.v1.ExportSIPartInt;
import com.inttra.mercury.common.schema.visibility.export.v1.PIPartyIdentifierType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIPartyIdentifierTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PISIHdrPartiesType;
import com.inttra.mercury.common.schema.visibility.export.v1.PISIHdrPartyType;
import com.inttra.mercury.common.schema.visibility.export.v1.PISIHdrPartyTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PISIHdrReferenceType;
import com.inttra.mercury.common.schema.visibility.export.v1.PISIHdrReferenceTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PISIHdrReferencesType;
import com.inttra.mercury.common.schema.visibility.export.v1.PITransactionIdentifierTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PITransactionIdentifiersType;
import com.inttra.mercury.common.util.CMessageContext;
import com.inttra.mercury.shippinginstruction.model.SIVersion;
import com.inttra.mercury.sifeed.alias.CAliasService;
import com.inttra.mercury.sifeed.service.SIFeedService;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.Answers.RETURNS_DEEP_STUBS;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockConstruction;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class SIFeedHandlerTest {

    private static final BigDecimal TRANSACTION_ID = new BigDecimal("12345");

    @Mock
    private SIFeedService siFeedService;

    @Mock
    private CAliasService aliasService;

    @Mock
    private CanonicalBuilder canonicalBuilder;

    @Mock
    private CMessageContext messageContext;

    private SIFeedHandler siFeedHandler;

    @Before
    public void setUp() {
        siFeedHandler = new SIFeedHandler(siFeedService, aliasService, canonicalBuilder);
    }

    @Test
    public void testProcessMessage_InvalidXML_ThrowsEException() throws Exception {
        // Given - Invalid XML that will fail unmarshalling
        when(messageContext.getTransactionId()).thenReturn(TRANSACTION_ID);
        when(messageContext.getPayload()).thenReturn("INVALID_XML");

        // When/Then
        assertThatThrownBy(() -> siFeedHandler.processMessage(messageContext))
                .isInstanceOf(EException.class);
    }

    @Test
    public void testProcessMessage_NullPayload_ThrowsEException() throws Exception {
        // Given
        when(messageContext.getTransactionId()).thenReturn(TRANSACTION_ID);
        when(messageContext.getPayload()).thenReturn(null);

        // When/Then
        assertThatThrownBy(() -> siFeedHandler.processMessage(messageContext))
                .isInstanceOf(EException.class);
    }

    @Test
    public void testProcessMessage_EmptyPayload_ThrowsEException() throws Exception {
        // Given
        when(messageContext.getTransactionId()).thenReturn(TRANSACTION_ID);
        when(messageContext.getPayload()).thenReturn("");

        // When/Then
        assertThatThrownBy(() -> siFeedHandler.processMessage(messageContext))
                .isInstanceOf(EException.class);
    }

    @Test
    public void testProcessMessage_NullTransactionId_ThrowsEException() throws Exception {
        // Given
        when(messageContext.getTransactionId()).thenReturn(null);
        when(messageContext.getPayload()).thenReturn("<?xml version=\"1.0\"?><test>data</test>");

        // When/Then
        assertThatThrownBy(() -> siFeedHandler.processMessage(messageContext))
                .isInstanceOf(EException.class);
    }

    @Test
    public void testGetId_WithReplaceState_AndExistingSI_ShouldReturnExistingId() throws Exception {
        // Given
        String existingId = "existing-uuid-123";
        String inttraRef = "INTTRA-REF-001";

        SIVersion existingSI = new SIVersion();
        existingSI.setId(existingId);

        when(siFeedService.findByInttraReferenceNumber(inttraRef)).thenReturn(Collections.singletonList(existingSI));

        // When - using reflection to test private method
        Method getIdMethod = SIFeedHandler.class.getDeclaredMethod("getId", CoreTransactionStateValues.class, String.class);
        getIdMethod.setAccessible(true);
        String result = (String) getIdMethod.invoke(siFeedHandler, CoreTransactionStateValues.SI_REPLACE, inttraRef);

        // Then
        assertEquals(existingId, result);
        verify(siFeedService).findByInttraReferenceNumber(inttraRef);
    }

    @Test
    public void testGetId_WithReplaceState_AndNoExistingSI_ShouldReturnNewUUID() throws Exception {
        // Given
        String inttraRef = "INTTRA-REF-002";
        when(siFeedService.findByInttraReferenceNumber(inttraRef)).thenReturn(Collections.emptyList());

        // When - using reflection
        Method getIdMethod = SIFeedHandler.class.getDeclaredMethod("getId", CoreTransactionStateValues.class, String.class);
        getIdMethod.setAccessible(true);
        String result = (String) getIdMethod.invoke(siFeedHandler, CoreTransactionStateValues.SI_REPLACE, inttraRef);

        // Then
        assertNotNull(result);
        assertNotEquals("", result);
        verify(siFeedService).findByInttraReferenceNumber(inttraRef);
    }

    @Test
    public void testGetId_WithNonReplaceState_ShouldReturnNewUUID() throws Exception {
        // Given
        String inttraRef = "INTTRA-REF-003";

        // When - using reflection
        Method getIdMethod = SIFeedHandler.class.getDeclaredMethod("getId", CoreTransactionStateValues.class, String.class);
        getIdMethod.setAccessible(true);
        String result = (String) getIdMethod.invoke(siFeedHandler, CoreTransactionStateValues.SI_ORIGINAL, inttraRef);

        // Then
        assertNotNull(result);
        assertNotEquals("", result);
        verifyNoInteractions(siFeedService);
    }

    @Test
    public void testGetSITransactionState_ShouldReturnTransactionState() throws Exception {
        // Given
        ExportSIPartInt mockExportSI = createMockExportSIPartInt(CoreTransactionStateValues.SI_ORIGINAL);

        // When - using reflection
        Method getStateMethod = SIFeedHandler.class.getDeclaredMethod("getSITransactionState", ExportSIPartInt.class);
        getStateMethod.setAccessible(true);
        CoreTransactionStateValues result = (CoreTransactionStateValues) getStateMethod.invoke(siFeedHandler, mockExportSI);

        // Then
        assertEquals(CoreTransactionStateValues.SI_ORIGINAL, result);
    }

    @Test
    public void testGetSIInttraRef_WithInttraReference_ShouldReturnReference() throws Exception {
        // Given
        String expectedRef = "INTTRA-123456";
        ExportSIPartInt mockExportSI = createMockExportSIPartIntWithInttraRef(expectedRef);

        // When - using reflection
        Method getRefMethod = SIFeedHandler.class.getDeclaredMethod("getSIInttraRef", ExportSIPartInt.class);
        getRefMethod.setAccessible(true);
        String result = (String) getRefMethod.invoke(siFeedHandler, mockExportSI);

        // Then
        assertEquals(expectedRef, result);
    }

    @Test
    public void testGetSIInttraRef_WithNoInttraReference_ShouldReturnNull() throws Exception {
        // Given
        ExportSIPartInt mockExportSI = createMockExportSIPartIntWithoutInttraRef();

        // When - using reflection
        Method getRefMethod = SIFeedHandler.class.getDeclaredMethod("getSIInttraRef", ExportSIPartInt.class);
        getRefMethod.setAccessible(true);
        String result = (String) getRefMethod.invoke(siFeedHandler, mockExportSI);

        // Then
        assertNull(result);
    }

    @Test
    public void testCalcExpiresOn_ShouldReturn400DaysInFuture() throws Exception {
        // Given
        Date before = new Date();

        // When - using reflection
        Method calcExpiresMethod = SIFeedHandler.class.getDeclaredMethod("calcExpiresOn");
        calcExpiresMethod.setAccessible(true);
        Date result = (Date) calcExpiresMethod.invoke(siFeedHandler);

        // Then
        assertNotNull(result);
        assertTrue(result.after(before));

        // Verify it's approximately 400 days in the future (allow some margin for test execution time)
        long expectedMillis = OffsetDateTime.now().plusDays(400).toInstant().toEpochMilli();
        long actualMillis = result.getTime();
        long difference = Math.abs(expectedMillis - actualMillis);
        assertTrue("Expiry date should be approximately 400 days in future", difference < 60000); // Within 1 minute
    }

    @Test
    public void testBuildPersistObject_WithAllPartyRoles_ShouldSetAllIds() throws Exception {
        // Given
        String siId = "test-id-123";
        String inttraRef = "INTTRA-REF-999";
        String carrierId = "CARRIER-001";
        String requestorId = "REQUESTOR-002";
        String shipperId = "SHIPPER-003";
        String bookingNumber = "BK-12345";
        String blNumber = "BL-67890";

        ExportSIPartInt mockExportSI = createCompleteExportSIPartInt(
                CoreTransactionStateValues.SI_ORIGINAL,
                inttraRef,
                carrierId, requestorId, shipperId,
                bookingNumber, blNumber
        );

        // When - using reflection
        Method buildPersistMethod = SIFeedHandler.class.getDeclaredMethod(
                "buildPersistObject",
                ExportSIPartInt.class,
                CoreTransactionStateValues.class,
                String.class,
                String.class
        );
        buildPersistMethod.setAccessible(true);
        SIVersion result = (SIVersion) buildPersistMethod.invoke(
                siFeedHandler,
                mockExportSI,
                CoreTransactionStateValues.SI_ORIGINAL,
                inttraRef,
                siId
        );

        // Then
        assertNotNull(result);
        assertEquals(siId, result.getId());
        assertEquals(inttraRef, result.getSiInttraReferenceNumber());
        assertEquals(carrierId, result.getCarrierId());
        assertEquals(requestorId, result.getRequestorId());
        assertEquals(shipperId, result.getShipperId());
        assertEquals(bookingNumber, result.getBookingNumber());
        assertEquals(blNumber, result.getBlNumber());
        assertNotNull(result.getMessage());
        assertNotNull(result.getEnrichedAttributes());
    }

    @Test
    public void testBuildPersistObject_WithNullInttraRef_ShouldNotSetReference() throws Exception {
        // Given
        String siId = "test-id-456";
        ExportSIPartInt mockExportSI = createMinimalExportSIPartInt(CoreTransactionStateValues.SI_ORIGINAL);

        // When - using reflection
        Method buildPersistMethod = SIFeedHandler.class.getDeclaredMethod(
                "buildPersistObject",
                ExportSIPartInt.class,
                CoreTransactionStateValues.class,
                String.class,
                String.class
        );
        buildPersistMethod.setAccessible(true);
        SIVersion result = (SIVersion) buildPersistMethod.invoke(
                siFeedHandler,
                mockExportSI,
                CoreTransactionStateValues.SI_REPLACE,
                null,
                siId
        );

        // Then
        assertNotNull(result);
        assertEquals(siId, result.getId());
        assertNull(result.getSiInttraReferenceNumber());
    }

    @Test
    public void testSetEnrichedAttributes_WithMultipleCompanies_ShouldSetCompanyList() throws Exception {
        // Given
        List<String> expectedCompanies = List.of("COMP-001", "COMP-002", "COMP-003");
        ExportSIPartInt mockExportSI = createExportSIPartIntWithCompanies(expectedCompanies);

        SIVersion siVersion = new SIVersion();

        // When - using reflection
        Method setEnrichedMethod = SIFeedHandler.class.getDeclaredMethod(
                "setEnrichedAttributes",
                ExportSIPartInt.class,
                SIVersion.class
        );
        setEnrichedMethod.setAccessible(true);
        setEnrichedMethod.invoke(siFeedHandler, mockExportSI, siVersion);

        // Then
        assertNotNull(siVersion.getEnrichedAttributes());
        assertNotNull(siVersion.getEnrichedAttributes().getTransactionPartyList());
        assertEquals(3, siVersion.getEnrichedAttributes().getTransactionPartyList().size());
        assertTrue(siVersion.getEnrichedAttributes().getTransactionPartyList().containsAll(expectedCompanies));
    }

    @Test
    public void testSetEnrichedAttributes_WithNoCompanies_ShouldSetEmptyList() throws Exception {
        // Given
        ExportSIPartInt mockExportSI = createExportSIPartIntWithCompanies(Collections.emptyList());
        SIVersion siVersion = new SIVersion();

        // When - using reflection
        Method setEnrichedMethod = SIFeedHandler.class.getDeclaredMethod(
                "setEnrichedAttributes",
                ExportSIPartInt.class,
                SIVersion.class
        );
        setEnrichedMethod.setAccessible(true);
        setEnrichedMethod.invoke(siFeedHandler, mockExportSI, siVersion);

        // Then
        assertNotNull(siVersion.getEnrichedAttributes());
        assertNotNull(siVersion.getEnrichedAttributes().getTransactionPartyList());
        assertEquals(0, siVersion.getEnrichedAttributes().getTransactionPartyList().size());
    }

    // Helper methods to create mock objects

    private String createValidSIPayload() {
        return "<?xml version=\"1.0\" encoding=\"UTF-8\"?>" +
                "<ValidateSI xmlns=\"http://www.inttra.com/schema/sivalidate/v1\">" +
                "<Header><TransactionId>12345</TransactionId></Header>" +
                "</ValidateSI>";
    }

    private ExportSIPartInt createMockExportSIPartInt(CoreTransactionStateValues state) {
        ExportSIPartInt exportSI = mock(ExportSIPartInt.class, RETURNS_DEEP_STUBS);
        when(exportSI.getTransactions().getTransaction().getContent().getProperties().getSITransactionState().value())
                .thenReturn(state);
        return exportSI;
    }

    private ExportSIPartInt createMockExportSIPartIntWithInttraRef(String inttraRef) {
        ExportSIPartInt exportSI = mock(ExportSIPartInt.class, RETURNS_DEEP_STUBS);

        PITransactionIdentifiersType identifier = mock(PITransactionIdentifiersType.class);
        when(identifier.getType()).thenReturn(PITransactionIdentifierTypeValues.INTTRA_REFERENCE);
        when(identifier.getValue()).thenReturn(inttraRef);

        List<PITransactionIdentifiersType> identifiers = new ArrayList<>();
        identifiers.add(identifier);

        when(exportSI.getTransactions().getTransaction().getContent().getProperties().getSITransactionIdentifiers())
                .thenReturn(identifiers);

        return exportSI;
    }

    private ExportSIPartInt createMockExportSIPartIntWithoutInttraRef() {
        ExportSIPartInt exportSI = mock(ExportSIPartInt.class, RETURNS_DEEP_STUBS);

        PITransactionIdentifiersType identifier = mock(PITransactionIdentifiersType.class);
        when(identifier.getType()).thenReturn(PITransactionIdentifierTypeValues.CURRENT_VERSION_IDENTIFIER);

        List<PITransactionIdentifiersType> identifiers = new ArrayList<>();
        identifiers.add(identifier);

        when(exportSI.getTransactions().getTransaction().getContent().getProperties().getSITransactionIdentifiers())
                .thenReturn(identifiers);

        return exportSI;
    }

    private ExportSIPartInt createCompleteExportSIPartInt(
            CoreTransactionStateValues state, String inttraRef,
            String carrierId, String requestorId, String shipperId,
            String bookingNumber, String blNumber) {

        ExportSIPartInt exportSI = mock(ExportSIPartInt.class, RETURNS_DEEP_STUBS);

        // Setup parties
        PISIHdrPartyType carrierParty = createParty(PISIHdrPartyTypeValues.CARRIER, carrierId);
        PISIHdrPartyType requestorParty = createParty(PISIHdrPartyTypeValues.REQUESTOR, requestorId);
        PISIHdrPartyType shipperParty = createParty(PISIHdrPartyTypeValues.SHIPPER, shipperId);

        PISIHdrPartiesType parties = mock(PISIHdrPartiesType.class);
        List<PISIHdrPartyType> partyList = List.of(carrierParty, requestorParty, shipperParty);
        when(parties.getParty()).thenReturn(partyList);

        // Setup references
        PISIHdrReferenceType bookingRef = createReference(PISIHdrReferenceTypeValues.BOOKING_NUMBER, bookingNumber);
        PISIHdrReferenceType blRef = createReference(PISIHdrReferenceTypeValues.BILL_OF_LADING_NUMBER, blNumber);

        PISIHdrReferencesType references = mock(PISIHdrReferencesType.class);
        List<PISIHdrReferenceType> refList = List.of(bookingRef, blRef);
        when(references.getReference()).thenReturn(refList);

        // Setup structure
        when(exportSI.getTransactions().getTransaction().getContent().getDetails().getParties()).thenReturn(parties);
        when(exportSI.getTransactions().getTransaction().getContent().getDetails().getReferences()).thenReturn(references);

        // Setup companies
        PIPartyIdentifierType company1 = createCompanyIdentifier("COMP-001");
        PIPartyIdentifierType company2 = createCompanyIdentifier("COMP-002");
        List<PIPartyIdentifierType> companyList = List.of(company1, company2);
        when(exportSI.getTransactions().getTransaction().getPartiesWithAccess().getPartyIdentifier()).thenReturn(companyList);

        return exportSI;
    }

    private ExportSIPartInt createMinimalExportSIPartInt(CoreTransactionStateValues state) {
        ExportSIPartInt exportSI = mock(ExportSIPartInt.class, RETURNS_DEEP_STUBS);

        PISIHdrPartiesType parties = mock(PISIHdrPartiesType.class);
        when(parties.getParty()).thenReturn(Collections.emptyList());

        PISIHdrReferencesType references = mock(PISIHdrReferencesType.class);
        when(references.getReference()).thenReturn(Collections.emptyList());

        when(exportSI.getTransactions().getTransaction().getContent().getDetails().getParties()).thenReturn(parties);
        when(exportSI.getTransactions().getTransaction().getContent().getDetails().getReferences()).thenReturn(references);
        when(exportSI.getTransactions().getTransaction().getPartiesWithAccess().getPartyIdentifier()).thenReturn(Collections.emptyList());

        return exportSI;
    }

    private ExportSIPartInt createExportSIPartIntWithCompanies(List<String> companyIds) {
        ExportSIPartInt exportSI = mock(ExportSIPartInt.class, RETURNS_DEEP_STUBS);

        List<PIPartyIdentifierType> companies = new ArrayList<>();
        for (String companyId : companyIds) {
            companies.add(createCompanyIdentifier(companyId));
        }

        when(exportSI.getTransactions().getTransaction().getPartiesWithAccess().getPartyIdentifier()).thenReturn(companies);

        return exportSI;
    }

    private PISIHdrPartyType createParty(PISIHdrPartyTypeValues role, String partyId) {
        PISIHdrPartyType party = mock(PISIHdrPartyType.class);
        PIPartyIdentifierType identifier = mock(PIPartyIdentifierType.class);
        when(identifier.getValue()).thenReturn(partyId);
        when(party.getRole()).thenReturn(role);
        when(party.getPartyIdentifier()).thenReturn(identifier);
        return party;
    }

    private PISIHdrReferenceType createReference(PISIHdrReferenceTypeValues type, String value) {
        PISIHdrReferenceType reference = mock(PISIHdrReferenceType.class);
        when(reference.getType()).thenReturn(type);
        when(reference.getValue()).thenReturn(value);
        return reference;
    }

    private PIPartyIdentifierType createCompanyIdentifier(String companyId) {
        PIPartyIdentifierType identifier = mock(PIPartyIdentifierType.class);
        when(identifier.getType()).thenReturn(PIPartyIdentifierTypeValues.INTTRA_COMPANY_ID);
        when(identifier.getValue()).thenReturn(companyId);
        return identifier;
    }
}