package com.inttra.mercury.xlog.resources;

import com.inttra.mercury.xlog.model.Xlog;
import com.inttra.mercury.xlog.model.XlogDetail;
import com.inttra.mercury.xlog.service.XlogService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("XlogServiceResource - Unit Tests")
class XlogServiceResourceUnitTest {

    @Mock
    private XlogService xlogService;

    private XlogServiceResource xlogServiceResource;

    @BeforeEach
    void setUp() {
        xlogServiceResource = new XlogServiceResource(xlogService);
    }

    // ==================== Constructor Tests ====================

    @Test
    @DisplayName("Constructor - with valid service - should initialize successfully")
    void constructor_withValidService_shouldInitializeSuccessfully() {
        // Act
        XlogServiceResource resource = new XlogServiceResource(xlogService);

        // Assert
        assertNotNull(resource);
    }

    @Test
    @DisplayName("Constructor - with null service - should not throw")
    void constructor_withNullService_shouldNotThrow() {
        // Act & Assert
        XlogServiceResource resource = new XlogServiceResource(null);
        assertNotNull(resource);
    }

    // ==================== getXlogDetail Tests ====================

    @Test
    @DisplayName("getXlogDetail - with valid xlogId - should return xlog detail")
    void getXlogDetail_withValidXlogId_shouldReturnXlogDetail() {
        // Arrange
        BigDecimal xlogId = new BigDecimal("12345");
        XlogDetail expectedDetail = new XlogDetail();
        Xlog xlog = new Xlog();
        xlog.setId(xlogId);
        expectedDetail.setXlog(xlog);
        when(xlogService.getXlogDetail(xlogId)).thenReturn(expectedDetail);

        // Act
        XlogDetail result = xlogServiceResource.getXlogDetail(xlogId);

        // Assert
        assertNotNull(result);
        assertEquals(xlogId, result.getXlog().getId());
        verify(xlogService, times(1)).getXlogDetail(xlogId);
    }

    @Test
    @DisplayName("getXlogDetail - with non-existent xlogId - should return null")
    void getXlogDetail_withNonExistentXlogId_shouldReturnNull() {
        // Arrange
        BigDecimal xlogId = new BigDecimal("99999");
        when(xlogService.getXlogDetail(xlogId)).thenReturn(null);

        // Act
        XlogDetail result = xlogServiceResource.getXlogDetail(xlogId);

        // Assert
        assertNull(result);
        verify(xlogService, times(1)).getXlogDetail(xlogId);
    }

    @Test
    @DisplayName("getXlogDetail - with null xlogId - should delegate to service")
    void getXlogDetail_withNullXlogId_shouldDelegateToService() {
        // Arrange
        when(xlogService.getXlogDetail(null)).thenReturn(null);

        // Act
        XlogDetail result = xlogServiceResource.getXlogDetail(null);

        // Assert
        assertNull(result);
        verify(xlogService, times(1)).getXlogDetail(null);
    }

    @Test
    @DisplayName("getXlogDetail - with zero xlogId - should return detail")
    void getXlogDetail_withZeroXlogId_shouldReturnDetail() {
        // Arrange
        BigDecimal xlogId = BigDecimal.ZERO;
        XlogDetail expectedDetail = new XlogDetail();
        when(xlogService.getXlogDetail(xlogId)).thenReturn(expectedDetail);

        // Act
        XlogDetail result = xlogServiceResource.getXlogDetail(xlogId);

        // Assert
        assertNotNull(result);
        verify(xlogService, times(1)).getXlogDetail(xlogId);
    }

    @Test
    @DisplayName("getXlogDetail - with negative xlogId - should delegate to service")
    void getXlogDetail_withNegativeXlogId_shouldDelegateToService() {
        // Arrange
        BigDecimal xlogId = new BigDecimal("-1");
        when(xlogService.getXlogDetail(xlogId)).thenReturn(null);

        // Act
        XlogDetail result = xlogServiceResource.getXlogDetail(xlogId);

        // Assert
        assertNull(result);
        verify(xlogService, times(1)).getXlogDetail(xlogId);
    }

    // ==================== createNewXlogDetail Tests ====================

    @Test
    @DisplayName("createNewXlogDetail - with valid xlog detail - should create and return detail")
    void createNewXlogDetail_withValidXlogDetail_shouldCreateAndReturnDetail() {
        // Arrange
        BigDecimal newXlogId = new BigDecimal("54321");
        XlogDetail inputDetail = new XlogDetail();
        Xlog inputXlog = new Xlog();
        inputDetail.setXlog(inputXlog);

        XlogDetail returnedDetail = new XlogDetail();
        Xlog returnedXlog = new Xlog();
        returnedXlog.setId(newXlogId);
        returnedDetail.setXlog(returnedXlog);

        when(xlogService.createXLOG(inputDetail)).thenReturn(newXlogId);
        when(xlogService.getXlogDetail(newXlogId)).thenReturn(returnedDetail);

        // Act
        XlogDetail result = xlogServiceResource.createNewXlogDetail(inputDetail);

        // Assert
        assertNotNull(result);
        assertEquals(newXlogId, result.getXlog().getId());
        verify(xlogService, times(1)).createXLOG(inputDetail);
        verify(xlogService, times(1)).getXlogDetail(newXlogId);
    }

    @Test
    @DisplayName("createNewXlogDetail - when creation returns null id - should handle gracefully")
    void createNewXlogDetail_whenCreationReturnsNullId_shouldHandleGracefully() {
        // Arrange
        XlogDetail inputDetail = new XlogDetail();
        when(xlogService.createXLOG(inputDetail)).thenReturn(null);
        when(xlogService.getXlogDetail(null)).thenReturn(null);

        // Act
        XlogDetail result = xlogServiceResource.createNewXlogDetail(inputDetail);

        // Assert
        assertNull(result);
        verify(xlogService, times(1)).createXLOG(inputDetail);
        verify(xlogService, times(1)).getXlogDetail(null);
    }

    @Test
    @DisplayName("createNewXlogDetail - with null xlog detail - should delegate to service")
    void createNewXlogDetail_withNullXlogDetail_shouldDelegateToService() {
        // Arrange
        BigDecimal newXlogId = new BigDecimal("11111");
        when(xlogService.createXLOG(null)).thenReturn(newXlogId);
        when(xlogService.getXlogDetail(newXlogId)).thenReturn(null);

        // Act
        XlogDetail result = xlogServiceResource.createNewXlogDetail(null);

        // Assert
        assertNull(result);
        verify(xlogService, times(1)).createXLOG(null);
        verify(xlogService, times(1)).getXlogDetail(newXlogId);
    }

    @Test
    @DisplayName("createNewXlogDetail - with empty xlog detail - should create successfully")
    void createNewXlogDetail_withEmptyXlogDetail_shouldCreateSuccessfully() {
        // Arrange
        BigDecimal newXlogId = new BigDecimal("22222");
        XlogDetail emptyDetail = new XlogDetail();
        XlogDetail returnedDetail = new XlogDetail();
        Xlog returnedXlog = new Xlog();
        returnedXlog.setId(newXlogId);
        returnedDetail.setXlog(returnedXlog);

        when(xlogService.createXLOG(emptyDetail)).thenReturn(newXlogId);
        when(xlogService.getXlogDetail(newXlogId)).thenReturn(returnedDetail);

        // Act
        XlogDetail result = xlogServiceResource.createNewXlogDetail(emptyDetail);

        // Assert
        assertNotNull(result);
        assertEquals(newXlogId, result.getXlog().getId());
        verify(xlogService, times(1)).createXLOG(emptyDetail);
        verify(xlogService, times(1)).getXlogDetail(newXlogId);
    }

    @Test
    @DisplayName("createNewXlogDetail - when getXlogDetail returns null - should return null")
    void createNewXlogDetail_whenGetXlogDetailReturnsNull_shouldReturnNull() {
        // Arrange
        BigDecimal newXlogId = new BigDecimal("33333");
        XlogDetail inputDetail = new XlogDetail();
        when(xlogService.createXLOG(inputDetail)).thenReturn(newXlogId);
        when(xlogService.getXlogDetail(newXlogId)).thenReturn(null);

        // Act
        XlogDetail result = xlogServiceResource.createNewXlogDetail(inputDetail);

        // Assert
        assertNull(result);
        verify(xlogService, times(1)).createXLOG(inputDetail);
        verify(xlogService, times(1)).getXlogDetail(newXlogId);
    }

    // ==================== updateXlogDetail Tests ====================

    @Test
    @DisplayName("updateXlogDetail - with valid xlog detail - should update and return detail")
    void updateXlogDetail_withValidXlogDetail_shouldUpdateAndReturnDetail() {
        // Arrange
        BigDecimal xlogId = new BigDecimal("67890");
        XlogDetail inputDetail = new XlogDetail();
        Xlog inputXlog = new Xlog();
        inputXlog.setId(xlogId);
        inputDetail.setXlog(inputXlog);

        XlogDetail returnedDetail = new XlogDetail();
        Xlog returnedXlog = new Xlog();
        returnedXlog.setId(xlogId);
        returnedDetail.setXlog(returnedXlog);

        when(xlogService.getXlogDetail(xlogId)).thenReturn(returnedDetail);

        // Act
        XlogDetail result = xlogServiceResource.updateXlogDetail(inputDetail);

        // Assert
        assertNotNull(result);
        assertEquals(xlogId, result.getXlog().getId());
        verify(xlogService, times(1)).updateXLOG(inputDetail);
        verify(xlogService, times(1)).getXlogDetail(xlogId);
    }

    @Test
    @DisplayName("updateXlogDetail - when update succeeds - should retrieve updated detail")
    void updateXlogDetail_whenUpdateSucceeds_shouldRetrieveUpdatedDetail() {
        // Arrange
        BigDecimal xlogId = new BigDecimal("11111");
        XlogDetail inputDetail = new XlogDetail();
        Xlog inputXlog = new Xlog();
        inputXlog.setId(xlogId);
        inputDetail.setXlog(inputXlog);

        XlogDetail updatedDetail = new XlogDetail();
        Xlog updatedXlog = new Xlog();
        updatedXlog.setId(xlogId);
        updatedDetail.setXlog(updatedXlog);

        when(xlogService.getXlogDetail(xlogId)).thenReturn(updatedDetail);

        // Act
        XlogDetail result = xlogServiceResource.updateXlogDetail(inputDetail);

        // Assert
        assertNotNull(result);
        assertEquals(xlogId, result.getXlog().getId());
        verify(xlogService, times(1)).updateXLOG(inputDetail);
        verify(xlogService, times(1)).getXlogDetail(xlogId);
    }

    @Test
    @DisplayName("updateXlogDetail - when getXlogDetail returns null - should return null")
    void updateXlogDetail_whenGetXlogDetailReturnsNull_shouldReturnNull() {
        // Arrange
        BigDecimal xlogId = new BigDecimal("22222");
        XlogDetail inputDetail = new XlogDetail();
        Xlog inputXlog = new Xlog();
        inputXlog.setId(xlogId);
        inputDetail.setXlog(inputXlog);

        when(xlogService.getXlogDetail(xlogId)).thenReturn(null);

        // Act
        XlogDetail result = xlogServiceResource.updateXlogDetail(inputDetail);

        // Assert
        assertNull(result);
        verify(xlogService, times(1)).updateXLOG(inputDetail);
        verify(xlogService, times(1)).getXlogDetail(xlogId);
    }

    @Test
    @DisplayName("updateXlogDetail - with xlog id zero - should update and return detail")
    void updateXlogDetail_withXlogIdZero_shouldUpdateAndReturnDetail() {
        // Arrange
        BigDecimal xlogId = BigDecimal.ZERO;
        XlogDetail inputDetail = new XlogDetail();
        Xlog inputXlog = new Xlog();
        inputXlog.setId(xlogId);
        inputDetail.setXlog(inputXlog);

        XlogDetail returnedDetail = new XlogDetail();
        when(xlogService.getXlogDetail(xlogId)).thenReturn(returnedDetail);

        // Act
        XlogDetail result = xlogServiceResource.updateXlogDetail(inputDetail);

        // Assert
        assertNotNull(result);
        verify(xlogService, times(1)).updateXLOG(inputDetail);
        verify(xlogService, times(1)).getXlogDetail(xlogId);
    }

    @Test
    @DisplayName("updateXlogDetail - with negative xlog id - should delegate to service")
    void updateXlogDetail_withNegativeXlogId_shouldDelegateToService() {
        // Arrange
        BigDecimal xlogId = new BigDecimal("-100");
        XlogDetail inputDetail = new XlogDetail();
        Xlog inputXlog = new Xlog();
        inputXlog.setId(xlogId);
        inputDetail.setXlog(inputXlog);

        when(xlogService.getXlogDetail(xlogId)).thenReturn(null);

        // Act
        XlogDetail result = xlogServiceResource.updateXlogDetail(inputDetail);

        // Assert
        assertNull(result);
        verify(xlogService, times(1)).updateXLOG(inputDetail);
        verify(xlogService, times(1)).getXlogDetail(xlogId);
    }
}
