package com.inttra.mercury.geography.excel;

import lombok.extern.slf4j.Slf4j;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellAddress;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.streaming.DeferredSXSSFWorkbook;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import javax.inject.Inject;
import java.beans.PropertyDescriptor;
import java.io.ByteArrayOutputStream;
import java.lang.reflect.Field;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import static org.apache.poi.ss.usermodel.FillPatternType.SOLID_FOREGROUND;

@Slf4j
public class ExcelWriter {

    private static final int MAX_HEADERS_ALLOWED = 5;

    public static final String EXCEL_HEADER_FONT_STYLE = "Open Sans";
    public static final short EXCEL_HEADER_FONT_SIZE = 11;

    public static final String DEFAULT_PARAM_DATETIME_FORMAT = "dd-MMM-yyyy HH:mm:ss";
    public static final SimpleDateFormat DEFAULT_DATE_FORMATTER = new SimpleDateFormat(DEFAULT_PARAM_DATETIME_FORMAT);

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
        try(Workbook workbook = new SXSSFWorkbook()) {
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

    public void writeToSheet(Workbook workbook, ResultSheet resultSheet) {
        try {
            Sheet sheet = workbook.createSheet(resultSheet.getName());
            if (sheet == null) {
                throw new IllegalArgumentException("No sheet available in template with the name: " + resultSheet.getName());
            }

            int headerRowsAdded = addGroupedHeaders(resultSheet.getHeaderClass(), sheet);
            addHeader(resultSheet.getHeaderClass(), sheet, headerRowsAdded);
            Row row = null;
            Cell cell = null;
            int rowIndex = resultSheet.getRowsOffSet();
            for (Object object : resultSheet.getResults()) {
                row = sheet.createRow(rowIndex++);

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
    }

    public void writeToExisingSheet(Workbook workbook, ResultSheet resultSheet, int sheetNumber) {
        try {
            Sheet sheet = workbook.getSheetAt(sheetNumber);
            if (sheet == null) {
                throw new IllegalArgumentException("No sheet available in template with the name: " + resultSheet.getName());
            }

            Row row = null;
            Cell cell = null;
            int rowIndex = resultSheet.getRowsOffSet();
            for (Object object : resultSheet.getResults()) {
                row = sheet.createRow(rowIndex++);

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
    }


    private void addHeader(Class<?> headerClass, Sheet workSheet, int nextHeaderRow) {
        if (headerClass != null) {
            Field[] fields =  headerClass.getDeclaredFields();
            if(fields != null && fields.length > 0 && Arrays.stream(fields).anyMatch(field -> field.getAnnotation(Column.class) != null)) {
                Row headerRow = workSheet.createRow(nextHeaderRow); // header row.
                Cell cell;
                for (Field field : fields) {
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
    }

    private int addGroupedHeaders(Class<?> headerClass, Sheet sheet) {
        int groupedHeaderRowsAdded = 0;
        if (headerClass != null) {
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
                        break;
                    }
                }
            }
        }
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

    public Workbook createWorkbook() {
        return new SXSSFWorkbook();
    }
}
