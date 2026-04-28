package com.inttra.mercury.alliancepartner.util;

import com.inttra.mercury.alliancepartner.model.AlliancePartner;
import com.inttra.mercury.alliancepartner.model.AlliancePartnerImportStatus;
import com.inttra.mercury.alliancepartner.model.AlliancePartnerStagingDetail;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import jakarta.ws.rs.core.StreamingOutput;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.ByteArrayOutputStream;
import java.util.List;

public final class AlliancePartnerImportResultUtil {

    private static final String SHEET_NAME = "Alliance Partners";

    private AlliancePartnerImportResultUtil() {
    }

    public static StreamingOutput buildResultWorkbook(List<AlliancePartnerStagingDetail> stagingDetails) {
        return out -> {
            try (Workbook workbook = new XSSFWorkbook()) {
                Sheet sheet = workbook.createSheet(SHEET_NAME);
                CellStyle failedStyle = buildStyle(workbook, IndexedColors.ROSE);
                CellStyle successStyle = buildStyle(workbook, IndexedColors.LIGHT_GREEN);

                Row header = sheet.createRow(0);
                header.createCell(0).setCellValue("alliancePartnerKey*");
                header.createCell(1).setCellValue("partnerInttraCompanyId*");
                header.createCell(2).setCellValue("partnerName");
                header.createCell(3).setCellValue("partnerType*");
                header.createCell(4).setCellValue("associatedCompanyId*");
                header.createCell(5).setCellValue("associatedCompanyName");
                header.createCell(6).setCellValue("alliancePartnerId");
                header.createCell(7).setCellValue("ImportStatus");
                header.createCell(8).setCellValue("ValidationMessage");

                int rowIndex = 1;
                for (AlliancePartnerStagingDetail detail : stagingDetails) {
                    AlliancePartner alliancePartner = detail.getAlliancePartner();
                    if (alliancePartner == null) {
                        continue;
                    }
                    String alliancePartnerKey = resolveAlliancePartnerKey(detail, alliancePartner);

                    CellStyle rowStyle = AlliancePartnerImportStatus.FAILED.equals(detail.getImportStatus())
                            ? failedStyle
                            : successStyle;

                    rowIndex = writeMainRow(sheet, rowIndex, alliancePartnerKey, alliancePartner, detail, rowStyle);
                    if (alliancePartner.getAssociatedNetworkParticipants() != null) {
                        for (NetworkParticipant associated : alliancePartner.getAssociatedNetworkParticipants()) {
                            rowIndex = writeAssociatedRow(sheet, rowIndex, alliancePartnerKey, associated);
                        }
                    }
                }

                for (int i = 0; i <= 8; i++) {
                    sheet.autoSizeColumn(i);
                }

                try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
                    workbook.write(baos);
                    out.write(baos.toByteArray());
                }
            }
        };
    }

    private static int writeMainRow(Sheet sheet,
            int rowIndex,
            String alliancePartnerKey,
            AlliancePartner alliancePartner,
            AlliancePartnerStagingDetail detail,
            CellStyle style) {
        Row row = sheet.createRow(rowIndex++);
        row.createCell(0).setCellValue(alliancePartnerKey);
        if (alliancePartner.getNetworkParticipant() != null
                && alliancePartner.getNetworkParticipant().getInttraCompanyId() != null) {
            row.createCell(1).setCellValue(String.valueOf(alliancePartner.getNetworkParticipant().getInttraCompanyId()));
            if (alliancePartner.getNetworkParticipant().getName() != null) {
                row.createCell(2).setCellValue(alliancePartner.getNetworkParticipant().getName());
            }
        }
        if (alliancePartner.getAlliancePartnerType() != null) {
            row.createCell(3).setCellValue(alliancePartner.getAlliancePartnerType());
        }
        if (alliancePartner.getId() != null) {
            row.createCell(6).setCellValue(String.valueOf(alliancePartner.getId()));
        }

        String status = detail.getImportStatus() != null ? detail.getImportStatus().name() : "";
        String message = detail.getImportStatusReason() != null ? detail.getImportStatusReason() : "";

        row.createCell(7).setCellValue(status);
        row.createCell(8).setCellValue(message);

        for (int i = 0; i <= 8; i++) {
            if (row.getCell(i) != null) {
                row.getCell(i).setCellStyle(style);
            }
        }

        return rowIndex;
    }

    private static int writeAssociatedRow(Sheet sheet,
            int rowIndex,
            String alliancePartnerKey,
            NetworkParticipant associated) {
        Row row = sheet.createRow(rowIndex++);
        row.createCell(0).setCellValue(alliancePartnerKey);
        if (associated.getInttraCompanyId() != null) {
            row.createCell(4).setCellValue(String.valueOf(associated.getInttraCompanyId()));
        }
        if (associated.getName() != null) {
            row.createCell(5).setCellValue(associated.getName());
        }
        return rowIndex;
    }

    private static String formatAlliancePartnerKey(Integer id) {
        if (id == null) {
            return "";
        }
        return String.format("AP-%03d", id);
    }

    private static String resolveAlliancePartnerKey(AlliancePartnerStagingDetail detail, AlliancePartner alliancePartner) {
        if (detail != null && detail.getApRowId() != null && !detail.getApRowId().isBlank()) {
            return detail.getApRowId();
        }
        return formatAlliancePartnerKey(alliancePartner.getId());
    }

    private static CellStyle buildStyle(Workbook workbook, IndexedColors color) {
        CellStyle style = workbook.createCellStyle();
        style.setFillForegroundColor(color.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        return style;
    }
}
