package com.inttra.mercury.txtracking.service;

import com.inttra.mercury.cloudsdk.storage.api.StorageClient;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;
import org.junit.runners.Parameterized.Parameters;

import java.io.ByteArrayInputStream;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;

import static java.time.Duration.ofMinutes;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(Parameterized.class)
public class S3SignatureServiceTest {
    
    private StorageClient s3Client;
    private S3SignatureService service;
    
    private final String input;
    private final String expected;
    
    public S3SignatureServiceTest(String input, String expected) {
        this.input = input;
        this.expected = expected;
    }
    
    @Parameters(name = "{index}: extractFileNameFromPath({0})={1}")
    public static Object[][] data() {
        return new Object[][]{
            {"file.txt", "file.txt"},
            {"path/to/file.txt", "file.txt"},
            {"another/path/file.csv", "file.csv"},
            {"", null},
            {"/", "/"},
            {"null", "null"},
            {"noSlashFile", "noSlashFile"},
            {"folder/", "folder/"},
            {"folder//file.txt", "file.txt"}
        };
    }
    
    @Before
    public void setUp() {
        s3Client = mock(StorageClient.class);
        service = new S3SignatureService(s3Client);
    }
    
    @Test
    public void getPresignedUrl_shouldCallGeneratePresignedUrlWithCorrectParams() {
        String bucket = "bucket";
        String key = "key";
        String fileName = "path/to/file.txt";
        String expectedUrl = "http://presigned.url";
        when(s3Client.generatePresignedUrl(eq(bucket), eq(key), any(), eq("file.txt"))).thenReturn(expectedUrl);
        
        String url = service.getPresignedUrl(bucket, key, fileName);
        
        assertThat(url).isEqualTo(expectedUrl);
        verify(s3Client).generatePresignedUrl(eq(bucket), eq(key), eq(ofMinutes(60)), eq("file.txt"));
    }
    
    @Test
    public void writeToS3_shouldCallPutObjectWithStringContent() {
        String bucket = "bucket";
        String reportName = "report.txt";
        String content = "data";
        service.writeToS3(bucket, reportName, content);
        
        verify(s3Client).putObject(bucket, reportName, content);
    }
    
    @Test
    public void writeToS3_shouldCallPutObjectWithInputStream() {
        String bucket = "bucket";
        String reportName = "report.txt";
        StringBuilder content = new StringBuilder("data");
        ByteArrayInputStream inputStream = new ByteArrayInputStream(content.toString().getBytes(StandardCharsets.UTF_8));
        
        service.writeToS3(bucket, reportName, content, inputStream);
        
        verify(s3Client).putObject(eq(bucket), eq(reportName), eq(inputStream), eq((long)content.length()));
    }
    
    @Test
    public void extractFileNameFromPath_shouldExtractCorrectFileName() throws Exception {
        String result = invokeExtractFileNameFromPath(input);
        if (expected == null) {
            assertThat(result).isNull();
        } else {
            assertThat(result).isEqualTo(expected);
        }
    }
    
    // Use reflection to test a private method
    private String invokeExtractFileNameFromPath(String input) throws Exception {
        Method method = S3SignatureService.class.getDeclaredMethod("extractFileNameFromPath", String.class);
        method.setAccessible(true);
        return (String) method.invoke(service, input);
    }
}