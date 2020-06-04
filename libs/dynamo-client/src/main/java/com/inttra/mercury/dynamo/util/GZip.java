package com.inttra.mercury.dynamo.util;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

/**
 * Compression utility
 *
 */
public class GZip {
    private final static int BUFFER_SIZE = 1024;

    /**
     * Compress source data array, using GZIP compression format
     * @param uncompressedData Source byte array
     * @return Byte array containing compressed data
     * @throws IOException If an I/O error has occurred.
     */
    public static byte[] compress(final byte[] uncompressedData) throws IOException {
        if (uncompressedData == null) {
            throw new IllegalArgumentException("Data Array is required");
        }
        try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream(uncompressedData.length);
             GZIPOutputStream gzipOut = new GZIPOutputStream(outputStream);) {
            gzipOut.write(uncompressedData);
            gzipOut.close();
            return outputStream.toByteArray();
        }
    }

    /**
     * Decompresses array into source data array
     * @param compressedData Byte array containing compressed data in GZIP format
     * @return Byte array containing uncompressed source data
     * @throws IOException If an I/O error has occurred.
     */
    public static byte[] decompress(final byte[] compressedData) throws IOException {
        if (compressedData == null) {
            throw new IllegalArgumentException("Compressed Data Array is required");
        }
        try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
             final GZIPInputStream gzipIn = new GZIPInputStream(new ByteArrayInputStream(compressedData));) {
            byte[] buffer = new byte[BUFFER_SIZE];
            int len;
            while ((len = gzipIn.read(buffer)) > 0) {
                outputStream.write(buffer, 0, len);
            }
            return outputStream.toByteArray();
        }
    }
}
