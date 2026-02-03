package com.inttra.mercury.blfeed.service;

import com.inttra.mercury.blfeed.dao.BLDao;
import com.inttra.mercury.blfeed.dao.BLDynamoDao;
import com.inttra.mercury.blfeed.model.BLContract;
import com.inttra.mercury.blfeed.model.BLVersion;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class BLFeedServiceTest {

    @Mock
    private BLDao blDao;

    @Mock
    private BLDynamoDao blDynamoDao;

    private BLFeedService blFeedService;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        blFeedService = new BLFeedService(blDao, blDynamoDao);
    }

    @Test
    public void testGetBLDetails_Success() {
        // Arrange
        String blId = "BL12345";
        BLContract expectedContract = new BLContract();
        expectedContract.setVersionId(blId);
        when(blDao.loadBL(blId)).thenReturn(expectedContract);

        // Act
        BLContract result = blFeedService.getBLDetails(blId);

        // Assert
        assertNotNull(result);
        assertEquals(blId, result.getVersionId());
        verify(blDao).loadBL(blId);
    }

    @Test
    public void testGetBLDetails_ReturnsNull() {
        // Arrange
        String blId = "NONEXISTENT";
        when(blDao.loadBL(blId)).thenReturn(null);

        // Act
        BLContract result = blFeedService.getBLDetails(blId);

        // Assert
        assertNull(result);
        verify(blDao).loadBL(blId);
    }

    @Test
    public void testGetBLDetails_WithNullId() {
        // Arrange
        when(blDao.loadBL(null)).thenReturn(null);

        // Act
        BLContract result = blFeedService.getBLDetails(null);

        // Assert
        assertNull(result);
        verify(blDao).loadBL(null);
    }

    @Test
    public void testFindByInttraReferenceNumber_Success() {
        // Arrange
        String inttraRef = "INTTRA123";
        BLVersion version1 = new BLVersion();
        BLVersion version2 = new BLVersion();
        List<BLVersion> expectedVersions = Arrays.asList(version1, version2);
        when(blDynamoDao.findByInttraReferenceNumber(inttraRef)).thenReturn(expectedVersions);

        // Act
        List<BLVersion> result = blFeedService.findByInttraReferenceNumber(inttraRef);

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
        verify(blDynamoDao).findByInttraReferenceNumber(inttraRef);
    }

    @Test
    public void testFindByInttraReferenceNumber_ReturnsEmptyList() {
        // Arrange
        String inttraRef = "NONEXISTENT";
        when(blDynamoDao.findByInttraReferenceNumber(inttraRef)).thenReturn(Collections.emptyList());

        // Act
        List<BLVersion> result = blFeedService.findByInttraReferenceNumber(inttraRef);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(blDynamoDao).findByInttraReferenceNumber(inttraRef);
    }

    @Test
    public void testFindByInttraReferenceNumber_ReturnsNull() {
        // Arrange
        String inttraRef = "NULLREF";
        when(blDynamoDao.findByInttraReferenceNumber(inttraRef)).thenReturn(null);

        // Act
        List<BLVersion> result = blFeedService.findByInttraReferenceNumber(inttraRef);

        // Assert
        assertNull(result);
        verify(blDynamoDao).findByInttraReferenceNumber(inttraRef);
    }

    @Test
    public void testFindByInttraReferenceNumber_WithNullReference() {
        // Arrange
        when(blDynamoDao.findByInttraReferenceNumber(null)).thenReturn(null);

        // Act
        List<BLVersion> result = blFeedService.findByInttraReferenceNumber(null);

        // Assert
        assertNull(result);
        verify(blDynamoDao).findByInttraReferenceNumber(null);
    }
}
