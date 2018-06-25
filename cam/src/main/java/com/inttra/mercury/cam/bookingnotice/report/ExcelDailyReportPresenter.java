package com.inttra.mercury.cam.bookingnotice.report;

import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;

@Slf4j
public class ExcelDailyReportPresenter implements ReportPresenter {
    private static final String DAILY_TEMPLATE = "com/inttra/mercury/cam/bookingnotices/report/templates/daily.xlsx";
    private static final String RECONCILED_SHEET_NAME = "Reconciled";
    private static final String EXCEPTIONS_SHEET_NAME = "Exceptions";
    private static final String NO_DATA = "No Booking Notices submitted.";

    @Override
    public InputStream createReport(List<ReportItem> reportItems) {
        InputStream excelInputStream = getClass().getClassLoader().getResourceAsStream(DAILY_TEMPLATE);

        try (Workbook workbook = new XSSFWorkbook(excelInputStream)) {
            populateSheets(reportItems, workbook);
            return createStream(workbook);
        } catch (IOException e) {
            log.error("Cannot compose excel report", e);
            throw new RuntimeException(e);
        }
    }

    private void populateSheets(List<ReportItem> reportItems, Workbook workbook) {
        Sheet reconciled = workbook.getSheet(RECONCILED_SHEET_NAME);
        Sheet exceptions = workbook.getSheet(EXCEPTIONS_SHEET_NAME);

        populateRows(reportItems, reconciled, ReportItem.ReportRecordType.RECONCILED);
        populateRows(reportItems, exceptions, ReportItem.ReportRecordType.EXCEPTION);
    }

    private void populateRows(List<ReportItem> reportItems, Sheet sheet, ReportItem.ReportRecordType reportRecordType) {
        int newRowIdx = 1;
        if (reportItems.isEmpty()) {
            sheet.createRow(newRowIdx)
                    .createCell(0)
                    .setCellValue(NO_DATA);
        } else {
            for (ReportItem item : reportItems) {
                if (item.getReportRecordType() == reportRecordType) {
                    Row row = sheet.createRow(newRowIdx);
                    populateCells(item, row);
                }
                newRowIdx++;
            }
        }
    }

    private void populateCells(ReportItem item, Row row) {
        row.createCell(0).setCellValue(item.getStatus());
    }

    private InputStream createStream(Workbook workbook) throws IOException {
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        workbook.write(outputStream);
        return new ByteArrayInputStream(outputStream.toByteArray());
    }
}
