package com.inttra.mercury.bl.service;

import com.amazonaws.util.Base64;
import com.inttra.mercury.bl.model.DatastoreType;
import com.inttra.mercury.bl.model.EblDocument;
import com.inttra.mercury.bl.model.EncodeType;
import com.inttra.mercury.bl.persistence.EblProviderDocumentDao;
import com.inttra.mercury.bl.persistence.S3BucketManager;
import com.inttra.mercury.config.ServiceDefinition;
import lombok.extern.slf4j.Slf4j;
import org.junit.Test;

import java.io.IOException;
import java.util.Arrays;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@Slf4j
public class EblDocumentCommonServiceTest {

    @Test
    public void testLoadFile() throws IOException {
        EblProviderDocumentDao eblProviderDocumentDaoMock = mock(EblProviderDocumentDao.class);
        ServiceDefinition serviceDefinition = new ServiceDefinition();
        serviceDefinition.setUri("/provideruri?token=");
        ActionStatusTranslator actionStatusTranslator = new ActionStatusTranslator();
        S3BucketManager s3BucketManagerMock = mock(S3BucketManager.class);
        when(eblProviderDocumentDaoMock.findOne(any(EblDocument.class))).thenReturn(
                Optional.of(EblDocument.builder()
                    .documentOwnerCompanyId(123)
                    .accessToken("token")
                    .actionUserId("123@inttra.com")
                    .thirdPartyDocumentId("documentId")
                    .eblNumber("eblNumber")
                    .encodeType(EncodeType.BASE_64)
                    .datastoreType(DatastoreType.S3)
                    .hashKey("hashkey")
                    .build()));

        // Scenario1: if byte can be decoded properly
        byte[] decodedBytes = new byte[]{74,86,66,69,82};
        byte[] encodedBytes = Base64.encode(decodedBytes);
        when(s3BucketManagerMock.getEblDocumentFromS3(any())).thenReturn(encodedBytes);

        // execute
        EblDocumentCommonService eblDocumentCommonService1 = new EblDocumentCommonService(eblProviderDocumentDaoMock, actionStatusTranslator, s3BucketManagerMock);
        EblDocument eblDocument1 = eblDocumentCommonService1.loadEblDocumentFile(123, "hashkey");
        log.info("EBL load with hashkey value: " + eblDocument1.getHashKey());

        // assert return decoded bytes
        assert(Arrays.equals(eblDocument1.getDocument(), decodedBytes));


        // Scenario2: if return bytes that not able to be decoded
        when(s3BucketManagerMock.getEblDocumentFromS3(any())).thenReturn(decodedBytes);

        // execute
        EblDocumentCommonService eblDocumentCommonService2 = new EblDocumentCommonService(eblProviderDocumentDaoMock, actionStatusTranslator, s3BucketManagerMock);
        EblDocument eblDocument2 = eblDocumentCommonService2.loadEblDocumentFile(123, "hashkey");
        log.info("EBL load with hashkey value: " + eblDocument2.getHashKey());

        // assert
        assert(Arrays.equals(eblDocument2.getDocument(), null));
    }
}
