package com.inttra.mercury.cam.bookingnotice.report.excel;

import com.inttra.mercury.cam.bookingnotice.report.DailyReportPresenter;
import com.inttra.mercury.cam.bookingnotice.report.ReportItem;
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
public class ExcelDailyReportPresenter implements DailyReportPresenter {
    private static final String DAILY_TEMPLATE = "com/inttra/mercury/cam/bookingnotices/report/templates/daily.xlsx";
    private static final String RECONCILED_SHEET_NAME = "Reconciled";
    private static final String EXCEPTIONS_SHEET_NAME = "Exceptions";
    private static final String NO_DATA = "No Booking Notices.";
    private static final int HEADER_ROW_INDEX = 0;
    private static final int START_ROW_INDEX = HEADER_ROW_INDEX + 1;

    private final ExcelRowEnricher excelRowEnricher = new ExcelRowEnricher();

    @Override
    public InputStream createReport(List<ReportItem> reconciledItems, List<ReportItem> exceptionItems) {
        InputStream excelInputStream = getClass().getClassLoader().getResourceAsStream(DAILY_TEMPLATE);

        try (Workbook workbook = new XSSFWorkbook(excelInputStream)) {
            populateWorkbook(workbook, reconciledItems, exceptionItems);
            return createStream(workbook);
        } catch (IOException e) {
            log.error("Cannot compose excel report", e);
            throw new RuntimeException(e);
        }
    }

    private void populateWorkbook(Workbook workbook, List<ReportItem> reconciledItems, List<ReportItem> exceptionItems) {
        Sheet reconciledSheet = workbook.getSheet(RECONCILED_SHEET_NAME);
        populateSheet(reconciledSheet, reconciledItems);

        Sheet exceptionsSheet = workbook.getSheet(EXCEPTIONS_SHEET_NAME);
        populateSheet(exceptionsSheet, exceptionItems);
    }

    private void populateSheet(Sheet sheet, List<ReportItem> reportItems) {
        if (reportItems.isEmpty()) {
            sheet.createRow(START_ROW_INDEX).createCell(0).setCellValue(NO_DATA);
        } else {
            int currentIndex = START_ROW_INDEX;
            for (ReportItem item : reportItems) {
                Row row = sheet.createRow(currentIndex++);
                excelRowEnricher.enrichWithReportItem(row, item);
            }
            resizeColumnsToFitContent(sheet);
        }
    }

    private void resizeColumnsToFitContent(Sheet sheet) {
        short lastColumnIndex = sheet.getRow(HEADER_ROW_INDEX).getLastCellNum();
        for (int columnIndex = 0; columnIndex <= lastColumnIndex; columnIndex++) {
            sheet.autoSizeColumn(columnIndex);
        }
    }

    private InputStream createStream(Workbook workbook) throws IOException {
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        workbook.write(outputStream);
        return new ByteArrayInputStream(outputStream.toByteArray());
    }
}
