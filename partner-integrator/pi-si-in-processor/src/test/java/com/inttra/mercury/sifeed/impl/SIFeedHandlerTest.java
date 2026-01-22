package com.inttra.mercury.sifeed.impl;

import com.inttra.mercury.common.exception.EException;
import com.inttra.mercury.common.util.CMessageContext;
import com.inttra.mercury.sifeed.alias.CAliasService;
import com.inttra.mercury.sifeed.service.SIFeedService;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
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
    public void testProcessMessage_MalformedXML_ThrowsEException() throws Exception {
        // Given - Malformed XML with unclosed tags
        when(messageContext.getTransactionId()).thenReturn(TRANSACTION_ID);
        when(messageContext.getPayload()).thenReturn("<?xml version=\"1.0\"?><test>unclosed");

        // When/Then
        assertThatThrownBy(() -> siFeedHandler.processMessage(messageContext))
            .isInstanceOf(EException.class);
    }

    @Test
    public void testProcessMessage_XMLWithInvalidStructure_ThrowsEException() throws Exception {
        // Given - Valid XML but not the expected schema
        when(messageContext.getTransactionId()).thenReturn(TRANSACTION_ID);
        when(messageContext.getPayload()).thenReturn("<?xml version=\"1.0\"?><wrongRoot><element>value</element></wrongRoot>");

        // When/Then
        assertThatThrownBy(() -> siFeedHandler.processMessage(messageContext))
            .isInstanceOf(EException.class);
    }
}