package com.inttra.mercury.bl.service;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.bl.model.Audit;
import com.inttra.mercury.bl.model.DocumentDirection;
import com.inttra.mercury.bl.model.DocumentStatus;
import com.inttra.mercury.bl.model.DocumentType;
import com.inttra.mercury.bl.model.EblDocument;
import com.inttra.mercury.bl.persistence.EblProviderDocumentDao;
import com.inttra.mercury.bl.resources.dto.wavebl.TitleDocumentSummaryADto;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.BadRequestException;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Base64;
import java.util.List;
import java.util.TimeZone;

@Slf4j
@Singleton
public class EblProviderDocumentService {

    public static final int MAX_DAYS_RANGE = 90;
    private final EblProviderDocumentDao eblProviderDocumentDao;
    private static final ByteArrayCompressor byteArrayCompressor = new ByteArrayCompressor();

    @Inject
    public EblProviderDocumentService(EblProviderDocumentDao eblProviderDocumentDao) {
        this.eblProviderDocumentDao = eblProviderDocumentDao;
//        amazonS3 = AmazonS3ClientBuilder.standard()
//                .withClientConfiguration(new ClientConfiguration()
//                .withMaxErrorRetry(5))
//                .build();
    }

    public EblDocument saveIncomingDocument(TitleDocumentSummaryADto titleDocumentSummaryADto, Audit audit) {
        log.info("Saving incoming document for {}", titleDocumentSummaryADto.getThirdPartyId());
        EblDocument eblDocument = mapToEblDocument(titleDocumentSummaryADto, audit, DocumentDirection.INCOMING);
        EblDocument document = eblProviderDocumentDao.save(eblDocument);
//        String id = eblDocument.getHashKey();
//        amazonS3.putObject("inttra-int-s3-eblDocuments-s3archive", id, titleDocumentSummaryADto.getDocument());
//        log.info("wrote content to location: s3://inttra-int-s3-eblDocuments-s3archive/{}", id);
        return document;
    }

    public EblDocument saveOutgoingDocument(TitleDocumentSummaryADto titleDocumentSummaryADto, Audit audit) {
        log.info("Saving outgoing document for {}", titleDocumentSummaryADto.getThirdPartyId());
        EblDocument eblDocument = mapToEblDocument(titleDocumentSummaryADto, audit, DocumentDirection.OUTGOING);
        inactivateDocumentStatus(eblDocument.getEblNumber(), eblDocument.getDocumentOwnerCompanyId());
        return eblProviderDocumentDao.save(eblDocument);
    }

    public List<EblDocument> getEblDocumentSummery(int inttraCompanyId, String fromDate, String toDate, boolean myPossessionOnly) {
        DateTimeFormatter isoFormat = DateTimeFormatter.ISO_DATE_TIME;
        OffsetDateTime fromUTCDate = OffsetDateTime.parse(fromDate + "T00:00:00Z", isoFormat);
        OffsetDateTime toUTCDate = OffsetDateTime.parse(toDate + "T23:59:59Z", isoFormat);
        if (toUTCDate.minusDays(MAX_DAYS_RANGE).isAfter(fromUTCDate)) {
            throw new BadRequestException("Date range is more than 90 days");
        }
        if (myPossessionOnly) {
            return eblProviderDocumentDao.getDocumentsSummery(inttraCompanyId, fromUTCDate, toUTCDate, DocumentStatus.UNDER_POSSESSION);
        } else {
            return eblProviderDocumentDao.getDocumentsSummery(inttraCompanyId, fromUTCDate, toUTCDate, null);
        }
    }

    public EblDocument loadEblDocumentFile(int inttraCompanyId, String key) {
        EblDocument hashKey = new EblDocument();
        hashKey.setHashKey(key);
        return eblProviderDocumentDao.findOne(hashKey)
                .filter(d -> inttraCompanyId == d.getDocumentOwnerCompanyId())
                .map(d -> {
                    byte[] encodedBytes = Base64.getDecoder().decode(d.getDocument());
                    return EblDocument.builder()
                            .hashKey(d.getHashKey())
                            .eblNumber(d.getEblNumber())
                            .documentId(d.getDocumentId())
                            .document(encodedBytes)
                            .build();
                })
                .orElse(null);
    }

    private EblDocument mapToEblDocument(TitleDocumentSummaryADto titleDocumentSummaryADto, Audit audit, DocumentDirection documentDirection) {
        EblDocument eblDocument = new EblDocument();
        int inttraCompanyId = titleDocumentSummaryADto.getThirdPartyId();
        eblDocument.setFromCompany(titleDocumentSummaryADto.getFrom());
        eblDocument.setToCompany(titleDocumentSummaryADto.getTo());
        eblDocument.setUserId(titleDocumentSummaryADto.getExternalUserId());
        eblDocument.setDocumentOwnerCompanyId(inttraCompanyId);
        eblDocument.setEblNumber(titleDocumentSummaryADto.getEblNumber());
        eblDocument.setShipperName(titleDocumentSummaryADto.getShipperName());
        eblDocument.setConsigneeName(titleDocumentSummaryADto.getConsigneeName());
        eblDocument.setAccessToken(titleDocumentSummaryADto.getAccessToken());
        eblDocument.setDocumentId(titleDocumentSummaryADto.getDocumentId());
        Instant actionDateTimeInstant = Instant.ofEpochMilli(titleDocumentSummaryADto.getTimestamp());
        OffsetDateTime actionDateTime = OffsetDateTime.ofInstant(actionDateTimeInstant, TimeZone.getTimeZone("UTC").toZoneId());
        eblDocument.setActionDateTime(actionDateTime);
        eblDocument.setAudit(audit);
        eblDocument.setDocumentType(DocumentType.WAVEBL_BASE_64_COMPRESSED_PDF);
        eblDocument.setDocumentDirection(documentDirection);
        if (documentDirection == DocumentDirection.OUTGOING) {
            eblDocument.setCurrentStatus(DocumentStatus.OUT_OF_POSSESSION);
        } else {
            eblDocument.setCurrentStatus(DocumentStatus.UNDER_POSSESSION);
        }
        eblDocument.setThirdPartyStatus(titleDocumentSummaryADto.getStatus());
        eblDocument.setDocument(titleDocumentSummaryADto.getDocument());
        eblDocument.setDocumentSize(titleDocumentSummaryADto.getDocument().length);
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

}
