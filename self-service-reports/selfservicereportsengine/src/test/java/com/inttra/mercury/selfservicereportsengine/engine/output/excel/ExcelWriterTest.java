package com.inttra.mercury.selfservicereportsengine.engine.output.excel;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.Assert;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.UUID;

public class ExcelWriterTest {

    @Test
    public void write() throws IOException {

        String sheetName = "TestSheet1";
        ResultSheet resultSheet = ResultSheet.builder()
                .name(sheetName)
                .rowsOffSet(0)
                .results(Arrays.asList(generateTestObject(), generateTestObject(), generateTestObject()))
                .build();


        byte[] updateExcel =  ExcelWriter.write(Arrays.asList(resultSheet), getEmptyWorkBookTemplate(Collections.singletonList(sheetName)));
        Workbook resultWorkBook = new XSSFWorkbook(new ByteArrayInputStream(updateExcel));
        Assert.assertNotNull(resultWorkBook);
        Assert.assertEquals(1, resultWorkBook.getNumberOfSheets());

        Sheet testSheet = resultWorkBook.getSheet(sheetName);
        Assert.assertEquals(2, testSheet.getLastRowNum());
        validateRow(testSheet.getRow(0), true);
        validateRow(testSheet.getRow(1), true);
        validateRow(testSheet.getRow(2), true);
    }

    private void validateRow(Row row, boolean hasValue) {
        Assert.assertNotNull(row);
        // Test object contains only 3 columns.
        Assert.assertEquals(3, row.getLastCellNum());
        Assert.assertNotNull(row.getCell(0).getStringCellValue());
        Assert.assertNotNull(row.getCell(1).getNumericCellValue());
        Assert.assertNotNull(row.getCell(2).getStringCellValue());
    }

    private byte[] getEmptyWorkBookTemplate(List<String> sheetNameList) throws IOException {
        Workbook workbook = new XSSFWorkbook();
        sheetNameList.forEach(sheetName -> workbook.createSheet(sheetName));
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        workbook.write(byteArrayOutputStream);
        workbook.close();
        return byteArrayOutputStream.toByteArray();
    }

    private TestObject generateTestObject() {
        return TestObject.builder()
                .column1(UUID.randomUUID().toString())
                .column2(new Random().nextInt())
                .column3(UUID.randomUUID().toString())
                .build();
    }


    @NoArgsConstructor
    @AllArgsConstructor
    @Data
    @Builder
    public static class TestObject {

        @Column(index = 0)
        private String column1;

        @Column(index = 1)
        private int column2;

        @Column(index = 2)
        private String column3;

    }

}