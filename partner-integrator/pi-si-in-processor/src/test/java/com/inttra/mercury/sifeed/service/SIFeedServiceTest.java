package com.inttra.mercury.sifeed.service;

import com.inttra.mercury.common.exception.EDataSupplementationException;
import com.inttra.mercury.shippinginstruction.model.SIVersion;
import com.inttra.mercury.sifeed.dao.CIntegratorDao;
import com.inttra.mercury.sifeed.dao.SIDao;
import com.inttra.mercury.sifeed.util.CSIBuilderVO;
import com.inttra.mercury.sifeed.util.CSIPackageDescVO;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class SIFeedServiceTest {

    @Mock
    private CIntegratorDao mockIntegratorDao;

    @Mock
    private SIDao mockSiDao;

    @Mock
    private CSIBuilderVO mockBuilderVO;

    @Mock
    private SIVersion mockSIVersion;

    @Mock
    private CSIPackageDescVO mockPackageDescVO;

    private SIFeedService siFeedService;

    @Before
    public void setUp() {
        siFeedService = new SIFeedService(mockIntegratorDao, mockSiDao);
    }

    @Test
    public void getSIDetails_WithValidBuilderVO_ShouldCallIntegratorDao() throws EDataSupplementationException {
        // Arrange
        doNothing().when(mockIntegratorDao).getSIDetails(mockBuilderVO);

        // Act
        siFeedService.getSIDetails(mockBuilderVO);

        // Assert
        verify(mockIntegratorDao).getSIDetails(mockBuilderVO);
    }

    @Test
    public void getSIDetails_WithNullBuilderVO_ShouldCallIntegratorDao() throws EDataSupplementationException {
        // Arrange
        doNothing().when(mockIntegratorDao).getSIDetails(null);

        // Act
        siFeedService.getSIDetails(null);

        // Assert
        verify(mockIntegratorDao).getSIDetails(null);
    }

    @Test(expected = EDataSupplementationException.class)
    public void getSIDetails_WhenDaoThrowsException_ShouldPropagateException() throws EDataSupplementationException {
        // Arrange
        doThrow(new EDataSupplementationException("Data error")).when(mockIntegratorDao).getSIDetails(mockBuilderVO);

        // Act
        siFeedService.getSIDetails(mockBuilderVO);

        // Assert - exception expected
    }

    @Test
    public void getPckgDetails_WithValidParameters_ShouldReturnPackageDescVO() throws EDataSupplementationException {
        // Arrange
        String sid = "SI-12345";
        String code = "PKG-001";
        when(mockIntegratorDao.getPackageTypeDescription(sid, code)).thenReturn(mockPackageDescVO);

        // Act
        CSIPackageDescVO result = siFeedService.getPckgDetails(sid, code);

        // Assert
        assertNotNull(result);
        assertEquals(mockPackageDescVO, result);
        verify(mockIntegratorDao).getPackageTypeDescription(sid, code);
    }

    @Test
    public void getPckgDetails_WithNullSid_ShouldCallDao() throws EDataSupplementationException {
        // Arrange
        String code = "PKG-002";
        when(mockIntegratorDao.getPackageTypeDescription(null, code)).thenReturn(mockPackageDescVO);

        // Act
        CSIPackageDescVO result = siFeedService.getPckgDetails(null, code);

        // Assert
        assertNotNull(result);
        verify(mockIntegratorDao).getPackageTypeDescription(null, code);
    }

    @Test
    public void getPckgDetails_WithNullCode_ShouldCallDao() throws EDataSupplementationException {
        // Arrange
        String sid = "SI-12345";
        when(mockIntegratorDao.getPackageTypeDescription(sid, null)).thenReturn(mockPackageDescVO);

        // Act
        CSIPackageDescVO result = siFeedService.getPckgDetails(sid, null);

        // Assert
        assertNotNull(result);
        verify(mockIntegratorDao).getPackageTypeDescription(sid, null);
    }

    @Test(expected = EDataSupplementationException.class)
    public void getPckgDetails_WhenDaoThrowsException_ShouldPropagateException() throws EDataSupplementationException {
        // Arrange
        String sid = "SI-12345";
        String code = "PKG-001";
        when(mockIntegratorDao.getPackageTypeDescription(sid, code))
                .thenThrow(new EDataSupplementationException("Package not found"));

        // Act
        siFeedService.getPckgDetails(sid, code);

        // Assert - exception expected
    }

    @Test
    public void getPckgDetails_WithDifferentCodes_ShouldReturnDifferentResults() throws EDataSupplementationException {
        // Arrange
        String sid = "SI-12345";
        String code1 = "PKG-001";
        String code2 = "PKG-002";
        
        CSIPackageDescVO package1 = mock(CSIPackageDescVO.class);
        CSIPackageDescVO package2 = mock(CSIPackageDescVO.class);
        
        when(mockIntegratorDao.getPackageTypeDescription(sid, code1)).thenReturn(package1);
        when(mockIntegratorDao.getPackageTypeDescription(sid, code2)).thenReturn(package2);

        // Act
        CSIPackageDescVO result1 = siFeedService.getPckgDetails(sid, code1);
        CSIPackageDescVO result2 = siFeedService.getPckgDetails(sid, code2);

        // Assert
        assertNotNull(result1);
        assertNotNull(result2);
        assertNotSame(result1, result2);
        verify(mockIntegratorDao).getPackageTypeDescription(sid, code1);
        verify(mockIntegratorDao).getPackageTypeDescription(sid, code2);
    }

    @Test
    public void save_WithValidSIVersion_ShouldCallDaoSave() {
        // Arrange
        when(mockSIVersion.getId()).thenReturn("SI-VERSION-123");
        when(mockSiDao.save(mockSIVersion)).thenReturn(mockSIVersion);

        // Act
        siFeedService.save(mockSIVersion);

        // Assert
        verify(mockSiDao).save(mockSIVersion);
        verify(mockSIVersion).getId();
    }

    @Test
    public void save_MultipleTimes_ShouldCallDaoEachTime() {
        // Arrange
        SIVersion version1 = mock(SIVersion.class);
        SIVersion version2 = mock(SIVersion.class);
        SIVersion version3 = mock(SIVersion.class);
        
        when(version1.getId()).thenReturn("ID-1");
        when(version2.getId()).thenReturn("ID-2");
        when(version3.getId()).thenReturn("ID-3");
        
        when(mockSiDao.save(any(SIVersion.class))).thenReturn(version1);

        // Act
        siFeedService.save(version1);
        siFeedService.save(version2);
        siFeedService.save(version3);

        // Assert
        verify(mockSiDao, times(3)).save(any(SIVersion.class));
        verify(mockSiDao).save(version1);
        verify(mockSiDao).save(version2);
        verify(mockSiDao).save(version3);
    }

    @Test
    public void findByInttraReferenceNumber_WithValidReference_ShouldReturnList() {
        // Arrange
        String inttraRef = "INTTRA-REF-001";
        List<SIVersion> expectedList = new ArrayList<>();
        expectedList.add(mockSIVersion);
        
        when(mockSiDao.findByInttraReferenceNumber(inttraRef)).thenReturn(expectedList);

        // Act
        List<SIVersion> result = siFeedService.findByInttraReferenceNumber(inttraRef);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(expectedList, result);
        verify(mockSiDao).findByInttraReferenceNumber(inttraRef);
    }

    @Test
    public void findByInttraReferenceNumber_WithNullReference_ShouldCallDao() {
        // Arrange
        when(mockSiDao.findByInttraReferenceNumber(null)).thenReturn(Collections.emptyList());

        // Act
        List<SIVersion> result = siFeedService.findByInttraReferenceNumber(null);

        // Assert
        assertNotNull(result);
        assertEquals(0, result.size());
        verify(mockSiDao).findByInttraReferenceNumber(null);
    }

    @Test
    public void findByInttraReferenceNumber_WithMultipleResults_ShouldReturnAllVersions() {
        // Arrange
        String inttraRef = "INTTRA-REF-MULTI";
        List<SIVersion> expectedList = new ArrayList<>();
        
        SIVersion version1 = mock(SIVersion.class);
        SIVersion version2 = mock(SIVersion.class);
        SIVersion version3 = mock(SIVersion.class);
        
        expectedList.add(version1);
        expectedList.add(version2);
        expectedList.add(version3);
        
        when(mockSiDao.findByInttraReferenceNumber(inttraRef)).thenReturn(expectedList);

        // Act
        List<SIVersion> result = siFeedService.findByInttraReferenceNumber(inttraRef);

        // Assert
        assertNotNull(result);
        assertEquals(3, result.size());
        assertEquals(expectedList, result);
        verify(mockSiDao).findByInttraReferenceNumber(inttraRef);
    }

    @Test
    public void findByInttraReferenceNumber_WithDifferentReferences_ShouldReturnDifferentResults() {
        // Arrange
        String ref1 = "INTTRA-REF-001";
        String ref2 = "INTTRA-REF-002";
        
        List<SIVersion> list1 = Collections.singletonList(mock(SIVersion.class));
        List<SIVersion> list2 = Collections.singletonList(mock(SIVersion.class));
        
        when(mockSiDao.findByInttraReferenceNumber(ref1)).thenReturn(list1);
        when(mockSiDao.findByInttraReferenceNumber(ref2)).thenReturn(list2);

        // Act
        List<SIVersion> result1 = siFeedService.findByInttraReferenceNumber(ref1);
        List<SIVersion> result2 = siFeedService.findByInttraReferenceNumber(ref2);

        // Assert
        assertNotNull(result1);
        assertNotNull(result2);
        assertNotSame(result1, result2);
        verify(mockSiDao).findByInttraReferenceNumber(ref1);
        verify(mockSiDao).findByInttraReferenceNumber(ref2);
    }

    @Test
    public void getPckgDetails_ReturnsNull_ShouldHandleGracefully() throws EDataSupplementationException {
        // Arrange
        String sid = "SI-NULL-TEST";
        String code = "PKG-NULL";
        when(mockIntegratorDao.getPackageTypeDescription(sid, code)).thenReturn(null);

        // Act
        CSIPackageDescVO result = siFeedService.getPckgDetails(sid, code);

        // Assert
        assertNull(result);
        verify(mockIntegratorDao).getPackageTypeDescription(sid, code);
    }
}
