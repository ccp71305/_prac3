package com.inttra.mercury.bl.service.providers;

import com.inttra.mercury.bl.model.Audit;
import com.inttra.mercury.bl.model.DocumentStatus;
import com.inttra.mercury.bl.model.EblDocument;
import com.inttra.mercury.bl.persistence.EblProviderDocumentDao;
import com.inttra.mercury.bl.persistence.S3BucketManager;
import com.inttra.mercury.bl.resources.dto.wavebl.TitleDocumentSummaryADto;
import com.inttra.mercury.config.ServiceDefinition;
import lombok.extern.slf4j.Slf4j;
import org.junit.Test;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@Slf4j
public class WaveblDocumentServiceTest {

    @Test
    public void testSaveOutgoing() {
        EblProviderDocumentDao eblProviderDocumentDaoMock = mock(EblProviderDocumentDao.class);
        ServiceDefinition serviceDefinition = new ServiceDefinition();
        serviceDefinition.setUri("/provideruri?token=");
        S3BucketManager s3BucketManagerMock = mock(S3BucketManager.class);
        TitleDocumentSummaryADto titleDocumentSummaryADto = new TitleDocumentSummaryADto();
        titleDocumentSummaryADto.setThirdPartyId(123);
        titleDocumentSummaryADto.setTimestamp(111L);
        titleDocumentSummaryADto.setDocument(new byte[]{1, 2});
        Audit audit = new Audit();
        when(eblProviderDocumentDaoMock.save(any(EblDocument.class))).thenReturn(EblDocument.builder()
                .documentOwnerCompanyId(123)
                .accessToken("token")
                .actionUserId("123@inttra.com")
                .thirdPartyDocumentId("documentId")
                .eblNumber("eblNumber")
                .hashKey("hashkey").build());
        when(eblProviderDocumentDaoMock.findUnderPossessionByEblNumberAndInttraCompanyId("eblNumber", 123))
                .thenReturn(List.of(
                        EblDocument.builder()
                            .documentOwnerCompanyId(123)
                            .accessToken("token")
                            .actionUserId("123@inttra.com")
                            .thirdPartyDocumentId("documentId")
                            .eblNumber("eblNumber")
                            .currentStatus(DocumentStatus.OUT_OF_POSSESSION)
                            .hashKey("hashkey1").build(),
                        EblDocument.builder()
                            .documentOwnerCompanyId(123)
                            .accessToken("token")
                            .actionUserId("123@inttra.com")
                            .thirdPartyDocumentId("documentId")
                            .eblNumber("eblNumber")
                            .currentStatus(DocumentStatus.UNDER_POSSESSION)
                            .hashKey("hashkey2").build()));

        // execute
        WaveblDocumentService waveblDocumentService = new WaveblDocumentService(eblProviderDocumentDaoMock, serviceDefinition, s3BucketManagerMock);
        EblDocument eblDocument = waveblDocumentService.saveOutgoingDocument(titleDocumentSummaryADto, audit);
        log.info("EBL saved with hashkey value: " + eblDocument.getHashKey());

        // assert - only hashkey2 being updated
        verify(eblProviderDocumentDaoMock, times(1)).findUnderPossessionByEblNumberAndInttraCompanyId("eblNumber", 123);
        verify(eblProviderDocumentDaoMock, times(1))
                .update(EblDocument.builder()
                            .hashKey("hashkey2")
                            .currentStatus(DocumentStatus.OUT_OF_POSSESSION)
                            .build());
        verify(s3BucketManagerMock, times(1)).saveEblDocumentIntoS3(any());
    }

}
