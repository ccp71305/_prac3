package com.inttra.mercury.bl.service.providers;

import com.amazonaws.util.Base64;
import com.inttra.mercury.bl.model.Audit;
import com.inttra.mercury.bl.model.DocumentStatus;
import com.inttra.mercury.bl.model.EblDocument;
import com.inttra.mercury.bl.networkservices.participant.NetworkParticipantService;
import com.inttra.mercury.bl.networkservices.participant.NetworkParticipantServiceImpl;
import com.inttra.mercury.bl.networkservices.providers.ProvidersServiceImpl;
import com.inttra.mercury.bl.networkservices.providers.model.ProviderInvocation;
import com.inttra.mercury.bl.persistence.EblProviderDocumentDao;
import com.inttra.mercury.bl.persistence.S3BucketManager;
import com.inttra.mercury.bl.resources.dto.wavebl.TitleDocumentSummaryADto;
import com.inttra.mercury.bl.service.RSA;
import com.inttra.mercury.config.ServiceDefinition;
import lombok.extern.slf4j.Slf4j;
import org.junit.Test;

import jakarta.ws.rs.NotFoundException;
import java.security.interfaces.RSAPrivateKey;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@Slf4j
public class WaveblDocumentServiceTest {

    @Test
    public void testGenerateActionPageUrl() throws Exception {
        // setup
        EblProviderDocumentDao eblProviderDocumentDao = mock(EblProviderDocumentDao.class);
        ServiceDefinition serviceDefinition = new ServiceDefinition();
        serviceDefinition.setUri("/DOMAIN/provideruri?token=");
        RSA rsa = new RSA();
        RSAPrivateKey privateKey = rsa.getPrivateKey();
        serviceDefinition.setClientSecret(new String(Base64.encode(privateKey.getEncoded())));

        S3BucketManager s3BucketManager = mock(S3BucketManager.class);
        when(eblProviderDocumentDao.findOne(EblDocument.builder().hashKey("abc-def").build()))
                .thenReturn(Optional.of(EblDocument.builder()
                        .documentOwnerCompanyId(123)
                        .accessToken("token")
                        .actionUserId("123@inttra.com")
                        .thirdPartyDocumentId("documentId")
                        .hashKey("abc-def").build()));
        ProvidersServiceImpl providersService = mock(ProvidersServiceImpl.class);
        Map<String, String> dynamicAttributes = new HashMap<>();
        dynamicAttributes.put("organizationDomain", "REPLACED_DOMAIN");
        when(providersService.getProviderInvocations(123))
                .thenReturn(List.of(ProviderInvocation.builder()
                                .status("CONNECTED")
                                .dynamicAttributes(dynamicAttributes)
                                .build()));
        NetworkParticipantService networkParticipantService = mock(NetworkParticipantServiceImpl.class);

        // execute
        WaveblDocumentService waveblDocumentService = new WaveblDocumentService(eblProviderDocumentDao, serviceDefinition, s3BucketManager, providersService, networkParticipantService);
        WaveblDocumentService spyWaveblDocumentService = spy(waveblDocumentService);
        when(spyWaveblDocumentService.getCurrentMilliTimestamp()).thenReturn("123");
        String url1 = spyWaveblDocumentService.generateActionPageUrl(123, "123@inttra.com", "abc-def");
        log.info(url1);

        // assert
        String expectedTokenUrl = "/REPLACED_DOMAIN/provideruri?token=eyJ0eXAiOiJKV1QiLCJhbGciOiJSUzUxMiJ9.eyJ0aGlyZFBhcnR5IjoiSU5UVFJBIiwidGhpcmRQYXJ0eUlkIjoiMTIzIiwiZXh0ZXJuYWxVc2VySWQiOiIxMjNAaW50dHJhLmNvbSIsImRvY3VtZW50SWQiOiJkb2N1bWVudElkIiwiYWNjZXNzVG9rZW4iOiJ0b2tlbiIsInRpbWVzdGFtcCI6IjEyMyJ9.AggviC1D-3JZkeya2OPzqfHCyGzxLSItwCqxY4grLIM08DxClr64DQ3dYqiJ_L9e5L2ov-j5VVuF0JdD-Pahgr1UxCZpjnVFkOTVvTM0_jBmOQoqnP0vNOxB1uJponYyEXja_5gCz39blM2Njd2539vgkFEWGzDLOMfiYS7VykjswrmuJC-Sye6OIxS-Ue2Lr4vVAVBXS0vzrSwJDhiCNKkyPsMw7kUGCuRpUjTKu4W7chMC1TA9ri_3_Coj0o4WDjN_fkDVzCnKOJ_py6ICOpFkDG3qxZL0WgROOZY8KaGYIb5u1x6Ue5uNk0Joed7J3np8puk701G0wRlcoLqEjw";
        assert(url1.equals(expectedTokenUrl));

        // execute and return a different timestamp
        when(spyWaveblDocumentService.getCurrentMilliTimestamp()).thenReturn("456");
        String url2 = spyWaveblDocumentService.generateActionPageUrl(123, "123@inttra.com", "abc-def");
        log.info(url2);

        // assert not equal
        assert(!url2.equals(expectedTokenUrl));
    }

    @Test
    public void testGenerateActionPageUrlNotFound() {
        // setup
        EblProviderDocumentDao eblProviderDocumentDao = mock(EblProviderDocumentDao.class);
        ServiceDefinition serviceDefinition = new ServiceDefinition();
        serviceDefinition.setUri("/provideruri?token=");
        S3BucketManager s3BucketManager = mock(S3BucketManager.class);
        when(eblProviderDocumentDao.findOne(EblDocument.builder().hashKey("abc-def").build()))
                .thenReturn(Optional.of(EblDocument.builder()
                        .documentOwnerCompanyId(234)
                        .accessToken("token")
                        .actionUserId("123@inttra.com")
                        .thirdPartyDocumentId("documentId")
                        .hashKey("abc-def").build()));
        ProvidersServiceImpl providersService = mock(ProvidersServiceImpl.class);
        Map<String, String> dynamicAttributes = new HashMap<>();
        dynamicAttributes.put("organizationDomain", "waveblDomain");
        when(providersService.getProviderInvocations(123))
                .thenReturn(List.of(ProviderInvocation.builder()
                        .status("CONNECTED")
                        .dynamicAttributes(dynamicAttributes)
                        .build()));
        NetworkParticipantService networkParticipantService = mock(NetworkParticipantServiceImpl.class);


        // execute
        WaveblDocumentService waveblDocumentService = new WaveblDocumentService(eblProviderDocumentDao, serviceDefinition, s3BucketManager, providersService, networkParticipantService);
        boolean thrown = false;
        try {
            String url = waveblDocumentService.generateActionPageUrl(123, "123@inttra.com", "abc-def");
            log.info(url);
        } catch (NotFoundException e) {
            thrown = true;
            assert (e.getMessage().equals("Not matching record found for company 123 and key abc-def"));
        }
        assert(thrown);
    }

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
        ProvidersServiceImpl providersService = mock(ProvidersServiceImpl.class);
        Map<String, String> dynamicAttributes = new HashMap<>();
        dynamicAttributes.put("organizationDomain", "waveblDomain");
        when(providersService.getProviderInvocations(123))
                .thenReturn(List.of(ProviderInvocation.builder()
                        .status("CONNECTED")
                        .dynamicAttributes(dynamicAttributes)
                        .build()));
        NetworkParticipantService networkParticipantService = mock(NetworkParticipantServiceImpl.class);

        // execute
        WaveblDocumentService waveblDocumentService = new WaveblDocumentService(eblProviderDocumentDaoMock, serviceDefinition, s3BucketManagerMock, providersService, networkParticipantService);
        EblDocument eblDocument = waveblDocumentService.saveOutgoingDocument(titleDocumentSummaryADto, audit);
        log.info("EBL saved with hashkey value: " + eblDocument.getHashKey());

        // assert - only hashkey2 being updated
        verify(eblProviderDocumentDaoMock, times(1)).findUnderPossessionByEblNumberAndInttraCompanyId("eblNumber", 123);
        verify(eblProviderDocumentDaoMock, times(1))
                .update(EblDocument.builder()
                            .hashKey("hashkey2")
                            .currentStatus(DocumentStatus.OUT_OF_POSSESSION)
                            .build());
        verify(s3BucketManagerMock, times(1)).saveEblDocument(any());
    }

}
