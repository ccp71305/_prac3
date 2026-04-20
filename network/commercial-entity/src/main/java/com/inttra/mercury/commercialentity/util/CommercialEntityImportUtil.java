package com.inttra.mercury.commercialentity.util;

import com.inttra.mercury.commercialentity.model.CommercialEntity;
import com.inttra.mercury.commercialentity.model.CommercialEntityAddress;
import com.inttra.mercury.commercialentity.model.CommercialEntityContact;
import com.inttra.mercury.commercialentity.model.CommercialEntityContract;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Parses a Commercial Entity import Excel workbook (produced by the export template)
 * and assembles a list of CommercialEntity objects ready for create-or-update.
 *
 * Excel structure (sheet "Commercial Entities"):
 *   Row 0  : title ("Commercial Entities")
 *   Row 1  : column header labels
 *   Rows 2-6: legend rows (CommercialEntity / Address / Contact / Contract / NetworkParticipant field names)
 *   Row 7  : legend separator ("↑ LEGEND ...")
 *   Rows 8+ : data rows
 *
 * Data row columns:
 *   Col 0  : CE_Row_ID   (e.g. CE-001)
 *   Col 1  : Record_Type (CommercialEntity | Address | Contact | Contract | NetworkParticipant)
 *   Col 2..N: fields (type-dependent, see below)
 *
 * If the ID column (last field) is non-empty for any record type, that record is treated
 * as an UPDATE; otherwise it is treated as a CREATE.
 */
@Slf4j
public final class CommercialEntityImportUtil {

    private static final String SHEET_NAME = "Commercial Entities";
    private static final int LEGEND_ROWS_COUNT = 8; // rows 0-7 are title, header, legend, separator

    // Record type discriminator values (col 1)
    private static final String TYPE_CE              = "CommercialEntity";
    private static final String TYPE_ADDRESS         = "Address";
    private static final String TYPE_CONTACT         = "Contact";
    private static final String TYPE_CONTRACT        = "Contract";
    private static final String TYPE_NETWORK_PART    = "NetworkParticipant";

    private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("yyyy-MM-dd");

    private CommercialEntityImportUtil() {
    }

    // -------------------------------------------------------------------------
    // Public API
    // -------------------------------------------------------------------------

    /**
     * Parses the import file and returns one CommercialEntity per distinct CE_Row_ID.
     * Rows with an ID value in the ID column will have the corresponding id field set
     * (signalling update).  Rows without an ID will have id = null (signalling create).
     *
     * @param file the uploaded .xlsx file
     * @return ordered list of assembled CommercialEntity objects
     * @throws IOException if the file cannot be read
     */
    public static List<CommercialEntity> parseWorkbook(File file) throws IOException {
        try (FileInputStream fis = new FileInputStream(file);
             Workbook workbook = new XSSFWorkbook(fis)) {
            Sheet sheet = workbook.getSheet(SHEET_NAME);
            if (sheet == null) {
                throw new IllegalArgumentException(
                        "Expected sheet '" + SHEET_NAME + "' not found in workbook");
            }
            return parseSheet(sheet);
        }
    }

    // -------------------------------------------------------------------------
    // Internal parsing
    // -------------------------------------------------------------------------

    private static List<CommercialEntity> parseSheet(Sheet sheet) {
        // Use LinkedHashMap to preserve CE_Row_ID insertion order
        Map<String, CommercialEntity> ceMap = new LinkedHashMap<>();

        int lastRow = sheet.getLastRowNum();
        for (int r = LEGEND_ROWS_COUNT; r <= lastRow; r++) {
            Row row = sheet.getRow(r);
            if (row == null) continue;

            String ceRowId   = cellString(row, 0);
            String recordType = cellString(row, 1);

            if (ceRowId == null || recordType == null) continue;

            ceMap.computeIfAbsent(ceRowId, k -> new CommercialEntity());
            CommercialEntity ce = ceMap.get(ceRowId);

            try {
                switch (recordType) {
                    case TYPE_CE           -> applyCommercialEntityRow(ce, row);
                    case TYPE_ADDRESS      -> applyAddressRow(ce, row);
                    case TYPE_CONTACT      -> applyContactRow(ce, row);
                    case TYPE_CONTRACT     -> applyContractRow(ce, row);
                    case TYPE_NETWORK_PART -> applyNetworkParticipantRow(ce, row);
                    default                -> log.warn("Unknown record type '{}' on row {}", recordType, r);
                }
            } catch (Exception e) {
                log.warn("Error parsing row {} ({}): {}", r, recordType, e.getMessage());
            }
        }

        return new ArrayList<>(ceMap.values());
    }

    // -------------------------------------------------------------------------
    // CommercialEntity row  (cols 2-8)
    //  2: CompanyLegalName  3: EnterpriseCode  4: TaxId  5: Status  6: AdditionalInfo  7: ID
    // -------------------------------------------------------------------------
    private static void applyCommercialEntityRow(CommercialEntity ce, Row row) {
        ce.setCompanyLegalName(cellString(row, 2));
        ce.setEnterpriseCode(cellString(row, 3));
        ce.setTaxId(cellString(row, 4));
        ce.setStatus(cellString(row, 5));
        ce.setAdditionalInfo(cellString(row, 6));
        ce.setId(cellInteger(row, 7)); // null → create, non-null → update
    }

    // -------------------------------------------------------------------------
    // Address row  (cols 2-9)
    //  2: Street  3: City  4: State  5: PostalCode  6: Country  7: AddressType  8: IsPrimary  9: ID
    // -------------------------------------------------------------------------
    private static void applyAddressRow(CommercialEntity ce, Row row) {
        CommercialEntityAddress address = new CommercialEntityAddress();
        address.setStreet(cellString(row, 2));
        address.setCity(cellString(row, 3));
        address.setStateProvinceSubdivision(cellString(row, 4));
        address.setPostalCode(cellString(row, 5));
        address.setCountry(cellString(row, 6));
        address.setAddressType(cellString(row, 7));
        address.setIsPrimary(booleanValue(cellString(row, 8)));
        address.setId(cellInteger(row, 9));

        if (ce.getAddresses() == null) ce.setAddresses(new ArrayList<>());
        ce.getAddresses().add(address);
    }

    // -------------------------------------------------------------------------
    // Contact row  (cols 2-6)
    //  2: ContactName  3: ContactEmail  4: ContactType  5: IsPrimary  6: ID
    // -------------------------------------------------------------------------
    private static void applyContactRow(CommercialEntity ce, Row row) {
        CommercialEntityContact contact = new CommercialEntityContact();
        contact.setContactName(cellString(row, 2));
        contact.setContactEmail(cellString(row, 3));
        contact.setContactType(cellString(row, 4));
        contact.setIsPrimary(booleanValue(cellString(row, 5)));
        contact.setId(cellInteger(row, 6));

        if (ce.getContacts() == null) ce.setContacts(new ArrayList<>());
        ce.getContacts().add(contact);
    }

    // -------------------------------------------------------------------------
    // Contract row  (cols 2-7)
    //  2: ContractNumber  3: ContractName  4: StartDate  5: EndDate  6: ContractStatus  7: ID
    // -------------------------------------------------------------------------
    private static void applyContractRow(CommercialEntity ce, Row row) {
        CommercialEntityContract contract = new CommercialEntityContract();
        contract.setContractNumber(cellString(row, 2));
        contract.setContractName(cellString(row, 3));
        contract.setStartDate(parseDate(cellString(row, 4)));
        contract.setEndDate(parseDate(cellString(row, 5)));
        contract.setContractStatus(cellString(row, 6));
        contract.setId(cellInteger(row, 7));

        if (ce.getContracts() == null) ce.setContracts(new ArrayList<>());
        ce.getContracts().add(contract);
    }

    // -------------------------------------------------------------------------
    // NetworkParticipant row  (cols 2-4)
    //  2: InttraCompanyId  3: Name  4: ID
    // -------------------------------------------------------------------------
    private static void applyNetworkParticipantRow(CommercialEntity ce, Row row) {
        NetworkParticipant np = new NetworkParticipant();
        String inttraCompanyIdStr = cellString(row, 2);
        if (inttraCompanyIdStr != null) {
            try {
                np.setInttraCompanyId(Integer.parseInt(inttraCompanyIdStr.trim()));
            } catch (NumberFormatException e) {
                log.warn("Invalid inttraCompanyId '{}' on NetworkParticipant row", inttraCompanyIdStr);
            }
        }
        np.setName(cellString(row, 3));
        Integer npId = cellInteger(row, 4);
        if (npId != null) np.setId(npId);

        if (ce.getNetworkParticipants() == null) ce.setNetworkParticipants(new ArrayList<>());
        ce.getNetworkParticipants().add(np);
    }

    // -------------------------------------------------------------------------
    // Cell helpers
    // -------------------------------------------------------------------------

    private static String cellString(Row row, int col) {
        Cell cell = row.getCell(col);
        if (cell == null) return null;
        String value = switch (cell.getCellType()) {
            case STRING  -> cell.getStringCellValue();
            case NUMERIC -> {
                // Avoid "1.0" for integer-like numerics
                double d = cell.getNumericCellValue();
                yield d == Math.floor(d) ? String.valueOf((long) d) : String.valueOf(d);
            }
            case BOOLEAN -> String.valueOf(cell.getBooleanCellValue());
            case FORMULA -> cell.getCachedFormulaResultType() == CellType.NUMERIC
                    ? String.valueOf((long) cell.getNumericCellValue())
                    : cell.getStringCellValue();
            default      -> null;
        };
        return (value == null || value.isBlank()) ? null : value.trim();
    }

    private static Integer cellInteger(Row row, int col) {
        String s = cellString(row, col);
        if (s == null) return null;
        try {
            return Integer.parseInt(s.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static boolean booleanValue(String value) {
        return "TRUE".equalsIgnoreCase(value) || "true".equalsIgnoreCase(value) || "1".equals(value);
    }

    private static Date parseDate(String value) {
        if (value == null) return null;
        try {
            synchronized (DATE_FORMAT) {
                return DATE_FORMAT.parse(value.trim());
            }
        } catch (ParseException e) {
            log.warn("Cannot parse date '{}', expected yyyy-MM-dd", value);
            return null;
        }
    }
}





