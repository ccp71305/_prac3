package com.inttra.mercury.alliancepartner.util;

import com.inttra.mercury.alliancepartner.model.AlliancePartner;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.FileOutputStream;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AlliancePartnerImportUtilTest {

    private File writeWorkbook(Path tempDir, String[][] rows) throws Exception {
        File file = tempDir.resolve("import-" + System.nanoTime() + ".xlsx").toFile();
        try (XSSFWorkbook workbook = new XSSFWorkbook();
                FileOutputStream out = new FileOutputStream(file)) {
            Sheet sheet = workbook.createSheet("Alliance Partners");
            for (int r = 0; r < rows.length; r++) {
                Row row = sheet.createRow(r);
                String[] cells = rows[r];
                for (int c = 0; c < cells.length; c++) {
                    if (cells[c] != null) {
                        row.createCell(c).setCellValue(cells[c]);
                    }
                }
            }
            workbook.write(out);
        }
        return file;
    }

    @Test
    void parseWorkbook_throwsWhenSheetMissing(@TempDir Path tempDir) throws Exception {
        File file = tempDir.resolve("no-sheet.xlsx").toFile();
        try (XSSFWorkbook workbook = new XSSFWorkbook();
                FileOutputStream out = new FileOutputStream(file)) {
            workbook.createSheet("Other");
            workbook.write(out);
        }

        assertThrows(IllegalArgumentException.class, () -> AlliancePartnerImportUtil.parseWorkbook(file));
    }

    @Test
    void parseWorkbook_returnsEmptyWhenOnlyHeader(@TempDir Path tempDir) throws Exception {
        String[][] rows = {
                {"alliancePartnerKey*", "partnerInttraCompanyId*", "partnerName", "partnerType*",
                        "associatedCompanyId*", "associatedCompanyName", "alliancePartnerId"}
        };
        File file = writeWorkbook(tempDir, rows);

        List<AlliancePartner> partners = AlliancePartnerImportUtil.parseWorkbook(file);

        assertTrue(partners.isEmpty());
    }

    @Test
    void parseWorkbook_parsesPartnerWithNamesAndIds(@TempDir Path tempDir) throws Exception {
        String[][] rows = {
                {"alliancePartnerKey*", "partnerInttraCompanyId*", "partnerName", "partnerType*",
                        "associatedCompanyId*", "associatedCompanyName", "alliancePartnerId"},
                {"AP-001", "111", "Partner One", "Reseller", "222", "Associated A", "55"},
                {"AP-001", null, null, null, "333", "Associated B", null}
        };
        File file = writeWorkbook(tempDir, rows);

        List<AlliancePartner> partners = AlliancePartnerImportUtil.parseWorkbook(file);

        assertEquals(1, partners.size());
        AlliancePartner partner = partners.get(0);
        assertEquals(55, partner.getId());
        assertEquals("Reseller", partner.getAlliancePartnerType());
        NetworkParticipant networkParticipant = partner.getNetworkParticipant();
        assertNotNull(networkParticipant);
        assertEquals(111, networkParticipant.getInttraCompanyId());
        assertEquals("Partner One", networkParticipant.getName());

        List<NetworkParticipant> associated = partner.getAssociatedNetworkParticipants();
        assertEquals(2, associated.size());
        assertEquals(222, associated.get(0).getInttraCompanyId());
        assertEquals("Associated A", associated.get(0).getName());
        assertEquals(333, associated.get(1).getInttraCompanyId());
        assertEquals("Associated B", associated.get(1).getName());
    }

    @Test
    void parseWorkbook_groupsRowsBySameAlliancePartnerKey(@TempDir Path tempDir) throws Exception {
        String[][] rows = {
                {"alliancePartnerKey*", "partnerInttraCompanyId*", "partnerName", "partnerType*",
                        "associatedCompanyId*", "associatedCompanyName", "alliancePartnerId"},
                {"AP-001", "111", null, "Reseller", "222", null, null},
                {"AP-002", "444", null, "Intermediary", "555", null, null}
        };
        File file = writeWorkbook(tempDir, rows);

        List<AlliancePartner> partners = AlliancePartnerImportUtil.parseWorkbook(file);

        assertEquals(2, partners.size());
        assertEquals(111, partners.get(0).getNetworkParticipant().getInttraCompanyId());
        assertEquals(444, partners.get(1).getNetworkParticipant().getInttraCompanyId());
    }

    @Test
    void parseWorkbook_skipsRowsWithoutKey(@TempDir Path tempDir) throws Exception {
        String[][] rows = {
                {"alliancePartnerKey*", "partnerInttraCompanyId*", "partnerName", "partnerType*",
                        "associatedCompanyId*", "associatedCompanyName", "alliancePartnerId"},
                {null, "111", null, "Reseller", null, null, null},
                {"AP-001", "222", null, "Reseller", null, null, null}
        };
        File file = writeWorkbook(tempDir, rows);

        List<AlliancePartner> partners = AlliancePartnerImportUtil.parseWorkbook(file);

        assertEquals(1, partners.size());
        assertEquals(222, partners.get(0).getNetworkParticipant().getInttraCompanyId());
    }

    @Test
    void parseWorkbook_handlesNonNumericIdsAsNull(@TempDir Path tempDir) throws Exception {
        String[][] rows = {
                {"alliancePartnerKey*", "partnerInttraCompanyId*", "partnerName", "partnerType*",
                        "associatedCompanyId*", "associatedCompanyName", "alliancePartnerId"},
                {"AP-001", "abc", "Partner", "Reseller", "xyz", "Assoc", "notAnInt"}
        };
        File file = writeWorkbook(tempDir, rows);

        List<AlliancePartner> partners = AlliancePartnerImportUtil.parseWorkbook(file);

        assertEquals(1, partners.size());
        AlliancePartner partner = partners.get(0);
        assertNull(partner.getId());
        assertNull(partner.getNetworkParticipant().getInttraCompanyId());
        assertEquals("Partner", partner.getNetworkParticipant().getName());
        assertNull(partner.getAssociatedNetworkParticipants().get(0).getInttraCompanyId());
        assertEquals("Assoc", partner.getAssociatedNetworkParticipants().get(0).getName());
    }
}
