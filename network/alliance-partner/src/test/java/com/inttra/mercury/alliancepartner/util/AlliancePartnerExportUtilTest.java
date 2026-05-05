package com.inttra.mercury.alliancepartner.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.Arrays;
import java.util.List;

import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;

import com.inttra.mercury.alliancepartner.model.AlliancePartner;
import com.inttra.mercury.alliancepartner.model.AlliancePartnerType;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;

class AlliancePartnerExportUtilTest {

    @Test
    void buildExportWorkbook_createsSheetWithValidHeaders() {
        Workbook workbook = new XSSFWorkbook();
        List<AlliancePartner> partners = Arrays.asList();

        AlliancePartnerExportUtil.buildExportWorkbook(workbook, partners);

        Sheet sheet = workbook.getSheetAt(0);
        assertNotNull(sheet);
        assertEquals("Alliance Partners", sheet.getSheetName());
        
        Row headerRow = sheet.getRow(0);
        assertNotNull(headerRow);
        assertEquals("alliancePartnerKey*", headerRow.getCell(0).getStringCellValue());
        assertEquals("partnerInttraCompanyId*", headerRow.getCell(1).getStringCellValue());
        assertEquals("partnerName", headerRow.getCell(2).getStringCellValue());
        assertEquals("partnerType*", headerRow.getCell(3).getStringCellValue());
        assertEquals("associatedCompanyId*", headerRow.getCell(4).getStringCellValue());
        assertEquals("associatedCompanyName", headerRow.getCell(5).getStringCellValue());
        assertEquals("alliancePartnerId", headerRow.getCell(6).getStringCellValue());
    }

    @Test
    void buildExportWorkbook_addsSinglePartnerRow() {
        Workbook workbook = new XSSFWorkbook();
        
        AlliancePartner partner = new AlliancePartner();
        partner.setId(1);
        partner.setAlliancePartnerType(AlliancePartnerType.RESELLER.getValue());
        NetworkParticipant networkParticipant = new NetworkParticipant();
        networkParticipant.setInttraCompanyId(500123);
        networkParticipant.setName("Test Partner");
        partner.setNetworkParticipant(networkParticipant);
        partner.setAssociatedNetworkParticipants(Arrays.asList());

        AlliancePartnerExportUtil.buildExportWorkbook(workbook, Arrays.asList(partner));

        Sheet sheet = workbook.getSheetAt(0);
        Row partnerRow = sheet.getRow(1);
        assertNotNull(partnerRow);
        assertEquals("AP-001", partnerRow.getCell(0).getStringCellValue());
        assertEquals("500123", partnerRow.getCell(1).getStringCellValue());
        assertEquals("Test Partner", partnerRow.getCell(2).getStringCellValue());
        assertEquals("Reseller", partnerRow.getCell(3).getStringCellValue());
        assertEquals("1", partnerRow.getCell(6).getStringCellValue());
    }

    @Test
    void buildExportWorkbook_addsAssociatedCompanyRows() {
        Workbook workbook = new XSSFWorkbook();
        
        AlliancePartner partner = new AlliancePartner();
        partner.setId(1);
        partner.setAlliancePartnerType(AlliancePartnerType.RESELLER.getValue());
        NetworkParticipant networkParticipant = new NetworkParticipant();
        networkParticipant.setInttraCompanyId(500123);
        networkParticipant.setName("Test Partner");
        partner.setNetworkParticipant(networkParticipant);

        NetworkParticipant associated1 = new NetworkParticipant();
        associated1.setInttraCompanyId(600901);
        associated1.setName("Associated 1");
        
        NetworkParticipant associated2 = new NetworkParticipant();
        associated2.setInttraCompanyId(600902);
        associated2.setName("Associated 2");
        
        partner.setAssociatedNetworkParticipants(Arrays.asList(associated1, associated2));

        AlliancePartnerExportUtil.buildExportWorkbook(workbook, Arrays.asList(partner));

        Sheet sheet = workbook.getSheetAt(0);
        Row row2 = sheet.getRow(2);
        assertNotNull(row2);
        assertEquals("AP-001", row2.getCell(0).getStringCellValue());
        assertEquals("600901", row2.getCell(4).getStringCellValue());
        assertEquals("Associated 1", row2.getCell(5).getStringCellValue());
        assertNull(row2.getCell(6));

        Row row3 = sheet.getRow(3);
        assertNotNull(row3);
        assertEquals("AP-001", row3.getCell(0).getStringCellValue());
        assertEquals("600902", row3.getCell(4).getStringCellValue());
        assertEquals("Associated 2", row3.getCell(5).getStringCellValue());
        assertNull(row3.getCell(6));
    }

    @Test
    void buildExportWorkbook_withNullNetworkParticipant() {
        Workbook workbook = new XSSFWorkbook();
        
        AlliancePartner partner = new AlliancePartner();
        partner.setId(1);
        partner.setAlliancePartnerType(AlliancePartnerType.RESELLER.getValue());
        partner.setNetworkParticipant(null);
        partner.setAssociatedNetworkParticipants(Arrays.asList());

        AlliancePartnerExportUtil.buildExportWorkbook(workbook, Arrays.asList(partner));

        Sheet sheet = workbook.getSheetAt(0);
        Row partnerRow = sheet.getRow(1);
        assertNotNull(partnerRow);
        assertEquals("AP-001", partnerRow.getCell(0).getStringCellValue());
        assertEquals("1", partnerRow.getCell(6).getStringCellValue());
    }

    @Test
    void buildExportWorkbook_withNullAssociatedNetworkParticipants() {
        Workbook workbook = new XSSFWorkbook();
        
        AlliancePartner partner = new AlliancePartner();
        partner.setId(1);
        partner.setAlliancePartnerType(AlliancePartnerType.RESELLER.getValue());
        NetworkParticipant networkParticipant = new NetworkParticipant();
        networkParticipant.setInttraCompanyId(500123);
        networkParticipant.setName("Test Partner");
        partner.setNetworkParticipant(networkParticipant);
        partner.setAssociatedNetworkParticipants(null);

        AlliancePartnerExportUtil.buildExportWorkbook(workbook, Arrays.asList(partner));

        Sheet sheet = workbook.getSheetAt(0);
        Row partnerRow = sheet.getRow(1);
        assertNotNull(partnerRow);
        assertEquals("AP-001", partnerRow.getCell(0).getStringCellValue());
        assertEquals("1", partnerRow.getCell(6).getStringCellValue());
    }

    @Test
    void buildExportWorkbook_withMultiplePartners() {
        Workbook workbook = new XSSFWorkbook();
        
        AlliancePartner partner1 = new AlliancePartner();
        partner1.setId(1);
        partner1.setAlliancePartnerType(AlliancePartnerType.RESELLER.getValue());
        NetworkParticipant np1 = new NetworkParticipant();
        np1.setInttraCompanyId(500123);
        np1.setName("Partner 1");
        partner1.setNetworkParticipant(np1);
        partner1.setAssociatedNetworkParticipants(Arrays.asList());

        AlliancePartner partner2 = new AlliancePartner();
        partner2.setId(2);
        partner2.setAlliancePartnerType(AlliancePartnerType.INTERMEDIARY.getValue());
        NetworkParticipant np2 = new NetworkParticipant();
        np2.setInttraCompanyId(500124);
        np2.setName("Partner 2");
        partner2.setNetworkParticipant(np2);
        partner2.setAssociatedNetworkParticipants(Arrays.asList());

        AlliancePartnerExportUtil.buildExportWorkbook(workbook, Arrays.asList(partner1, partner2));

        Sheet sheet = workbook.getSheetAt(0);
        Row row1 = sheet.getRow(1);
        assertEquals("AP-001", row1.getCell(0).getStringCellValue());
        assertEquals("500123", row1.getCell(1).getStringCellValue());
        assertEquals("1", row1.getCell(6).getStringCellValue());

        Row row2 = sheet.getRow(2);
        assertEquals("AP-002", row2.getCell(0).getStringCellValue());
        assertEquals("500124", row2.getCell(1).getStringCellValue());
        assertEquals("2", row2.getCell(6).getStringCellValue());
    }
}
