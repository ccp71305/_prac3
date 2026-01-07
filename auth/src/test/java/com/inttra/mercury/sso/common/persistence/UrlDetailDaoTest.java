package com.inttra.mercury.sso.common.persistence;

import com.inttra.mercury.sso.common.model.UrlDetail;
import com.inttra.mercury.sso.common.persistence.mapper.UrlDetailMapper;
import com.inttra.mercury.sso.common.persistence.mapper.UrlDetailMapperReadOnly;
import jakarta.ws.rs.NotFoundException;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.Silent.class)
public class UrlDetailDaoTest {

    private UrlDetailDao urlDetailDao;

    @Mock
    private UrlDetailMapperReadOnly urlDetailMapperReadOnly;

    @Mock
    private UrlDetailMapper urlDetailMapper;

    @Before
    public void setUp() {
        urlDetailDao = new UrlDetailDao(urlDetailMapperReadOnly, urlDetailMapper);
    }

    // Test getAllUrlMappingDetails
    @Test
    public void testGetAllUrlMappingDetails_ReturnsMultipleRecords() {
        List<UrlDetail> expectedList = Arrays.asList(
            UrlDetail.builder().id(1).component("Dashboard").build(),
            UrlDetail.builder().id(2).component("Booking").build(),
            UrlDetail.builder().id(3).component("Shipment").build()
        );
        when(urlDetailMapperReadOnly.getAllUrlMappingDetails()).thenReturn(expectedList);

        List<UrlDetail> result = urlDetailDao.getAllUrlMappingDetails();

        assertNotNull(result);
        assertEquals(3, result.size());
        assertEquals((Integer) 1, result.get(0).getId());
        assertEquals("Dashboard", result.get(0).getComponent());
        verify(urlDetailMapperReadOnly, times(1)).getAllUrlMappingDetails();
        verifyNoMoreInteractions(urlDetailMapperReadOnly);
        verifyNoInteractions(urlDetailMapper);
    }

    @Test
    public void testGetAllUrlMappingDetails_ReturnsEmptyList() {
        when(urlDetailMapperReadOnly.getAllUrlMappingDetails()).thenReturn(Collections.emptyList());

        List<UrlDetail> result = urlDetailDao.getAllUrlMappingDetails();

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(urlDetailMapperReadOnly, times(1)).getAllUrlMappingDetails();
    }

    @Test
    public void testGetAllUrlMappingDetails_ReturnsSingleRecord() {
        List<UrlDetail> expectedList = Collections.singletonList(
            UrlDetail.builder().id(100).component("Dashboard").baseUrl("https://my.inttra.com").build()
        );
        when(urlDetailMapperReadOnly.getAllUrlMappingDetails()).thenReturn(expectedList);

        List<UrlDetail> result = urlDetailDao.getAllUrlMappingDetails();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals((Integer) 100, result.get(0).getId());
        assertEquals("Dashboard", result.get(0).getComponent());
        assertEquals("https://my.inttra.com", result.get(0).getBaseUrl());
        verify(urlDetailMapperReadOnly, times(1)).getAllUrlMappingDetails();
    }

    // Test getUrlMappingByComponent
    @Test
    public void testGetUrlMappingByComponent_ReturnsMatchingRecords() {
        String component = "Dashboard";
        List<UrlDetail> expectedList = Arrays.asList(
            UrlDetail.builder().id(1).component(component).appName("dashboard").build(),
            UrlDetail.builder().id(2).component(component).appName("admin").build()
        );
        when(urlDetailMapperReadOnly.getUrlMappingByComponentName(component)).thenReturn(expectedList);

        List<UrlDetail> result = urlDetailDao.getUrlMappingByComponent(component);

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals(component, result.get(0).getComponent());
        verify(urlDetailMapperReadOnly, times(1)).getUrlMappingByComponentName(component);
        verifyNoMoreInteractions(urlDetailMapperReadOnly);
        verifyNoInteractions(urlDetailMapper);
    }

    @Test
    public void testGetUrlMappingByComponent_ReturnsEmptyList() {
        String component = "NonExistent";
        when(urlDetailMapperReadOnly.getUrlMappingByComponentName(component)).thenReturn(Collections.emptyList());

        List<UrlDetail> result = urlDetailDao.getUrlMappingByComponent(component);

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(urlDetailMapperReadOnly, times(1)).getUrlMappingByComponentName(component);
    }

    @Test
    public void testGetUrlMappingByComponent_WithNullComponent() {
        when(urlDetailMapperReadOnly.getUrlMappingByComponentName(null)).thenReturn(Collections.emptyList());

        List<UrlDetail> result = urlDetailDao.getUrlMappingByComponent(null);

        assertNotNull(result);
        verify(urlDetailMapperReadOnly, times(1)).getUrlMappingByComponentName(null);
    }

    @Test
    public void testGetUrlMappingByComponent_WithEmptyComponent() {
        String component = "";
        when(urlDetailMapperReadOnly.getUrlMappingByComponentName(component)).thenReturn(Collections.emptyList());

        List<UrlDetail> result = urlDetailDao.getUrlMappingByComponent(component);

        assertNotNull(result);
        verify(urlDetailMapperReadOnly, times(1)).getUrlMappingByComponentName(component);
    }

    // Test getUrlMappingById
    @Test
    public void testGetUrlMappingById_ReturnsMatchingRecord() {
        int id = 100;
        UrlDetail expected = UrlDetail.builder()
            .id(id)
            .component("Dashboard")
            .baseUrl("https://my.inttra.com")
            .build();
        when(urlDetailMapperReadOnly.getUrlMappingById(id)).thenReturn(expected);

        UrlDetail result = urlDetailDao.getUrlMappingById(id);

        assertNotNull(result);
        assertEquals((Integer) id, result.getId());
        assertEquals("Dashboard", result.getComponent());
        verify(urlDetailMapperReadOnly, times(1)).getUrlMappingById(id);
        verifyNoMoreInteractions(urlDetailMapperReadOnly);
        verifyNoInteractions(urlDetailMapper);
    }

    @Test
    public void testGetUrlMappingById_ReturnsNull() {
        int id = 999;
        when(urlDetailMapperReadOnly.getUrlMappingById(id)).thenReturn(null);

        UrlDetail result = urlDetailDao.getUrlMappingById(id);

        assertNull(result);
        verify(urlDetailMapperReadOnly, times(1)).getUrlMappingById(id);
    }

    @Test
    public void testGetUrlMappingById_WithZeroId() {
        int id = 0;
        when(urlDetailMapperReadOnly.getUrlMappingById(id)).thenReturn(null);

        UrlDetail result = urlDetailDao.getUrlMappingById(id);

        assertNull(result);
        verify(urlDetailMapperReadOnly, times(1)).getUrlMappingById(id);
    }

    @Test
    public void testGetUrlMappingById_WithNegativeId() {
        int id = -1;
        when(urlDetailMapperReadOnly.getUrlMappingById(id)).thenReturn(null);

        UrlDetail result = urlDetailDao.getUrlMappingById(id);

        assertNull(result);
        verify(urlDetailMapperReadOnly, times(1)).getUrlMappingById(id);
    }

    // Test insertUrlMapping
    @Test
    public void testInsertUrlMapping_Success() {
        UrlDetail urlDetail = UrlDetail.builder()
            .component("NewComponent")
            .baseUrl("https://new.inttra.com")
            .build();
        UrlDetail insertedDetail = UrlDetail.builder()
            .id(150)
            .component("NewComponent")
            .baseUrl("https://new.inttra.com")
            .build();

        // Simulate ID being set after insert
        urlDetail.setId(150);
        when(urlDetailMapper.getUrlMappingById(150)).thenReturn(insertedDetail);

        UrlDetail result = urlDetailDao.insertUrlMapping(urlDetail);

        assertNotNull(result);
        assertEquals((Integer) 150, result.getId());
        assertEquals("NewComponent", result.getComponent());
        verify(urlDetailMapper, times(1)).insertUrlMapping(urlDetail);
        verify(urlDetailMapper, times(1)).getUrlMappingById(150);
        verifyNoMoreInteractions(urlDetailMapper);
        verifyNoInteractions(urlDetailMapperReadOnly);
    }

    @Test
    public void testInsertUrlMapping_WithAllFields() {
        UrlDetail urlDetail = UrlDetail.builder()
            .component("Dashboard")
            .baseUrl("https://my.inttra.com")
            .appName("dashboard")
            .appNameRequired(true)
            .functionRequired(false)
            .appendSlashAtEnd(false)
            .active(true)
            .createdBy("testUser")
            .lastModifiedBy("testUser")
            .build();
        UrlDetail insertedDetail = UrlDetail.builder()
            .id(200)
            .component("Dashboard")
            .baseUrl("https://my.inttra.com")
            .appName("dashboard")
            .createdBy("testUser")
            .build();

        // Simulate ID being set after insert
        urlDetail.setId(200);
        when(urlDetailMapper.getUrlMappingById(200)).thenReturn(insertedDetail);

        UrlDetail result = urlDetailDao.insertUrlMapping(urlDetail);

        assertNotNull(result);
        assertEquals((Integer) 200, result.getId());
        verify(urlDetailMapper, times(1)).insertUrlMapping(urlDetail);
        verify(urlDetailMapper, times(1)).getUrlMappingById(200);
    }

    @Test
    public void testInsertUrlMapping_ReturnsPersistedEntity() {
        UrlDetail urlDetail = UrlDetail.builder()
            .component("Test")
            .baseUrl("https://test.com")
            .build();
        
        // Simulate that after insert, the ID is set
        urlDetail.setId(999);
        UrlDetail persistedDetail = UrlDetail.builder()
            .id(999)
            .component("Test")
            .baseUrl("https://test.com")
            .build();
        when(urlDetailMapper.getUrlMappingById(999)).thenReturn(persistedDetail);

        UrlDetail result = urlDetailDao.insertUrlMapping(urlDetail);

        assertNotNull(result);
        assertEquals((Integer) 999, result.getId());
    }

    // Test updateUrlMapping
    @Test
    public void testUpdateUrlMapping_Success() {
        UrlDetail urlDetail = UrlDetail.builder()
            .id(100)
            .component("UpdatedComponent")
            .baseUrl("https://updated.inttra.com")
            .build();
        UrlDetail existingDetail = UrlDetail.builder()
            .id(100)
            .component("OldComponent")
            .build();
        UrlDetail updatedDetail = UrlDetail.builder()
            .id(100)
            .component("UpdatedComponent")
            .baseUrl("https://updated.inttra.com")
            .build();

        when(urlDetailMapper.getUrlMappingById(100)).thenReturn(existingDetail, updatedDetail);
        doNothing().when(urlDetailMapper).updateUrlMapping(urlDetail);

        UrlDetail result = urlDetailDao.updateUrlMapping(urlDetail);

        assertNotNull(result);
        assertEquals((Integer) 100, result.getId());
        assertEquals("UpdatedComponent", result.getComponent());
        verify(urlDetailMapper, times(2)).getUrlMappingById(100);
        verify(urlDetailMapper, times(1)).updateUrlMapping(urlDetail);
        verifyNoMoreInteractions(urlDetailMapper);
        verifyNoInteractions(urlDetailMapperReadOnly);
    }

    @Test(expected = NotFoundException.class)
    public void testUpdateUrlMapping_ThrowsNotFoundException() {
        UrlDetail urlDetail = UrlDetail.builder()
            .id(999)
            .component("NonExistent")
            .build();

        when(urlDetailMapper.getUrlMappingById(999)).thenReturn(null);

        urlDetailDao.updateUrlMapping(urlDetail);
    }

    @Test
    public void testUpdateUrlMapping_NotFoundExceptionMessage() {
        UrlDetail urlDetail = UrlDetail.builder()
            .id(500)
            .component("Test")
            .build();

        when(urlDetailMapper.getUrlMappingById(500)).thenReturn(null);

        try {
            urlDetailDao.updateUrlMapping(urlDetail);
            fail("Expected NotFoundException to be thrown");
        } catch (NotFoundException e) {
            assertEquals("No Url mapping found for id: 500", e.getMessage());
        }

        verify(urlDetailMapper, times(1)).getUrlMappingById(500);
        verify(urlDetailMapper, never()).updateUrlMapping(any());
    }

    @Test
    public void testUpdateUrlMapping_WithAllFields() {
        UrlDetail urlDetail = UrlDetail.builder()
            .id(250)
            .component("FullUpdate")
            .baseUrl("https://full.inttra.com")
            .appName("fullapp")
            .appNameRequired(true)
            .functionRequired(true)
            .appendSlashAtEnd(true)
            .active(true)
            .lastModifiedBy("updateUser")
            .build();
        UrlDetail existingDetail = UrlDetail.builder().id(250).component("Old").build();
        UrlDetail updatedDetail = UrlDetail.builder()
            .id(250)
            .component("FullUpdate")
            .lastModifiedBy("updateUser")
            .build();

        when(urlDetailMapper.getUrlMappingById(250)).thenReturn(existingDetail, updatedDetail);
        doNothing().when(urlDetailMapper).updateUrlMapping(urlDetail);

        UrlDetail result = urlDetailDao.updateUrlMapping(urlDetail);

        assertNotNull(result);
        assertEquals((Integer) 250, result.getId());
        assertEquals("FullUpdate", result.getComponent());
        verify(urlDetailMapper, times(2)).getUrlMappingById(250);
        verify(urlDetailMapper, times(1)).updateUrlMapping(urlDetail);
    }

    // Test deleteUrlMapping
    @Test
    public void testDeleteUrlMapping_Success() {
        int id = 100;
        UrlDetail existingDetail = UrlDetail.builder().id(id).component("ToDelete").build();

        when(urlDetailMapper.getUrlMappingById(id)).thenReturn(existingDetail);
        doNothing().when(urlDetailMapper).deleteUrlMapping(id);

        urlDetailDao.deleteUrlMapping(id);

        verify(urlDetailMapper, times(1)).getUrlMappingById(id);
        verify(urlDetailMapper, times(1)).deleteUrlMapping(id);
        verifyNoMoreInteractions(urlDetailMapper);
        verifyNoInteractions(urlDetailMapperReadOnly);
    }

    @Test(expected = NotFoundException.class)
    public void testDeleteUrlMapping_ThrowsNotFoundException() {
        int id = 999;
        when(urlDetailMapper.getUrlMappingById(id)).thenReturn(null);

        urlDetailDao.deleteUrlMapping(id);
    }

    @Test
    public void testDeleteUrlMapping_NotFoundExceptionMessage() {
        int id = 777;
        when(urlDetailMapper.getUrlMappingById(id)).thenReturn(null);

        try {
            urlDetailDao.deleteUrlMapping(id);
            fail("Expected NotFoundException to be thrown");
        } catch (NotFoundException e) {
            assertEquals("No Url mapping found for id: 777", e.getMessage());
        }

        verify(urlDetailMapper, times(1)).getUrlMappingById(id);
        verify(urlDetailMapper, never()).deleteUrlMapping(anyInt());
    }

    @Test
    public void testDeleteUrlMapping_WithZeroId() {
        int id = 0;
        when(urlDetailMapper.getUrlMappingById(id)).thenReturn(null);

        try {
            urlDetailDao.deleteUrlMapping(id);
            fail("Expected NotFoundException");
        } catch (NotFoundException e) {
            assertEquals("No Url mapping found for id: 0", e.getMessage());
        }
    }

    @Test
    public void testDeleteUrlMapping_VerifiesExistenceBeforeDelete() {
        int id = 555;
        UrlDetail existingDetail = UrlDetail.builder()
            .id(id)
            .component("ExistingComponent")
            .baseUrl("https://existing.com")
            .build();

        when(urlDetailMapper.getUrlMappingById(id)).thenReturn(existingDetail);
        doNothing().when(urlDetailMapper).deleteUrlMapping(id);

        urlDetailDao.deleteUrlMapping(id);

        ArgumentCaptor<Integer> idCaptor = ArgumentCaptor.forClass(Integer.class);
        verify(urlDetailMapper, times(1)).getUrlMappingById(id);
        verify(urlDetailMapper, times(1)).deleteUrlMapping(idCaptor.capture());
        assertEquals((Integer) id, idCaptor.getValue());
    }
}
