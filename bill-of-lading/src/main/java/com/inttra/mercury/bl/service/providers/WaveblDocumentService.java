package com.inttra.mercury.bl.service.providers;

import com.amazonaws.services.dynamodbv2.model.AmazonDynamoDBException;
import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTCreator;
import com.auth0.jwt.algorithms.Algorithm;
import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.bl.model.Audit;
import com.inttra.mercury.bl.model.CompressorType;
import com.inttra.mercury.bl.model.DatastoreType;
import com.inttra.mercury.bl.model.DocumentDirection;
import com.inttra.mercury.bl.model.DocumentStatus;
import com.inttra.mercury.bl.model.DocumentType;
import com.inttra.mercury.bl.model.EblDocument;
import com.inttra.mercury.bl.model.EblProviderCode;
import com.inttra.mercury.bl.model.EncodeType;
import com.inttra.mercury.bl.persistence.EblProviderDocumentDao;
import com.inttra.mercury.bl.resources.dto.wavebl.LightWavePayload;
import com.inttra.mercury.bl.resources.dto.wavebl.TitleDocumentSummaryADto;
import com.inttra.mercury.bl.service.S3BucketManager;
import com.inttra.mercury.bl.service.RSA;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.util.JsonSupport;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ArrayUtils;

import com.google.inject.name.Named;

import javax.ws.rs.NotFoundException;
import java.security.interfaces.RSAPrivateKey;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.TimeZone;

@Slf4j
@Singleton
public class WaveblDocumentService implements EblProviderDocumentService {

    private final EblProviderDocumentDao eblProviderDocumentDao;
    private final S3BucketManager s3BucketManager;
    private static final RSA rsa = new RSA();
    private final ServiceDefinition waveblServiceDefinition;

    @Inject
    public WaveblDocumentService(EblProviderDocumentDao eblProviderDocumentDao,
                                 @Named("wavebl-action-page") ServiceDefinition waveblServiceDefinition,
                                 S3BucketManager s3BucketManager) {
        this.eblProviderDocumentDao = eblProviderDocumentDao;
        this.waveblServiceDefinition = waveblServiceDefinition;
        this.s3BucketManager = s3BucketManager;
    }

    @Override
    public EblDocument saveIncomingDocument(TitleDocumentSummaryADto titleDocumentSummaryADto, Audit audit) {
        log.info("Saving incoming document for {}", titleDocumentSummaryADto.getThirdPartyId());
        EblDocument eblDocument = mapToEblDocument(titleDocumentSummaryADto, audit, DocumentDirection.INCOMING);
        return saveEblDocument(eblDocument);
    }

    @Override
    public EblDocument saveOutgoingDocument(TitleDocumentSummaryADto titleDocumentSummaryADto, Audit audit) {
        log.info("Saving outgoing document for {}", titleDocumentSummaryADto.getThirdPartyId());
        EblDocument eblDocument = mapToEblDocument(titleDocumentSummaryADto, audit, DocumentDirection.OUTGOING);
        inactivateDocumentStatus(eblDocument.getEblNumber(), eblDocument.getDocumentOwnerCompanyId());
        return saveEblDocument(eblDocument);
    }

    @Override
    public String generateActionPageUrl(int inttraCompanyId, String inttraUserId, String key) {
        return eblProviderDocumentDao.findOne(EblDocument.builder().hashKey(key).build())
                .filter(d -> inttraCompanyId == d.getDocumentOwnerCompanyId())
                .map(d -> LightWavePayload.builder()
                        .thirdParty("INTTRA")
                        .accessToken(d.getAccessToken())
                        .thirdPartyId(String.valueOf(d.getDocumentOwnerCompanyId()))
                        .externalUserId(inttraUserId)
                        .documentId(d.getThirdPartyDocumentId())
                        .timestamp(String.valueOf(System.currentTimeMillis()))
                        .build())
                .map(this::generateLightWaveToken)
                .map(t -> waveblServiceDefinition.getUri() + t)
                .orElseThrow(() -> new NotFoundException("Not matching record found for company " + inttraCompanyId + " and key " + key));
    }

    private EblDocument saveEblDocument(EblDocument eblDocument) {
        try {
            return eblProviderDocumentDao.save(eblDocument);
        // TODO : remove this
        } catch (AmazonDynamoDBException e) {
            log.error("File size is too big", e);
            eblDocument.setDocument(null);
            return eblProviderDocumentDao.save(eblDocument);
        }
    }

    private EblDocument mapToEblDocument(TitleDocumentSummaryADto titleDocumentSummaryADto, Audit audit, DocumentDirection documentDirection) {
        EblDocument eblDocument = new EblDocument();
        int inttraCompanyId = titleDocumentSummaryADto.getThirdPartyId();
        // common fields
        eblDocument.setEblProviderCode(EblProviderCode.WAVE_BL);
        eblDocument.setFromCompany(titleDocumentSummaryADto.getFrom());
        eblDocument.setToCompany(titleDocumentSummaryADto.getTo());
        eblDocument.setUserId(titleDocumentSummaryADto.getExternalUserId());
        eblDocument.setDocumentOwnerCompanyId(inttraCompanyId);
        eblDocument.setEblNumber(titleDocumentSummaryADto.getEblNumber());
        String shipperName = titleDocumentSummaryADto.getShipperName();
        eblDocument.setShipperName(shipperName);
        String consigneeName = titleDocumentSummaryADto.getConsigneeName();
        eblDocument.setConsigneeName(consigneeName);
        String issuerName = titleDocumentSummaryADto.getIssuerName();
        eblDocument.setIssuerName(issuerName);
        if (!Strings.isNullOrEmpty(issuerName) && !issuerName.equals(shipperName) && !issuerName.equals(consigneeName)) {
            eblDocument.setCarrierName(titleDocumentSummaryADto.getIssuerName());
        }
        eblDocument.setTitleHolderName(titleDocumentSummaryADto.getTitleHolderName());
        eblDocument.setAccessToken(titleDocumentSummaryADto.getAccessToken());
        Instant actionDateTimeInstant = Instant.ofEpochMilli(titleDocumentSummaryADto.getTimestamp());
        OffsetDateTime actionDateTime = OffsetDateTime.ofInstant(actionDateTimeInstant, TimeZone.getTimeZone("UTC").toZoneId());
        eblDocument.setActionDateTime(actionDateTime);
        eblDocument.setAudit(audit);

        // references
        eblDocument.setShipmentReference(titleDocumentSummaryADto.getShipmentReference());
        eblDocument.setShippersReference(titleDocumentSummaryADto.getShippersReference());

        // status fields
        if (documentDirection == DocumentDirection.OUTGOING) {
            eblDocument.setCurrentStatus(DocumentStatus.OUT_OF_POSSESSION);
        } else {
            eblDocument.setCurrentStatus(DocumentStatus.UNDER_POSSESSION);
        }
        eblDocument.setThirdPartyStatus(titleDocumentSummaryADto.getStatus());

        // document related fields
        eblDocument.setThirdPartyDocumentId(titleDocumentSummaryADto.getDocumentId());
        eblDocument.setCompressorType(CompressorType.NONE);
        eblDocument.setDocumentDirection(documentDirection);
        eblDocument.setEncodeType(EncodeType.BASE_64);

        // TODO: check with wave bl how to get DocumentType
        byte[] documentBytes = null;
        if (ArrayUtils.isEmpty(titleDocumentSummaryADto.getDocument())) {
            documentBytes = titleDocumentSummaryADto.getDocumentMachineData();
            eblDocument.setDocumentSize(titleDocumentSummaryADto.getDocumentMachineData().length);
            eblDocument.setDocumentType(DocumentType.JSON);
        } else {
            documentBytes = titleDocumentSummaryADto.getDocument();
            eblDocument.setDocumentSize(titleDocumentSummaryADto.getDocument().length);
            eblDocument.setDocumentType(DocumentType.PDF);
        }
        eblDocument.setDatastoreType(DatastoreType.S3);
        if (DatastoreType.S3 == eblDocument.getDatastoreType()) {
            String location = s3BucketManager.saveEblDocumentIntoS3(EblProviderCode.WAVE_BL, eblDocument.getDocumentOwnerCompanyId(), documentBytes);
            eblDocument.setS3Location(location);
        } else if (DatastoreType.DYNAMODB == eblDocument.getDatastoreType()) {
            eblDocument.setDocument(documentBytes);
        }
        return eblDocument;
    }

    private void inactivateDocumentStatus(String eblNumber, int documentOwnerCompanyId) {
        eblProviderDocumentDao.findUnderPossessionByEblNumberAndInttraCompanyId(eblNumber, documentOwnerCompanyId)
            .forEach(d ->
                eblProviderDocumentDao.update(EblDocument.builder()
                    .hashKey(d.getHashKey())
                    .currentStatus(DocumentStatus.OUT_OF_POSSESSION)
                    .build()));
    }

    private String generateLightWaveToken(LightWavePayload payload) {
        Map<String, Object> jwtHeader = new HashMap<>();
        jwtHeader.put("alg", "RS512");
        jwtHeader.put("typ", "JWT");
        String json = JsonSupport.toJsonString(payload);
        log.debug("JSON: {}", json);

        try {
            RSAPrivateKey rsaPrivateKey = rsa.getPrivateKey();
            JWTCreator.Builder jwtBuilder = JWT.create();
            String jwtToken = jwtBuilder
                    .withHeader(jwtHeader)
                    .withPayload(JsonSupport.fromJson(json, HashMap.class))
                    .sign(Algorithm.RSA512(rsaPrivateKey));
            log.debug("JWT Token : {}", jwtToken);
            return jwtToken;
        } catch (Exception e) {
            throw new RuntimeException("Error when generate token", e);
        }
    }

}
