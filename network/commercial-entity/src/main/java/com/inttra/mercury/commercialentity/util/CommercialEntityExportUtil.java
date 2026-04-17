package com.inttra.mercury.commercialentity.util;

import com.inttra.mercury.commercialentity.model.CommercialEntity;
import com.inttra.mercury.commercialentity.model.CommercialEntityAddress;
import com.inttra.mercury.commercialentity.model.CommercialEntityContact;
import com.inttra.mercury.commercialentity.model.CommercialEntityContract;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;

public final class CommercialEntityExportUtil {

    private static final String MAIN_EXPORT_SHEET = "Commercial Entities";

    private CommercialEntityExportUtil() {
    }

    public static void buildExportWorkbook(Workbook workbook, List<CommercialEntity> entities) {
        Sheet sheet = workbook.createSheet(MAIN_EXPORT_SHEET);

        int rowIndex = 0;
        addRow(sheet, rowIndex++, "Commercial Entities");
        addRow(sheet, rowIndex++,
                "CE_Row_ID\n(required)",
                "Record_Type\n(required)",
                "Field 01",
                "Field 02",
                "Field 03",
                "Field 04",
                "Field 05",
                "Field 06",
                "Field 07",
                "Field 08",
                "Field 09");

        addRow(sheet, rowIndex++, "", "CommercialEntity", "CompanyLegalName*", "EnterpriseCode", "TaxId", "Status*",
                "AdditionalInfo", "ID");
        addRow(sheet, rowIndex++, "", "Address", "Street*", "City*", "State/Province", "PostalCode", "Country*",
                "AddressType*", "IsPrimary*", "ID");
        addRow(sheet, rowIndex++, "", "Contact", "ContactName*", "ContactEmail*", "ContactType*", "IsPrimary*", "ID");
        addRow(sheet, rowIndex++, "", "Contract", "ContractNumber*", "ContractName*", "StartDate*", "EndDate",
                "ContractStatus*", "ID");
        addRow(sheet, rowIndex++, "", "NetworkParticipant", "InttraCompanyId*", "InttraCompanyName", "ID");
        addRow(sheet, rowIndex++, "↑ LEGEND (do not edit)  ↑   DATA ROWS START BELOW ↓");

        int ceCounter = 1;
        for (CommercialEntity entity : entities) {
            String ceRowId = String.format("CE-%03d", ceCounter++);
            addCommercialEntityRows(sheet, rowIndex, ceRowId, entity);

            rowIndex += 1;
            rowIndex += entity.getAddresses() == null ? 0 : entity.getAddresses().size();
            rowIndex += entity.getContacts() == null ? 0 : entity.getContacts().size();
            rowIndex += entity.getContracts() == null ? 0 : entity.getContracts().size();
            rowIndex += entity.getNetworkParticipants() == null ? 0 : entity.getNetworkParticipants().size();
        }

        for (int i = 0; i <= 10; i++) {
            sheet.autoSizeColumn(i);
        }
    }

    private static void addCommercialEntityRows(Sheet sheet, int startRowIndex, String ceRowId, CommercialEntity entity) {
        int rowIndex = startRowIndex;
        addRow(sheet, rowIndex++,
                ceRowId,
                "CommercialEntity",
                entity.getCompanyLegalName(),
                entity.getEnterpriseCode(),
                entity.getTaxId(),
                entity.getStatus(),
                entity.getAdditionalInfo(),
                entity.getId() == null ? null : entity.getId().toString());

        if (entity.getAddresses() != null) {
            for (CommercialEntityAddress address : entity.getAddresses()) {
                addRow(sheet, rowIndex++,
                        ceRowId,
                        "Address",
                        address.getStreet(),
                        address.getCity(),
                        address.getStateProvinceSubdivision(),
                        address.getPostalCode(),
                        address.getCountry(),
                        address.getAddressType(),
                        booleanToString(address.isPrimary()),
                        address.getId() == null ? null : address.getId().toString());
            }
        }

        if (entity.getContacts() != null) {
            for (CommercialEntityContact contact : entity.getContacts()) {
                addRow(sheet, rowIndex++,
                        ceRowId,
                        "Contact",
                        contact.getContactName(),
                        contact.getContactEmail(),
                        contact.getContactType(),
                        booleanToString(contact.isPrimary()),
                        contact.getId() == null ? null : contact.getId().toString());
            }
        }

        if (entity.getContracts() != null) {
            for (CommercialEntityContract contract : entity.getContracts()) {
                addRow(sheet, rowIndex++,
                        ceRowId,
                        "Contract",
                        contract.getContractNumber(),
                        contract.getContractName(),
                        formatDate(contract.getStartDate()),
                        formatDate(contract.getEndDate()),
                        contract.getContractStatus(),
                        contract.getId() == null ? null : contract.getId().toString());
            }
        }

        if (entity.getNetworkParticipants() != null) {
            for (NetworkParticipant participant : entity.getNetworkParticipants()) {
                addRow(sheet, rowIndex++,
                        ceRowId,
                        "NetworkParticipant",
                        participant.getInttraCompanyId() == null ? null : participant.getInttraCompanyId().toString(),
                        participant.getName(),
                        String.valueOf(participant.getId()));
            }
        }
    }

    private static void addRow(Sheet sheet, int rowIndex, String... values) {
        Row row = sheet.createRow(rowIndex);
        for (int i = 0; i < values.length; i++) {
            if (values[i] != null) {
                row.createCell(i).setCellValue(values[i]);
            }
        }
    }

    private static String formatDate(Date date) {
        return date == null ? null : new SimpleDateFormat("yyyy-MM-dd").format(date);
    }

    private static String booleanToString(Boolean value) {
        return value == null ? null : (value ? "TRUE" : "FALSE");
    }
}
