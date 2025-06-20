package com.inttra.mercury.sefeed.outprocessor.processor;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.inttra.mercury.common.networkservices.integrationprofile.IntegrationProfile;
import com.inttra.mercury.common.networkservices.integrationprofile.IntegrationProfileList;
import com.inttra.mercury.common.networkservices.integrationprofile.IntegrationProfileService;
import com.inttra.mercury.common.networkservices.integrationprofileformat.IntegrationProfileFormat;
import com.inttra.mercury.common.networkservices.integrationprofileformat.IntegrationProfileFormatAttribute;
import com.inttra.mercury.common.networkservices.integrationprofileformat.IntegrationProfileFormatRequestParams;
import com.inttra.mercury.common.networkservices.integrationprofileformat.IntegrationProfileFormatService;
import com.inttra.mercury.sefeed.outprocessor.config.SEFeedApplicationConfig;
import com.inttra.mercury.sefeed.outprocessor.config.WatermillPublisherConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;


class DXRouteServiceTest {

    private SEFeedApplicationConfig config;
    private IntegrationProfileFormatService ipfService;
    private IntegrationProfileService ipService;
    private WatermillPublisherConfig publisherConfig;

    @BeforeEach
    void setUp() {
        config = mock(SEFeedApplicationConfig.class);
        ipfService = mock(IntegrationProfileFormatService.class);
        ipService = mock(IntegrationProfileService.class);
        publisherConfig = mock(WatermillPublisherConfig.class);
        when(config.getWatermillPublisherConfig()).thenReturn(publisherConfig);
        when(publisherConfig.getE2openEdiId()).thenReturn("ediId");
    }

    @Test
    void testGetPISEE2OpenIPFId_EmptyOptional() {
        when(ipService.getIntegrationProfile(any())).thenReturn(Optional.empty());
        DXRouteService service = new DXRouteService(config, ipfService, ipService);
        List<IntegrationProfileFormat> result = service.getPISEE2OpenIPFId();
        assertTrue(result.isEmpty());
    }

    @Test
    void testGetPISEE2OpenIPFId_NullProfiles() {
        IntegrationProfileList list = mock(IntegrationProfileList.class);
        when(list.getIntegrationProfiles()).thenReturn(null);
        when(ipService.getIntegrationProfile(any())).thenReturn(Optional.of(list));
        DXRouteService service = new DXRouteService(config, ipfService, ipService);
        List<IntegrationProfileFormat> result = service.getPISEE2OpenIPFId();
        assertTrue(result.isEmpty());
    }

    @Test
    void testGetPISEE2OpenIPFId_EmptyProfiles() {
        IntegrationProfileList list = mock(IntegrationProfileList.class);
        when(list.getIntegrationProfiles()).thenReturn(Collections.emptyList());
        when(ipService.getIntegrationProfile(any())).thenReturn(Optional.of(list));
        DXRouteService service = new DXRouteService(config, ipfService, ipService);
        List<IntegrationProfileFormat> result = service.getPISEE2OpenIPFId();
        assertTrue(result.isEmpty());
    }

    @Test
    void testGetPISEE2OpenIPFId_WithProfiles() {
        IntegrationProfile profile = mock(IntegrationProfile.class);
        when(profile.getIntegrationProfileId()).thenReturn(42);
        IntegrationProfileList list = mock(IntegrationProfileList.class);
        when(list.getIntegrationProfiles()).thenReturn(Collections.singletonList(profile));
        when(ipService.getIntegrationProfile(any())).thenReturn(Optional.of(list));
        List<IntegrationProfileFormat> ipfList = Arrays.asList(mock(IntegrationProfileFormat.class));
        when(ipfService.getIntegrationProfileFormat(any(IntegrationProfileFormatRequestParams.class))).thenReturn(ipfList);

        DXRouteService service = new DXRouteService(config, ipfService, ipService);
        List<IntegrationProfileFormat> result = service.getPISEE2OpenIPFId();
        assertEquals(ipfList, result);

        ArgumentCaptor<IntegrationProfileFormatRequestParams> captor = ArgumentCaptor.forClass(IntegrationProfileFormatRequestParams.class);
        verify(ipfService, times(2)).getIntegrationProfileFormat(captor.capture());
        assertEquals(42, captor.getValue().getIntegrationProfileId());
        assertTrue(captor.getValue().isActive());
    }

    @Test
    void testFindDXRoutes_MatchAndNoMatch() {
        // Prepare attributes
        IntegrationProfileFormatAttribute attr1 = mock(IntegrationProfileFormatAttribute.class);
        when(attr1.getCode()).thenReturn("fileNamePattern");
        when(attr1.getValue()).thenReturn("abc_DEF_xyz");
        IntegrationProfileFormatAttribute attr2 = mock(IntegrationProfileFormatAttribute.class);
        when(attr2.getCode()).thenReturn("otherCode");
        when(attr2.getValue()).thenReturn("value");

        // Prepare formats
        IntegrationProfileFormat ipf1 = mock(IntegrationProfileFormat.class);
        when(ipf1.getIntegrationProfileFormatId()).thenReturn(1);
        when(ipf1.getIntegrationProfileFormatAttributes()).thenReturn(Arrays.asList(attr1, attr2));

        IntegrationProfileFormat ipf2 = mock(IntegrationProfileFormat.class);
        when(ipf2.getIntegrationProfileFormatId()).thenReturn(2);
        when(ipf2.getIntegrationProfileFormatAttributes()).thenReturn(Collections.singletonList(attr2));

        // Service with pre-populated formats
        DXRouteService service = new DXRouteService(config, ipfService, ipService) {
            @Override
            public List<IntegrationProfileFormat> getPISEE2OpenIPFId() {
                return Arrays.asList(ipf1, ipf2);
            }
        };

        List<String> result = service.findDXRoutes(Arrays.asList(1, 2));
        assertEquals(1, result.size());
        assertEquals("DEF", result.get(0));
    }

    @Test
    void testFindDXRoutes_NoAttributes() {
        IntegrationProfileFormat ipf = mock(IntegrationProfileFormat.class);
        when(ipf.getIntegrationProfileFormatId()).thenReturn(1);
        when(ipf.getIntegrationProfileFormatAttributes()).thenReturn(Collections.emptyList());

        DXRouteService service = new DXRouteService(config, ipfService, ipService) {
            @Override
            public List<IntegrationProfileFormat> getPISEE2OpenIPFId() {
                return Collections.singletonList(ipf);
            }
        };

        List<String> result = service.findDXRoutes(Collections.singletonList(1));
        assertTrue(result.isEmpty());
    }

    @Test
    void testFindDXRoutes_FileNamePatternWithOneToken() {
        IntegrationProfileFormatAttribute attr = mock(IntegrationProfileFormatAttribute.class);
        when(attr.getCode()).thenReturn("fileNamePattern");
        when(attr.getValue()).thenReturn("SINGLETOKEN");

        IntegrationProfileFormat ipf = mock(IntegrationProfileFormat.class);
        when(ipf.getIntegrationProfileFormatId()).thenReturn(1);
        when(ipf.getIntegrationProfileFormatAttributes()).thenReturn(Collections.singletonList(attr));

        DXRouteService service = new DXRouteService(config, ipfService, ipService) {
            @Override
            public List<IntegrationProfileFormat> getPISEE2OpenIPFId() {
                return Collections.singletonList(ipf);
            }
        };

        List<String> result = service.findDXRoutes(Collections.singletonList(1));
        assertTrue(result.isEmpty());
    }
}