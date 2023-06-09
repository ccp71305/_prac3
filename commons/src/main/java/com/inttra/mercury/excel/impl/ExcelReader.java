package com.inttra.mercury.excel.impl;

import lombok.extern.slf4j.Slf4j;
import org.apache.poi.openxml4j.exceptions.InvalidFormatException;
import org.apache.poi.openxml4j.exceptions.OpenXML4JException;
import org.apache.poi.openxml4j.opc.OPCPackage;
import org.apache.poi.openxml4j.opc.PackageAccess;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.util.XMLHelper;
import org.apache.poi.xssf.eventusermodel.ReadOnlySharedStringsTable;
import org.apache.poi.xssf.eventusermodel.XSSFReader;
import org.apache.poi.xssf.eventusermodel.XSSFSheetXMLHandler;
import org.apache.poi.xssf.model.StylesTable;
import org.xml.sax.ContentHandler;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;
import org.xml.sax.XMLReader;

import javax.xml.parsers.ParserConfigurationException;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.function.Consumer;

@Slf4j
public class ExcelReader {

    private final File _excelFile;
    private StylesTable styles;
    private XSSFReader xssfReader;
    private ReadOnlySharedStringsTable strings;


    public ExcelReader(File excelFile) throws OpenXML4JException, IOException, SAXException {
        this._excelFile = excelFile;
        init();
    }

    private void init() throws OpenXML4JException, IOException, SAXException {
        OPCPackage xlsxPackage = OPCPackage.open(_excelFile, PackageAccess.READ);
        strings = new ReadOnlySharedStringsTable(xlsxPackage);
        xssfReader = new XSSFReader(xlsxPackage);
        styles = xssfReader.getStylesTable();
    }

    public void processSheet(String sheetName, Consumer<ExcelRow> rowConsumer) throws IOException, InvalidFormatException, SAXException {
        XSSFReader.SheetIterator iter = (XSSFReader.SheetIterator) xssfReader.getSheetsData();
        boolean sheetFound = false;
        while(iter.hasNext()) {
            try(InputStream sheetStream = iter.next()) {
                if(iter.getSheetName().equals(sheetName)) {
                    sheetFound = true;
                    process(sheetStream, rowConsumer);
                }
            }
        }

        if(!sheetFound) {
            throw new IllegalArgumentException("Given sheet does not exist in the file ");
        }
    }


    private void process(InputStream sheetInputStream, Consumer<ExcelRow> excelRowConsumer) throws IOException, SAXException {
        DataFormatter formatter = new DataFormatter(true);
        InputSource sheetSource = new InputSource(sheetInputStream);
        try {
            XMLReader sheetParser = XMLHelper.newXMLReader();
            ContentHandler handler = new XSSFSheetXMLHandler(
                    styles, null, strings, new ExcelSheetHandler(excelRowConsumer), formatter, false);
            sheetParser.setContentHandler(handler);
            sheetParser.parse(sheetSource);
        } catch(ParserConfigurationException e) {
            throw new RuntimeException("SAX parser appears to be broken - " + e.getMessage());
        }
    }
}
