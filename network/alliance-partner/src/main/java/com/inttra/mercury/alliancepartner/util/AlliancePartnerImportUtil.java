package com.inttra.mercury.alliancepartner.util;

import com.inttra.mercury.alliancepartner.model.AlliancePartner;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class AlliancePartnerImportUtil {

    private static final String SHEET_NAME = "Alliance Partners";

    private AlliancePartnerImportUtil() {
    }

    public static List<AlliancePartner> parseWorkbook(File file) throws IOException {
        try (FileInputStream fis = new FileInputStream(file);
                Workbook workbook = new XSSFWorkbook(fis)) {
            Sheet sheet = workbook.getSheet(SHEET_NAME);
            if (sheet == null) {
                throw new IllegalArgumentException("Expected sheet '" + SHEET_NAME + "' not found in workbook");
            }
            return parseSheet(sheet);
        }
    }

    private static List<AlliancePartner> parseSheet(Sheet sheet) {
        Map<String, AlliancePartner> grouped = new LinkedHashMap<>();

        int lastRow = sheet.getLastRowNum();
        for (int rowIndex = 1; rowIndex <= lastRow; rowIndex++) {
            Row row = sheet.getRow(rowIndex);
            if (row == null) {
                continue;
            }

            String alliancePartnerKey = cellString(row, 0);
            if (alliancePartnerKey == null) {
                continue;
            }

            AlliancePartner alliancePartner = grouped.computeIfAbsent(alliancePartnerKey, key -> {
                AlliancePartner created = new AlliancePartner();
                created.setAssociatedNetworkParticipants(new ArrayList<>());
                return created;
            });

            String partnerInttraCompanyId = cellString(row, 1);
            String partnerName = cellString(row, 2);
            String partnerType = cellString(row, 3);
            String associatedCompanyId = cellString(row, 4);
            String associatedCompanyName = cellString(row, 5);
            String alliancePartnerId = cellString(row, 6);

            Integer parsedAlliancePartnerId = parseInteger(alliancePartnerId);
            if (parsedAlliancePartnerId != null) {
                alliancePartner.setId(parsedAlliancePartnerId);
            }

            if (partnerInttraCompanyId != null || partnerName != null) {
                NetworkParticipant partnerCompany = new NetworkParticipant();
                partnerCompany.setInttraCompanyId(parseInteger(partnerInttraCompanyId));
                if (partnerName != null) {
                    partnerCompany.setName(partnerName);
                }
                alliancePartner.setNetworkParticipant(partnerCompany);
            }
            if (partnerType != null) {
                alliancePartner.setAlliancePartnerType(partnerType);
            }

            if (associatedCompanyId != null || associatedCompanyName != null) {
                NetworkParticipant associated = new NetworkParticipant();
                associated.setInttraCompanyId(parseInteger(associatedCompanyId));
                if (associatedCompanyName != null) {
                    associated.setName(associatedCompanyName);
                }
                alliancePartner.getAssociatedNetworkParticipants().add(associated);
            }
        }

        return new ArrayList<>(grouped.values());
    }



    private static Integer parseInteger(String value) {
        try {
            return Integer.parseInt(value.trim());
        } catch (Exception exception) {
            return null;
        }
    }

    private static String cellString(Row row, int col) {
        Cell cell = row.getCell(col);
        if (cell == null) {
            return null;
        }
        String value = switch (cell.getCellType()) {
            case STRING -> cell.getStringCellValue();
            case NUMERIC -> {
                double d = cell.getNumericCellValue();
                yield d == Math.floor(d) ? String.valueOf((long) d) : String.valueOf(d);
            }
            case BOOLEAN -> String.valueOf(cell.getBooleanCellValue());
            case FORMULA -> cell.getCachedFormulaResultType() == CellType.NUMERIC
                    ? String.valueOf((long) cell.getNumericCellValue())
                    : cell.getStringCellValue();
            default -> null;
        };
        return (value == null || value.isBlank()) ? null : value.trim();
    }
}
