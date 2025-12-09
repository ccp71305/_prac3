package com.inttra.mercury.txtracking.report;

import com.inttra.mercury.cloudsdk.storage.api.StorageClient;
import com.inttra.mercury.cloudsdk.storage.api.StorageObject;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class S3QueryServiceTest {

    @Mock
    private StorageClient s3Client;

    @Mock
    private StorageObject storageObject;

    private S3QueryService s3QueryService;

    private static final String TEST_BUCKET = "test-bucket";
    private static final String TEST_REPORT_NAME = "test-report.sql";
    private static final String TEST_CONTENT = "SELECT * FROM transactions WHERE status = 'completed'";

    @Before
    public void setUp() {
        s3QueryService = new S3QueryService(s3Client);
    }

    // ==================== getQuery Tests ====================

    @Test
    public void testGetQuery_withValidBucketAndReportName() {
        // given
        InputStream inputStream = new ByteArrayInputStream(TEST_CONTENT.getBytes(StandardCharsets.UTF_8));
        when(s3Client.getObject(TEST_BUCKET, TEST_REPORT_NAME)).thenReturn(storageObject);
        when(storageObject.getContent()).thenReturn(inputStream);

        // when
        String result = s3QueryService.getQuery(TEST_BUCKET, TEST_REPORT_NAME);

        // then
        assertThat(result).isEqualTo(TEST_CONTENT);
        verify(s3Client).getObject(TEST_BUCKET, TEST_REPORT_NAME);
        verify(storageObject).getContent();
    }


    @Test
    public void testGetQuery_withIOException() {
        // given
        InputStream mockInputStream = new InputStream() {
            @Override
            public int read() throws IOException {
                throw new IOException("Simulated I/O error");
            }
        };
        when(s3Client.getObject(TEST_BUCKET, TEST_REPORT_NAME)).thenReturn(storageObject);
        when(storageObject.getContent()).thenReturn(mockInputStream);

        // when & then
        assertThatThrownBy(() -> s3QueryService.getQuery(TEST_BUCKET, TEST_REPORT_NAME))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Unable to read S3 object due to unexpected I/O error")
                .hasCauseInstanceOf(IOException.class);
    }

    // ==================== getHeadings Tests ====================

    @Test
    public void testGetHeadings_withValidBucketAndReportName() {
        // given
        String headingsContent = "Column1,Column2,Column3,Column4";
        InputStream inputStream = new ByteArrayInputStream(headingsContent.getBytes(StandardCharsets.UTF_8));
        when(s3Client.getObject(TEST_BUCKET, TEST_REPORT_NAME)).thenReturn(storageObject);
        when(storageObject.getContent()).thenReturn(inputStream);

        // when
        String result = s3QueryService.getHeadings(TEST_BUCKET, TEST_REPORT_NAME);

        // then
        assertThat(result).isEqualTo(headingsContent);
        verify(s3Client).getObject(TEST_BUCKET, TEST_REPORT_NAME);
        verify(storageObject).getContent();
    }

    @Test
    public void testGetHeadings_withIOException() {
        // given
        InputStream mockInputStream = new InputStream() {
            @Override
            public int read() throws IOException {
                throw new IOException("Read error");
            }
        };
        when(s3Client.getObject(TEST_BUCKET, TEST_REPORT_NAME)).thenReturn(storageObject);
        when(storageObject.getContent()).thenReturn(mockInputStream);

        // when & then
        assertThatThrownBy(() -> s3QueryService.getHeadings(TEST_BUCKET, TEST_REPORT_NAME))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Unable to read S3 object due to unexpected I/O error")
                .hasCauseInstanceOf(IOException.class);
    }

    // ==================== writeReport Tests ====================

    @Test
    public void testWriteReport_withValidContent() {
        // given
        String reportContent = "Report Content Line 1\nReport Content Line 2";

        // when
        s3QueryService.writeReport(TEST_BUCKET, TEST_REPORT_NAME, reportContent);

        // then
        verify(s3Client).putObject(TEST_BUCKET, TEST_REPORT_NAME, reportContent);
    }

    // ==================== Edge Cases and Integration Tests ====================

    @Test
    public void testGetQuery_withDifferentBucketNames() {
        // given
        String bucket1 = "bucket-one";
        String bucket2 = "bucket-two";
        String content = "Query content";
        InputStream inputStream1 = new ByteArrayInputStream(content.getBytes(StandardCharsets.UTF_8));
        InputStream inputStream2 = new ByteArrayInputStream(content.getBytes(StandardCharsets.UTF_8));

        when(s3Client.getObject(bucket1, TEST_REPORT_NAME)).thenReturn(storageObject);
        when(s3Client.getObject(bucket2, TEST_REPORT_NAME)).thenReturn(storageObject);
        when(storageObject.getContent()).thenReturn(inputStream1).thenReturn(inputStream2);

        // when
        String result1 = s3QueryService.getQuery(bucket1, TEST_REPORT_NAME);
        String result2 = s3QueryService.getQuery(bucket2, TEST_REPORT_NAME);

        // then
        assertThat(result1).isEqualTo(content);
        assertThat(result2).isEqualTo(content);
        verify(s3Client).getObject(bucket1, TEST_REPORT_NAME);
        verify(s3Client).getObject(bucket2, TEST_REPORT_NAME);
    }
}

