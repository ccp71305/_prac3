package com.inttra.mercury.bl.service;

import com.amazonaws.util.Base64;
import com.inttra.mercury.bl.model.Audit;
import com.inttra.mercury.bl.model.DatastoreType;
import com.inttra.mercury.bl.model.DocumentDirection;
import com.inttra.mercury.bl.model.DocumentStatus;
import com.inttra.mercury.bl.model.EblDocument;
import com.inttra.mercury.bl.model.EblProviderCode;
import com.inttra.mercury.bl.model.EncodeType;
import com.inttra.mercury.bl.persistence.EblProviderDocumentDao;
import com.inttra.mercury.bl.persistence.S3BucketManager;
import com.inttra.mercury.config.ServiceDefinition;
import lombok.extern.slf4j.Slf4j;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.io.IOException;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@Slf4j
@RunWith(MockitoJUnitRunner.class)
public class EblDocumentCommonServiceTest {

    @Mock
    private EblProviderDocumentDao eblProviderDocumentDao;

    @Mock
    private ActionStatusTranslator actionStatusTranslator;

    @Mock
    private S3BucketManager s3BucketManager;

    private EblDocumentCommonService service;

    @Before
    public void setUp() {
        service = new EblDocumentCommonService(eblProviderDocumentDao, actionStatusTranslator, s3BucketManager);
    }

    @Test
    public void testConstructor() {
        assertNotNull(service);
    }

    @Test
    public void testLoadFile() throws IOException {
        EblProviderDocumentDao eblProviderDocumentDaoMock = mock(EblProviderDocumentDao.class);
        ServiceDefinition serviceDefinition = new ServiceDefinition();
        serviceDefinition.setUri("/provideruri?token=");
        ActionStatusTranslator actionStatusTranslator = new ActionStatusTranslator();
        S3BucketManager s3BucketManagerMock = mock(S3BucketManager.class);
        when(eblProviderDocumentDaoMock.findOne(any(EblDocument.class))).thenReturn(
                Optional.of(EblDocument.builder()
                    .documentOwnerCompanyId(123)
                    .accessToken("token")
                    .actionUserId("123@inttra.com")
                    .thirdPartyDocumentId("documentId")
                    .eblNumber("eblNumber")
                    .encodeType(EncodeType.BASE_64)
                    .datastoreType(DatastoreType.S3)
                    .hashKey("hashkey")
                    .build()));

        // Scenario1: if byte can be decoded properly
        byte[] decodedBytes = new byte[]{74,86,66,69,82};
        byte[] encodedBytes = Base64.encode(decodedBytes);
        when(s3BucketManagerMock.getEblDocumentFromS3(any())).thenReturn(encodedBytes);

        // execute
        EblDocumentCommonService eblDocumentCommonService1 = new EblDocumentCommonService(eblProviderDocumentDaoMock, actionStatusTranslator, s3BucketManagerMock);
        EblDocument eblDocument1 = eblDocumentCommonService1.loadEblDocumentFile(123, "hashkey");
        log.info("EBL load with hashkey value: " + eblDocument1.getHashKey());

        // assert return decoded bytes
        assert(Arrays.equals(eblDocument1.getDocument(), decodedBytes));


        // Scenario2: if return bytes that not able to be decoded
        when(s3BucketManagerMock.getEblDocumentFromS3(any())).thenReturn(decodedBytes);

        // execute
        EblDocumentCommonService eblDocumentCommonService2 = new EblDocumentCommonService(eblProviderDocumentDaoMock, actionStatusTranslator, s3BucketManagerMock);
        EblDocument eblDocument2 = eblDocumentCommonService2.loadEblDocumentFile(123, "hashkey");
        log.info("EBL load with hashkey value: " + eblDocument2.getHashKey());

        // assert
        assert(Arrays.equals(eblDocument2.getDocument(), null));
    }

    // ========== getEblDocumentSummery Tests ==========

    @Test
    public void testGetEblDocumentSummery_MyPossessionOnly_True() {
        // Arrange
        int companyId = 123;
        OffsetDateTime fromDate = OffsetDateTime.now().minusDays(7);
        OffsetDateTime toDate = OffsetDateTime.now();
        List<EblDocument> expectedDocs = Arrays.asList(new EblDocument(), new EblDocument());
        
        when(eblProviderDocumentDao.getDocumentsSummery(
            eq(companyId), eq(fromDate), eq(toDate), 
            eq(DocumentDirection.INCOMING), eq(DocumentStatus.UNDER_POSSESSION)))
            .thenReturn(expectedDocs);

        // Act
        List<EblDocument> result = service.getEblDocumentSummery(companyId, fromDate, toDate, true);

        // Assert
        assertEquals(expectedDocs, result);
        verify(eblProviderDocumentDao).getDocumentsSummery(
            companyId, fromDate, toDate, DocumentDirection.INCOMING, DocumentStatus.UNDER_POSSESSION);
    }

    @Test
    public void testGetEblDocumentSummery_MyPossessionOnly_False() {
        // Arrange
        int companyId = 456;
        OffsetDateTime fromDate = OffsetDateTime.now().minusDays(30);
        OffsetDateTime toDate = OffsetDateTime.now();
        List<EblDocument> expectedDocs = Arrays.asList(new EblDocument(), new EblDocument(), new EblDocument());
        
        when(eblProviderDocumentDao.getDocumentsSummery(
            eq(companyId), eq(fromDate), eq(toDate), eq(null), eq(null)))
            .thenReturn(expectedDocs);

        // Act
        List<EblDocument> result = service.getEblDocumentSummery(companyId, fromDate, toDate, false);

        // Assert
        assertEquals(expectedDocs, result);
        verify(eblProviderDocumentDao).getDocumentsSummery(companyId, fromDate, toDate, null, null);
    }

    @Test
    public void testGetEblDocumentSummery_EmptyResult() {
        // Arrange
        int companyId = 789;
        OffsetDateTime fromDate = OffsetDateTime.now().minusDays(1);
        OffsetDateTime toDate = OffsetDateTime.now();
        
        when(eblProviderDocumentDao.getDocumentsSummery(
            anyInt(), any(OffsetDateTime.class), any(OffsetDateTime.class), eq(null), eq(null)))
            .thenReturn(Collections.emptyList());

        // Act
        List<EblDocument> result = service.getEblDocumentSummery(companyId, fromDate, toDate, false);

        // Assert
        assertTrue(result.isEmpty());
    }

    // ========== getEblDocumentHistory Tests ==========

    @Test
    public void testGetEblDocumentHistory_Success() {
        // Arrange
        String eblNumber = "EBL123";
        int companyId = 100;
        
        EblDocument doc1 = new EblDocument();
        doc1.setDocumentOwnerCompanyId(100);
        doc1.setEblProviderCode(EblProviderCode.WAVE_BL);
        
        EblDocument doc2 = new EblDocument();
        doc2.setDocumentOwnerCompanyId(200);
        doc2.setEblProviderCode(EblProviderCode.WAVE_BL);
        
        List<EblDocument> documents = Arrays.asList(doc1, doc2);
        
        when(eblProviderDocumentDao.findByEblNumber(eblNumber)).thenReturn(documents);

        // Act
        List<EblDocument> result = service.getEblDocumentHistory(eblNumber, companyId);

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
        verify(actionStatusTranslator).transformActionStatus(documents, EblProviderCode.WAVE_BL);
    }

    @Test
    public void testGetEblDocumentHistory_CompanyNotInActionList() {
        // Arrange
        String eblNumber = "EBL456";
        int companyId = 999;
        
        EblDocument doc1 = new EblDocument();
        doc1.setDocumentOwnerCompanyId(100);
        
        EblDocument doc2 = new EblDocument();
        doc2.setDocumentOwnerCompanyId(200);
        
        List<EblDocument> documents = Arrays.asList(doc1, doc2);
        
        when(eblProviderDocumentDao.findByEblNumber(eblNumber)).thenReturn(documents);

        // Act
        List<EblDocument> result = service.getEblDocumentHistory(eblNumber, companyId);

        // Assert
        assertTrue(result.isEmpty());
    }

    @Test
    public void testGetEblDocumentHistory_EmptyDocumentList() {
        // Arrange
        String eblNumber = "EBL789";
        int companyId = 100;
        
        when(eblProviderDocumentDao.findByEblNumber(eblNumber)).thenReturn(Collections.emptyList());

        // Act
        List<EblDocument> result = service.getEblDocumentHistory(eblNumber, companyId);

        // Assert
        assertTrue(result.isEmpty());
    }

    @Test
    public void testGetEblDocumentHistory_WithCargoXProvider() {
        // Arrange
        String eblNumber = "EBL999";
        int companyId = 300;
        
        EblDocument doc = new EblDocument();
        doc.setDocumentOwnerCompanyId(300);
        doc.setEblProviderCode(EblProviderCode.CARGO_X);
        
        List<EblDocument> documents = Collections.singletonList(doc);
        
        when(eblProviderDocumentDao.findByEblNumber(eblNumber)).thenReturn(documents);

        // Act
        List<EblDocument> result = service.getEblDocumentHistory(eblNumber, companyId);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(actionStatusTranslator).transformActionStatus(documents, EblProviderCode.CARGO_X);
    }

    // ========== loadEblDocumentFile Tests ==========

    @Test
    public void testLoadEblDocumentFile_Success_DynamoDB_WithEncoding() {
        // Arrange
        int companyId = 123;
        String key = "hashkey123";
        byte[] originalBytes = "test content".getBytes();
        byte[] encodedBytes = java.util.Base64.getEncoder().encode(originalBytes);
        
        EblDocument storedDoc = EblDocument.builder()
            .hashKey(key)
            .documentOwnerCompanyId(companyId)
            .eblNumber("EBL001")
            .thirdPartyDocumentId("doc123")
            .document(encodedBytes)
            .datastoreType(DatastoreType.DYNAMODB)
            .encodeType(EncodeType.BASE_64)
            .s3Location("s3://bucket/file")
            .build();
        
        when(eblProviderDocumentDao.findOne(any(EblDocument.class))).thenReturn(Optional.of(storedDoc));

        // Act
        EblDocument result = service.loadEblDocumentFile(companyId, key);

        // Assert
        assertNotNull(result);
        assertEquals(key, result.getHashKey());
        assertEquals("EBL001", result.getEblNumber());
        assertArrayEquals(originalBytes, result.getDocument());
    }

    @Test
    public void testLoadEblDocumentFile_Success_S3_WithEncoding() throws IOException {
        // Arrange
        int companyId = 456;
        String key = "hashkey456";
        String s3Location = "s3://mybucket/myfile.pdf";
        byte[] originalBytes = "s3 content".getBytes();
        byte[] encodedBytes = java.util.Base64.getEncoder().encode(originalBytes);
        
        EblDocument storedDoc = EblDocument.builder()
            .hashKey(key)
            .documentOwnerCompanyId(companyId)
            .eblNumber("EBL002")
            .thirdPartyDocumentId("doc456")
            .datastoreType(DatastoreType.S3)
            .encodeType(EncodeType.BASE_64)
            .s3Location(s3Location)
            .build();
        
        when(eblProviderDocumentDao.findOne(any(EblDocument.class))).thenReturn(Optional.of(storedDoc));
        when(s3BucketManager.getEblDocumentFromS3(s3Location)).thenReturn(encodedBytes);

        // Act
        EblDocument result = service.loadEblDocumentFile(companyId, key);

        // Assert
        assertNotNull(result);
        assertEquals(key, result.getHashKey());
        assertArrayEquals(originalBytes, result.getDocument());
        verify(s3BucketManager).getEblDocumentFromS3(s3Location);
    }

    @Test
    public void testLoadEblDocumentFile_Success_S3_NoEncoding() throws IOException {
        // Arrange
        int companyId = 789;
        String key = "hashkey789";
        String s3Location = "s3://mybucket/plain.txt";
        byte[] plainBytes = "plain content".getBytes();
        
        EblDocument storedDoc = EblDocument.builder()
            .hashKey(key)
            .documentOwnerCompanyId(companyId)
            .eblNumber("EBL003")
            .datastoreType(DatastoreType.S3)
            .encodeType(EncodeType.NONE)
            .s3Location(s3Location)
            .build();
        
        when(eblProviderDocumentDao.findOne(any(EblDocument.class))).thenReturn(Optional.of(storedDoc));
        when(s3BucketManager.getEblDocumentFromS3(s3Location)).thenReturn(plainBytes);

        // Act
        EblDocument result = service.loadEblDocumentFile(companyId, key);

        // Assert
        assertNotNull(result);
        assertArrayEquals(plainBytes, result.getDocument());
    }

    @Test
    public void testLoadEblDocumentFile_S3_IOException() throws IOException {
        // Arrange
        int companyId = 111;
        String key = "hashkey111";
        String s3Location = "s3://mybucket/error.pdf";
        
        EblDocument storedDoc = EblDocument.builder()
            .hashKey(key)
            .documentOwnerCompanyId(companyId)
            .datastoreType(DatastoreType.S3)
            .encodeType(EncodeType.NONE)
            .s3Location(s3Location)
            .build();
        
        when(eblProviderDocumentDao.findOne(any(EblDocument.class))).thenReturn(Optional.of(storedDoc));
        when(s3BucketManager.getEblDocumentFromS3(s3Location)).thenThrow(new IOException("S3 error"));

        // Act
        EblDocument result = service.loadEblDocumentFile(companyId, key);

        // Assert
        assertNotNull(result);
        assertArrayEquals(new byte[]{}, result.getDocument());
    }

    @Test
    public void testLoadEblDocumentFile_DecodeException() {
        // Arrange
        int companyId = 222;
        String key = "hashkey222";
        byte[] invalidEncodedBytes = "not valid base64!!!".getBytes();
        
        EblDocument storedDoc = EblDocument.builder()
            .hashKey(key)
            .documentOwnerCompanyId(companyId)
            .document(invalidEncodedBytes)
            .datastoreType(DatastoreType.DYNAMODB)
            .encodeType(EncodeType.BASE_64)
            .build();
        
        when(eblProviderDocumentDao.findOne(any(EblDocument.class))).thenReturn(Optional.of(storedDoc));

        // Act
        EblDocument result = service.loadEblDocumentFile(companyId, key);

        // Assert
        assertNotNull(result);
        // When decode fails, should return original document bytes
        assertArrayEquals(invalidEncodedBytes, result.getDocument());
    }

    @Test
    public void testLoadEblDocumentFile_WrongCompanyId() {
        // Arrange
        int requestingCompanyId = 333;
        int ownerCompanyId = 444;
        String key = "hashkey333";
        
        EblDocument storedDoc = EblDocument.builder()
            .hashKey(key)
            .documentOwnerCompanyId(ownerCompanyId)
            .build();
        
        when(eblProviderDocumentDao.findOne(any(EblDocument.class))).thenReturn(Optional.of(storedDoc));

        // Act
        EblDocument result = service.loadEblDocumentFile(requestingCompanyId, key);

        // Assert
        assertNull(result);
    }

    @Test
    public void testLoadEblDocumentFile_DocumentNotFound() {
        // Arrange
        int companyId = 555;
        String key = "nonexistent";
        
        when(eblProviderDocumentDao.findOne(any(EblDocument.class))).thenReturn(Optional.empty());

        // Act
        EblDocument result = service.loadEblDocumentFile(companyId, key);

        // Assert
        assertNull(result);
    }

    @Test
    public void testLoadEblDocumentFile_DynamoDB_NoEncoding() {
        // Arrange
        int companyId = 666;
        String key = "hashkey666";
        byte[] plainBytes = "plain dynamodb content".getBytes();
        
        EblDocument storedDoc = EblDocument.builder()
            .hashKey(key)
            .documentOwnerCompanyId(companyId)
            .document(plainBytes)
            .datastoreType(DatastoreType.DYNAMODB)
            .encodeType(EncodeType.NONE)
            .build();
        
        when(eblProviderDocumentDao.findOne(any(EblDocument.class))).thenReturn(Optional.of(storedDoc));

        // Act
        EblDocument result = service.loadEblDocumentFile(companyId, key);

        // Assert
        assertNotNull(result);
        assertArrayEquals(plainBytes, result.getDocument());
    }

    // ========== updateDocument Tests ==========

    @Test
    public void testUpdateDocument_Success() {
        // Arrange
        EblDocument document = new EblDocument();
        document.setHashKey("key123");
        document.setEblNumber("EBL999");
        
        Audit audit = new Audit();
        audit.setCreatedBy("user@example.com");
        
        EblDocument updatedDoc = new EblDocument();
        updatedDoc.setHashKey("key123");
        updatedDoc.setAudit(audit);
        
        when(eblProviderDocumentDao.update(document)).thenReturn(updatedDoc);

        // Act
        EblDocument result = service.updateDocument(document, audit);

        // Assert
        assertNotNull(result);
        assertEquals(audit, result.getAudit());
        verify(eblProviderDocumentDao).update(document);
    }

    @Test
    public void testUpdateDocument_WithNullAudit() {
        // Arrange
        EblDocument document = new EblDocument();
        document.setHashKey("key456");
        
        when(eblProviderDocumentDao.update(document)).thenReturn(document);

        // Act
        EblDocument result = service.updateDocument(document, null);

        // Assert
        assertNotNull(result);
        assertNull(result.getAudit());
        verify(eblProviderDocumentDao).update(document);
    }
}
