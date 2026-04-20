package com.inttra.mercury.commercialentity.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Date;
import java.util.List;

import org.apache.poi.ss.usermodel.FormulaEvaluator;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.inttra.mercury.commercialentity.model.CommercialEntity;
import com.inttra.mercury.commercialentity.model.CommercialEntityAddress;
import com.inttra.mercury.commercialentity.model.CommercialEntityContact;
import com.inttra.mercury.commercialentity.model.CommercialEntityContract;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;

class CommercialEntityImportUtilTest {

    @TempDir
    File tempDir;

    private static void createLegendRows(XSSFSheet sheet) {
        for (int i = 0; i < 8; i++) {
            sheet.createRow(i);
        }
    }

    private File writeWorkbook(XSSFWorkbook workbook, String fileName) throws IOException {
        File file = new File(tempDir, fileName);
        try (FileOutputStream fos = new FileOutputStream(file)) {
            workbook.write(fos);
        }
        return file;
    }

    @Test
    void parseWorkbook_throwsWhenExpectedSheetMissing() throws Exception {
        try (XSSFWorkbook wb = new XSSFWorkbook()) {
            wb.createSheet("AnotherSheet");
            File file = writeWorkbook(wb, "missing-sheet.xlsx");

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> CommercialEntityImportUtil.parseWorkbook(file));
            assertTrue(ex.getMessage().contains("Expected sheet 'Commercial Entities' not found"));
        }
    }

    @Test
    void parseWorkbook_parsesAllRecordTypesForSingleCommercialEntity() throws Exception {
        try (XSSFWorkbook wb = new XSSFWorkbook()) {
            XSSFSheet sheet = wb.createSheet("Commercial Entities");
            createLegendRows(sheet);

            Row ceRow = sheet.createRow(8);
            ceRow.createCell(0).setCellValue("CE-001");
            ceRow.createCell(1).setCellValue("CommercialEntity");
            ceRow.createCell(2).setCellValue("Acme Corp");
            ceRow.createCell(3).setCellValue("EC01");
            ceRow.createCell(4).setCellValue("TAX-123");
            ceRow.createCell(5).setCellValue("ACTIVE");
            ceRow.createCell(6).setCellValue("Notes");
            ceRow.createCell(7).setCellValue(42d);

            Row addrRow = sheet.createRow(9);
            addrRow.createCell(0).setCellValue("CE-001");
            addrRow.createCell(1).setCellValue("Address");
            addrRow.createCell(2).setCellValue("1 Main St");
            addrRow.createCell(3).setCellValue("Austin");
            addrRow.createCell(4).setCellValue("TX");
            addrRow.createCell(5).setCellValue("78701");
            addrRow.createCell(6).setCellValue("US");
            addrRow.createCell(7).setCellValue("HQ");
            addrRow.createCell(8).setCellValue("TRUE");
            addrRow.createCell(9).setCellValue(100d);

            Row contactRow = sheet.createRow(10);
            contactRow.createCell(0).setCellValue("CE-001");
            contactRow.createCell(1).setCellValue("Contact");
            contactRow.createCell(2).setCellValue("Jane Doe");
            contactRow.createCell(3).setCellValue("jane@example.com");
            contactRow.createCell(4).setCellValue("PRIMARY");
            contactRow.createCell(5).setCellValue("1");
            contactRow.createCell(6).setCellValue(200d);

            Row contractRow = sheet.createRow(11);
            contractRow.createCell(0).setCellValue("CE-001");
            contractRow.createCell(1).setCellValue("Contract");
            contractRow.createCell(2).setCellValue("CN-1");
            contractRow.createCell(3).setCellValue("Master");
            contractRow.createCell(4).setCellValue("2025-01-01");
            contractRow.createCell(5).setCellValue("2026-01-01");
            contractRow.createCell(6).setCellValue("ACTIVE");
            contractRow.createCell(7).setCellValue(300d);

            Row npRow = sheet.createRow(12);
            npRow.createCell(0).setCellValue("CE-001");
            npRow.createCell(1).setCellValue("NetworkParticipant");
            npRow.createCell(2).setCellValue("500");
            npRow.createCell(3).setCellValue("Acme Logistics");
            npRow.createCell(4).setCellValue(400d);

            Row unknownType = sheet.createRow(13);
            unknownType.createCell(0).setCellValue("CE-001");
            unknownType.createCell(1).setCellValue("UnknownType");

            Row missingRecordType = sheet.createRow(14);
            missingRecordType.createCell(0).setCellValue("CE-001");

            Row missingCeRowId = sheet.createRow(15);
            missingCeRowId.createCell(1).setCellValue("Address");

            File file = writeWorkbook(wb, "all-record-types.xlsx");
            List<CommercialEntity> entities = CommercialEntityImportUtil.parseWorkbook(file);

            assertEquals(1, entities.size());
            CommercialEntity ce = entities.get(0);
            assertEquals("Acme Corp", ce.getCompanyLegalName());
            assertEquals("EC01", ce.getEnterpriseCode());
            assertEquals("TAX-123", ce.getTaxId());
            assertEquals("ACTIVE", ce.getStatus());
            assertEquals("Notes", ce.getAdditionalInfo());
            assertEquals(42, ce.getId());

            assertNotNull(ce.getAddresses());
            assertEquals(1, ce.getAddresses().size());
            CommercialEntityAddress address = ce.getAddresses().get(0);
            assertEquals("1 Main St", address.getStreet());
            assertEquals("Austin", address.getCity());
            assertTrue(address.isPrimary());
            assertEquals(100, address.getId());

            assertNotNull(ce.getContacts());
            assertEquals(1, ce.getContacts().size());
            CommercialEntityContact contact = ce.getContacts().get(0);
            assertEquals("Jane Doe", contact.getContactName());
            assertTrue(contact.isPrimary());
            assertEquals(200, contact.getId());

            assertNotNull(ce.getContracts());
            assertEquals(1, ce.getContracts().size());
            CommercialEntityContract contract = ce.getContracts().get(0);
            assertEquals("CN-1", contract.getContractNumber());
            assertNotNull(contract.getStartDate());
            assertNotNull(contract.getEndDate());
            assertEquals(300, contract.getId());

            assertNotNull(ce.getNetworkParticipants());
            assertEquals(1, ce.getNetworkParticipants().size());
            NetworkParticipant np = ce.getNetworkParticipants().get(0);
            assertEquals(500, np.getInttraCompanyId());
            assertEquals("Acme Logistics", np.getName());
            assertEquals(400, np.getId());
        }
    }

    @Test
    void parseWorkbook_toleratesInvalidValuesAndStillReturnsEntity() throws Exception {
        try (XSSFWorkbook wb = new XSSFWorkbook()) {
            XSSFSheet sheet = wb.createSheet("Commercial Entities");
            createLegendRows(sheet);

            Row ceRow = sheet.createRow(8);
            ceRow.createCell(0).setCellValue("CE-002");
            ceRow.createCell(1).setCellValue("CommercialEntity");
            ceRow.createCell(2).setCellValue("Beta Corp");
            ceRow.createCell(7).setCellValue("invalid-int"); // id parse should return null

            Row contractRow = sheet.createRow(9);
            contractRow.createCell(0).setCellValue("CE-002");
            contractRow.createCell(1).setCellValue("Contract");
            contractRow.createCell(2).setCellValue("CN-2");
            contractRow.createCell(4).setCellValue("invalid-date");
            contractRow.createCell(5).setCellValue("not-a-date");
            contractRow.createCell(7).setCellValue("bad-id");

            Row npRow = sheet.createRow(10);
            npRow.createCell(0).setCellValue("CE-002");
            npRow.createCell(1).setCellValue("NetworkParticipant");
            npRow.createCell(2).setCellValue("not-a-number");
            npRow.createCell(3).setCellValue("Name only");
            npRow.createCell(4).setCellValue("bad-id");

            Row addressRow = sheet.createRow(11);
            addressRow.createCell(0).setCellValue("CE-002");
            addressRow.createCell(1).setCellValue("Address");
            addressRow.createCell(8).setCellValue("no"); // false branch for booleanValue

            Row contactRow = sheet.createRow(12);
            contactRow.createCell(0).setCellValue("CE-002");
            contactRow.createCell(1).setCellValue("Contact");
            contactRow.createCell(5).setCellValue("true");
            contactRow.createCell(6).setCellValue("bad-contact-id");

            File file = writeWorkbook(wb, "invalid-values.xlsx");
            List<CommercialEntity> entities = CommercialEntityImportUtil.parseWorkbook(file);

            assertEquals(1, entities.size());
            CommercialEntity ce = entities.get(0);
            assertEquals("Beta Corp", ce.getCompanyLegalName());
            assertNull(ce.getId());

            CommercialEntityContract contract = ce.getContracts().get(0);
            assertNull(contract.getStartDate());
            assertNull(contract.getEndDate());
            assertNull(contract.getId());

            NetworkParticipant np = ce.getNetworkParticipants().get(0);
            assertNull(np.getInttraCompanyId());
            assertEquals(0, np.getId());

            CommercialEntityAddress address = ce.getAddresses().get(0);
            assertEquals(false, address.isPrimary());

            CommercialEntityContact contact = ce.getContacts().get(0);
            assertTrue(contact.isPrimary());
            assertNull(contact.getId());
        }
    }

    @Test
    void parseWorkbook_handlesFormulaAndBooleanCellTypes() throws Exception {
        try (XSSFWorkbook wb = new XSSFWorkbook()) {
            XSSFSheet sheet = wb.createSheet("Commercial Entities");
            createLegendRows(sheet);

            Row ceRow = sheet.createRow(8);
            ceRow.createCell(0).setCellValue("CE-003");
            ceRow.createCell(1).setCellValue("CommercialEntity");
            ceRow.createCell(2).setCellValue("Gamma Corp");
            ceRow.createCell(5).setCellValue(true); // BOOLEAN branch in cellString

            Row npRow = sheet.createRow(9);
            npRow.createCell(0).setCellValue("CE-003");
            npRow.createCell(1).setCellValue("NetworkParticipant");

            // FORMULA branch in cellString for numeric formula (2+3)
            var formulaCell = npRow.createCell(2);
            formulaCell.setCellFormula("2+3");
            FormulaEvaluator evaluator = wb.getCreationHelper().createFormulaEvaluator();
            evaluator.evaluateFormulaCell(formulaCell);

            File file = writeWorkbook(wb, "formula-cells.xlsx");
            List<CommercialEntity> entities = CommercialEntityImportUtil.parseWorkbook(file);

            assertEquals(1, entities.size());
            CommercialEntity ce = entities.get(0);
            assertEquals("true", ce.getStatus());
            assertEquals(5, ce.getNetworkParticipants().get(0).getInttraCompanyId());
        }
    }

    @Test
    void parseWorkbook_handlesMultipleCommercialEntitiesInOrder() throws Exception {
        try (XSSFWorkbook wb = new XSSFWorkbook()) {
            XSSFSheet sheet = wb.createSheet("Commercial Entities");
            createLegendRows(sheet);

            Row ce1 = sheet.createRow(8);
            ce1.createCell(0).setCellValue("CE-010");
            ce1.createCell(1).setCellValue("CommercialEntity");
            ce1.createCell(2).setCellValue("First");

            Row ce2 = sheet.createRow(9);
            ce2.createCell(0).setCellValue("CE-011");
            ce2.createCell(1).setCellValue("CommercialEntity");
            ce2.createCell(2).setCellValue("Second");

            File file = writeWorkbook(wb, "order.xlsx");
            List<CommercialEntity> entities = CommercialEntityImportUtil.parseWorkbook(file);

            assertEquals(2, entities.size());
            assertEquals("First", entities.get(0).getCompanyLegalName());
            assertEquals("Second", entities.get(1).getCompanyLegalName());
        }
    }
}
