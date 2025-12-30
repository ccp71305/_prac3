package com.inttra.mercury.bl.persistence;

import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.model.S3Object;
import com.amazonaws.services.s3.model.S3ObjectInputStream;
import com.inttra.mercury.bl.model.Audit;
import com.inttra.mercury.bl.model.EblDocument;
import com.inttra.mercury.bl.model.EblProviderCode;
import com.inttra.mercury.util.JsonSupport;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class S3BucketManagerTest {

    private static final String EBL_JSON_BUCKET = "test-ebl-json-bucket";
    private static final String EBL_ETL_BUCKET = "test-ebl-etl-bucket";
    private static final String HASH_KEY = "test-hash-key-123";
    private static final int COMPANY_ID = 12345;
    private static final String DOCUMENT_CONTENT = "test-document-content";
    private static final String S3_KEY_PREFIX = "document/";

    @Mock private AmazonS3 amazonS3;
    @Mock private S3Object s3Object;

    private S3BucketManager s3BucketManager;

    @Before
    public void setUp() {
        s3BucketManager = new S3BucketManager(amazonS3, EBL_JSON_BUCKET, EBL_ETL_BUCKET);
    }

    @Test
    public void testConstructor() {
        assertNotNull(s3BucketManager);
    }

    @Test
    public void testSaveEblDocument_Success() {
        EblDocument document = createValidDocument();
        document.setDocument(DOCUMENT_CONTENT.getBytes());

        String result = s3BucketManager.saveEblDocument(document);

        assertNotNull(result);
        assertTrue(result.startsWith("s3://" + EBL_JSON_BUCKET + "/"));
        assertTrue(result.contains(HASH_KEY));
        assertTrue(result.contains(String.valueOf(COMPANY_ID)));
        
        ArgumentCaptor<String> bucketCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<String> keyCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<String> contentCaptor = ArgumentCaptor.forClass(String.class);
        
        verify(amazonS3).putObject(bucketCaptor.capture(), keyCaptor.capture(), contentCaptor.capture());
        assertEquals(EBL_JSON_BUCKET, bucketCaptor.getValue());
        assertTrue(keyCaptor.getValue().contains(HASH_KEY));
        assertEquals(DOCUMENT_CONTENT, contentCaptor.getValue());
    }

    @Test(expected = IllegalStateException.class)
    public void testSaveEblDocument_NullHashKey() {
        EblDocument document = createValidDocument();
        document.setHashKey(null);
        document.setDocument(DOCUMENT_CONTENT.getBytes());

        s3BucketManager.saveEblDocument(document);
    }

    @Test(expected = IllegalStateException.class)
    public void testSaveEblDocument_NullEblProviderCode() {
        EblDocument document = createValidDocument();
        document.setEblProviderCode(null);
        document.setDocument(DOCUMENT_CONTENT.getBytes());

        s3BucketManager.saveEblDocument(document);
    }

    @Test(expected = IllegalStateException.class)
    public void testSaveEblDocument_NullActionDateTime() {
        EblDocument document = createValidDocument();
        document.setActionDateTime(null);
        document.setDocument(DOCUMENT_CONTENT.getBytes());

        s3BucketManager.saveEblDocument(document);
    }

    @Test
    public void testSaveEblJsonForEtlJob_Success() {
        EblDocument document = createValidDocument();
        document.setDocument(DOCUMENT_CONTENT.getBytes());

        s3BucketManager.saveEblJsonForEtlJob(document);

        ArgumentCaptor<String> bucketCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<String> keyCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<String> contentCaptor = ArgumentCaptor.forClass(String.class);
        
        verify(amazonS3).putObject(bucketCaptor.capture(), keyCaptor.capture(), contentCaptor.capture());
        assertEquals(EBL_ETL_BUCKET, bucketCaptor.getValue());
        
        String s3Key = keyCaptor.getValue();
        assertTrue(s3Key.endsWith(HASH_KEY + ".json"));
        assertTrue(s3Key.contains("2024/01/15/10/"));
        
        String jsonContent = contentCaptor.getValue();
        assertNotNull(jsonContent);
        EblDocument savedDoc = JsonSupport.fromJson(jsonContent, EblDocument.class);
        assertNull(savedDoc.getDocument());
    }

    @Test
    public void testSaveEblJsonForEtlJob_DocumentRemovedFromJson() {
        EblDocument document = createValidDocument();
        document.setDocument(DOCUMENT_CONTENT.getBytes());

        s3BucketManager.saveEblJsonForEtlJob(document);

        ArgumentCaptor<String> contentCaptor = ArgumentCaptor.forClass(String.class);
        verify(amazonS3).putObject(any(), any(), contentCaptor.capture());
        
        String jsonContent = contentCaptor.getValue();
        EblDocument savedDoc = JsonSupport.fromJson(jsonContent, EblDocument.class);
        assertNull(savedDoc.getDocument());
    }

    @Test
    public void testGetEblDocumentFromS3_ArchiveFileType() throws IOException {
        String locationUri = "s3://" + EBL_JSON_BUCKET + "/document/WaveBL/12345/2024-01-15/test-hash";
        String expectedContent = "archived-content";
        S3ObjectInputStream inputStream = new S3ObjectInputStream(new ByteArrayInputStream(expectedContent.getBytes()), null);
        
        when(amazonS3.getObject(eq(EBL_JSON_BUCKET), any(String.class))).thenReturn(s3Object);
        when(s3Object.getObjectContent()).thenReturn(inputStream);

        byte[] result = s3BucketManager.getEblDocumentFromS3(locationUri);

        assertNotNull(result);
        assertEquals(expectedContent, new String(result));
        verify(amazonS3).getObject(eq(EBL_JSON_BUCKET), eq("document/WaveBL/12345/2024-01-15/test-hash"));
    }

    @Test
    public void testGetEblDocumentFromS3_NonArchiveFileType() throws IOException {
        String locationUri = "s3://" + EBL_JSON_BUCKET + "/other/path/file.json";
        EblDocument storedDocument = EblDocument.builder()
                .hashKey(HASH_KEY)
                .document("stored-document".getBytes())
                .build();
        String jsonContent = JsonSupport.toJson(storedDocument);
        S3ObjectInputStream inputStream = new S3ObjectInputStream(new ByteArrayInputStream(jsonContent.getBytes()), null);
        
        when(amazonS3.getObject(eq(EBL_JSON_BUCKET), any(String.class))).thenReturn(s3Object);
        when(s3Object.getObjectContent()).thenReturn(inputStream);

        byte[] result = s3BucketManager.getEblDocumentFromS3(locationUri);

        assertNotNull(result);
        assertArrayEquals("stored-document".getBytes(), result);
        verify(amazonS3).getObject(eq(EBL_JSON_BUCKET), eq("other/path/file.json"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetEblDocumentFromS3_NullLocationUri() throws IOException {
        s3BucketManager.getEblDocumentFromS3(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetEblDocumentFromS3_EmptyLocationUri() throws IOException {
        s3BucketManager.getEblDocumentFromS3("");
    }

    @Test
    public void testSaveEblDocument_CorrectS3KeyFormat() {
        EblDocument document = createValidDocument();
        document.setDocument(DOCUMENT_CONTENT.getBytes());

        String result = s3BucketManager.saveEblDocument(document);

        ArgumentCaptor<String> keyCaptor = ArgumentCaptor.forClass(String.class);
        verify(amazonS3).putObject(any(String.class), keyCaptor.capture(), any(String.class));
        
        String s3Key = keyCaptor.getValue();
        assertTrue(s3Key.startsWith("document/"));
        assertTrue(s3Key.contains("WaveBL"));
        assertTrue(s3Key.contains(String.valueOf(COMPANY_ID)));
        assertTrue(s3Key.contains("2024-01-15"));
        assertTrue(s3Key.endsWith(HASH_KEY));
        
        String expectedPattern = "document/WaveBL/" + COMPANY_ID + "/2024-01-15/" + HASH_KEY;
        assertEquals(expectedPattern, s3Key);
    }

    @Test
    public void testSaveEblDocument_ReturnedUriFormat() {
        EblDocument document = createValidDocument();
        document.setDocument(DOCUMENT_CONTENT.getBytes());

        String result = s3BucketManager.saveEblDocument(document);

        assertTrue(result.startsWith("s3://" + EBL_JSON_BUCKET + "/"));
        String expectedUri = "s3://" + EBL_JSON_BUCKET + "/document/WaveBL/" + COMPANY_ID + "/2024-01-15/" + HASH_KEY;
        assertEquals(expectedUri, result);
    }

    @Test
    public void testSaveEblJsonForEtlJob_WithDifferentProviderCodes() {
        EblDocument document = createValidDocument();
        document.setEblProviderCode(EblProviderCode.CARGO_X);

        s3BucketManager.saveEblJsonForEtlJob(document);

        ArgumentCaptor<String> contentCaptor = ArgumentCaptor.forClass(String.class);
        verify(amazonS3).putObject(any(String.class), any(String.class), contentCaptor.capture());
        
        String jsonContent = contentCaptor.getValue();
        EblDocument savedDoc = JsonSupport.fromJson(jsonContent, EblDocument.class);
        assertEquals(EblProviderCode.CARGO_X, savedDoc.getEblProviderCode());
    }

    @Test
    public void testGetEblDocumentFromS3_WithArchivePrefix() throws IOException {
        String locationUri = "s3://" + EBL_JSON_BUCKET + "/document/TRADELENS/54321/2024-02-20/hash-456";
        String expectedContent = "tradelens-content";
        S3ObjectInputStream inputStream = new S3ObjectInputStream(new ByteArrayInputStream(expectedContent.getBytes()), null);
        
        when(amazonS3.getObject(eq(EBL_JSON_BUCKET), any(String.class))).thenReturn(s3Object);
        when(s3Object.getObjectContent()).thenReturn(inputStream);

        byte[] result = s3BucketManager.getEblDocumentFromS3(locationUri);

        assertNotNull(result);
        assertEquals(expectedContent, new String(result));
    }

    @Test
    public void testSaveEblDocument_DifferentProviderCodes() {
        EblDocument document = createValidDocument();
        document.setEblProviderCode(EblProviderCode.TRADELENS);
        document.setDocument(DOCUMENT_CONTENT.getBytes());

        String result = s3BucketManager.saveEblDocument(document);

        assertTrue(result.contains("TRADELENS"));
        
        ArgumentCaptor<String> keyCaptor = ArgumentCaptor.forClass(String.class);
        verify(amazonS3).putObject(any(String.class), keyCaptor.capture(), any(String.class));
        assertTrue(keyCaptor.getValue().contains("TRADELENS"));
    }

    @Test
    public void testSaveEblDocument_DifferentCompanyIds() {
        EblDocument document = createValidDocument();
        document.setDocumentOwnerCompanyId(99999);
        document.setDocument(DOCUMENT_CONTENT.getBytes());

        String result = s3BucketManager.saveEblDocument(document);

        assertTrue(result.contains("99999"));
        
        ArgumentCaptor<String> keyCaptor = ArgumentCaptor.forClass(String.class);
        verify(amazonS3).putObject(any(String.class), keyCaptor.capture(), any(String.class));
        assertTrue(keyCaptor.getValue().contains("99999"));
    }

    @Test
    public void testSaveEblJsonForEtlJob_TimeBasedKeyGeneration() {
        OffsetDateTime specificTime = OffsetDateTime.of(2024, 3, 25, 14, 30, 0, 0, ZoneOffset.UTC);
        EblDocument document = createValidDocument();
        document.setActionDateTime(specificTime);

        s3BucketManager.saveEblJsonForEtlJob(document);

        ArgumentCaptor<String> keyCaptor = ArgumentCaptor.forClass(String.class);
        verify(amazonS3).putObject(any(String.class), keyCaptor.capture(), any(String.class));
        
        String s3Key = keyCaptor.getValue();
        assertTrue(s3Key.startsWith("2024/03/25/14/"));
    }

    @Test
    public void testGetEblDocumentFromS3_ReplacesS3Prefix() throws IOException {
        String locationUri = "s3://" + EBL_JSON_BUCKET + "/document/test/path";
        S3ObjectInputStream inputStream = new S3ObjectInputStream(new ByteArrayInputStream("content".getBytes()), null);
        
        when(amazonS3.getObject(eq(EBL_JSON_BUCKET), any(String.class))).thenReturn(s3Object);
        when(s3Object.getObjectContent()).thenReturn(inputStream);

        s3BucketManager.getEblDocumentFromS3(locationUri);

        verify(amazonS3).getObject(EBL_JSON_BUCKET, "document/test/path");
    }

    @Test
    public void testSaveEblDocument_WithComplexHashKey() {
        EblDocument document = createValidDocument();
        document.setHashKey("complex-hash-key-with-dashes-123-456");
        document.setDocument(DOCUMENT_CONTENT.getBytes());

        String result = s3BucketManager.saveEblDocument(document);

        assertTrue(result.contains("complex-hash-key-with-dashes-123-456"));
    }

    @Test
    public void testSaveEblJsonForEtlJob_PreservesOtherFields() {
        EblDocument document = createValidDocument();
        document.setDocument(DOCUMENT_CONTENT.getBytes());
        document.setEblNumber("EBL-TEST-123");
        document.setDocumentOwnerCompanyId(COMPANY_ID);

        s3BucketManager.saveEblJsonForEtlJob(document);

        ArgumentCaptor<String> contentCaptor = ArgumentCaptor.forClass(String.class);
        verify(amazonS3).putObject(any(String.class), any(String.class), contentCaptor.capture());
        
        String jsonContent = contentCaptor.getValue();
        EblDocument savedDoc = JsonSupport.fromJson(jsonContent, EblDocument.class);
        
        assertEquals("EBL-TEST-123", savedDoc.getEblNumber());
        assertEquals(COMPANY_ID, savedDoc.getDocumentOwnerCompanyId().intValue());
        assertNull(savedDoc.getDocument());
    }

    private EblDocument createValidDocument() {
        OffsetDateTime actionDateTime = OffsetDateTime.of(2024, 1, 15, 10, 30, 0, 0, ZoneOffset.UTC);
        Audit audit = Audit.builder()
                .createdDateUtc(actionDateTime)
                .build();
        
        return EblDocument.builder()
                .hashKey(HASH_KEY)
                .eblProviderCode(EblProviderCode.WaveBL)
                .documentOwnerCompanyId(COMPANY_ID)
                .actionDateTime(actionDateTime)
                .audit(audit)
                .build();
    }
}
