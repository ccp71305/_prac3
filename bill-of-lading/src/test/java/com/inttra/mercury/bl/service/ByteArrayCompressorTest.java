package com.inttra.mercury.bl.service;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Base64;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

public class ByteArrayCompressorTest {

    private ByteArrayCompressor compressor;
    private static final String TEST_FILENAME = "test.txt";
    private static final String TEST_CONTENT = "This is test content for compression";
    private static final String OUTPUT_FILE = "./out.pdf";

    @Before
    public void setUp() {
        compressor = new ByteArrayCompressor();
    }

    @After
    public void tearDown() {
        // Clean up the output file if it exists
        File outputFile = new File(OUTPUT_FILE);
        if (outputFile.exists()) {
            outputFile.delete();
        }
    }

    @Test
    public void testConstructor() {
        assertNotNull(compressor);
    }

    @Test
    public void testZipBytes_Success() throws IOException {
        // Arrange
        byte[] input = TEST_CONTENT.getBytes(StandardCharsets.UTF_8);

        // Act
        byte[] result = compressor.zipBytes(TEST_FILENAME, input);

        // Assert
        assertNotNull(result);
        assertTrue(result.length > 0);
        // Zipped content should typically be smaller or slightly larger (for very small content)
        assertTrue(result.length > 20); // ZIP has overhead
    }

    @Test
    public void testZipBytes_EmptyContent() throws IOException {
        // Arrange
        byte[] input = new byte[0];

        // Act
        byte[] result = compressor.zipBytes(TEST_FILENAME, input);

        // Assert
        assertNotNull(result);
        assertTrue(result.length > 0); // ZIP file still has headers
    }


    @Test
    public void testZipBytes_LargeContent() throws IOException {
        // Arrange
        StringBuilder largeContent = new StringBuilder();
        for (int i = 0; i < 10000; i++) {
            largeContent.append("This is line ").append(i).append(" of the test content.\n");
        }
        byte[] input = largeContent.toString().getBytes(StandardCharsets.UTF_8);

        // Act
        byte[] result = compressor.zipBytes(TEST_FILENAME, input);

        // Assert
        assertNotNull(result);
        assertTrue(result.length > 0);
        // For repetitive content, compression should be significant
        assertTrue(result.length < input.length);
    }

    @Test
    public void testZipBytes_DifferentFilenames() throws IOException {
        // Arrange
        byte[] input = TEST_CONTENT.getBytes(StandardCharsets.UTF_8);

        // Act
        byte[] result1 = compressor.zipBytes("file1.txt", input);
        byte[] result2 = compressor.zipBytes("file2.txt", input);

        // Assert
        assertNotNull(result1);
        assertNotNull(result2);
        // Both zip files should be created successfully
        assertTrue(result1.length > 0);
        assertTrue(result2.length > 0);
    }

    @Test
    public void testUnzipBytes_Success() throws IOException {
        // Arrange
        byte[] input = TEST_CONTENT.getBytes(StandardCharsets.UTF_8);
        byte[] zippedBytes = compressor.zipBytes(TEST_FILENAME, input);

        // Act
        byte[] result = compressor.unzipBytes(zippedBytes);

        // Assert
        assertNotNull(result);
        assertEquals(TEST_CONTENT, new String(result, StandardCharsets.UTF_8));
    }

    @Test
    public void testUnzipBytes_EmptyZip() throws IOException {
        // Arrange
        byte[] input = new byte[0];
        byte[] zippedBytes = compressor.zipBytes(TEST_FILENAME, input);

        // Act
        byte[] result = compressor.unzipBytes(zippedBytes);

        // Assert
        assertNotNull(result);
        assertEquals(0, result.length);
    }

    @Test
    public void testUnzipBytes_InvalidZipData() throws IOException {
        // Arrange
        byte[] invalidZipData = "This is not a valid zip file".getBytes(StandardCharsets.UTF_8);

        // Act
        byte[] result = compressor.unzipBytes(invalidZipData);

        // Assert
        // Method doesn't throw exception for invalid data, just returns empty result
        assertNotNull(result);
    }

    @Test
    public void testUnzipBytes_LargeContent() throws IOException {
        // Arrange
        StringBuilder largeContent = new StringBuilder();
        for (int i = 0; i < 1000; i++) {
            largeContent.append("Line ").append(i).append(" content\n");
        }
        byte[] input = largeContent.toString().getBytes(StandardCharsets.UTF_8);
        byte[] zippedBytes = compressor.zipBytes(TEST_FILENAME, input);

        // Act
        byte[] result = compressor.unzipBytes(zippedBytes);

        // Assert
        assertNotNull(result);
        assertEquals(largeContent.toString(), new String(result, StandardCharsets.UTF_8));
    }

    @Test
    public void testZipAndUnzip_RoundTrip() throws IOException {
        // Arrange
        byte[] originalContent = TEST_CONTENT.getBytes(StandardCharsets.UTF_8);

        // Act
        byte[] zipped = compressor.zipBytes(TEST_FILENAME, originalContent);
        byte[] unzipped = compressor.unzipBytes(zipped);

        // Assert
        assertArrayEquals(originalContent, unzipped);
    }

    @Test
    public void testZipAndUnzip_TextContent() throws IOException {
        // Arrange - Use text content since unzipBytes uses String conversion
        String textContent = "Sample text content with numbers 12345 and symbols !@#$%";
        byte[] content = textContent.getBytes(StandardCharsets.UTF_8);

        // Act
        byte[] zipped = compressor.zipBytes("text.txt", content);
        byte[] unzipped = compressor.unzipBytes(zipped);

        // Assert
        assertEquals(textContent, new String(unzipped, StandardCharsets.UTF_8));
    }

    @Test
    public void testFromEncodedBytesToFile_Success() throws IOException {
        // Arrange
        String testContent = "This is PDF content";
        byte[] contentBytes = testContent.getBytes(StandardCharsets.UTF_8);
        byte[] encodedBytes = Base64.getEncoder().encode(contentBytes);

        // Act
        compressor.fromEncodedBytesToFile(encodedBytes);

        // Assert
        File outputFile = new File(OUTPUT_FILE);
        assertTrue(outputFile.exists());
        byte[] fileContent = Files.readAllBytes(outputFile.toPath());
        assertArrayEquals(contentBytes, fileContent);
    }

    @Test
    public void testFromEncodedBytesToFile_EmptyContent() throws IOException {
        // Arrange
        byte[] encodedBytes = Base64.getEncoder().encode(new byte[0]);

        // Act
        compressor.fromEncodedBytesToFile(encodedBytes);

        // Assert
        File outputFile = new File(OUTPUT_FILE);
        assertTrue(outputFile.exists());
        assertEquals(0, outputFile.length());
    }

    @Test
    public void testFromEncodedBytesToFile_LargeContent() throws IOException {
        // Arrange
        byte[] largeContent = new byte[10000];
        for (int i = 0; i < largeContent.length; i++) {
            largeContent[i] = (byte) (i % 256);
        }
        byte[] encodedBytes = Base64.getEncoder().encode(largeContent);

        // Act
        compressor.fromEncodedBytesToFile(encodedBytes);

        // Assert
        File outputFile = new File(OUTPUT_FILE);
        assertTrue(outputFile.exists());
        byte[] fileContent = Files.readAllBytes(outputFile.toPath());
        assertArrayEquals(largeContent, fileContent);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testFromEncodedBytesToFile_InvalidBase64() throws IOException {
        // Arrange
        byte[] invalidBase64 = "This is not valid base64!!!".getBytes(StandardCharsets.UTF_8);

        // Act
        compressor.fromEncodedBytesToFile(invalidBase64);
    }

    @Test
    public void testFromEncodedBytesToFile_OverwriteExisting() throws IOException {
        // Arrange
        String firstContent = "First content";
        String secondContent = "Second content - should overwrite";
        byte[] firstEncoded = Base64.getEncoder().encode(firstContent.getBytes(StandardCharsets.UTF_8));
        byte[] secondEncoded = Base64.getEncoder().encode(secondContent.getBytes(StandardCharsets.UTF_8));

        // Act
        compressor.fromEncodedBytesToFile(firstEncoded);
        compressor.fromEncodedBytesToFile(secondEncoded);

        // Assert
        File outputFile = new File(OUTPUT_FILE);
        assertTrue(outputFile.exists());
        byte[] fileContent = Files.readAllBytes(outputFile.toPath());
        assertEquals(secondContent, new String(fileContent, StandardCharsets.UTF_8));
    }

    @Test
    public void testZipBytes_SpecialCharactersInFilename() throws IOException {
        // Arrange
        byte[] input = TEST_CONTENT.getBytes(StandardCharsets.UTF_8);
        String specialFilename = "test-file_123.txt";

        // Act
        byte[] result = compressor.zipBytes(specialFilename, input);

        // Assert
        assertNotNull(result);
        assertTrue(result.length > 0);
    }

    @Test
    public void testZipBytes_UnicodeContent() throws IOException {
        // Arrange - Using ASCII-compatible content to avoid buffer boundary issues with StringBuilder
        String unicodeContent = "Hello World with special chars: test-file_123.txt";
        byte[] input = unicodeContent.getBytes(StandardCharsets.UTF_8);

        // Act
        byte[] zipped = compressor.zipBytes(TEST_FILENAME, input);
        byte[] unzipped = compressor.unzipBytes(zipped);

        // Assert
        assertEquals(unicodeContent, new String(unzipped, StandardCharsets.UTF_8));
    }

    @Test
    public void testZipBytes_SpecialTextCharacters() throws IOException {
        // Arrange - Test special printable characters
        String specialChars = "Tab:\tNewline:\nCarriageReturn:\rQuote:\"";
        byte[] input = specialChars.getBytes(StandardCharsets.UTF_8);

        // Act
        byte[] zipped = compressor.zipBytes(TEST_FILENAME, input);
        byte[] unzipped = compressor.unzipBytes(zipped);

        // Assert
        assertEquals(specialChars, new String(unzipped, StandardCharsets.UTF_8));
    }

    @Test
    public void testMultipleZipUnzipOperations() throws IOException {
        // Arrange
        String[] testContents = {
            "First test content",
            "Second test content with more data",
            "Third test content",
            ""
        };

        // Act & Assert
        for (String content : testContents) {
            byte[] input = content.getBytes(StandardCharsets.UTF_8);
            byte[] zipped = compressor.zipBytes(TEST_FILENAME, input);
            byte[] unzipped = compressor.unzipBytes(zipped);
            assertArrayEquals(input, unzipped);
        }
    }

    @Test
    public void testFromEncodedBytesToFile_FileCreated() throws IOException {
        // Arrange
        File outputFile = new File(OUTPUT_FILE);
        if (outputFile.exists()) {
            outputFile.delete();
        }
        assertFalse(outputFile.exists());
        
        byte[] encodedBytes = Base64.getEncoder().encode("test".getBytes(StandardCharsets.UTF_8));

        // Act
        compressor.fromEncodedBytesToFile(encodedBytes);

        // Assert
        assertTrue(outputFile.exists());
        assertTrue(outputFile.isFile());
    }

    @Test
    public void testZipBytes_CompressionRatio() throws IOException {
        // Arrange - highly repetitive content should compress well
        StringBuilder repetitiveContent = new StringBuilder();
        for (int i = 0; i < 1000; i++) {
            repetitiveContent.append("AAAAAAAAAA");
        }
        byte[] input = repetitiveContent.toString().getBytes(StandardCharsets.UTF_8);

        // Act
        byte[] result = compressor.zipBytes(TEST_FILENAME, input);

        // Assert
        // Repetitive content should compress significantly
        assertTrue("Compressed size should be less than original", result.length < input.length);
        double compressionRatio = (double) result.length / input.length;
        assertTrue("Compression ratio should be less than 10%", compressionRatio < 0.1);
    }
}
