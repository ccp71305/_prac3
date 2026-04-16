package com.inttra.mercury.commercialentity.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;

import com.inttra.mercury.commercialentity.model.CommercialEntity;
import com.inttra.mercury.commercialentity.model.CommercialEntityAddress;
import com.inttra.mercury.commercialentity.model.CommercialEntityContact;
import com.inttra.mercury.commercialentity.model.CommercialEntityContract;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;

class CommercialEntityExportUtilTest {

    // -----------------------------------------------------------------------
    // Helpers
    // -----------------------------------------------------------------------

    private static byte[] buildWorkbook(List<CommercialEntity> entities) throws IOException {
        try (Workbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            CommercialEntityExportUtil.buildExportWorkbook(workbook, entities);
            workbook.write(out);
            return out.toByteArray();
        }
    }

    private static Sheet readSheet(byte[] bytes) throws IOException {
        return new XSSFWorkbook(new ByteArrayInputStream(bytes)).getSheetAt(0);
    }

    private static String cell(Row row, int col) {
        if (row == null || row.getCell(col) == null) return null;
        return row.getCell(col).getStringCellValue();
    }

    private static String getZipEntry(byte[] zipBytes, String name) throws IOException {
        try (ZipInputStream zis = new ZipInputStream(new ByteArrayInputStream(zipBytes))) {
            ZipEntry e;
            while ((e = zis.getNextEntry()) != null) {
                if (name.equals(e.getName())) {
                    return new String(zis.readAllBytes(), StandardCharsets.UTF_8);
                }
            }
        }
        return null;
    }

    // -----------------------------------------------------------------------
    // Sheet structure / legend
    // -----------------------------------------------------------------------

    @Test
    void buildExportWorkbook_createsSheetNamedCommercialEntities() throws IOException {
        byte[] bytes = buildWorkbook(Collections.emptyList());
        try (Workbook wb = new XSSFWorkbook(new ByteArrayInputStream(bytes))) {
            assertNotNull(wb.getSheet("Commercial Entities"));
        }
    }

    @Test
    void buildExportWorkbook_row0_titleCell() throws IOException {
        Sheet sheet = readSheet(buildWorkbook(Collections.emptyList()));
        assertEquals("Commercial Entities", cell(sheet.getRow(0), 0));
    }

    @Test
    void buildExportWorkbook_row1_hasColumnHeaders() throws IOException {
        Sheet sheet = readSheet(buildWorkbook(Collections.emptyList()));
        Row headers = sheet.getRow(1);
        assertTrue(cell(headers, 0).contains("CE_Row_ID"));
        assertTrue(cell(headers, 1).contains("Record_Type"));
        assertEquals("Field 01", cell(headers, 2));
    }

    @Test
    void buildExportWorkbook_legendRows_containExpectedRecordTypes() throws IOException {
        Sheet sheet = readSheet(buildWorkbook(Collections.emptyList()));
        // rows 2-6 are the legend rows
        assertEquals("CommercialEntity", cell(sheet.getRow(2), 1));
        assertEquals("Address",          cell(sheet.getRow(3), 1));
        assertEquals("Contact",          cell(sheet.getRow(4), 1));
        assertEquals("Contract",         cell(sheet.getRow(5), 1));
        assertEquals("NetworkParticipant", cell(sheet.getRow(6), 1));
    }

    @Test
    void buildExportWorkbook_legendRows_containIDasLastColumn() throws IOException {
        Sheet sheet = readSheet(buildWorkbook(Collections.emptyList()));
        assertEquals("ID", cell(sheet.getRow(2), 7));  // CommercialEntity ID col
        assertEquals("ID", cell(sheet.getRow(3), 9));  // Address ID col
        assertEquals("ID", cell(sheet.getRow(4), 6));  // Contact ID col
        assertEquals("ID", cell(sheet.getRow(5), 7));  // Contract ID col
    }

    @Test
    void buildExportWorkbook_row7_hasLegendSeparator() throws IOException {
        Sheet sheet = readSheet(buildWorkbook(Collections.emptyList()));
        assertTrue(cell(sheet.getRow(7), 0).contains("LEGEND (do not edit)"));
    }

    @Test
    void buildExportWorkbook_emptyEntities_noDataRowsAfterRow7() throws IOException {
        Sheet sheet = readSheet(buildWorkbook(Collections.emptyList()));
        assertNull(sheet.getRow(8));
    }

    // -----------------------------------------------------------------------
    // CommercialEntity data row (row 8 for first entity)
    // -----------------------------------------------------------------------

    @Test
    void buildExportWorkbook_ceDataRow_containsAllFields() throws IOException {
        CommercialEntity entity = new CommercialEntity();
        entity.setId(42);
        entity.setCompanyLegalName("Acme Corp");
        entity.setEnterpriseCode("EC01");
        entity.setTaxId("TAX123");
        entity.setStatus("ACTIVE");
        entity.setAdditionalInfo("Notes");

        Sheet sheet = readSheet(buildWorkbook(List.of(entity)));
        Row row = sheet.getRow(8);

        assertEquals("CE-001",     cell(row, 0));
        assertEquals("CommercialEntity", cell(row, 1));
        assertEquals("Acme Corp",  cell(row, 2));
        assertEquals("EC01",       cell(row, 3));
        assertEquals("TAX123",     cell(row, 4));
        assertEquals("ACTIVE",     cell(row, 5));
        assertEquals("Notes",      cell(row, 6));
        assertEquals("42",         cell(row, 7));
    }

    @Test
    void buildExportWorkbook_ceDataRow_nullIdWritesNoCell() throws IOException {
        CommercialEntity entity = new CommercialEntity();
        entity.setId(null);

        Sheet sheet = readSheet(buildWorkbook(List.of(entity)));
        Row row = sheet.getRow(8);
        assertNull(row.getCell(7));
    }

    @Test
    void buildExportWorkbook_ceRowId_incrementsForEachEntity() throws IOException {
        CommercialEntity e1 = new CommercialEntity();
        e1.setId(1);
        CommercialEntity e2 = new CommercialEntity();
        e2.setId(2);

        Sheet sheet = readSheet(buildWorkbook(List.of(e1, e2)));
        assertEquals("CE-001", cell(sheet.getRow(8), 0));
        assertEquals("CE-002", cell(sheet.getRow(9), 0));
    }

    // -----------------------------------------------------------------------
    // Address data row
    // -----------------------------------------------------------------------

    @Test
    void buildExportWorkbook_addressDataRow_containsAllFields() throws IOException {
        CommercialEntityAddress addr = new CommercialEntityAddress();
        addr.setId(10);
        addr.setStreet("123 Main St");
        addr.setCity("New York");
        addr.setStateProvinceSubdivision("NY");
        addr.setPostalCode("10001");
        addr.setCountry("US");
        addr.setAddressType("BILLING");
        addr.setPrimary(true);

        CommercialEntity entity = new CommercialEntity();
        entity.setId(1);
        entity.setAddresses(List.of(addr));

        Sheet sheet = readSheet(buildWorkbook(List.of(entity)));
        Row row = sheet.getRow(9); // row 8 = CE row, row 9 = first address

        assertEquals("CE-001",    cell(row, 0));
        assertEquals("Address",   cell(row, 1));
        assertEquals("123 Main St", cell(row, 2));
        assertEquals("New York",  cell(row, 3));
        assertEquals("NY",        cell(row, 4));
        assertEquals("10001",     cell(row, 5));
        assertEquals("US",        cell(row, 6));
        assertEquals("BILLING",   cell(row, 7));
        assertEquals("TRUE",      cell(row, 8));
        assertEquals("10",        cell(row, 9));
    }

    @Test
    void buildExportWorkbook_addressDataRow_isPrimaryFalse() throws IOException {
        CommercialEntityAddress addr = new CommercialEntityAddress();
        addr.setId(1);
        addr.setPrimary(false);

        CommercialEntity entity = new CommercialEntity();
        entity.setId(1);
        entity.setAddresses(List.of(addr));

        Sheet sheet = readSheet(buildWorkbook(List.of(entity)));
        assertEquals("FALSE", cell(sheet.getRow(9), 8));
    }

    @Test
    void buildExportWorkbook_addressDataRow_nullIdWritesNoCell() throws IOException {
        CommercialEntityAddress addr = new CommercialEntityAddress();
        addr.setId(null);

        CommercialEntity entity = new CommercialEntity();
        entity.setId(1);
        entity.setAddresses(List.of(addr));

        Sheet sheet = readSheet(buildWorkbook(List.of(entity)));
        assertNull(sheet.getRow(9).getCell(9));
    }

    // -----------------------------------------------------------------------
    // Contact data row
    // -----------------------------------------------------------------------

    @Test
    void buildExportWorkbook_contactDataRow_containsAllFields() throws IOException {
        CommercialEntityContact contact = new CommercialEntityContact();
        contact.setId(20);
        contact.setContactName("Jane Doe");
        contact.setContactEmail("jane@example.com");
        contact.setContactType("PRIMARY");
        contact.setPrimary(true);

        CommercialEntity entity = new CommercialEntity();
        entity.setId(1);
        entity.setContacts(List.of(contact));

        Sheet sheet = readSheet(buildWorkbook(List.of(entity)));
        Row row = sheet.getRow(9); // row 8 = CE, row 9 = first contact

        assertEquals("CE-001",           cell(row, 0));
        assertEquals("Contact",          cell(row, 1));
        assertEquals("Jane Doe",         cell(row, 2));
        assertEquals("jane@example.com", cell(row, 3));
        assertEquals("PRIMARY",          cell(row, 4));
        assertEquals("TRUE",             cell(row, 5));
        assertEquals("20",               cell(row, 6));
    }

    @Test
    void buildExportWorkbook_contactDataRow_nullIdWritesNoCell() throws IOException {
        CommercialEntityContact contact = new CommercialEntityContact();
        contact.setId(null);

        CommercialEntity entity = new CommercialEntity();
        entity.setId(1);
        entity.setContacts(List.of(contact));

        Sheet sheet = readSheet(buildWorkbook(List.of(entity)));
        assertNull(sheet.getRow(9).getCell(6));
    }

    // -----------------------------------------------------------------------
    // Contract data row
    // -----------------------------------------------------------------------

    @Test
    void buildExportWorkbook_contractDataRow_containsAllFields() throws IOException {
        CommercialEntityContract contract = new CommercialEntityContract();
        contract.setId(30);
        contract.setContractNumber("CN-001");
        contract.setContractName("Master Agreement");
        contract.setStartDate(new Date(0));          // 1970-01-01
        contract.setEndDate(new Date(86400000L));    // 1970-01-02
        contract.setContractStatus("ACTIVE");

        CommercialEntity entity = new CommercialEntity();
        entity.setId(1);
        entity.setContracts(List.of(contract));

        Sheet sheet = readSheet(buildWorkbook(List.of(entity)));
        Row row = sheet.getRow(9);

        assertEquals("CE-001",           cell(row, 0));
        assertEquals("Contract",         cell(row, 1));
        assertEquals("CN-001",           cell(row, 2));
        assertEquals("Master Agreement", cell(row, 3));
        assertNotNull(cell(row, 4));      // startDate formatted
        assertNotNull(cell(row, 5));      // endDate formatted
        assertEquals("ACTIVE",           cell(row, 6));
        assertEquals("30",               cell(row, 7));
    }

    @Test
    void buildExportWorkbook_contractDataRow_nullDatesWriteNoCells() throws IOException {
        CommercialEntityContract contract = new CommercialEntityContract();
        contract.setId(1);
        contract.setStartDate(null);
        contract.setEndDate(null);

        CommercialEntity entity = new CommercialEntity();
        entity.setId(1);
        entity.setContracts(List.of(contract));

        Sheet sheet = readSheet(buildWorkbook(List.of(entity)));
        Row row = sheet.getRow(9);
        assertNull(row.getCell(4));
        assertNull(row.getCell(5));
    }

    @Test
    void buildExportWorkbook_contractDataRow_nullIdWritesNoCell() throws IOException {
        CommercialEntityContract contract = new CommercialEntityContract();
        contract.setId(null);

        CommercialEntity entity = new CommercialEntity();
        entity.setId(1);
        entity.setContracts(List.of(contract));

        Sheet sheet = readSheet(buildWorkbook(List.of(entity)));
        assertNull(sheet.getRow(9).getCell(7));
    }

    // -----------------------------------------------------------------------
    // NetworkParticipant data row
    // -----------------------------------------------------------------------

    @Test
    void buildExportWorkbook_networkParticipantDataRow_containsAllFields() throws IOException {
        NetworkParticipant np = new NetworkParticipant();
        np.setId(99);
        np.setInttraCompanyId(555);
        np.setName("Carrier Co");

        CommercialEntity entity = new CommercialEntity();
        entity.setId(1);
        entity.setNetworkParticipants(List.of(np));

        Sheet sheet = readSheet(buildWorkbook(List.of(entity)));
        Row row = sheet.getRow(9);

        assertEquals("CE-001",             cell(row, 0));
        assertEquals("NetworkParticipant", cell(row, 1));
        assertEquals("555",               cell(row, 2));
        assertEquals("Carrier Co",        cell(row, 3));
        assertEquals("99",                cell(row, 4));
    }

    @Test
    void buildExportWorkbook_networkParticipantDataRow_nullInttraCompanyIdWritesNoCell() throws IOException {
        NetworkParticipant np = new NetworkParticipant();
        np.setId(1);
        np.setInttraCompanyId(null);

        CommercialEntity entity = new CommercialEntity();
        entity.setId(1);
        entity.setNetworkParticipants(List.of(np));

        Sheet sheet = readSheet(buildWorkbook(List.of(entity)));
        assertNull(sheet.getRow(9).getCell(2));
    }

    @Test
    void buildExportWorkbook_networkParticipantDataRow_defaultPrimitiveIdWritesZero() throws IOException {
        NetworkParticipant np = new NetworkParticipant();
        // primitive int defaults to 0

        CommercialEntity entity = new CommercialEntity();
        entity.setId(1);
        entity.setNetworkParticipants(List.of(np));

        Sheet sheet = readSheet(buildWorkbook(List.of(entity)));
        assertEquals("0", cell(sheet.getRow(9), 4));
    }

    // -----------------------------------------------------------------------
    // Null child collections are skipped gracefully
    // -----------------------------------------------------------------------

    @Test
    void buildExportWorkbook_nullChildCollections_onlyCeRowWritten() throws IOException {
        CommercialEntity entity = new CommercialEntity();
        entity.setId(1);
        entity.setAddresses(null);
        entity.setContacts(null);
        entity.setContracts(null);
        entity.setNetworkParticipants(null);

        Sheet sheet = readSheet(buildWorkbook(List.of(entity)));
        // Only the CE row at index 8; row 9 should be absent
        assertNotNull(sheet.getRow(8));
        assertNull(sheet.getRow(9));
    }

    // -----------------------------------------------------------------------
    // Multiple children interleaved correctly
    // -----------------------------------------------------------------------

    @Test
    void buildExportWorkbook_allChildrenPresent_rowOrderIsCorrect() throws IOException {
        CommercialEntityAddress addr = new CommercialEntityAddress();
        addr.setId(1);

        CommercialEntityContact contact = new CommercialEntityContact();
        contact.setId(2);

        CommercialEntityContract contract = new CommercialEntityContract();
        contract.setId(3);

        NetworkParticipant np = new NetworkParticipant();
        np.setId(4);

        CommercialEntity entity = new CommercialEntity();
        entity.setId(10);
        entity.setAddresses(List.of(addr));
        entity.setContacts(List.of(contact));
        entity.setContracts(List.of(contract));
        entity.setNetworkParticipants(List.of(np));

        Sheet sheet = readSheet(buildWorkbook(List.of(entity)));

        assertEquals("CommercialEntity",   cell(sheet.getRow(8), 1));
        assertEquals("Address",            cell(sheet.getRow(9), 1));
        assertEquals("Contact",            cell(sheet.getRow(10), 1));
        assertEquals("Contract",           cell(sheet.getRow(11), 1));
        assertEquals("NetworkParticipant", cell(sheet.getRow(12), 1));
    }

    // -----------------------------------------------------------------------
    // sharedStrings contains all legend labels
    // -----------------------------------------------------------------------

    @Test
    void buildExportWorkbook_sharedStrings_containsAllExpectedLegendLabels() throws IOException {
        byte[] bytes = buildWorkbook(Collections.emptyList());
        String ss = getZipEntry(bytes, "xl/sharedStrings.xml");
        assertNotNull(ss);

        assertTrue(ss.contains("CE_Row_ID"));
        assertTrue(ss.contains("Record_Type"));
        assertTrue(ss.contains("CompanyLegalName*"));
        assertTrue(ss.contains("EnterpriseCode"));
        assertTrue(ss.contains("TaxId"));
        assertTrue(ss.contains("Status*"));
        assertTrue(ss.contains("AdditionalInfo"));
        assertTrue(ss.contains("Street*"));
        assertTrue(ss.contains("City*"));
        assertTrue(ss.contains("Country*"));
        assertTrue(ss.contains("AddressType*"));
        assertTrue(ss.contains("IsPrimary*"));
        assertTrue(ss.contains("ContactName*"));
        assertTrue(ss.contains("ContactEmail*"));
        assertTrue(ss.contains("ContactType*"));
        assertTrue(ss.contains("ContractNumber*"));
        assertTrue(ss.contains("ContractName*"));
        assertTrue(ss.contains("StartDate*"));
        assertTrue(ss.contains("ContractStatus*"));
        assertTrue(ss.contains("InttraCompanyId*"));
        assertTrue(ss.contains("InttraCompanyName"));
        assertTrue(ss.contains("LEGEND (do not edit)"));
    }
}
