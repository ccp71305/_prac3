package com.inttra.mercury.bl.service.providers;

import com.amazonaws.util.Base64;
import com.fasterxml.jackson.core.type.TypeReference;
import com.inttra.mercury.bl.model.Audit;
import com.inttra.mercury.bl.model.DocumentStatus;
import com.inttra.mercury.bl.model.EblDocument;
import com.inttra.mercury.bl.networkservices.participant.NetworkParticipantService;
import com.inttra.mercury.bl.networkservices.participant.NetworkParticipantServiceImpl;
import com.inttra.mercury.bl.networkservices.participant.model.NetworkParticipant;
import com.inttra.mercury.bl.networkservices.providers.ProvidersServiceImpl;
import com.inttra.mercury.bl.networkservices.providers.model.ProviderInvocation;
import com.inttra.mercury.bl.persistence.EblProviderDocumentDao;
import com.inttra.mercury.bl.persistence.S3BucketManager;
import com.inttra.mercury.bl.resources.dto.wavebl.IdentifyingCodeDto;
import com.inttra.mercury.bl.resources.dto.wavebl.TitleDocumentSummaryADto;
import com.inttra.mercury.bl.resources.dto.wavebl.TitleSignatureDto;
import com.inttra.mercury.bl.service.RSA;
import com.inttra.mercury.bl.service.booking.BookingService;
import com.inttra.mercury.bl.service.booking.model.BookingDetail;
import com.inttra.mercury.bl.service.booking.model.BookingForBillOfLading;
import com.inttra.mercury.bl.service.shippinginstruction.ShippingInstructionService;
import com.inttra.mercury.bl.service.shippinginstruction.model.Reference;
import com.inttra.mercury.bl.service.shippinginstruction.model.ReferenceType;
import com.inttra.mercury.bl.service.shippinginstruction.model.SIDetailForBillOfLading;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.util.JsonSupport;
import com.inttra.mercury.util.ResourceHelper;
import lombok.extern.slf4j.Slf4j;
import org.junit.Test;

import jakarta.ws.rs.NotFoundException;

import java.io.IOException;
import java.security.interfaces.RSAPrivateKey;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Stream;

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
        BookingService bookingService = mock(BookingService.class);

        // execute
        WaveblDocumentService waveblDocumentService = new WaveblDocumentService(eblProviderDocumentDao, serviceDefinition, s3BucketManager, providersService, networkParticipantService, mock(ShippingInstructionService.class), bookingService);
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
        WaveblDocumentService waveblDocumentService =
                new WaveblDocumentService(eblProviderDocumentDao, serviceDefinition, s3BucketManager, providersService, networkParticipantService, mock(ShippingInstructionService.class), mock(BookingService.class));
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
    public void testSaveOutgoing() throws IOException {
        EblProviderDocumentDao eblProviderDocumentDaoMock = mock(EblProviderDocumentDao.class);
        ServiceDefinition serviceDefinition = new ServiceDefinition();
        serviceDefinition.setUri("/provideruri?token=");
        S3BucketManager s3BucketManagerMock = mock(S3BucketManager.class);
        TitleDocumentSummaryADto titleDocumentSummaryADto = getTestPayload();
        System.out.println(JsonSupport.toJson(titleDocumentSummaryADto));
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
        when(networkParticipantService.getByScacCode("CA20")).thenReturn(Optional.of(NetworkParticipant.builder().id(123).inttraCompanyId("802435").build()));

        BookingService bookingService = mock(BookingService.class);
        List<BookingDetail> bookingDetailList = ResourceHelper.getJsonResource("booking/booking4bl.json", new TypeReference<List<BookingDetail>>() {});
        BookingForBillOfLading bookingForBillOfLading = BookingForBillOfLading.builder().bookingDetailList(bookingDetailList).build();
        when(bookingService.getBooking4BillOfLading(any(), any(), any())).thenReturn(Optional.ofNullable(bookingForBillOfLading));

        // execute
        ShippingInstructionService shippingInstructionService = mock(ShippingInstructionService.class);
        when(shippingInstructionService.getSIInfoByBL(123, "eblNumber")).thenReturn(null);
        WaveblDocumentService waveblDocumentService = new WaveblDocumentService(eblProviderDocumentDaoMock, serviceDefinition, s3BucketManagerMock, providersService, networkParticipantService, shippingInstructionService, bookingService);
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

    @Test
    public void testSaveOutgoingWithShippingInstructions() throws IOException {
        EblProviderDocumentDao eblProviderDocumentDaoMock = mock(EblProviderDocumentDao.class);
        ServiceDefinition serviceDefinition = new ServiceDefinition();
        BookingService bookingService = mock(BookingService.class);
        serviceDefinition.setUri("/provideruri?token=");
        S3BucketManager s3BucketManagerMock = mock(S3BucketManager.class);
        TitleDocumentSummaryADto titleDocumentSummaryADto = getTestPayload();
        System.out.println(JsonSupport.toJson(titleDocumentSummaryADto));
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
        when(networkParticipantService.getByScacCode("CA20")).thenReturn(Optional.of(NetworkParticipant.builder().id(123).inttraCompanyId("802435").build()));


        // execute
        ShippingInstructionService shippingInstructionService = mock(ShippingInstructionService.class);
        when(shippingInstructionService.getSIInfoByBL(802435, "eblNumber"))
                .thenReturn(SIDetailForBillOfLading.builder()
                        .originalSiId(123)
                        .siId(123)
                        .shipmentId(UUID.randomUUID().toString())
                        .references(Arrays.asList(
                                Reference.builder().referenceType(ReferenceType.ShipperReferenceNumber.name()).referenceValue("SRNumber").build(),
                                Reference.builder().referenceType(ReferenceType.BookingNumber.name()).referenceValue("BKNumber").build()
                        ))
                        .build());
        WaveblDocumentService waveblDocumentService = new WaveblDocumentService(eblProviderDocumentDaoMock, serviceDefinition, s3BucketManagerMock, providersService, networkParticipantService, shippingInstructionService, bookingService);
        log.info(JsonSupport.toJson(titleDocumentSummaryADto));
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
        verify(shippingInstructionService, times(1)).getSIInfoByBL(802435, "eblNumber");
        verifyNoInteractions(bookingService);
    }

    private byte[] getTestDocument() throws IOException {
        return Base64.encodeAsString(ResourceHelper.getResource("wavebl/TESTDocument.pdf").readAllBytes()).getBytes();
    }

    private TitleDocumentSummaryADto getTestPayload() throws IOException {
        return TitleDocumentSummaryADto.builder()
                .documentId(UUID.randomUUID().toString())
                .thirdPartyId(123)
                .eblNumber("eblNumber")
                .document(getTestDocument())
                .titleSignatures(Stream.of(TitleSignatureDto.builder()
                                .signatoryName("Carrier")
                                .signatureType("ISSUE_RESTRICT")
                                .signatureTime(System.currentTimeMillis()).build())
                        .toArray(TitleSignatureDto[]::new))
                .from("802442")
                .to("802435")
                .issuerName("Carrier")
                .identifyingCodes(Stream.of(IdentifyingCodeDto.builder()
                        .DCSAResponsibleAgencyCode("SCAC")
                        .partyCode("CA20").build()).toArray(IdentifyingCodeDto[]::new))
                .shipperName("Shipper")
                .consigneeName("Consignee")
                .status("RECEIVED_POSSESSION")
                .titleStatus("UNCLAIMED_CONSIGNMENT_TO_CONSIGNEE")
                .accessToken(UUID.randomUUID().toString())
                .timestamp(System.currentTimeMillis())
                .build();
    }
}
