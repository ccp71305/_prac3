// Java
package com.inttra.mercury.rates.common;

import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GZipTest {

    @Test
    void testCompress_ValidData() throws IOException {
        byte[] data = "Test data".getBytes();
        byte[] compressed = GZip.compress(data);

        assertNotNull(compressed);
        assertTrue(compressed.length > 0);
    }

    @Test
    void testCompress_EmptyData() throws IOException {
        byte[] data = new byte[0];
        byte[] compressed = GZip.compress(data);

        assertNotNull(compressed);
        assertTrue(compressed.length > 0);
    }

    @Test
    void testCompress_NullData() {
        assertThrows(NullPointerException.class, () -> GZip.compress(null));
    }

    @Test
    void testDecompress_ValidCompressedData() throws IOException {
        byte[] data = "Test data".getBytes();
        byte[] compressed = GZip.compress(data);
        byte[] decompressed = GZip.decompress(compressed);

        assertNotNull(decompressed);
        assertArrayEquals(data, decompressed);
    }

    @Test
    void testDecompress_InvalidCompressedData() {
        byte[] invalidData = "Invalid compressed data".getBytes();

        assertThrows(IOException.class, () -> GZip.decompress(invalidData));
    }

    @Test
    void testDecompress_NullData() {
        assertThrows(NullPointerException.class, () -> GZip.decompress(null));
    }

    @Test
    void testDecompress_EmptyCompressedData() {
        byte[] emptyData = new byte[0];

        assertThrows(IOException.class, () -> GZip.decompress(emptyData));
    }
}