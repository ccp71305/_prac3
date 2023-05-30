package com.inttra.mercury.excel;

import com.inttra.mercury.excel.impl.Column;
import com.inttra.mercury.excel.impl.ResultSheet;
import org.apache.poi.openxml4j.exceptions.InvalidFormatException;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFCell;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.text.ParseException;
import java.util.Date;
import java.util.List;

import static com.inttra.mercury.excel.impl.Constants.DEFAULT_DATE_FORMATTER;

public class ExcelReader {

    private final Workbook _workBook;

    private final int batchSize;

    private boolean[] endOfSheet;

    public boolean getEndOfSheet(int index) {
        return endOfSheet[index];
    }

    public ExcelReader(File excelFile, int batchSize) throws IOException, InvalidFormatException {
        this._workBook = new XSSFWorkbook(excelFile);
        this.batchSize = batchSize;
        endOfSheet = new boolean[getNumberOfSheets()];
    }

    public ResultSheet readFromSheet(ResultSheet resultSheet) {
        XSSFSheet excelSheet = (XSSFSheet) this._workBook.getSheet(resultSheet.getName());
        int excelSheetIndex = this._workBook.getSheetIndex(resultSheet.getName());
        if (excelSheet.getLastRowNum() > resultSheet.getRowsOffSet()) {
            int counter = 0;
            Integer offset = resultSheet.getRowsOffSet();
            List<Object> results = resultSheet.getResults();
            while (counter < batchSize && offset < excelSheet.getLastRowNum()) {
                counter++;
                XSSFRow row = excelSheet.getRow(offset);
                try {
                    Object result = resultSheet.getHeaderClass().getDeclaredConstructor().newInstance();
                    for (Field field : resultSheet.getHeaderClass().getDeclaredFields()) {
                        Column columnAnnotation = field.getAnnotation(Column.class);
                        if(columnAnnotation != null) {
                            field.setAccessible(true);
                            XSSFCell cell = row.getCell(columnAnnotation.index());
                            Class fieldClass = field.getType();
                            if (fieldClass == String.class) {
                                field.set(result, cell != null ? cell.getStringCellValue() : "");
                            } else if (fieldClass == int.class) {
                                field.set(result,  cell != null ? ((int) cell.getNumericCellValue()) : 0);
                            } else if (fieldClass == double.class) {
                                field.set(result,  cell != null ? cell.getNumericCellValue() : 0);
                            } else if (fieldClass == boolean.class) {
                                field.set(result,  cell != null ?  cell.getBooleanCellValue() : false);
                            } else if (fieldClass == Integer.class) {
                                field.set(result,  cell != null ? Integer.valueOf((int) cell.getNumericCellValue()) : 0);
                            } else if (fieldClass == Double.class) {
                                field.set(result,  cell != null ? Double.valueOf(cell.getNumericCellValue()) : 0);
                            } else if (fieldClass == Boolean.class) {
                                field.set(result,  cell != null ?  Boolean.valueOf(cell.getBooleanCellValue()) : false);
                            } else if (fieldClass == Date.class) {
                                field.set(result, cell != null ?  (DEFAULT_DATE_FORMATTER.parse(cell.getStringCellValue())) : null);
                            } else if (fieldClass.isEnum()) {
                                String cellValue = cell != null ? cell.getStringCellValue() : "";
                                Enum<?> enumValue = Enum.valueOf((Class<Enum>) fieldClass, cellValue);
                                field.set(result, enumValue);
                            } else {
                                field.set(result, null);
                            }
                        }
                    }
                    results.add(result);

                } catch (IllegalAccessException e) {
                    e.printStackTrace();
                } catch (InvocationTargetException e) {
                    e.printStackTrace();
                } catch (InstantiationException e) {
                    e.printStackTrace();
                } catch (NoSuchMethodException e) {
                    e.printStackTrace();
                } catch (ParseException e) {
                    e.printStackTrace();
                }
                offset++;
            }
            resultSheet.setResults(results);
        }

        this.endOfSheet[excelSheetIndex] = excelSheet.getLastRowNum() > resultSheet.getRowsOffSet() ? false : true;
        return resultSheet;
    }

    public int getSheetIndex(String sheetName) {
        return this._workBook.getSheetIndex(sheetName);
    }

    public void close() throws Exception {
        if(this._workBook != null) {
            this._workBook.close();
        }
    }

    public int getNumberOfSheets() {
        return this._workBook.getNumberOfSheets();
    }

    public boolean validateSheetNames(List<String> sheetNames) {
        for (String sheetName: sheetNames) {
            if (this._workBook.getSheetIndex(sheetName) == -1) {
                return true;
            }
        }
        return false;
    }

    public boolean validateSheetsColumns(List<String[]> columns) {
        for (int i = 0; i < getNumberOfSheets(); i++) {
            XSSFRow row = (XSSFRow) this._workBook.getSheetAt(i).getRow(0);
            for (int j = row.getFirstCellNum(); j < row.getLastCellNum(); j++) {
                if(! row.getCell(j).getStringCellValue().equals(columns.get(i)[j])) {
                    return true;
                }
            }
        }
        return false;
    }
}
