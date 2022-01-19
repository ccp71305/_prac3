package com.inttra.mercury.selfservicereportsengine.engine.output.excel;

import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.yaml.snakeyaml.introspector.PropertyUtils;

import java.beans.PropertyDescriptor;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.util.List;

import static com.inttra.mercury.selfservicereportsengine.engine.common.Constants.DEFAULT_DATE_FORMATTER;

@Slf4j
public class ExcelWriter {

    public static ByteArrayInputStream write(List<ResultSheet> resultSheets, InputStream excelTemplateAsStream) throws IOException {
        if(excelTemplateAsStream == null) {
            throw new IllegalArgumentException("Excel Template cannot be empty");
        }

        Workbook workbook = new XSSFWorkbook(excelTemplateAsStream);
        resultSheets.stream().forEach(resultSheet -> writeToSheet(workbook, resultSheet));
        return getInputStream(workbook);
    }

    private static ByteArrayInputStream getInputStream(Workbook workbook) throws IOException {
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        workbook.write(byteArrayOutputStream);
        workbook.close();
        return new ByteArrayInputStream(byteArrayOutputStream.toByteArray());
    }

    private static void writeToSheet(Workbook workbook, ResultSheet resultSheet) {
        try {
            Sheet sheet = workbook.getSheet(resultSheet.getName());
            if (sheet == null) {
                throw new IllegalArgumentException("No sheet available in template with the name: " + resultSheet.getName());
            }

            int rowIndex = resultSheet.getRowsOffSet();
            Row row = null;
            Cell cell = null;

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
}
