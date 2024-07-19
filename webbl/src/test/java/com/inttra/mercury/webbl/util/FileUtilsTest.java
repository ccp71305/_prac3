package com.inttra.mercury.webbl.util;

import org.testng.annotations.Test;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.stream.Collectors;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

import static org.assertj.core.api.Assertions.assertThat;

public class FileUtilsTest {


    @Test
    public void testZipFileCreation() throws IOException {
        InputStream pdfFileIS = FileUtilsTest.class.getClassLoader().getResourceAsStream("EGLV_000240.pdf");
        File pdfFile = new File("EGLV_000240.pdf");
        assert pdfFileIS != null;
        Files.copy(pdfFileIS, pdfFile.toPath(), StandardCopyOption.REPLACE_EXISTING);

        InputStream xmlFileIS = FileUtilsTest.class.getClassLoader().getResourceAsStream("EGLV_000240.xml");
        File xmlFile = new File("EGLV_000240.xml");
        assert xmlFileIS != null;
        Files.copy(xmlFileIS, xmlFile.toPath(), StandardCopyOption.REPLACE_EXISTING);

        File testFile = FileUtils.createZipFile(pdfFile, xmlFile);
        List<? extends ZipEntry> entries;
        try (ZipFile zipFile = new ZipFile(testFile)) {
            entries = zipFile.stream().collect(Collectors.toList());
        }
        assertThat(entries).isNotNull().hasSize(2);
        assertThat(entries.stream().map(ZipEntry::getName).collect(Collectors.toList())).containsExactlyInAnyOrder("EGLV_000240.pdf", "EGLV_000240.xml");
        pdfFile.delete();
        xmlFile.delete();
        testFile.delete();
    }

    @Test
    public void testCreateFilesFromByteArray() throws IOException {
        InputStream pdfFileIS = FileUtilsTest.class.getClassLoader().getResourceAsStream("EGLV_000240.pdf");
        assert pdfFileIS != null;
        File file = FileUtils.createFileFromBytes(pdfFileIS.readAllBytes(), "test_file.pdf");
        pdfFileIS.close();
        assertThat(file).isFile().hasFileName("test_file.pdf");
        file.delete();
    }

}