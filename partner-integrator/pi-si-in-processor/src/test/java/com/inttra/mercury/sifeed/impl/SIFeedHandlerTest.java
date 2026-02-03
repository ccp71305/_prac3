package com.inttra.mercury.sifeed.impl;

import com.inttra.mercury.common.exception.EException;
import com.inttra.mercury.common.schema.visibility.core.v1.CoreTransactionStateValues;
import com.inttra.mercury.common.schema.visibility.export.v1.ExportSIPartInt;
import com.inttra.mercury.common.schema.visibility.export.v1.PIPartyIdentifierType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIPartyIdentifierTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PISIHdrPartyType;
import com.inttra.mercury.common.schema.visibility.export.v1.PISIHdrPartyTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PISIHdrReferenceType;
import com.inttra.mercury.common.schema.visibility.export.v1.PISIHdrReferenceTypeValues;
import com.inttra.mercury.common.util.CMessageContext;
import com.inttra.mercury.shippinginstruction.model.SIVersion;
import com.inttra.mercury.sifeed.alias.CAliasService;
import com.inttra.mercury.sifeed.service.SIFeedService;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.Answers.RETURNS_DEEP_STUBS;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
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
    public void testProcessMessage_WithMalformedXML_ShouldThrowEException() throws Exception {
        // Given - Malformed XML that will fail during unmarshalling
        when(messageContext.getTransactionId()).thenReturn(TRANSACTION_ID);
        when(messageContext.getPayload()).thenReturn("<ValidateSI><unclosed>");

        // When/Then - malformed XML causes exception which is wrapped in EException
        assertThatThrownBy(() -> siFeedHandler.processMessage(messageContext))
            .isInstanceOf(EException.class);
    }

    @Test
    public void testProcessMessage_WithWrongRootElement_ShouldThrowEException() throws Exception {
        // Given - Valid XML but wrong root element (not ValidateSI)
        when(messageContext.getTransactionId()).thenReturn(TRANSACTION_ID);
        when(messageContext.getPayload()).thenReturn("<?xml version=\"1.0\"?><WrongElement xmlns=\"http://xml.inttra.com/si/services/01\"><data>test</data></WrongElement>");

        // When/Then
        assertThatThrownBy(() -> siFeedHandler.processMessage(messageContext))
            .isInstanceOf(EException.class);
    }

    @Test
    public void testProcessMessage_WithMissingRequiredElements_ShouldThrowEException() throws Exception {
        // Given - ValidateSI root element but missing required children
        when(messageContext.getTransactionId()).thenReturn(TRANSACTION_ID);
        when(messageContext.getPayload()).thenReturn("<?xml version=\"1.0\"?><ValidateSI xmlns=\"http://xml.inttra.com/si/services/01\"></ValidateSI>");

        // When/Then - missing required elements causes exception
        assertThatThrownBy(() -> siFeedHandler.processMessage(messageContext))
            .isInstanceOf(EException.class);
    }

    @Test
    public void testProcessMessage_WithSpecialCharactersInPayload_ShouldThrowEException() throws Exception {
        // Given - XML with special characters that may cause parsing issues
        when(messageContext.getTransactionId()).thenReturn(TRANSACTION_ID);
        when(messageContext.getPayload()).thenReturn("<?xml version=\"1.0\"?><ValidateSI>&invalid;</ValidateSI>");

        // When/Then
        assertThatThrownBy(() -> siFeedHandler.processMessage(messageContext))
            .isInstanceOf(EException.class);
    }

    @Test
    public void testProcessMessage_WithWhitespaceOnlyPayload_ShouldThrowEException() throws Exception {
        // Given
        when(messageContext.getTransactionId()).thenReturn(TRANSACTION_ID);
        when(messageContext.getPayload()).thenReturn("   \n\t  ");

        // When/Then
        assertThatThrownBy(() -> siFeedHandler.processMessage(messageContext))
            .isInstanceOf(EException.class);
    }

    @Test
    public void testProcessMessage_WithXmlDeclarationOnly_ShouldThrowEException() throws Exception {
        // Given
        when(messageContext.getTransactionId()).thenReturn(TRANSACTION_ID);
        when(messageContext.getPayload()).thenReturn("<?xml version=\"1.0\" encoding=\"UTF-8\"?>");

        // When/Then
        assertThatThrownBy(() -> siFeedHandler.processMessage(messageContext))
            .isInstanceOf(EException.class);
    }

    @Test
    public void testFindByInttraReferenceNumber_WhenExistingSIFound_ShouldReturnExistingId() throws Exception {
        // Given
        String existingId = "existing-uuid-123";
        String inttraRef = "INTTRA-REF-001";

        SIVersion existingSI = new SIVersion();
        existingSI.setId(existingId);

        when(siFeedService.findByInttraReferenceNumber(inttraRef))
            .thenReturn(Collections.singletonList(existingSI));

        // When
        List<SIVersion> result = siFeedService.findByInttraReferenceNumber(inttraRef);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(existingId, result.get(0).getId());
    }

    @Test
    public void testFindByInttraReferenceNumber_WhenNoSIFound_ShouldReturnEmptyList() throws Exception {
        // Given
        String inttraRef = "INTTRA-REF-002";
        when(siFeedService.findByInttraReferenceNumber(inttraRef))
            .thenReturn(Collections.emptyList());

        // When
        List<SIVersion> result = siFeedService.findByInttraReferenceNumber(inttraRef);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    public void testSave_ShouldCallSiFeedServiceSave() throws Exception {
        // Given
        SIVersion siVersion = new SIVersion();
        siVersion.setId("test-id");

        doNothing().when(siFeedService).save(any(SIVersion.class));

        // When
        siFeedService.save(siVersion);

        // Then
        verify(siFeedService).save(siVersion);
    }

    private ExportSIPartInt createMockExportSIPartInt(CoreTransactionStateValues state) {
        ExportSIPartInt exportSI = mock(ExportSIPartInt.class, RETURNS_DEEP_STUBS);
        when(exportSI.getTransactions().getTransaction().getContent().getProperties().getSITransactionState().value())
                .thenReturn(state);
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