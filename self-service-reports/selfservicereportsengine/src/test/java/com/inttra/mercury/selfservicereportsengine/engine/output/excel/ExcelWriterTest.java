package com.inttra.mercury.selfservicereportsengine.engine.output.excel;

import com.inttra.mercury.excel.temp.InttraTempFileCreationStrategy;
import com.inttra.mercury.selfservicereportsengine.engine.common.FontsModule;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.util.TempFile;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.Arrays;
import java.util.Collections;
import java.util.Random;
import java.util.UUID;

import static org.junit.Assert.*;

public class ExcelWriterTest {

    private ExcelWriter excelWriter;

    @Before
    public void setUp() throws Exception {
        FontsModule.getNewInstance().configureCustomFonts();
        TempFile.setTempFileCreationStrategy(new InttraTempFileCreationStrategy(new File("/poitemp")));
        excelWriter = new ExcelWriter();
    }

    @After
    public void cleanUp() throws Exception {
        File tempFolder = new File("/poitemp");
        Assert.assertTrue(tempFolder.isDirectory());

        for (File tempFile : tempFolder.listFiles()) {
            Files.delete(tempFile.toPath());
        }

        tempFolder.delete();
    }
    @Test
    public void write() throws IOException {

        String sheetName = "TestSheet";
        ResultSheet resultSheet = ResultSheet.builder()
                .headerClass(TestObject.class)
                .rowsOffSet(2)
                .name(sheetName)
                .results(Collections.singletonList(generateTestObject()))
                .build();

        byte[] updateExcel = excelWriter.write(Collections.singletonList(resultSheet));
        Workbook resultWorkBook = new XSSFWorkbook(new ByteArrayInputStream(updateExcel));
        Assert.assertNotNull(resultWorkBook);
        Assert.assertEquals(1, resultWorkBook.getNumberOfSheets());

        Sheet testSheet = resultWorkBook.getSheet(sheetName);
        Assert.assertEquals(2, testSheet.getLastRowNum());
        validateRow(testSheet.getRow(0));
        resultWorkBook.close();
    }

    private void validateRow(Row row) {
        Assert.assertNotNull(row);
        // Test object contains only 3 columns.
        Assert.assertEquals(3, row.getLastCellNum());
        Assert.assertNotNull(row.getCell(0).getStringCellValue());
        Assert.assertNotNull(row.getCell(1).getNumericCellValue());
        Assert.assertNotNull(row.getCell(2).getStringCellValue());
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
    @GroupHeaders(value = {
            @GroupHeader(rowIndex = 0, title = "Source: TESTING", mergeCells = true, mergeCellsStartAt = "A1", mergeCellsEndAt = "C1")
    })
    public static class TestObject {

        @Column(index = 0, header = "Column 1", columnWidth = 50)
        private String column1;

        @Column(index = 1, header = "Column 2", columnWidth = 50)
        private int column2;

        @Column(index = 2, header = "Column 3", columnWidth = 50)
        private String column3;

    }

    @Test
    public void testWriteWithMultipleSheets() throws IOException {
        ResultSheet sheet1 = ResultSheet.builder()
                .headerClass(TestObject.class)
                .rowsOffSet(2)
                .name("Sheet1")
                .results(Collections.singletonList(generateTestObject()))
                .build();

        ResultSheet sheet2 = ResultSheet.builder()
                .headerClass(TestObject.class)
                .rowsOffSet(1)
                .name("Sheet2")
                .results(Arrays.asList(generateTestObject(), generateTestObject()))
                .build();

        byte[] updateExcel = excelWriter.write(Arrays.asList(sheet1, sheet2));
        Workbook resultWorkBook = new XSSFWorkbook(new ByteArrayInputStream(updateExcel));

        assertEquals(2, resultWorkBook.getNumberOfSheets());
        assertEquals("Sheet1", resultWorkBook.getSheetAt(0).getSheetName());
        assertEquals("Sheet2", resultWorkBook.getSheetAt(1).getSheetName());
        
        resultWorkBook.close();
    }

    @Test
    public void testWriteWithEmptyResults() throws IOException {
        ResultSheet resultSheet = ResultSheet.builder()
                .headerClass(TestObject.class)
                .rowsOffSet(2)
                .name("EmptySheet")
                .results(Collections.emptyList())
                .build();

        byte[] updateExcel = excelWriter.write(Collections.singletonList(resultSheet));
        Workbook resultWorkBook = new XSSFWorkbook(new ByteArrayInputStream(updateExcel));
        
        assertNotNull(resultWorkBook);
        assertEquals(1, resultWorkBook.getNumberOfSheets());
        
        Sheet sheet = resultWorkBook.getSheet("EmptySheet");
        // Should have grouped header row (row 0) and column header row (row 1)
        assertEquals(1, sheet.getLastRowNum());
        
        resultWorkBook.close();
    }

    @Test
    public void testWriteWithNullHeaderClass() throws IOException {
        ResultSheet resultSheet = ResultSheet.builder()
                .headerClass(null)
                .rowsOffSet(0)
                .name("NoHeaderSheet")
                .results(Collections.singletonList(generateSimpleObject()))
                .build();

        byte[] updateExcel = excelWriter.write(Collections.singletonList(resultSheet));
        Workbook resultWorkBook = new XSSFWorkbook(new ByteArrayInputStream(updateExcel));
        
        assertNotNull(resultWorkBook);
        assertEquals(1, resultWorkBook.getNumberOfSheets());
        
        resultWorkBook.close();
    }

    @Test
    public void testWriteWithDifferentDataTypes() throws IOException {
        ResultSheet resultSheet = ResultSheet.builder()
                .headerClass(ComplexTestObject.class)
                .rowsOffSet(1)
                .name("ComplexSheet")
                .results(Collections.singletonList(generateComplexTestObject()))
                .build();

        byte[] updateExcel = excelWriter.write(Collections.singletonList(resultSheet));
        Workbook resultWorkBook = new XSSFWorkbook(new ByteArrayInputStream(updateExcel));
        
        assertNotNull(resultWorkBook);
        assertEquals(1, resultWorkBook.getNumberOfSheets());
        
        Sheet sheet = resultWorkBook.getSheet("ComplexSheet");
        Row dataRow = sheet.getRow(1);
        assertNotNull(dataRow);
        
        resultWorkBook.close();
    }

    @Test(expected = RuntimeException.class)
    public void testWriteWithException() {
        // Create a result sheet that will cause an exception during writing
        ResultSheet resultSheet = ResultSheet.builder()
                .headerClass(InvalidTestObject.class)
                .rowsOffSet(0)
                .name("InvalidSheet")
                .results(Collections.singletonList(new InvalidTestObject()))
                .build();

        excelWriter.write(Collections.singletonList(resultSheet));
    }

    @Test
    public void testWriteWithMultipleGroupHeaders() throws IOException {
        ResultSheet resultSheet = ResultSheet.builder()
                .headerClass(MultiGroupHeaderObject.class)
                .rowsOffSet(3)
                .name("MultiHeaderSheet")
                .results(Collections.singletonList(generateMultiGroupHeaderObject()))
                .build();

        byte[] updateExcel = excelWriter.write(Collections.singletonList(resultSheet));
        Workbook resultWorkBook = new XSSFWorkbook(new ByteArrayInputStream(updateExcel));
        
        assertNotNull(resultWorkBook);
        assertEquals(1, resultWorkBook.getNumberOfSheets());
        
        Sheet sheet = resultWorkBook.getSheet("MultiHeaderSheet");
        // Should have 2 grouped header rows + 1 column header row + 1 data row
        assertEquals(3, sheet.getLastRowNum());
        
        resultWorkBook.close();
    }

    @Test
    public void testWriteWithNoColumnAnnotations() throws IOException {
        ResultSheet resultSheet = ResultSheet.builder()
                .headerClass(NoColumnAnnotationObject.class)
                .rowsOffSet(0)
                .name("NoColumnSheet")
                .results(Collections.singletonList(new NoColumnAnnotationObject()))
                .build();

        byte[] updateExcel = excelWriter.write(Collections.singletonList(resultSheet));
        Workbook resultWorkBook = new XSSFWorkbook(new ByteArrayInputStream(updateExcel));
        
        assertNotNull(resultWorkBook);
        assertEquals(1, resultWorkBook.getNumberOfSheets());
        
        resultWorkBook.close();
    }

    private Object generateSimpleObject() {
        return "Simple String Object";
    }

    private ComplexTestObject generateComplexTestObject() {
        return ComplexTestObject.builder()
                .stringField("Test String")
                .intField(42)
                .doubleField(3.14)
                .dateField(new java.util.Date())
                .booleanField(true)
                .nullField(null)
                .build();
    }

    private MultiGroupHeaderObject generateMultiGroupHeaderObject() {
        return MultiGroupHeaderObject.builder()
                .field1("Value 1")
                .field2("Value 2")
                .build();
    }

    @NoArgsConstructor
    @AllArgsConstructor
    @Data
    @Builder
    public static class ComplexTestObject {
        @Column(index = 0, header = "String Field")
        private String stringField;

        @Column(index = 1, header = "Int Field")
        private Integer intField;

        @Column(index = 2, header = "Double Field")
        private Double doubleField;

        @Column(index = 3, header = "Date Field")
        private java.util.Date dateField;

        @Column(index = 4, header = "Boolean Field")
        private Boolean booleanField;

        @Column(index = 5, header = "Null Field")
        private String nullField;
    }

    @NoArgsConstructor
    @AllArgsConstructor
    @Data
    @Builder
    @GroupHeaders(value = {
            @GroupHeader(rowIndex = 0, title = "First Group", mergeCells = true, mergeCellsStartAt = "A1", mergeCellsEndAt = "B1"),
            @GroupHeader(rowIndex = 1, title = "Second Group", mergeCells = true, mergeCellsStartAt = "A2", mergeCellsEndAt = "B2")
    })
    public static class MultiGroupHeaderObject {
        @Column(index = 0, header = "Field 1")
        private String field1;

        @Column(index = 1, header = "Field 2")
        private String field2;
    }

    public static class NoColumnAnnotationObject {
        @SuppressWarnings("unused")
        private String fieldWithoutAnnotation = "test";
    }

    public static class InvalidTestObject {
        @Column(index = 0, header = "Invalid Field")
        private String field = "test";
        
        // This will cause an exception during reflection
        @SuppressWarnings("unused")
        private String getField() {
            throw new RuntimeException("Intentional exception for testing");
        }
    }
}