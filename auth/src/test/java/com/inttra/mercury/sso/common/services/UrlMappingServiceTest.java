package com.inttra.mercury.sso.common.services;

import com.inttra.mercury.cache.ServiceCache;
import com.inttra.mercury.sso.common.model.UrlDetail;
import com.inttra.mercury.storedconfiguration.service.UIConfigurationService;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class UrlMappingServiceTest {

    private ServiceCache<String, List<UrlDetail>> urlMappingCache;
    private UrlMappingService urlMappingService;

    private UIConfigurationService uiConfigurationService;

    @Before
    public void setUp() throws Exception {
        urlMappingCache = mock(ServiceCache.class);
        uiConfigurationService= mock(UIConfigurationService.class);
        urlMappingService = new UrlMappingService(urlMappingCache,uiConfigurationService);
        UrlDetail urlDetail = UrlDetail.builder()
                .id(1)
                .component("Dashboard")
                .appName("dashboard")
                .appNameRequired(true)
                .functionRequired(false)
                .appendSlashAtEnd(false)
                .active(true)
                .baseUrl("https://my.inttra.com")
                .build();
        when(urlMappingCache.getValue(anyString())).thenReturn(Optional.of(Collections.singletonList(urlDetail)));
        when(uiConfigurationService.getDomainSwitchFlag()).thenReturn(false);
    }

    @Test
    public void getMappedUrl() {
        String urlParams = "{ \"appName\": \"dashboard\"}";
        String mappedUrl = urlMappingService.getMappedUrl(Base64.getEncoder().encodeToString(urlParams.getBytes(StandardCharsets.UTF_8)));
        Assert.assertEquals("https://my.inttra.com/dashboard", mappedUrl);
    }

    @Test
    public void getDefaultMappedUrl() {
        Assert.assertEquals("https://my.inttra.com/dashboard", urlMappingService.getDefaultMappedUrl());
    }
}
