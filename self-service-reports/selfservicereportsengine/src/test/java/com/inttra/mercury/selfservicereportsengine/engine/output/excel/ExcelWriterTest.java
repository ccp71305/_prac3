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
import org.apache.poi.util.DefaultTempFileCreationStrategy;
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
import java.util.Collections;
import java.util.Random;
import java.util.UUID;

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
}