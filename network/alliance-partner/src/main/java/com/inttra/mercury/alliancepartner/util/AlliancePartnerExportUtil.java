package com.inttra.mercury.alliancepartner.util;

import com.inttra.mercury.alliancepartner.model.AlliancePartner;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;

import java.util.List;

public final class AlliancePartnerExportUtil {

    private static final String EXPORT_SHEET = "Alliance Partners";

    private AlliancePartnerExportUtil() {
    }

    public static void buildExportWorkbook(Workbook workbook, List<AlliancePartner> alliancePartners) {
        Sheet sheet = workbook.createSheet(EXPORT_SHEET);

        int rowIndex = 0;
        addRow(sheet, rowIndex++,
                "alliancePartnerKey*",
            "partnerInttraCompanyId*",
                "partnerName",
            "partnerType*",
            "associatedCompanyId*",
                "associatedCompanyName",
                "alliancePartnerId");

        int partnerCounter = 1;
        for (AlliancePartner alliancePartner : alliancePartners) {
            String partnerKey = String.format("AP-%03d", partnerCounter++);
            Integer partnerCompanyId = alliancePartner.getNetworkParticipant() == null
                    ? null
                    : alliancePartner.getNetworkParticipant().getInttraCompanyId();
            String partnerName = alliancePartner.getAlliancePartnerName() != null
                    ? alliancePartner.getAlliancePartnerName()
                    : alliancePartner.getNetworkParticipant() == null ? null : alliancePartner.getNetworkParticipant().getName();

            addRow(sheet, rowIndex++,
                    partnerKey,
                    partnerCompanyId == null ? null : partnerCompanyId.toString(),
                    partnerName,
                    alliancePartner.getAlliancePartnerType(),
                    null,
                    null,
                    alliancePartner.getId() == null ? null : alliancePartner.getId().toString());

            List<NetworkParticipant> associatedNetworkParticipants = alliancePartner.getAssociatedNetworkParticipants();
            if (associatedNetworkParticipants == null) {
                continue;
            }

            for (NetworkParticipant associatedNetworkParticipant : associatedNetworkParticipants) {
                addRow(sheet, rowIndex++,
                        partnerKey,
                        null,
                        null,
                        null,
                        associatedNetworkParticipant.getInttraCompanyId() == null
                                ? null
                                : associatedNetworkParticipant.getInttraCompanyId().toString(),
                        associatedNetworkParticipant.getName(),
                    null);
            }
        }

        for (int i = 0; i <= 6; i++) {
            sheet.autoSizeColumn(i);
        }
    }

    private static void addRow(Sheet sheet, int rowIndex, String... values) {
        Row row = sheet.createRow(rowIndex);
        for (int index = 0; index < values.length; index++) {
            if (values[index] != null) {
                row.createCell(index).setCellValue(values[index]);
            }
        }
    }
}
