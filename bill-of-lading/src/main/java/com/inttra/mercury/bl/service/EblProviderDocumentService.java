package com.inttra.mercury.bl.service;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.bl.model.DocumentDirection;
import com.inttra.mercury.bl.model.DocumentStatus;
import com.inttra.mercury.bl.model.DocumentType;
import com.inttra.mercury.bl.model.EblDocument;
import com.inttra.mercury.bl.persistence.EblProviderDocumentDao;
import com.inttra.mercury.bl.resources.dto.wavebl.TitleDocumentSummaryADto;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.BadRequestException;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Optional;
import java.util.TimeZone;
import java.util.stream.Collectors;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

@Slf4j
public class EblProviderDocumentService {

    private final EblProviderDocumentDao eblProviderDocumentDao;

    @Inject
    public EblProviderDocumentService(EblProviderDocumentDao eblProviderDocumentDao) {
        this.eblProviderDocumentDao = eblProviderDocumentDao;
    }

    public void saveIncomingDocument(TitleDocumentSummaryADto titleDocumentSummaryADto) {
        log.info("Saving incoming document for {}", titleDocumentSummaryADto.getThirdPartyId());
        validateDocument(titleDocumentSummaryADto);
        EblDocument eblDocument = mapToEblDocument(titleDocumentSummaryADto, DocumentDirection.INCOMING);
        eblProviderDocumentDao.save(eblDocument);
    }

    public void saveOutgoingDocument(TitleDocumentSummaryADto titleDocumentSummaryADto) {
        log.info("Saving outgoing document for {}", titleDocumentSummaryADto.getThirdPartyId());
        validateDocument(titleDocumentSummaryADto);
        EblDocument eblDocument = mapToEblDocument(titleDocumentSummaryADto, DocumentDirection.OUTGOING);
        inactivateDocumentStatus(eblDocument.getEblNumber(), eblDocument.getDocumentOwnerCompanyId());
        eblProviderDocumentDao.save(eblDocument);
    }

    private EblDocument mapToEblDocument(TitleDocumentSummaryADto titleDocumentSummaryADto, DocumentDirection documentDirection) {
        EblDocument eblDocument = new EblDocument();
        int inttraCompanyId = titleDocumentSummaryADto.getThirdPartyId();
        eblDocument.setFromCompany(titleDocumentSummaryADto.getFrom());
        eblDocument.setDocumentOwnerCompanyId(inttraCompanyId);
        eblDocument.setEblNumber(titleDocumentSummaryADto.getEblNumber());
        eblDocument.setShipperName(titleDocumentSummaryADto.getShipperName());
        eblDocument.setConsigneeName(titleDocumentSummaryADto.getConsigneeName());
        eblDocument.setAccessToken(titleDocumentSummaryADto.getAccessToken());
        eblDocument.setDocumentId(titleDocumentSummaryADto.getDocumentId());
        // to local date time
        Instant actionDateTimeInstant = Instant.ofEpochMilli(titleDocumentSummaryADto.getTimestamp());
        LocalDateTime actionDateTime = LocalDateTime.ofInstant(actionDateTimeInstant, TimeZone.getTimeZone("UTC").toZoneId());
        eblDocument.setActionDateTime(actionDateTime);
        eblDocument.setDocumentType(DocumentType.BASE_64_COMPRESSED_PDF);
        eblDocument.setDocumentDirection(documentDirection);
        if (documentDirection == DocumentDirection.OUTGOING) {
            eblDocument.setCurrentStatus(DocumentStatus.OUT_OF_POSSESSION);
        } else {
            eblDocument.setCurrentStatus(DocumentStatus.UNDER_POSSESSION);
        }
        eblDocument.setStatus(titleDocumentSummaryADto.getStatus());
        try {
            byte[] base64EncodedDocument = eblDocument.getDocument();
            log.info("Size before compression : {}", base64EncodedDocument.length);
            byte[] base64ZippedBytes = zipBytes(titleDocumentSummaryADto.getDocumentId() + ".pdf", base64EncodedDocument);
            eblDocument.setDocument(base64ZippedBytes);
            log.info("Size after compression : {}", base64ZippedBytes.length);
        } catch (IOException e) {
            log.warn("Not able to zip file: " + e.getMessage(), e);
            throw new RuntimeException(e);
        }
        return eblDocument;
    }

    private void validateDocument(TitleDocumentSummaryADto titleDocumentSummaryADto) {
        byte[] base64EncodedDocument = titleDocumentSummaryADto.getDocument();
        if (base64EncodedDocument == null && base64EncodedDocument.length == 0) {
            throw new BadRequestException("Document is empty");
        }
        if (titleDocumentSummaryADto.getThirdPartyId() == null) {
            throw new BadRequestException("Inttra Company Id is empty");
        }
        if (Strings.isNullOrEmpty(titleDocumentSummaryADto.getDocumentId())) {
            throw new BadRequestException("Document Id is empty");
        }
        if (Strings.isNullOrEmpty(titleDocumentSummaryADto.getEblNumber())) {
            throw new BadRequestException("EBL Number is empty");
        }
        if (titleDocumentSummaryADto.getTimestamp() == null) {
            throw new BadRequestException("Processing timestamp is empty");
        }
    }

    private byte[] zipBytes(String filename, byte[] input) throws IOException {
        try (
            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
            ZipOutputStream zipOutputStream = new ZipOutputStream(byteArrayOutputStream
        )) {
            ZipEntry entry = new ZipEntry(filename);
            entry.setSize(input.length);
            zipOutputStream.putNextEntry(entry);
            zipOutputStream.write(input);
            zipOutputStream.closeEntry();
            return byteArrayOutputStream.toByteArray();
        }
    }

    /**
     * TODO: update current status for previous documents update current status to OUT_OF_POSSESSION
     */
    private void inactivateDocumentStatus(String eblNumber, int inttraCompanyId) {
        List<EblDocument> eblDocuments = new ArrayList<>();
        eblDocuments = eblDocuments.stream()
                .filter(d -> d.getCurrentStatus() == DocumentStatus.UNDER_POSSESSION)
                .peek(d -> d.setCurrentStatus(DocumentStatus.OUT_OF_POSSESSION))
                .collect(Collectors.toList());
        eblProviderDocumentDao.save(eblDocuments);
    }


    public List<EblDocument> getAllEblDocumentSummery() {
        List<EblDocument> eblDocuments = eblProviderDocumentDao.getAllDocumentsSummery();
        // Should exclude bytes to reduce loads
        if (!eblDocuments.isEmpty() && eblDocuments.get(0).getDocument() == null) {
            throw new IllegalStateException("Should exclude document bytes to reduce loads!");
        }
        return eblProviderDocumentDao.getAllDocumentsSummery();
    }

    public List<EblDocument> getAllActiveEblDocument() {
        // TODO: get all document with UNDER_POSSESSION status
        return eblProviderDocumentDao.getAllDocumentsSummery();
    }

    public Optional<EblDocument> loadEblDocumentFile(String key) {
        EblDocument hashKey = new EblDocument();
        hashKey.setHashKey(key);
        // TODO : unzip bytes
        return eblProviderDocumentDao.findOne(hashKey);
    }

    private void fromEncodedBytesToFile(byte[] encodedBytes) throws IOException {
        byte[] decodedBytes = Base64.getDecoder().decode(encodedBytes);
        File f2 = new File("./out.pdf");
        FileOutputStream fos = new FileOutputStream(f2);
        fos.write(decodedBytes);
        fos.flush();
        fos.close();
    }
}
