package com.inttra.mercury.alliancepartner.util;

import com.inttra.mercury.alliancepartner.model.AlliancePartner;
import com.inttra.mercury.alliancepartner.model.AlliancePartnerImportStatus;
import com.inttra.mercury.alliancepartner.model.AlliancePartnerStagingDetail;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import jakarta.ws.rs.core.StreamingOutput;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

class AlliancePartnerImportResultUtilTest {

    @Test
    void buildResultWorkbook_writesAlliancePartnerIdOnlyInMainRow() throws Exception {
        AlliancePartner alliancePartner = new AlliancePartner();
        alliancePartner.setId(123);
        alliancePartner.setAlliancePartnerType("Reseller");

        NetworkParticipant mainCompany = new NetworkParticipant();
        mainCompany.setInttraCompanyId(500123);
        mainCompany.setName("Main Partner");
        alliancePartner.setNetworkParticipant(mainCompany);

        NetworkParticipant associated = new NetworkParticipant();
        associated.setInttraCompanyId(600901);
        associated.setName("Associated Partner");
        alliancePartner.setAssociatedNetworkParticipants(Arrays.asList(associated));

        AlliancePartnerStagingDetail detail = AlliancePartnerStagingDetail.builder()
            .apRowId("AP-123")
                .alliancePartner(alliancePartner)
                .importStatus(AlliancePartnerImportStatus.SUCCESS)
                .build();

        Workbook workbook = buildWorkbook(Arrays.asList(detail));
        Sheet sheet = workbook.getSheetAt(0);

        Row header = sheet.getRow(0);
        assertEquals("alliancePartnerId", header.getCell(6).getStringCellValue());
        assertEquals("ImportStatus", header.getCell(7).getStringCellValue());
        assertEquals("ValidationMessage", header.getCell(8).getStringCellValue());

        Row mainRow = sheet.getRow(1);
        assertEquals("AP-123", mainRow.getCell(0).getStringCellValue());
        assertEquals("123", mainRow.getCell(6).getStringCellValue());
        assertEquals("SUCCESS", mainRow.getCell(7).getStringCellValue());

        Row associatedRow = sheet.getRow(2);
        assertNotNull(associatedRow);
        assertEquals("AP-123", associatedRow.getCell(0).getStringCellValue());
        assertNull(associatedRow.getCell(6));
        assertNull(associatedRow.getCell(7));
        assertNull(associatedRow.getCell(8));
    }

    @Test
    void buildResultWorkbook_keepsAlliancePartnerIdBlankWhenInputDidNotContainIt() throws Exception {
        AlliancePartner alliancePartner = new AlliancePartner();
        alliancePartner.setId(null);
        alliancePartner.setAlliancePartnerType("Intermediary");
        alliancePartner.setAssociatedNetworkParticipants(List.of());

        NetworkParticipant mainCompany = new NetworkParticipant();
        mainCompany.setInttraCompanyId(500124);
        mainCompany.setName("Main Partner");
        alliancePartner.setNetworkParticipant(mainCompany);

        AlliancePartnerStagingDetail detail = AlliancePartnerStagingDetail.builder()
            .apRowId("AP-001")
                .alliancePartner(alliancePartner)
                .importStatus(AlliancePartnerImportStatus.FAILED)
                .importStatusReason("Validation error")
                .build();

        Workbook workbook = buildWorkbook(Arrays.asList(detail));
        Sheet sheet = workbook.getSheetAt(0);

        Row mainRow = sheet.getRow(1);
        assertNotNull(mainRow);
        assertEquals("AP-001", mainRow.getCell(0).getStringCellValue());
        assertNull(mainRow.getCell(6));
        assertEquals("FAILED", mainRow.getCell(7).getStringCellValue());
        assertEquals("Validation error", mainRow.getCell(8).getStringCellValue());
    }

    private Workbook buildWorkbook(List<AlliancePartnerStagingDetail> stagingDetails) throws Exception {
        StreamingOutput streamingOutput = AlliancePartnerImportResultUtil.buildResultWorkbook(stagingDetails);
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        streamingOutput.write(outputStream);
        return new XSSFWorkbook(new ByteArrayInputStream(outputStream.toByteArray()));
    }
}
