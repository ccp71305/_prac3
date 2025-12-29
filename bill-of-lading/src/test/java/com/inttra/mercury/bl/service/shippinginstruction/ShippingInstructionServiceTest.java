package com.inttra.mercury.bl.service.shippinginstruction;

import com.inttra.mercury.bl.service.shippinginstruction.model.SIDetailForBillOfLading;
import com.inttra.mercury.client.ServiceClient;
import com.inttra.mercury.config.ServiceDefinition;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;


@RunWith(MockitoJUnitRunner.class)
public class ShippingInstructionServiceTest {

    @Mock
    private ServiceDefinition serviceDefinition;

    @Mock
    private ServiceClient serviceClient;

    private ShippingInstructionService service;

    private static final String SERVICE_URI = "http://test-service/si";
    private static final Integer CARRIER_COMPANY_ID = 12345;
    private static final String BL_NUMBER = "BL123456";

    @Before
    public void setUp() {
        when(serviceDefinition.getUri()).thenReturn(SERVICE_URI);
        service = new ShippingInstructionService(serviceDefinition, serviceClient);
    }

    @Test
    public void testConstructor() {
        assertNotNull(service);
    }

    @Test
    public void testGetSIInfoByBL_Success() {
        // Arrange
        SIDetailForBillOfLading expectedDetail = new SIDetailForBillOfLading();
        String expectedUrl = String.format("%s?carrierId=%s&blNumber=%s", SERVICE_URI, CARRIER_COMPANY_ID, BL_NUMBER);
        
        when(serviceClient.get(eq(expectedUrl), isNull(), eq(SIDetailForBillOfLading.class)))
                .thenReturn(Optional.of(expectedDetail));

        // Act
        SIDetailForBillOfLading result = service.getSIInfoByBL(CARRIER_COMPANY_ID, BL_NUMBER);

        // Assert
        assertNotNull(result);
        assertEquals(expectedDetail, result);
        verify(serviceClient).get(eq(expectedUrl), isNull(), eq(SIDetailForBillOfLading.class));
    }

    @Test
    public void testGetSIInfoByBL_EmptyOptional() {
        // Arrange
        String expectedUrl = String.format("%s?carrierId=%s&blNumber=%s", SERVICE_URI, CARRIER_COMPANY_ID, BL_NUMBER);
        
        when(serviceClient.get(eq(expectedUrl), isNull(), eq(SIDetailForBillOfLading.class)))
                .thenReturn(Optional.empty());

        // Act
        SIDetailForBillOfLading result = service.getSIInfoByBL(CARRIER_COMPANY_ID, BL_NUMBER);

        // Assert
        assertNull(result);
        verify(serviceClient).get(eq(expectedUrl), isNull(), eq(SIDetailForBillOfLading.class));
    }

    @Test
    public void testGetSIInfoByBL_Exception() {
        // Arrange
        String expectedUrl = String.format("%s?carrierId=%s&blNumber=%s", SERVICE_URI, CARRIER_COMPANY_ID, BL_NUMBER);
        
        when(serviceClient.get(eq(expectedUrl), isNull(), eq(SIDetailForBillOfLading.class)))
                .thenThrow(new RuntimeException("Service unavailable"));

        // Act
        SIDetailForBillOfLading result = service.getSIInfoByBL(CARRIER_COMPANY_ID, BL_NUMBER);

        // Assert
        assertNull(result);
        verify(serviceClient).get(eq(expectedUrl), isNull(), eq(SIDetailForBillOfLading.class));
    }

    @Test
    public void testGetSIInfoByBL_WithNullCarrierId() {
        // Arrange
        String expectedUrl = String.format("%s?carrierId=%s&blNumber=%s", SERVICE_URI, null, BL_NUMBER);
        SIDetailForBillOfLading expectedDetail = new SIDetailForBillOfLading();
        
        when(serviceClient.get(eq(expectedUrl), isNull(), eq(SIDetailForBillOfLading.class)))
                .thenReturn(Optional.of(expectedDetail));

        // Act
        SIDetailForBillOfLading result = service.getSIInfoByBL(null, BL_NUMBER);

        // Assert
        assertNotNull(result);
        verify(serviceClient).get(eq(expectedUrl), isNull(), eq(SIDetailForBillOfLading.class));
    }

    @Test
    public void testGetSIInfoByBL_WithNullBlNumber() {
        // Arrange
        String expectedUrl = String.format("%s?carrierId=%s&blNumber=%s", SERVICE_URI, CARRIER_COMPANY_ID, null);
        SIDetailForBillOfLading expectedDetail = new SIDetailForBillOfLading();
        
        when(serviceClient.get(eq(expectedUrl), isNull(), eq(SIDetailForBillOfLading.class)))
                .thenReturn(Optional.of(expectedDetail));

        // Act
        SIDetailForBillOfLading result = service.getSIInfoByBL(CARRIER_COMPANY_ID, null);

        // Assert
        assertNotNull(result);
        verify(serviceClient).get(eq(expectedUrl), isNull(), eq(SIDetailForBillOfLading.class));
    }

    @Test
    public void testGetSIInfoByBL_WithDifferentCarrierIds() {
        // Arrange
        Integer differentCarrierId = 99999;
        String expectedUrl = String.format("%s?carrierId=%s&blNumber=%s", SERVICE_URI, differentCarrierId, BL_NUMBER);
        SIDetailForBillOfLading expectedDetail = new SIDetailForBillOfLading();
        
        when(serviceClient.get(eq(expectedUrl), isNull(), eq(SIDetailForBillOfLading.class)))
                .thenReturn(Optional.of(expectedDetail));

        // Act
        SIDetailForBillOfLading result = service.getSIInfoByBL(differentCarrierId, BL_NUMBER);

        // Assert
        assertNotNull(result);
        verify(serviceClient).get(eq(expectedUrl), isNull(), eq(SIDetailForBillOfLading.class));
    }

    @Test
    public void testGetSIInfoByBL_WithDifferentBlNumbers() {
        // Arrange
        String differentBlNumber = "BL-DIFFERENT-789";
        String expectedUrl = String.format("%s?carrierId=%s&blNumber=%s", SERVICE_URI, CARRIER_COMPANY_ID, differentBlNumber);
        SIDetailForBillOfLading expectedDetail = new SIDetailForBillOfLading();
        
        when(serviceClient.get(eq(expectedUrl), isNull(), eq(SIDetailForBillOfLading.class)))
                .thenReturn(Optional.of(expectedDetail));

        // Act
        SIDetailForBillOfLading result = service.getSIInfoByBL(CARRIER_COMPANY_ID, differentBlNumber);

        // Assert
        assertNotNull(result);
        verify(serviceClient).get(eq(expectedUrl), isNull(), eq(SIDetailForBillOfLading.class));
    }

    @Test
    public void testGetSIInfoByBL_UrlFormatting() {
        // Arrange
        SIDetailForBillOfLading expectedDetail = new SIDetailForBillOfLading();
        String expectedUrl = SERVICE_URI + "?carrierId=" + CARRIER_COMPANY_ID + "&blNumber=" + BL_NUMBER;
        
        when(serviceClient.get(eq(expectedUrl), isNull(), eq(SIDetailForBillOfLading.class)))
                .thenReturn(Optional.of(expectedDetail));

        // Act
        service.getSIInfoByBL(CARRIER_COMPANY_ID, BL_NUMBER);

        // Assert
        verify(serviceClient).get(eq(expectedUrl), isNull(), eq(SIDetailForBillOfLading.class));
    }

    @Test
    public void testGetSIInfoByBL_ServiceClientCalledOnce() {
        // Arrange
        String expectedUrl = String.format("%s?carrierId=%s&blNumber=%s", SERVICE_URI, CARRIER_COMPANY_ID, BL_NUMBER);
        
        when(serviceClient.get(eq(expectedUrl), isNull(), eq(SIDetailForBillOfLading.class)))
                .thenReturn(Optional.empty());

        // Act
        service.getSIInfoByBL(CARRIER_COMPANY_ID, BL_NUMBER);

        // Assert
        verify(serviceClient, times(1)).get(eq(expectedUrl), isNull(), eq(SIDetailForBillOfLading.class));
    }

    @Test
    public void testGetSIInfoByBL_ExceptionLogging() {
        // Arrange
        String expectedUrl = String.format("%s?carrierId=%s&blNumber=%s", SERVICE_URI, CARRIER_COMPANY_ID, BL_NUMBER);
        Exception testException = new IllegalStateException("Test exception");
        
        when(serviceClient.get(eq(expectedUrl), isNull(), eq(SIDetailForBillOfLading.class)))
                .thenThrow(testException);

        // Act
        SIDetailForBillOfLading result = service.getSIInfoByBL(CARRIER_COMPANY_ID, BL_NUMBER);

        // Assert
        assertNull(result);
        verify(serviceClient).get(eq(expectedUrl), isNull(), eq(SIDetailForBillOfLading.class));
    }

    @Test
    public void testGetSIInfoByBL_MultipleInvocations() {
        // Arrange
        SIDetailForBillOfLading expectedDetail1 = new SIDetailForBillOfLading();
        SIDetailForBillOfLading expectedDetail2 = new SIDetailForBillOfLading();
        
        String url1 = String.format("%s?carrierId=%s&blNumber=%s", SERVICE_URI, CARRIER_COMPANY_ID, BL_NUMBER);
        String url2 = String.format("%s?carrierId=%s&blNumber=%s", SERVICE_URI, 67890, "BL-OTHER");
        
        when(serviceClient.get(eq(url1), isNull(), eq(SIDetailForBillOfLading.class)))
                .thenReturn(Optional.of(expectedDetail1));
        when(serviceClient.get(eq(url2), isNull(), eq(SIDetailForBillOfLading.class)))
                .thenReturn(Optional.of(expectedDetail2));

        // Act
        SIDetailForBillOfLading result1 = service.getSIInfoByBL(CARRIER_COMPANY_ID, BL_NUMBER);
        SIDetailForBillOfLading result2 = service.getSIInfoByBL(67890, "BL-OTHER");

        // Assert
        assertNotNull(result1);
        assertNotNull(result2);
        assertEquals(expectedDetail1, result1);
        assertEquals(expectedDetail2, result2);
    }

    @Test
    public void testGetSIInfoByBL_WithSpecialCharactersInBlNumber() {
        // Arrange
        String specialBlNumber = "BL-123/456@TEST";
        String expectedUrl = String.format("%s?carrierId=%s&blNumber=%s", SERVICE_URI, CARRIER_COMPANY_ID, specialBlNumber);
        SIDetailForBillOfLading expectedDetail = new SIDetailForBillOfLading();
        
        when(serviceClient.get(eq(expectedUrl), isNull(), eq(SIDetailForBillOfLading.class)))
                .thenReturn(Optional.of(expectedDetail));

        // Act
        SIDetailForBillOfLading result = service.getSIInfoByBL(CARRIER_COMPANY_ID, specialBlNumber);

        // Assert
        assertNotNull(result);
        verify(serviceClient).get(eq(expectedUrl), isNull(), eq(SIDetailForBillOfLading.class));
    }
}
