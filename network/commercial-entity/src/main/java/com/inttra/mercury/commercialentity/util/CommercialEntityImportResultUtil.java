package com.inttra.mercury.commercialentity.util;

import com.inttra.mercury.commercialentity.model.CommercialEntity;
import com.inttra.mercury.commercialentity.model.CommercialEntityAddress;
import com.inttra.mercury.commercialentity.model.CommercialEntityContact;
import com.inttra.mercury.commercialentity.model.CommercialEntityContract;
import com.inttra.mercury.commercialentity.model.CommercialEntityImportStatus;
import com.inttra.mercury.commercialentity.model.CommercialEntityStagingDetail;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import jakarta.ws.rs.core.StreamingOutput;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.ByteArrayOutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

/**
 * Builds a result Excel workbook from a list of CommercialEntityStagingDetail rows.
 *
 * The output mirrors the import template structure exactly (same columns, same
 * "Commercial Entities" sheet) with two additional columns appended at the end:
 *   - ImportStatus  (SUCCEED | FAILED)
 *   - ValidationMessage  (empty on success, error text on failure)
 *
 * Rows with status FAILED have a light-red background to aid visual review.
 */
public final class CommercialEntityImportResultUtil {

    private static final String SHEET_NAME = "Commercial Entities";
    private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("yyyy-MM-dd");

    // Extra result column indices (appended after the widest existing record row = 10 cols → idx 0-9)
    private static final int COL_STATUS  = 10;
    private static final int COL_MESSAGE = 11;

    private CommercialEntityImportResultUtil() {}

    // -------------------------------------------------------------------------
    // Public API
    // -------------------------------------------------------------------------

    public static StreamingOutput buildResultWorkbook(List<CommercialEntityStagingDetail> stagingDetails) {
        return out -> {
            try (Workbook workbook = new XSSFWorkbook()) {
                Sheet sheet = workbook.createSheet(SHEET_NAME);

                // Styles
                CellStyle failStyle   = buildFailStyle(workbook);
                CellStyle succeedStyle = buildSucceedStyle(workbook);

                int rowIndex = 0;

                // Title row
                addRow(sheet, rowIndex++, null, "Commercial Entities",
                        null, null, null, null, null, null, null, null, null,
                        "ImportStatus", "ValidationMessage");

                // Column header row
                addRow(sheet, rowIndex++, null,
                        "CE_Row_ID\n(required)", "Record_Type\n(required)",
                        "Field 01", "Field 02", "Field 03", "Field 04",
                        "Field 05", "Field 06", "Field 07", "Field 08",
                        "ImportStatus", "ValidationMessage");

                // Legend rows
                addRow(sheet, rowIndex++, null, "", "CommercialEntity",
                        "CompanyLegalName*", "EnterpriseCode", "TaxId", "Status*",
                        "AdditionalInfo", "ID", null, null, null, null);
                addRow(sheet, rowIndex++, null, "", "Address",
                        "Street*", "City*", "State/Province", "PostalCode",
                        "Country*", "AddressType*", "IsPrimary*", "ID", null, null);
                addRow(sheet, rowIndex++, null, "", "Contact",
                        "ContactName*", "ContactEmail*", "ContactType*", "IsPrimary*",
                        "ID", null, null, null, null, null);
                addRow(sheet, rowIndex++, null, "", "Contract",
                        "ContractNumber*", "ContractName*", "StartDate*", "EndDate",
                        "ContractStatus*", "ID", null, null, null, null);
                addRow(sheet, rowIndex++, null, "", "NetworkParticipant",
                        "InttraCompanyId*", "InttraCompanyName", "ID",
                        null, null, null, null, null, null, null);
                addRow(sheet, rowIndex++, null, "↑ LEGEND (do not edit)  ↑   DATA ROWS START BELOW ↓",
                        null, null, null, null, null, null, null, null, null, null, null);

                // Data rows
                for (CommercialEntityStagingDetail staging : stagingDetails) {
                    CommercialEntity entity = staging.getCommercialEntity();
                    if (entity == null) continue;

                    String ceRowId  = staging.getCeRowId();
                    String status   = staging.getImportStatus() != null
                            ? staging.getImportStatus().name() : "";
                    String message  = staging.getImportStatusReason() != null
                            ? staging.getImportStatusReason() : "";

                    boolean failed = CommercialEntityImportStatus.FAILED.equals(staging.getImportStatus());
                    CellStyle rowStyle = failed ? failStyle : succeedStyle;

                    // CommercialEntity row
                    rowIndex = addDataRow(sheet, rowIndex, rowStyle, ceRowId,
                            "CommercialEntity",
                            entity.getCompanyLegalName(),
                            entity.getEnterpriseCode(),
                            entity.getTaxId(),
                            entity.getStatus(),
                            entity.getAdditionalInfo(),
                            idStr(entity.getId()),
                            null, null,
                            status, message);

                    // Address rows – status/message only on the CE row; child rows are blank
                    if (entity.getAddresses() != null) {
                        for (CommercialEntityAddress a : entity.getAddresses()) {
                            rowIndex = addDataRow(sheet, rowIndex, null, ceRowId,
                                    "Address",
                                    a.getStreet(), a.getCity(),
                                    a.getStateProvinceSubdivision(), a.getPostalCode(),
                                    a.getCountry(), a.getAddressType(),
                                    boolStr(a.isPrimary()), idStr(a.getId()),
                                    null, null);
                        }
                    }

                    // Contact rows
                    if (entity.getContacts() != null) {
                        for (CommercialEntityContact c : entity.getContacts()) {
                            rowIndex = addDataRow(sheet, rowIndex, null, ceRowId,
                                    "Contact",
                                    c.getContactName(), c.getContactEmail(),
                                    c.getContactType(), boolStr(c.isPrimary()),
                                    idStr(c.getId()),
                                    null, null, null, null, null);
                        }
                    }

                    // Contract rows
                    if (entity.getContracts() != null) {
                        for (CommercialEntityContract ct : entity.getContracts()) {
                            rowIndex = addDataRow(sheet, rowIndex, null, ceRowId,
                                    "Contract",
                                    ct.getContractNumber(), ct.getContractName(),
                                    dateStr(ct.getStartDate()), dateStr(ct.getEndDate()),
                                    ct.getContractStatus(), idStr(ct.getId()),
                                    null, null, null, null);
                        }
                    }

                    // NetworkParticipant rows
                    if (entity.getNetworkParticipants() != null) {
                        for (NetworkParticipant np : entity.getNetworkParticipants()) {
                            rowIndex = addDataRow(sheet, rowIndex, null, ceRowId,
                                    "NetworkParticipant",
                                    np.getInttraCompanyId() != null ? np.getInttraCompanyId().toString() : null,
                                    np.getName(), idStr(np.getId()),
                                    null, null, null, null, null, null, null);
                        }
                    }
                }

                // Auto-size all columns
                for (int i = 0; i <= COL_MESSAGE; i++) {
                    sheet.autoSizeColumn(i);
                }

                try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
                    workbook.write(baos);
                    out.write(baos.toByteArray());
                }
            }
        };
    }

    // -------------------------------------------------------------------------
    // Row helpers
    // -------------------------------------------------------------------------

    /** Adds a raw String-array row with no styling. */
    private static void addRow(Sheet sheet, int rowIndex, CellStyle style, String... values) {
        Row row = sheet.createRow(rowIndex);
        for (int i = 0; i < values.length; i++) {
            if (values[i] != null) {
                var cell = row.createCell(i);
                cell.setCellValue(values[i]);
                if (style != null) cell.setCellStyle(style);
            }
        }
    }

    /** Adds a data row and applies the provided style to col 0 & 1 (CE_Row_ID and Record_Type). */
    private static int addDataRow(Sheet sheet, int rowIndex, CellStyle ceStyle, String... values) {
        Row row = sheet.createRow(rowIndex);
        for (int i = 0; i < values.length; i++) {
            if (values[i] != null) {
                var cell = row.createCell(i);
                cell.setCellValue(values[i]);
                // Apply highlight style to first two cols (CE identifier) only
                if (ceStyle != null && i <= 1) {
                    cell.setCellStyle(ceStyle);
                }
            }
        }
        // Write status/message columns always (even if empty string)
        if (values.length > COL_STATUS && ceStyle != null) {
            // Status and message col already written above if non-null; ensure style applied
            var statusCell = row.getCell(COL_STATUS);
            var msgCell    = row.getCell(COL_MESSAGE);
            if (statusCell != null) statusCell.setCellStyle(ceStyle);
            if (msgCell    != null) msgCell.setCellStyle(ceStyle);
        }
        return rowIndex + 1;
    }

    // -------------------------------------------------------------------------
    // Style helpers
    // -------------------------------------------------------------------------

    private static CellStyle buildFailStyle(Workbook wb) {
        CellStyle style = wb.createCellStyle();
        style.setFillForegroundColor(IndexedColors.ROSE.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        return style;
    }

    private static CellStyle buildSucceedStyle(Workbook wb) {
        CellStyle style = wb.createCellStyle();
        style.setFillForegroundColor(IndexedColors.LIGHT_GREEN.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        return style;
    }

    // -------------------------------------------------------------------------
    // Formatting helpers
    // -------------------------------------------------------------------------

    private static String idStr(Integer id) {
        return id == null ? null : id.toString();
    }

    private static String boolStr(boolean value) {
        return value ? "TRUE" : "FALSE";
    }

    private static String dateStr(Date date) {
        if (date == null) return null;
        synchronized (DATE_FORMAT) {
            return DATE_FORMAT.format(date);
        }
    }
}






