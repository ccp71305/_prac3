package com.inttra.mercury.webbl.common.s3;

import com.inttra.mercury.cloudsdk.storage.api.StorageClient;
import com.inttra.mercury.cloudsdk.storage.api.StorageObject;
import com.inttra.mercury.webbl.externalwrapper.exception.UnrecoverableAWSException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class S3WorkspaceServiceTest {

    private StorageClient storageClient;
    private S3WorkspaceService service;

    @BeforeEach
    void setUp() {
        storageClient = mock(StorageClient.class);
        service = new S3WorkspaceService(storageClient);
    }

    @Test
    void copyObject_success() {
        when(storageClient.copyObject("srcBucket", "srcFile", "tgtBucket", "tgtFile")).thenReturn(true);
        service.copyObject("srcBucket", "srcFile", "tgtBucket", "tgtFile");
        verify(storageClient).copyObject("srcBucket", "srcFile", "tgtBucket", "tgtFile");
    }

    @Test
    void copyObject_returnsFalse_throwsUnrecoverableAWSException() {
        when(storageClient.copyObject("srcBucket", "srcFile", "tgtBucket", "tgtFile")).thenReturn(false);
        assertThatThrownBy(() -> service.copyObject("srcBucket", "srcFile", "tgtBucket", "tgtFile"))
                .isInstanceOf(UnrecoverableAWSException.class)
                .hasMessageContaining("Unable to copy object");
    }

    @Test
    void copyObject_exception_throwsUnrecoverableAWSException() {
        when(storageClient.copyObject(anyString(), anyString(), anyString(), anyString()))
                .thenThrow(new RuntimeException("S3 error"));
        assertThatThrownBy(() -> service.copyObject("a", "b", "c", "d"))
                .isInstanceOf(UnrecoverableAWSException.class)
                .hasMessageContaining("Unable to copy object")
                .hasCauseInstanceOf(RuntimeException.class);
    }

    @Test
    void putObject_success() {
        service.putObject("bucket", "file", "content");
        verify(storageClient).putObject("bucket", "file", "content");
    }

    @Test
    void putObject_exception_throwsUnrecoverableAWSException() {
        doThrow(new RuntimeException("S3 error")).when(storageClient)
                .putObject(anyString(), anyString(), anyString());
        assertThatThrownBy(() -> service.putObject("bucket", "file", "content"))
                .isInstanceOf(UnrecoverableAWSException.class)
                .hasMessageContaining("Unable to put object")
                .hasCauseInstanceOf(RuntimeException.class);
    }

    @Test
    void getContent_success() {
        when(storageClient.getContent("bucket", "file", StandardCharsets.UTF_8)).thenReturn("hello");
        String content = service.getContent("bucket", "file");
        assertThat(content).isEqualTo("hello");
    }

    @Test
    void getContent_exception_throwsUnrecoverableAWSException() {
        when(storageClient.getContent(anyString(), anyString(), any()))
                .thenThrow(new RuntimeException("S3 error"));
        assertThatThrownBy(() -> service.getContent("bucket", "file"))
                .isInstanceOf(UnrecoverableAWSException.class)
                .hasMessageContaining("Unable read object");
    }

    @Test
    void getContent_withCharset_success() throws IOException {
        when(storageClient.getContent("bucket", "file", StandardCharsets.ISO_8859_1)).thenReturn("hello");
        String content = service.getContent("bucket", "file", StandardCharsets.ISO_8859_1);
        assertThat(content).isEqualTo("hello");
    }

    @Test
    void getContent_withCharset_exception_throwsIOException() {
        when(storageClient.getContent(anyString(), anyString(), any()))
                .thenThrow(new RuntimeException("S3 error"));
        assertThatThrownBy(() -> service.getContent("bucket", "file", StandardCharsets.UTF_8))
                .isInstanceOf(IOException.class)
                .hasMessageContaining("Unable read object");
    }

    @Test
    void getContentAsBytes_success() throws IOException {
        StorageObject storageObject = mock(StorageObject.class);
        byte[] expectedBytes = "hello".getBytes(StandardCharsets.UTF_8);
        when(storageObject.getContent()).thenReturn(new ByteArrayInputStream(expectedBytes));
        when(storageClient.getObject("bucket", "file")).thenReturn(storageObject);

        byte[] result = service.getContentAsBytes("bucket", "file");
        assertThat(new String(result, StandardCharsets.UTF_8)).isEqualTo("hello");
    }

    @Test
    void getContentAsBytes_exception_throwsIOException() {
        when(storageClient.getObject(anyString(), anyString()))
                .thenThrow(new RuntimeException("S3 error"));
        assertThatThrownBy(() -> service.getContentAsBytes("bucket", "file"))
                .isInstanceOf(IOException.class)
                .hasMessageContaining("Unable read object");
    }

    @Test
    void putObject_file_success() {
        File file = mock(File.class);
        service.putObject("bucket", "file", file);
        verify(storageClient).putObject("bucket", "file", file);
    }

    @Test
    void putObject_file_exception_throwsUnrecoverableAWSException() {
        File file = mock(File.class);
        doThrow(new RuntimeException("S3 error")).when(storageClient)
                .putObject(anyString(), anyString(), any(File.class));
        assertThatThrownBy(() -> service.putObject("bucket", "file", file))
                .isInstanceOf(UnrecoverableAWSException.class)
                .hasMessageContaining("Unable to put object");
    }
}