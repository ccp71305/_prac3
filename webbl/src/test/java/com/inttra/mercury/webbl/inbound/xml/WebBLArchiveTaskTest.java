package com.inttra.mercury.webbl.inbound.xml;

import com.inttra.mercury.cloudsdk.notification.workflow.EventLogger;
import com.inttra.mercury.webbl.common.s3.S3WorkspaceService;
import com.inttra.mercury.webbl.config.WebBLConfig;
import com.inttra.mercury.webbl.inbound.service.WebBLService;
import com.inttra.mercury.webbl.model.BillOfLading;
import com.inttra.mercury.webbl.model.NetworkParticipant;
import com.inttra.mercury.webbl.model.WebBLProcessRequest;
import com.inttra.mercury.webbl.model.geography.Geography;
import com.inttra.mercury.webbl.model.schema.BlCrossReferenceType;
import com.inttra.mercury.webbl.networkservices.geography.CacheGeographyService;
import com.inttra.mercury.webbl.networkservices.networkparticipant.AliasCacheKey;
import com.inttra.mercury.webbl.networkservices.networkparticipant.CacheNetworkParticipantService;
import com.inttra.mercury.webbl.util.FileUtils;
import com.inttra.mercury.webbl.util.Json;
import com.inttra.mercury.webbl.util.MappingUtils;
import com.inttra.mercury.webbl.util.TestUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.clearInvocations;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class WebBLArchiveTaskTest {

    WebBLArchiveTask archiveTask;
    @Mock
    S3WorkspaceService s3WorkspaceService;
    @Mock
    WebBLService webBLService;
    @Mock
    EventLogger eventLogger;
    @Mock
    CacheGeographyService geographyService;
    @Mock
    CacheNetworkParticipantService networkParticipantService;
    @Mock
    WebBLConfig config;

    @BeforeEach
    public void setUp() {
        archiveTask = new WebBLArchiveTask(
                s3WorkspaceService,
                webBLService,
                eventLogger,
                geographyService,
                networkParticipantService,
                config
        );
    }

    @Test
    void process() throws Exception {
        WebBLProcessRequest webBLProcessRequest = WebBLProcessRequest.builder().webBLFeedId(123).blId(456).build();
        BlCrossReferenceType blCrossReferenceType = initializeMocks();
        doReturn(blCrossReferenceType).when(webBLService).getBlCrossReferenceType(anyInt());
        archiveTask.process(List.of(webBLProcessRequest));

        verify(networkParticipantService, times(1)).getNetworkParticipantByAlias(any(AliasCacheKey.class));
        verify(networkParticipantService, times(1)).getNetworkParticipantByCompanyId(anyString());
        verify(geographyService, times(2)).getByLocationCode(anyString());
        verify(webBLService, times(1)).updateWebBLProcessRequests(anyList(), anyString());
        verify(webBLService, times(1)).getBlCrossReferenceType(anyInt());
    }

    @Test
    void process_shouldHandleNullList() {
        assertThatCode(() -> archiveTask.process(null))
                .doesNotThrowAnyException();

        verify(webBLService, never()).getBlCrossReferenceType(anyInt());
    }

    @Test
    void process_shouldHandleEmptyList() {
        assertThatCode(() -> archiveTask.process(Collections.emptyList()))
                .doesNotThrowAnyException();

        verify(webBLService, never()).getBlCrossReferenceType(anyInt());
    }

    @Test
    void process_shouldHandleFewerItemsThanBatchSize() throws Exception {
        BlCrossReferenceType blCrossReferenceType = initializeMocks();
        doReturn(blCrossReferenceType).when(webBLService).getBlCrossReferenceType(anyInt());

        int count = 3; // well under BATCH_SIZE of 50
        List<WebBLProcessRequest> requests = IntStream.rangeClosed(1, count)
                .mapToObj(i -> WebBLProcessRequest.builder().webBLFeedId(i).blId(i + 100).build())
                .collect(Collectors.toList());

        archiveTask.process(requests);

        verify(webBLService, times(count)).getBlCrossReferenceType(anyInt());
    }

    @Test
    void process_shouldHandleExactBatchSizeItems() throws Exception {
        BlCrossReferenceType blCrossReferenceType = initializeMocks();
        doReturn(blCrossReferenceType).when(webBLService).getBlCrossReferenceType(anyInt());

        int count = WebBLArchiveTask.BATCH_SIZE; // exactly 50
        List<WebBLProcessRequest> requests = IntStream.rangeClosed(1, count)
                .mapToObj(i -> WebBLProcessRequest.builder().webBLFeedId(i).blId(i + 100).build())
                .collect(Collectors.toList());

        archiveTask.process(requests);

        verify(webBLService, times(count)).getBlCrossReferenceType(anyInt());
    }

    @Test
    void process_shouldHandleUnevenBatching() throws Exception {
        BlCrossReferenceType blCrossReferenceType = initializeMocks();
        doReturn(blCrossReferenceType).when(webBLService).getBlCrossReferenceType(anyInt());

        int count = WebBLArchiveTask.BATCH_SIZE + 13; // 63 → batches of [50, 13]
        List<WebBLProcessRequest> requests = IntStream.rangeClosed(1, count)
                .mapToObj(i -> WebBLProcessRequest.builder().webBLFeedId(i).blId(i + 100).build())
                .collect(Collectors.toList());

        archiveTask.process(requests);

        // every request should be mapped regardless of batch boundaries
        verify(webBLService, times(count)).getBlCrossReferenceType(anyInt());
    }

    @Test
    void mapToBillOfLading() throws Exception {
        List<BillOfLading> successList = new ArrayList<>();
        List<BillOfLading> failedList = new ArrayList<>();
        WebBLProcessRequest webBLProcessRequest = WebBLProcessRequest.builder().webBLFeedId(123).blId(456).build();
        archiveTask.mapToBillOfLading(webBLProcessRequest, successList, failedList, Optional.ofNullable(null));
        assertThat(successList).isEmpty();
        assertThat(failedList).isNotEmpty();

        BlCrossReferenceType blCrossReferenceType = initializeMocks();
        failedList.clear();
        archiveTask.mapToBillOfLading(webBLProcessRequest, successList, failedList, Optional.of(blCrossReferenceType));
        assertThat(successList).hasSize(1);
        assertThat(failedList).isEmpty();
        verify(networkParticipantService, times(1)).getNetworkParticipantByAlias(any(AliasCacheKey.class));
        verify(networkParticipantService, times(1)).getNetworkParticipantByCompanyId(anyString());
        verify(geographyService, times(2)).getByLocationCode(anyString());
    }

    @Test
    void writeWebBLsToS3() throws Exception {
        ArgumentCaptor<String> jsonString = ArgumentCaptor.forClass(String.class);
        List<BillOfLading> successList = new ArrayList<>();
        List<BillOfLading> failedList = new ArrayList<>();
        BlCrossReferenceType blCrossReferenceType = initializeMocks();
        WebBLProcessRequest webBLProcessRequest = WebBLProcessRequest.builder().webBLFeedId(123).blId(456).build();
        archiveTask.mapToBillOfLading(webBLProcessRequest, successList, failedList, Optional.of(blCrossReferenceType));
        doNothing().when(s3WorkspaceService).putObject(anyString(), anyString(), anyString());
        doReturn("bucket").when(config).getS3ArchiveBucket();

        String dateString = MappingUtils.CCYYMMDDHHMMSS_FORMAT.format(new Date()).substring(0,12);
        archiveTask.writeWebBLsToS3(successList, true, Optional.empty());
        verify(s3WorkspaceService, times(1)).putObject(anyString(), anyString(), jsonString.capture());
        String generatedJson = jsonString.getValue().trim();
        assertThat(generatedJson).isNotNull().contains("\"archiveDate\":{\"dateValue\":\""+dateString);

        archiveTask.writeWebBLsToS3(successList, true, Optional.empty());
        verify(webBLService, never()).updateWebBLProcessRequests(anyList(), anyString());

        doNothing().when(webBLService).updateWebBLProcessRequests(anyList(), anyString());
        archiveTask.writeWebBLsToS3(successList, false, Optional.empty());
        verify(webBLService, times(1)).updateWebBLProcessRequests(anyList(), anyString());

        clearInvocations(webBLService);
        doThrow(new RuntimeException("test")).when(s3WorkspaceService).putObject(anyString(), anyString(), anyString());
        archiveTask.writeWebBLsToS3(successList, true, Optional.empty());
        verify(webBLService, never()).updateWebBLProcessRequests(anyList(), anyString());

        archiveTask.writeWebBLsToS3(successList, false, Optional.empty());
        verify(webBLService, times(1)).updateWebBLProcessRequests(anyList(), anyString());

    }

    private static NetworkParticipant getNetworkParticipant(String name, Integer companyId) {
        return NetworkParticipant.builder().id(1).name(name).inttraCompanyId(companyId).build();
    }

    private BlCrossReferenceType initializeMocks() throws Exception {
        String xmlContent = TestUtil.loadResource("EGLV_000240.xml");
        BlCrossReferenceType blCrossReferenceType = FileUtils.unmarshalBlCrossReferenceType(xmlContent);
        doReturn(Optional.of(getNetworkParticipant("carrier", 1))).
                when(networkParticipantService)
                .getNetworkParticipantBySCACCode(anyString());
        doReturn(Optional.of(getNetworkParticipant("customer1", 2))).
                when(networkParticipantService)
                .getNetworkParticipantByAlias(any(AliasCacheKey.class));
        doReturn(Optional.of(getNetworkParticipant("customer2", 3))).
                when(networkParticipantService)
                .getNetworkParticipantByCompanyId(anyString());
        doReturn(Optional.of(Geography.builder().build())).
                when(geographyService)
                .getByLocationCode(anyString());
        return blCrossReferenceType;
    }
}