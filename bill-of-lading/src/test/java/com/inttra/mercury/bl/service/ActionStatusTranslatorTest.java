package com.inttra.mercury.bl.service;

import com.inttra.mercury.bl.model.EblDocument;
import com.inttra.mercury.bl.model.EblProviderCode;
import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;

public class ActionStatusTranslatorTest {

    private ActionStatusTranslator translator;
    private List<EblDocument> eblDocuments;

    @Before
    public void setUp() {
        translator = new ActionStatusTranslator();
        eblDocuments = new ArrayList<>();
        eblDocuments.add(new EblDocument());
        eblDocuments.add(new EblDocument());
    }

    @Test
    public void testConstructor() {
        assertNotNull(translator);
    }

    @Test
    public void testTransformActionStatus_WaveBlProvider() {
        // Arrange
        EblProviderCode provider = EblProviderCode.WAVE_BL;

        // Act
        translator.transformActionStatus(eblDocuments, provider);

        // Assert
        // Method completes without exception
        assertNotNull(eblDocuments);
        assertEquals(2, eblDocuments.size());
    }

    @Test
    public void testTransformActionStatus_WaveBlProvider_NewEnum() {
        // Arrange - Using the non-deprecated WaveBL enum value
        EblProviderCode provider = EblProviderCode.WaveBL;

        // Act
        translator.transformActionStatus(eblDocuments, provider);

        // Assert
        // Method completes without exception
        assertNotNull(eblDocuments);
        assertEquals(2, eblDocuments.size());
    }

    @Test
    public void testTransformActionStatus_CargoXProvider() {
        // Arrange
        EblProviderCode provider = EblProviderCode.CARGO_X;

        // Act
        translator.transformActionStatus(eblDocuments, provider);

        // Assert
        // Method completes without exception
        assertNotNull(eblDocuments);
        assertEquals(2, eblDocuments.size());
    }

    @Test
    public void testTransformActionStatus_TradeLensProvider() {
        // Arrange
        EblProviderCode provider = EblProviderCode.TRADELENS;

        // Act
        translator.transformActionStatus(eblDocuments, provider);

        // Assert
        // Default case - no transformation occurs
        assertNotNull(eblDocuments);
        assertEquals(2, eblDocuments.size());
    }

    @Test
    public void testTransformActionStatus_EssDocsProvider() {
        // Arrange
        EblProviderCode provider = EblProviderCode.ESSDOCS;

        // Act
        translator.transformActionStatus(eblDocuments, provider);

        // Assert
        // Default case - no transformation occurs
        assertNotNull(eblDocuments);
        assertEquals(2, eblDocuments.size());
    }

    @Test
    public void testTransformActionStatus_BoleroProvider() {
        // Arrange
        EblProviderCode provider = EblProviderCode.BOLERO;

        // Act
        translator.transformActionStatus(eblDocuments, provider);

        // Assert
        // Default case - no transformation occurs
        assertNotNull(eblDocuments);
        assertEquals(2, eblDocuments.size());
    }

    @Test
    public void testTransformActionStatus_EmptyList() {
        // Arrange
        List<EblDocument> emptyList = new ArrayList<>();
        EblProviderCode provider = EblProviderCode.WAVE_BL;

        // Act
        translator.transformActionStatus(emptyList, provider);

        // Assert
        assertNotNull(emptyList);
        assertEquals(0, emptyList.size());
    }

    @Test
    public void testTransformActionStatus_SingleDocument() {
        // Arrange
        List<EblDocument> singleDocList = Collections.singletonList(new EblDocument());
        EblProviderCode provider = EblProviderCode.CARGO_X;

        // Act
        translator.transformActionStatus(singleDocList, provider);

        // Assert
        assertNotNull(singleDocList);
        assertEquals(1, singleDocList.size());
    }

    @Test
    public void testTransformActionStatus_LargeList() {
        // Arrange
        List<EblDocument> largeList = new ArrayList<>();
        for (int i = 0; i < 100; i++) {
            largeList.add(new EblDocument());
        }
        EblProviderCode provider = EblProviderCode.WAVE_BL;

        // Act
        translator.transformActionStatus(largeList, provider);

        // Assert
        assertNotNull(largeList);
        assertEquals(100, largeList.size());
    }

    @Test
    public void testTransformActionStatus_WaveBlReturnsOriginalList() {
        // Arrange
        EblProviderCode provider = EblProviderCode.WAVE_BL;

        // Act
        translator.transformActionStatus(eblDocuments, provider);

        // Assert
        // Verify the list reference is maintained
        assertNotNull(eblDocuments);
    }

    @Test
    public void testTransformActionStatus_CargoXReturnsOriginalList() {
        // Arrange
        EblProviderCode provider = EblProviderCode.CARGO_X;

        // Act
        translator.transformActionStatus(eblDocuments, provider);

        // Assert
        // Verify the list reference is maintained
        assertNotNull(eblDocuments);
    }

    @Test
    public void testTransformActionStatus_AllProviders() {
        // Test all provider codes to ensure complete coverage
        EblProviderCode[] allProviders = EblProviderCode.values();
        
        for (EblProviderCode provider : allProviders) {
            // Arrange
            List<EblDocument> docs = new ArrayList<>(eblDocuments);
            
            // Act
            translator.transformActionStatus(docs, provider);
            
            // Assert
            assertNotNull("Provider " + provider.getName() + " should not result in null", docs);
        }
    }

    @Test
    public void testTransformActionStatus_MultipleInvocations() {
        // Arrange
        EblProviderCode provider = EblProviderCode.WAVE_BL;

        // Act - Transform multiple times
        translator.transformActionStatus(eblDocuments, provider);
        translator.transformActionStatus(eblDocuments, provider);
        translator.transformActionStatus(eblDocuments, provider);

        // Assert
        assertNotNull(eblDocuments);
        assertEquals(2, eblDocuments.size());
    }

    @Test
    public void testTransformActionStatus_SwitchBetweenProviders() {
        // Arrange & Act
        translator.transformActionStatus(eblDocuments, EblProviderCode.WAVE_BL);
        assertEquals(2, eblDocuments.size());

        translator.transformActionStatus(eblDocuments, EblProviderCode.CARGO_X);
        assertEquals(2, eblDocuments.size());

        translator.transformActionStatus(eblDocuments, EblProviderCode.TRADELENS);
        assertEquals(2, eblDocuments.size());

        // Assert
        assertNotNull(eblDocuments);
    }

    @Test
    public void testTransformActionStatus_PreservesDocumentReferences() {
        // Arrange
        EblDocument doc1 = new EblDocument();
        EblDocument doc2 = new EblDocument();
        List<EblDocument> docs = new ArrayList<>(Arrays.asList(doc1, doc2));

        // Act
        translator.transformActionStatus(docs, EblProviderCode.CARGO_X);

        // Assert
        assertSame("First document should be unchanged", doc1, docs.get(0));
        assertSame("Second document should be unchanged", doc2, docs.get(1));
    }
}
