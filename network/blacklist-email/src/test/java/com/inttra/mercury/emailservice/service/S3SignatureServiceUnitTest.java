package com.inttra.mercury.emailservice.service;

import com.inttra.mercury.cloudsdk.storage.api.StorageClient;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class S3SignatureServiceUnitTest {

    @Mock
    private StorageClient s3Client;

    @InjectMocks
    private S3SignatureService uut;

    @Test
    void toString_doesNotThrow() {
        assertDoesNotThrow(() -> String.valueOf(uut));
    }

    @Test
    void getPresignedUrl_returnsOrDoesNotThrow() {
        when(s3Client.generatePresignedUrl(anyString(), anyString(), any(Duration.class), any()))
            .thenReturn("https://presigned-url");
        
        assertDoesNotThrow(() -> {
            var result = uut.getPresignedUrl("bucket", "key");
            assertNotNull(result);
            assertEquals("https://presigned-url", result);
        });
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "test-bucket", " ", "my-bucket"})
    void getPresignedUrl_stringBranch1(String val) {
        when(s3Client.generatePresignedUrl(anyString(), anyString(), any(Duration.class), any()))
            .thenReturn("https://presigned-url");
        
        assertDoesNotThrow(() -> {
            var r = uut.getPresignedUrl(val, "key");
            assertNotNull(r);
        });
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "test-key", " ", "path/to/object"})
    void getPresignedUrl_stringBranch2(String val) {
        when(s3Client.generatePresignedUrl(anyString(), anyString(), any(Duration.class), any()))
            .thenReturn("https://presigned-url");
        
        assertDoesNotThrow(() -> {
            var r = uut.getPresignedUrl("bucket", val);
            assertNotNull(r);
        });
    }

    @Test
    void getPresignedUrl_withValidBucketAndKey() {
        when(s3Client.generatePresignedUrl(eq("my-bucket"), eq("my-key"), any(Duration.class), isNull()))
            .thenReturn("https://my-bucket.s3.amazonaws.com/my-key?signature=abc");
        
        assertDoesNotThrow(() -> {
            var result = uut.getPresignedUrl("my-bucket", "my-key");
            assertNotNull(result);
            assertTrue(result.contains("signature"));
        });
    }

    @Test
    void getPresignedUrl_verifyDurationIs60Minutes() {
        when(s3Client.generatePresignedUrl(anyString(), anyString(), any(Duration.class), any()))
            .thenReturn("https://presigned-url");
        
        assertDoesNotThrow(() -> {
            uut.getPresignedUrl("bucket", "key");
            verify(s3Client).generatePresignedUrl(
                eq("bucket"),
                eq("key"),
                eq(Duration.ofMinutes(60)),
                isNull()
            );
        });
    }
}
