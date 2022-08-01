package com.inttra.mercury.selfservicereportsengine.engine.output.excel;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.util.CellAddress;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.streaming.SXSSFSheet;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;

import javax.inject.Inject;
import java.beans.PropertyDescriptor;
import java.io.ByteArrayOutputStream;
import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

// Static constants
import static com.inttra.mercury.selfservicereportsengine.engine.common.Constants.DEFAULT_DATE_FORMATTER;
import static com.inttra.mercury.selfservicereportsengine.engine.common.Constants.EXCEL_HEADER_FONT_SIZE;
import static com.inttra.mercury.selfservicereportsengine.engine.common.Constants.EXCEL_HEADER_FONT_STYLE;
import static org.apache.poi.ss.usermodel.FillPatternType.SOLID_FOREGROUND;

@Slf4j
public class ExcelWriter {

    private static final int MAX_HEADERS_ALLOWED = 5;

    @Inject
    public ExcelWriter() {

    }

    /**
     * Write Result Sheets to Excel WorkBook.
     * @param resultSheets
     * @return return byte[] representation of the excel workbook.
     *
     * Uses Apache POI SXSSFWorkbook - Implementation of the workbook.
     * This implementation is memory optimized, but need physical file temp location to store the file during creation.
     * Only 100 rows (Default settings) are present in memory, reset of the rows are flushed to disk.
     * This is forward only implementation. Once flushed to disk, the rows cannot be retrieved or modified.
     * Custom temp location is configured refer ReportEngineAppModule.java for Temp file settings.
     */
    public byte[] write(List<ResultSheet> resultSheets) {
        try(SXSSFWorkbook workbook = new SXSSFWorkbook()) {
            resultSheets.stream().forEach(resultSheet -> writeToSheet(workbook, resultSheet));
            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
            workbook.write(byteArrayOutputStream);
            workbook.close();
            return byteArrayOutputStream.toByteArray();
        }
        catch (Exception ex) {
            throw new RuntimeException("Error while generating excel workbook", ex);
        }
    }

    private void writeToSheet(SXSSFWorkbook workbook, ResultSheet resultSheet) {
        try {
            log.info("---Entering writeToSheet---");
            workbook.setCompressTempFiles(true);
            log.info("Creating sheet");
            SXSSFSheet sheet = (SXSSFSheet)workbook.createSheet(resultSheet.getName());
            log.info("Sheet Created");
            if (sheet == null) {
                throw new IllegalArgumentException("No sheet available in template with the name: " + resultSheet.getName());
            }

            int headerRowsAdded = addGroupedHeaders(resultSheet.getHeaderClass(), sheet);
            headerRowsAdded = createInfoRows(resultSheet, sheet, headerRowsAdded);
            addHeader(resultSheet.getHeaderClass(), sheet, headerRowsAdded);
            log.info("---Adding values to cells---");
            Row row = null;
            Cell cell = null;
            int rowIndex = resultSheet.getRowsOffSet();
            for (Object object : resultSheet.getResults()) {
                row = sheet.createRow(rowIndex++);
                log.info("---Row created---");
                for (Field field : object.getClass().getDeclaredFields()) {
                    Column columnAnnotation = field.getAnnotation(Column.class);
                    if(columnAnnotation != null) {
                        Object value = new PropertyDescriptor(field.getName(), field.getDeclaringClass()).getReadMethod().invoke(object);
                        cell = row.createCell(columnAnnotation.index());
                        if (value != null) {
                            if (value instanceof String) {
                                cell.setCellValue((String) value);
                            } else if (value instanceof Double) {
                                cell.setCellValue((Double) value);
                            } else if (value instanceof Integer) {
                                cell.setCellValue((Integer) value);
                            } else if (value instanceof java.util.Date) {
                                cell.setCellValue(DEFAULT_DATE_FORMATTER.format((java.util.Date) value));
                            } else if (value instanceof Boolean) {
                                cell.setCellValue((Boolean) value);
                            }
                        }
                    }
                }
            }
        }
        catch (Exception ex) {
            throw new RuntimeException("Error while writing to excel sheet" + resultSheet.getName(), ex );
        }
        log.info("---Exiting writeToSheet---");
    }

    private void addHeader(Class<?> headerClass, Sheet workSheet, int nextHeaderRow) {
        log.info("---Entering addHeader---");
        if (headerClass != null) {
            Field[] fields =  headerClass.getDeclaredFields();
            if(fields != null && fields.length > 0 && Arrays.stream(fields).anyMatch(field -> field.getAnnotation(Column.class) != null)) {
                Row headerRow = workSheet.createRow(nextHeaderRow); // header row.
                Cell cell;
                for (Field field : fields) {
                    log.info("field:"+field.getName());
                    Column columnAnnotation = field.getAnnotation(Column.class);
                    if(columnAnnotation != null) {
                        cell = headerRow.createCell(columnAnnotation.index());
                        cell.setCellValue(columnAnnotation.header());
                        cell.setCellStyle(getHeaderCellStyle(workSheet.getWorkbook()));
                        workSheet.setColumnWidth(columnAnnotation.index(), calculateColumnWidth(columnAnnotation.columnWidth()));
                    }
                }
            }
        }
        log.info("---Exiting addHeader---");
    }

    private int addGroupedHeaders(Class<?> headerClass, Sheet sheet) {
        log.info("---Entering addGroupedHeaders---");
        int groupedHeaderRowsAdded = 0;
        if (headerClass != null) {
            log.info("header class is not null");
            GroupHeaders grpHeadersAnnotation = headerClass.getAnnotation(GroupHeaders.class);
            if (grpHeadersAnnotation != null && grpHeadersAnnotation.value() != null && grpHeadersAnnotation.value().length > 0) {
                Row headerRow = null;
                for (int headerIndex = 0; headerIndex < MAX_HEADERS_ALLOWED; headerIndex++) {
                    int finalHeaderIndex = headerIndex;
                    List<GroupHeader> groupHeaderList = Arrays.stream(grpHeadersAnnotation.value())
                            .filter(Objects::nonNull)
                            .filter(annotation -> annotation.rowIndex() == finalHeaderIndex)
                            .collect(Collectors.toList());

                    if (groupHeaderList != null && !groupHeaderList.isEmpty()) {
                        headerRow = sheet.createRow(headerIndex);
                        groupedHeaderRowsAdded++;
                        for (GroupHeader grpHeader : groupHeaderList) {
                            CellRangeAddress cellAddresses = CellRangeAddress.valueOf(String.format("%s:%s", grpHeader.mergeCellsStartAt(), grpHeader.mergeCellsEndAt()));
                            Iterator<CellAddress> cellAddIterator = cellAddresses.iterator();
                            boolean firstCell = true;
                            while (cellAddIterator.hasNext()) {
                                CellAddress cellAddress = cellAddIterator.next();
                                Cell cell = headerRow.createCell(cellAddress.getColumn());
                                cell.setCellStyle(getGroupedHeaderCellStyle(sheet.getWorkbook()));
                                if (firstCell) {
                                    cell.setCellValue(grpHeader.title());
                                    firstCell = false;
                                }
                            }
                            if (grpHeader.mergeCells()) {
                                sheet.addMergedRegion(cellAddresses);
                            }
                        }
                    }
                    else {
                        log.info("---breaking addGroupedHeaders---");
                        break;
                    }
                }
            }
        }
        log.info("---Exiting addGroupedHeaders---");
        return groupedHeaderRowsAdded;
    }

    private CellStyle getHeaderCellStyle(Workbook wb) {
            CellStyle headerCellStyle = wb.createCellStyle();
            headerCellStyle = wb.createCellStyle();
            headerCellStyle.setAlignment(HorizontalAlignment.CENTER);
            headerCellStyle.setFillBackgroundColor(IndexedColors.DARK_BLUE.getIndex());
            headerCellStyle.setFillPattern(SOLID_FOREGROUND);
            Font font= wb.createFont();
            font.setFontHeightInPoints(EXCEL_HEADER_FONT_SIZE);
            font.setFontName(EXCEL_HEADER_FONT_STYLE);
            font.setColor(IndexedColors.WHITE.getIndex());
            font.setBold(true);
            font.setItalic(false);
            headerCellStyle.setFont(font);
            return headerCellStyle;
    }

    private CellStyle getGroupedHeaderCellStyle(Workbook wb) {
        CellStyle headerCellStyle = wb.createCellStyle();
        headerCellStyle = wb.createCellStyle();
        headerCellStyle.setAlignment(HorizontalAlignment.LEFT);
        headerCellStyle.setFillBackgroundColor(IndexedColors.DARK_BLUE.getIndex());
        headerCellStyle.setFillPattern(SOLID_FOREGROUND);
        Font font= wb.createFont();
        font.setFontHeightInPoints(EXCEL_HEADER_FONT_SIZE);
        font.setFontName(EXCEL_HEADER_FONT_STYLE);
        font.setColor(IndexedColors.WHITE.getIndex());
        font.setBold(true);
        font.setItalic(false);
        headerCellStyle.setFont(font);
        return headerCellStyle;
    }

    /**
     * Width of the column is set in the multiples of 256.
     * Refer sheet.setColumnWidth(int columnIndex, int width); documentation
     * @param columnWidthInCharacters
     * @return
     */
    private static int calculateColumnWidth(int columnWidthInCharacters) {
        return columnWidthInCharacters * 256;
    }


    private int createInfoRows(ResultSheet resultSheet, Sheet sheet, int headerRowsAdded) {
        log.info("---Entering createInfoRows---");
        if(null!= resultSheet.getInfo() && CollectionUtils.isNotEmpty(resultSheet.getInfo().getInfo())){
            int row = resultSheet.getInfo().getCreateAtRowIndex();
            int cell = resultSheet.getInfo().getCreateAtCellIndex();
            for(String info : resultSheet.getInfo().getInfo()) {
                Row infoRow = sheet.createRow(row);
                Cell infoCell = infoRow.createCell(cell);
                infoCell.setCellValue(info);
                ++headerRowsAdded;
                ++row;
            }
            ++headerRowsAdded;
        }
        log.info("---Exiting createInfoRows---");
        return headerRowsAdded;
    }

}
