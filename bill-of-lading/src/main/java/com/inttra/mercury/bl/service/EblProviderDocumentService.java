package com.inttra.mercury.bl.service;

import com.google.inject.Inject;
import com.inttra.mercury.bl.model.DocumentStatus;
import com.inttra.mercury.bl.model.EblDocument;
import com.inttra.mercury.bl.persistence.EblProviderDocumentDao;
import com.inttra.mercury.bl.model.DocumentDirection;
import com.inttra.mercury.bl.resources.dto.wavebl.TitleDocumentSummaryADto;
import lombok.extern.slf4j.Slf4j;
import org.bouncycastle.util.Arrays;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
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

    private EblProviderDocumentDao eblProviderDocumentDao;

    @Inject
    public EblProviderDocumentService(EblProviderDocumentDao eblProviderDocumentDao) {
        this.eblProviderDocumentDao = eblProviderDocumentDao;
    }

    public void saveDocument(TitleDocumentSummaryADto titleDocumentSummaryADto, DocumentDirection documentDirection) {
        int inttraCompanyId = titleDocumentSummaryADto.getThirdPartyId();
        log.info("Saving document for {}", inttraCompanyId);
        EblDocument eblDocument = new EblDocument();
        eblDocument.setFromCompany(titleDocumentSummaryADto.getFrom());
        eblDocument.setInttraCompanyId(inttraCompanyId);
        eblDocument.setEblNumber(titleDocumentSummaryADto.getEblNumber());
        eblDocument.setShipperName(titleDocumentSummaryADto.getShipperName());
        eblDocument.setConsigneeName(titleDocumentSummaryADto.getConsigneeName());
        eblDocument.setAccessToken(titleDocumentSummaryADto.getAccessToken());
        eblDocument.setDocumentId(titleDocumentSummaryADto.getDocumentId());
        // to local date time
        Instant actionDateTimeInstant = Instant.ofEpochMilli(titleDocumentSummaryADto.getTimestamp());
        LocalDateTime actionDateTime = LocalDateTime.ofInstant(actionDateTimeInstant, TimeZone.getTimeZone("UTC").toZoneId());
        eblDocument.setActionDateTime(actionDateTime);
        eblDocument.setStatus(titleDocumentSummaryADto.getStatus());
        try {
            byte[] document = titleDocumentSummaryADto.getDocument();
            if (!Arrays.isNullOrEmpty(document)) {
                log.info("Size before compression : {}", document.length);
                byte[] base64ZippedBytes = zipBytes(titleDocumentSummaryADto.getDocumentId() + ".pdf", document);
                eblDocument.setDocument(base64ZippedBytes);
                log.info("Size after compression : {}", base64ZippedBytes.length);
            } else {
                throw new IllegalArgumentException("Document is empty");
            }
        } catch (IOException e) {
            log.warn("Not able to zip file: " + e.getMessage(), e);
            throw new RuntimeException(e);
        }
        if (documentDirection == DocumentDirection.OUTBOUND) {
            inactivateDocumentStatus(inttraCompanyId);
        }
        eblProviderDocumentDao.save(eblDocument);
    }

    private byte[] zipBytes(String filename, byte[] input) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ZipOutputStream zos = new ZipOutputStream(baos);
        ZipEntry entry = new ZipEntry(filename);
        entry.setSize(input.length);
        zos.putNextEntry(entry);
        zos.write(input);
        zos.closeEntry();
        zos.close();
        return baos.toByteArray();
    }

    private void inactivateDocumentStatus(int inttraCompanyId) {
        // TODO: update current status for previous documents, get by inttra id , update current status to inactive when outgoing
        List<EblDocument> eblDocuments = new ArrayList<>();
        eblDocuments = eblDocuments.stream()
                .filter(d -> d.getCurrentStatus() == DocumentStatus.UNDER_POSSESSION)
                .peek(d -> d.setCurrentStatus(DocumentStatus.OUT_OF_POSSESSION))
                .collect(Collectors.toList());
        eblProviderDocumentDao.save(eblDocuments);
    }


}
