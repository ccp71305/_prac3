package com.inttra.mercury.commercialentity.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Collections;
import java.util.Date;
import java.util.List;

import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;

import com.inttra.mercury.commercialentity.model.CommercialEntity;
import com.inttra.mercury.commercialentity.model.CommercialEntityAddress;
import com.inttra.mercury.commercialentity.model.CommercialEntityContact;
import com.inttra.mercury.commercialentity.model.CommercialEntityContract;
import com.inttra.mercury.commercialentity.model.CommercialEntityImportStatus;
import com.inttra.mercury.commercialentity.model.CommercialEntityStagingDetail;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;

class CommercialEntityImportResultUtilTest {

    private static byte[] buildWorkbookBytes(List<CommercialEntityStagingDetail> details) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        CommercialEntityImportResultUtil.buildResultWorkbook(details).write(out);
        return out.toByteArray();
    }

    private static Sheet readSheet(byte[] bytes) throws IOException {
        Workbook workbook = new XSSFWorkbook(new ByteArrayInputStream(bytes));
        return workbook.getSheet("Commercial Entities");
    }

    private static String cell(Row row, int col) {
        if (row == null || row.getCell(col) == null) {
            return null;
        }
        return row.getCell(col).getStringCellValue();
    }

    @Test
    void buildResultWorkbook_createsExpectedTemplateRowsAndHeaders() throws IOException {
        Sheet sheet = readSheet(buildWorkbookBytes(Collections.emptyList()));

        assertNotNull(sheet);
        assertEquals("Commercial Entities", cell(sheet.getRow(0), 0));
        assertTrue(cell(sheet.getRow(1), 0).contains("CE_Row_ID"));
        assertEquals("ImportStatus", cell(sheet.getRow(1), 10));
        assertEquals("ValidationMessage", cell(sheet.getRow(1), 11));

        assertEquals("CommercialEntity", cell(sheet.getRow(2), 1));
        assertEquals("Address", cell(sheet.getRow(3), 1));
        assertEquals("Contact", cell(sheet.getRow(4), 1));
        assertEquals("Contract", cell(sheet.getRow(5), 1));
        assertEquals("NetworkParticipant", cell(sheet.getRow(6), 1));
        assertTrue(cell(sheet.getRow(7), 0).contains("LEGEND (do not edit)"));

        assertNull(sheet.getRow(8));
    }

    @Test
    void buildResultWorkbook_skipsRowsWhereCommercialEntityIsNull() throws IOException {
        CommercialEntityStagingDetail detail = CommercialEntityStagingDetail.builder()
                .ceRowId("CE-001")
                .commercialEntity(null)
                .importStatus(CommercialEntityImportStatus.FAILED)
                .importStatusReason("Bad row")
                .build();

        Sheet sheet = readSheet(buildWorkbookBytes(List.of(detail)));

        assertNull(sheet.getRow(8));
    }

    @Test
    void buildResultWorkbook_failedRow_hasStatusMessageAndFailStyle() throws IOException {
        CommercialEntityAddress address = new CommercialEntityAddress();
        address.setStreet("1 Main St");
        address.setCity("Austin");
        address.setStateProvinceSubdivision("TX");
        address.setPostalCode("78701");
        address.setCountry("US");
        address.setAddressType("BILLING");
        address.setPrimary(true);
        address.setId(100);

        CommercialEntityContact contact = new CommercialEntityContact();
        contact.setContactName("Jane Doe");
        contact.setContactEmail("jane@acme.com");
        contact.setContactType("PRIMARY");
        contact.setPrimary(false);
        contact.setId(200);

        CommercialEntityContract contract = new CommercialEntityContract();
        contract.setContractNumber("CN-1");
        contract.setContractName("Master Contract");
        contract.setStartDate(new Date(1735689600000L)); // 2025-01-01 UTC
        contract.setEndDate(new Date(1767225600000L));   // 2026-01-01 UTC
        contract.setContractStatus("ACTIVE");
        contract.setId(300);

        NetworkParticipant participant = NetworkParticipant.builder()
                .id(400)
                .inttraCompanyId(500)
                .name("Acme Logistics")
                .build();

        CommercialEntity entity = new CommercialEntity();
        entity.setId(42);
        entity.setCompanyLegalName("Acme Corp");
        entity.setEnterpriseCode("EC01");
        entity.setTaxId("TAX-1");
        entity.setStatus("ACTIVE");
        entity.setAdditionalInfo("notes");
        entity.setAddresses(List.of(address));
        entity.setContacts(List.of(contact));
        entity.setContracts(List.of(contract));
        entity.setNetworkParticipants(List.of(participant));

        CommercialEntityStagingDetail detail = CommercialEntityStagingDetail.builder()
                .ceRowId("CE-001")
                .commercialEntity(entity)
                .importStatus(CommercialEntityImportStatus.FAILED)
                .importStatusReason("Invalid participant mapping")
                .build();

        Sheet sheet = readSheet(buildWorkbookBytes(List.of(detail)));

        Row ceRow = sheet.getRow(8);
        assertEquals("CE-001", cell(ceRow, 0));
        assertEquals("CommercialEntity", cell(ceRow, 1));
        assertEquals("Acme Corp", cell(ceRow, 2));
        assertEquals("42", cell(ceRow, 7));
        assertEquals("FAILED", cell(ceRow, 10));
        assertEquals("Invalid participant mapping", cell(ceRow, 11));

        short failColor = IndexedColors.ROSE.getIndex();
        assertEquals(failColor, ceRow.getCell(0).getCellStyle().getFillForegroundColor());
        assertEquals(failColor, ceRow.getCell(1).getCellStyle().getFillForegroundColor());
        assertEquals(failColor, ceRow.getCell(10).getCellStyle().getFillForegroundColor());
        assertEquals(failColor, ceRow.getCell(11).getCellStyle().getFillForegroundColor());

        Row addressRow = sheet.getRow(9);
        assertEquals("Address", cell(addressRow, 1));
        assertEquals("TRUE", cell(addressRow, 8));
        assertEquals("100", cell(addressRow, 9));
        assertNull(addressRow.getCell(10));
        assertNull(addressRow.getCell(11));
        assertNotEquals(failColor, addressRow.getCell(0).getCellStyle().getFillForegroundColor());

        Row contactRow = sheet.getRow(10);
        assertEquals("Contact", cell(contactRow, 1));
        assertEquals("FALSE", cell(contactRow, 5));
        assertEquals("200", cell(contactRow, 6));

        Row contractRow = sheet.getRow(11);
        assertEquals("Contract", cell(contractRow, 1));
        assertEquals("2025-01-01", cell(contractRow, 4));
        assertEquals("2026-01-01", cell(contractRow, 5));
        assertEquals("300", cell(contractRow, 7));

        Row participantRow = sheet.getRow(12);
        assertEquals("NetworkParticipant", cell(participantRow, 1));
        assertEquals("500", cell(participantRow, 2));
        assertEquals("Acme Logistics", cell(participantRow, 3));
        assertEquals("400", cell(participantRow, 4));
    }

    @Test
    void buildResultWorkbook_succeedRow_hasGreenStyleAndBlankMessageWhenNullReason() throws IOException {
        CommercialEntity entity = new CommercialEntity();
        entity.setCompanyLegalName("Beta Corp");
        entity.setAddresses(Collections.emptyList());
        entity.setContacts(Collections.emptyList());
        entity.setContracts(Collections.emptyList());
        entity.setNetworkParticipants(Collections.emptyList());

        CommercialEntityStagingDetail detail = CommercialEntityStagingDetail.builder()
                .ceRowId("CE-007")
                .commercialEntity(entity)
                .importStatus(CommercialEntityImportStatus.SUCCESS)
                .importStatusReason(null)
                .build();

        Sheet sheet = readSheet(buildWorkbookBytes(List.of(detail)));

        Row ceRow = sheet.getRow(8);
        assertEquals("SUCCESS", cell(ceRow, 10));
        assertEquals("", cell(ceRow, 11));

        short successColor = IndexedColors.LIGHT_GREEN.getIndex();
        assertEquals(successColor, ceRow.getCell(0).getCellStyle().getFillForegroundColor());
        assertEquals(successColor, ceRow.getCell(10).getCellStyle().getFillForegroundColor());
        assertEquals(successColor, ceRow.getCell(11).getCellStyle().getFillForegroundColor());
    }

    @Test
    void buildResultWorkbook_emptyStatusAndMessageWhenImportStatusNull() throws IOException {
        CommercialEntity entity = new CommercialEntity();
        entity.setCompanyLegalName("Gamma Corp");

        CommercialEntityStagingDetail detail = CommercialEntityStagingDetail.builder()
                .ceRowId("CE-009")
                .commercialEntity(entity)
                .importStatus(null)
                .importStatusReason(null)
                .build();

        Sheet sheet = readSheet(buildWorkbookBytes(List.of(detail)));

        Row ceRow = sheet.getRow(8);
        assertEquals("", cell(ceRow, 10));
        assertEquals("", cell(ceRow, 11));
    }
}
