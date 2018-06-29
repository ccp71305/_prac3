package com.inttra.mercury.cam.bookingnotice.report;

import com.inttra.mercury.cam.core.model.Seaport;
import org.apache.commons.lang.StringUtils;
import org.apache.poi.ss.usermodel.Row;

import java.util.Collections;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.apache.commons.lang.StringUtils.isBlank;

public class ExcelRowEnricher {
    private static final int STATUS_COLUMN = 0;
    private static final int CARRIER_COLUMN = 1;
    private static final int CONTRACT_COLUMN = 2;
    private static final int PORT_OF_LOAD_COLUMN = 3;
    private static final int PORT_OF_DISCHARGE_COLUMN = 4;
    private static final int SAIL_DATE_COLUMN = 5;
    private static final int TEU_COLUMN = 6;
    private static final int CONTAINER_TYPE_COLUMN = 7;
    private static final int FREIGHT_FORWARDER_REFERENCE_COLUMN = 8;
    private static final int CUSTOMER_COLUMN = 9;
    private static final int RECEIVED_COLUMN = 10;

    public void enrichWithReportItem(Row row, ReportItem reportItem) {
        row.createCell(STATUS_COLUMN)
                .setCellValue(reportItem.getStatus());
        row.createCell(CARRIER_COLUMN)
                .setCellValue(formatCarrier(reportItem));
        row.createCell(CONTRACT_COLUMN)
                .setCellValue(formatContractNumber(reportItem));
        row.createCell(PORT_OF_LOAD_COLUMN)
                .setCellValue(formatPort(reportItem.getPortOfLoad()));
        row.createCell(PORT_OF_DISCHARGE_COLUMN)
                .setCellValue(formatPort(reportItem.getPortOfDischarge()));
        row.createCell(SAIL_DATE_COLUMN)
                .setCellValue(formatSailDate(reportItem));
        row.createCell(TEU_COLUMN)
                .setCellValue(formatTeu(reportItem));
        row.createCell(CONTAINER_TYPE_COLUMN)
                .setCellValue(formatContainers(reportItem));
        row.createCell(FREIGHT_FORWARDER_REFERENCE_COLUMN)
                .setCellValue(reportItem.getFreightForwarderRef());
        row.createCell(CUSTOMER_COLUMN)
                .setCellValue(formatCustomers(reportItem));
        row.createCell(RECEIVED_COLUMN)
                .setCellValue(reportItem.getReceived().toString());
    }

    private String formatContractNumber(ReportItem reportItem) {
        if (reportItem.getContractNumber() == null) {
            return StringUtils.EMPTY;
        }
        return Integer.toString(reportItem.getTotalTeu());
    }

    private String formatTeu(ReportItem reportItem) {
        return reportItem.getTotalTeu() == 0 ? StringUtils.EMPTY : Integer.toString(reportItem.getTotalTeu());
    }

    private String formatCarrier(ReportItem reportItem) {
        if (isBlank(reportItem.getCarrierName()) || isBlank(reportItem.getCarrierScac())) {
            return StringUtils.EMPTY;
        }
        return reportItem.getCarrierName() + " (" + reportItem.getCarrierScac() + ")";
    }

    private String formatPort(Seaport port) {
        if (port == null) {
            return StringUtils.EMPTY;
        }
        return port.getLocationName() + " (" + port.getUnlocCode() + ")";
    }

    private String formatCustomers(ReportItem reportItem) {
        return Stream.of(reportItem.getConsignee(), reportItem.getConsignor())
                .filter(Objects::nonNull)
                .map(customer -> customer.getName() + " (" + customer.getAlias() + ")")
                .collect(Collectors.joining(" | "));
    }

    private String formatSailDate(ReportItem reportItem) {
        if (reportItem.getSailDateUtc() == null || reportItem.getSailYearAndWeek() == null) {
            return StringUtils.EMPTY;
        }
        return reportItem.getSailDateUtc() + " (" + reportItem.getSailYearAndWeek() + ")";
    }

    private String formatContainers(ReportItem reportItem) {
        return Optional.ofNullable(reportItem.getContainerList()).orElse(Collections.emptyList()).stream()
                .filter(Objects::nonNull)
                .map(container -> container.getContainer().getCount() + " x " + container.getContainerType().getShortDescription())
                .collect(Collectors.joining(" | "));
    }
}
