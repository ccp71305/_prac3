package com.inttra.mercury.bl.service;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Base64;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

public class ByteArrayCompressor {

    public byte[] zipBytes(String filename, byte[] input) throws IOException {
        try (
                ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
                ZipOutputStream zipOutputStream = new ZipOutputStream(byteArrayOutputStream)) {

            ZipEntry entry = new ZipEntry(filename);
            entry.setSize(input.length);
            zipOutputStream.putNextEntry(entry);
            zipOutputStream.write(input);
            zipOutputStream.closeEntry();
            return byteArrayOutputStream.toByteArray();
        }
    }

    public byte[] unzipBytes(byte[] input) throws IOException {
        try (
                ByteArrayInputStream byteArrayInputStream = new ByteArrayInputStream(input);
                ZipInputStream zipInputStream = new ZipInputStream(byteArrayInputStream)) {

            StringBuilder stringBuilder = new StringBuilder();
            byte[] buffer = new byte[1024];
            int read;
            while ((zipInputStream.getNextEntry())!= null) {
                while ((read = zipInputStream.read(buffer, 0, 1024)) >= 0) {
                    stringBuilder.append(new String(buffer, 0, read));
                }
            }
            return stringBuilder.toString().getBytes();
        }
    }

    public void fromEncodedBytesToFile(byte[] encodedBytes) throws IOException {
        byte[] decodedBytes = Base64.getDecoder().decode(encodedBytes);
        File f2 = new File("./out.pdf");
        FileOutputStream fos = new FileOutputStream(f2);
        fos.write(decodedBytes);
        fos.flush();
        fos.close();
    }
}
