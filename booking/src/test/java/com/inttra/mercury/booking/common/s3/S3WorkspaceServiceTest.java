package com.inttra.mercury.booking.common.s3;

import com.inttra.mercury.booking.externalwrapper.exception.UnrecoverableAWSException;
import com.inttra.mercury.cloudsdk.storage.api.StorageClient;
import com.inttra.mercury.cloudsdk.storage.api.StorageObject;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for S3WorkspaceService (cloud-sdk migration).
 * Validates copyObject, putObject, getContent using StorageClient.
 */
@ExtendWith(MockitoExtension.class)
public class S3WorkspaceServiceTest {

    @Mock
    private StorageClient mockStorageClient;

    @Mock
    private StorageObject mockStorageObject;

    private S3WorkspaceService s3WorkspaceService;

    @BeforeEach
    public void setUp() {
        s3WorkspaceService = new S3WorkspaceService(mockStorageClient);
    }

    // ========================================
    // Constructor tests
    // ========================================

    @Test
    @DisplayName("constructor creates instance with StorageClient")
    public void constructor_withStorageClient_createsInstance() {
        S3WorkspaceService service = new S3WorkspaceService(mockStorageClient);
        assertThat(service).isNotNull();
    }

    // ========================================
    // copyObject tests
    // ========================================

    @Nested
    @DisplayName("copyObject")
    class CopyObjectTests {

        @Test
        @DisplayName("should copy object successfully")
        public void copyObject_success() {
            String sourceBucket = "source-bucket";
            String sourceFileName = "source.txt";
            String targetBucket = "target-bucket";
            String targetFileName = "target.txt";

            s3WorkspaceService.copyObject(sourceBucket, sourceFileName, targetBucket, targetFileName);

            verify(mockStorageClient).copyObject(sourceBucket, sourceFileName, targetBucket, targetFileName);
        }

        @Test
        @DisplayName("should throw UnrecoverableAWSException when copy fails")
        public void copyObject_throwsUnrecoverableAWSException() {
            String sourceBucket = "source-bucket";
            String sourceFileName = "source.txt";
            String targetBucket = "target-bucket";
            String targetFileName = "target.txt";

            RuntimeException cause = new RuntimeException("S3 copy failed");
            doThrow(cause).when(mockStorageClient)
                    .copyObject(sourceBucket, sourceFileName, targetBucket, targetFileName);

            assertThatThrownBy(() ->
                    s3WorkspaceService.copyObject(sourceBucket, sourceFileName, targetBucket, targetFileName))
                    .isInstanceOf(UnrecoverableAWSException.class)
                    .hasMessageContaining("Unable to copy object")
                    .hasMessageContaining(sourceBucket)
                    .hasMessageContaining(sourceFileName)
                    .hasMessageContaining(targetBucket)
                    .hasMessageContaining(targetFileName)
                    .hasCause(cause);
        }
    }

    // ========================================
    // putObject tests
    // ========================================

    @Nested
    @DisplayName("putObject")
    class PutObjectTests {

        @Test
        @DisplayName("should put object and return true on success")
        public void putObject_success_returnsTrue() {
            String bucket = "test-bucket";
            String fileName = "test.txt";
            String content = "test content";

            boolean result = s3WorkspaceService.putObject(bucket, fileName, content);

            assertThat(result).isTrue();
            verify(mockStorageClient).putObject(bucket, fileName, content);
        }

        @Test
        @DisplayName("should throw UnrecoverableAWSException when put fails")
        public void putObject_throwsUnrecoverableAWSException() {
            String bucket = "test-bucket";
            String fileName = "test.txt";
            String content = "test content";

            RuntimeException cause = new RuntimeException("S3 put failed");
            doThrow(cause).when(mockStorageClient).putObject(bucket, fileName, content);

            assertThatThrownBy(() ->
                    s3WorkspaceService.putObject(bucket, fileName, content))
                    .isInstanceOf(UnrecoverableAWSException.class)
                    .hasMessageContaining("Unable to put object")
                    .hasMessageContaining(bucket)
                    .hasMessageContaining(fileName)
                    .hasCause(cause);
        }

        @Test
        @DisplayName("should put empty content successfully")
        public void putObject_emptyContent() {
            boolean result = s3WorkspaceService.putObject("bucket", "file.txt", "");
            assertThat(result).isTrue();
            verify(mockStorageClient).putObject("bucket", "file.txt", "");
        }
    }

    // ========================================
    // getContent (no charset) tests
    // ========================================

    @Nested
    @DisplayName("getContent (default charset)")
    class GetContentTests {

        @Test
        @DisplayName("should return content from S3 object")
        public void getContent_success() {
            String bucket = "test-bucket";
            String fileName = "test.txt";
            String expectedContent = "line1\nline2\nline3";
            InputStream inputStream = new ByteArrayInputStream(expectedContent.getBytes());

            when(mockStorageClient.getObject(bucket, fileName)).thenReturn(mockStorageObject);
            when(mockStorageObject.getContent()).thenReturn(inputStream);

            String result = s3WorkspaceService.getContent(bucket, fileName);

            assertThat(result).isEqualTo(expectedContent);
            verify(mockStorageClient).getObject(bucket, fileName);
        }

        @Test
        @DisplayName("should return empty string for empty file")
        public void getContent_emptyFile() {
            String bucket = "test-bucket";
            String fileName = "empty.txt";
            InputStream inputStream = new ByteArrayInputStream(new byte[0]);

            when(mockStorageClient.getObject(bucket, fileName)).thenReturn(mockStorageObject);
            when(mockStorageObject.getContent()).thenReturn(inputStream);

            String result = s3WorkspaceService.getContent(bucket, fileName);

            assertThat(result).isEmpty();
        }

        @Test
        @DisplayName("should preserve newlines in multiline content")
        public void getContent_multipleLines() {
            String bucket = "test-bucket";
            String fileName = "multiline.txt";
            String content = "line1\nline2\nline3\nline4";
            InputStream inputStream = new ByteArrayInputStream(content.getBytes());

            when(mockStorageClient.getObject(bucket, fileName)).thenReturn(mockStorageObject);
            when(mockStorageObject.getContent()).thenReturn(inputStream);

            String result = s3WorkspaceService.getContent(bucket, fileName);

            assertThat(result).isEqualTo(content);
        }

        @Test
        @DisplayName("should throw UnrecoverableAWSException when getObject fails")
        public void getContent_throwsUnrecoverableAWSException() {
            String bucket = "test-bucket";
            String fileName = "test.txt";

            RuntimeException cause = new RuntimeException("S3 getObject failed");
            when(mockStorageClient.getObject(bucket, fileName)).thenThrow(cause);

            assertThatThrownBy(() -> s3WorkspaceService.getContent(bucket, fileName))
                    .isInstanceOf(UnrecoverableAWSException.class)
                    .hasMessageContaining("Unable read object")
                    .hasMessageContaining(bucket)
                    .hasMessageContaining(fileName)
                    .hasCause(cause);
        }

        @Test
        @DisplayName("should throw UnableToReadS3Object on IO error reading stream")
        public void getContent_ioErrorThrowsUnableToRead() {
            String bucket = "test-bucket";
            String fileName = "test.txt";
            InputStream faultyInputStream = new InputStream() {
                @Override
                public int read() throws IOException {
                    throw new IOException("Simulated I/O error");
                }
            };

            when(mockStorageClient.getObject(bucket, fileName)).thenReturn(mockStorageObject);
            when(mockStorageObject.getContent()).thenReturn(faultyInputStream);

            assertThatThrownBy(() -> s3WorkspaceService.getContent(bucket, fileName))
                    .isInstanceOf(UnrecoverableAWSException.class)
                    .hasMessageContaining("Unable read object")
                    .hasCauseInstanceOf(UnableToReadS3Object.class);
        }
    }

    // ========================================
    // getContent (with charset) tests
    // ========================================

    @Nested
    @DisplayName("getContent (with charset)")
    class GetContentWithCharsetTests {

        @Test
        @DisplayName("should return content using specified charset")
        public void getContent_withUtf8Charset() throws IOException {
            String bucket = "test-bucket";
            String fileName = "test.txt";
            String expectedContent = "test content with special chars: ñ é ü";
            Charset charset = StandardCharsets.UTF_8;
            InputStream inputStream = new ByteArrayInputStream(expectedContent.getBytes(charset));

            when(mockStorageClient.getObject(bucket, fileName)).thenReturn(mockStorageObject);
            when(mockStorageObject.getContent()).thenReturn(inputStream);

            String result = s3WorkspaceService.getContent(bucket, fileName, charset);

            assertThat(result).isEqualTo(expectedContent);
        }

        @Test
        @DisplayName("should handle ISO-8859-1 charset")
        public void getContent_withIso88591Charset() throws IOException {
            String bucket = "test-bucket";
            String fileName = "test.txt";
            String content = "Special characters: Ø Å Æ";
            Charset charset = StandardCharsets.ISO_8859_1;
            InputStream inputStream = new ByteArrayInputStream(content.getBytes(charset));

            when(mockStorageClient.getObject(bucket, fileName)).thenReturn(mockStorageObject);
            when(mockStorageObject.getContent()).thenReturn(inputStream);

            String result = s3WorkspaceService.getContent(bucket, fileName, charset);

            assertThat(result).isEqualTo(content);
        }

        @Test
        @DisplayName("should throw IOException when stream read fails")
        public void getContent_withCharset_ioException() {
            String bucket = "test-bucket";
            String fileName = "test.txt";
            Charset charset = StandardCharsets.UTF_8;
            InputStream faultyInputStream = new InputStream() {
                @Override
                public int read() throws IOException {
                    throw new IOException("Simulated I/O error");
                }
            };

            when(mockStorageClient.getObject(bucket, fileName)).thenReturn(mockStorageObject);
            when(mockStorageObject.getContent()).thenReturn(faultyInputStream);

            assertThatThrownBy(() -> s3WorkspaceService.getContent(bucket, fileName, charset))
                    .isInstanceOf(IOException.class);
        }

        @Test
        @DisplayName("should throw IOException when getObject fails with charset variant")
        public void getContent_withCharset_getObjectFails() {
            String bucket = "test-bucket";
            String fileName = "test.txt";
            Charset charset = StandardCharsets.UTF_8;

            RuntimeException cause = new RuntimeException("S3 getObject failed");
            when(mockStorageClient.getObject(bucket, fileName)).thenThrow(cause);

            assertThatThrownBy(() -> s3WorkspaceService.getContent(bucket, fileName, charset))
                    .isInstanceOf(IOException.class)
                    .hasMessageContaining("Unable read object");
        }
    }
}