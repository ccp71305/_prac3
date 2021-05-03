package com.inttra.mercury.sso.common.services;

import com.inttra.mercury.sso.common.model.UrlDetail;
import com.inttra.mercury.sso.common.persistence.UrlDetailDao;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

public class UrlMappingMaintenanceServiceTest {

    private UrlDetailDao dao;
    private UrlMappingMaintenanceService mappingMaintenanceService;

    @Before
    public void setUp() throws Exception {
        dao = mock(UrlDetailDao.class);
        mappingMaintenanceService = new UrlMappingMaintenanceService(dao);
    }

    @Test
    public void getUrlMappingByComponent() {
        when(dao.getUrlMappingByComponent(anyString())).thenReturn(Collections.singletonList(UrlDetail.builder().id(100).build()));
        List<UrlDetail> urlDetailList = mappingMaintenanceService.getUrlMappingByComponent("Dashboard");
        Assert.assertNotNull(urlDetailList);
        Assert.assertEquals(1, urlDetailList.size());
        Assert.assertEquals((Integer) 100, urlDetailList.get(0).getId());
        verify(dao, Mockito.times(1)).getUrlMappingByComponent(anyString());
        verifyNoMoreInteractions(dao);
    }

    @Test
    public void getUrlMappingById() {
        when(dao.getUrlMappingById(100)).thenReturn(UrlDetail.builder().id(100).build());
        UrlDetail urlDetail = mappingMaintenanceService.getUrlMappingById(100);
        Assert.assertNotNull(urlDetail);
        Assert.assertEquals((Integer) 100, urlDetail.getId());
        verify(dao, Mockito.times(1)).getUrlMappingById(100);
        verifyNoMoreInteractions(dao);
    }
}
