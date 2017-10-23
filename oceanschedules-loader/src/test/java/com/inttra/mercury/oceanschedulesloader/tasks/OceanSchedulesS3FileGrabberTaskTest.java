package com.inttra.mercury.oceanschedulesloader.tasks;

import com.amazonaws.AmazonServiceException;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.AmazonS3ClientBuilder;
import com.amazonaws.services.s3.model.CopyObjectResult;
import com.amazonaws.services.s3.model.S3Object;
import com.amazonaws.services.s3.model.S3ObjectInputStream;

import mockit.Expectations;
import mockit.Injectable;
import mockit.Mock;
import mockit.MockUp;
import mockit.Tested;
import mockit.integration.junit4.JMockit;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.CopyOption;
import java.nio.file.Files;
import java.nio.file.Path;

import static mockit.Deencapsulation.invoke;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

@RunWith(JMockit.class)
public class OceanSchedulesS3FileGrabberTaskTest {
    private final String S3_OBJ_PATH = "s3_bucket_path";
    private final String S3_OBJ_NAME = "backup_object";
    private final String S3_OBJ_BKUP_NAME = "2017-10-10-backup_object";
    enum ErrorMessages {
        INITIALIZE_NULL_S3_CLIENT("Error when creating S3 client"),
        INITIALIZE_ANY_EXCEPTION("Error when creating S3 client"),
        GET_AND_DELETE_EXCEPTION("GET_AND_DELETE_EXCEPTION"),
        COPY_S3_TO_FILE_IO_EXCEPTION("COPY_S3_TO_FILE_IO_EXCEPTION"),
        CREATE_BACKUP_FAIL("CREATE_BACKUP_FAIL"),
        RENAME_S3_OBJECT_FAIL_ON_BACKUP("RENAME_S3_OBJECT_FAIL_ON_BACKUP"),
        RENAME_S3_OBJECT_EXCEPTION_ON_S3_COPY("RENAME_S3_OBJECT_EXCEPTION_ON_S3_COPY"),
        RENAME_S3_OBJECT_FAIL_ON_S3_COPY("Could not find backup S3 object ->"),
        RENAME_S3_OBJECT_EXCEPTION_ON_S3_DELETE("RENAME_S3_OBJECT_EXCEPTION_ON_S3_DELETE"),
        RENAME_S3_OBJECT_FAIL_ON_S3_DELETE("Delete object did not work. Found original S3 object ->");
        private final String message;

        ErrorMessages(String message) {
            this.message = message;
        }

        public String getMessage() {
            return message;
        }
    }

    enum TestCaseScenario {
        INITIALIZE_PASS,
        INITIALIZE_NULL_S3_CLIENT,
        INITIALIZE_ANY_EXCEPTION,
        GET_AND_DELETE_PASS,
        GET_AND_DELETE_EXCEPTION,
        COPY_S3_TO_FILE_PASS,
        COPY_S3_TO_FILE_NULL_S3_OBJECT,
        COPY_S3_TO_FILE_NULL_S3_INPUT_STREAM,
        COPY_S3_TO_FILE_IO_EXCEPTION,
        CREATE_BACKUP_PASS_WITHOUT_VERSION,
        CREATE_BACKUP_PASS_WITH_VERSION,
        CREATE_BACKUP_FAIL,
        RENAME_S3_OBJECT_PASS,
        RENAME_S3_OBJECT_FAIL_ON_BACKUP,
        RENAME_S3_OBJECT_EXCEPTION_ON_S3_COPY,
        RENAME_S3_OBJECT_FAIL_ON_S3_COPY,
        RENAME_S3_OBJECT_EXCEPTION_ON_S3_DELETE,
        RENAME_S3_OBJECT_FAIL_ON_S3_DELETE
    }

    @Injectable
    AmazonS3 s3client;

    @Tested
    OceanSchedulesS3FileGrabberTask oceanSchedulesS3FileGrabberTask;

    @Before
    public void setUp() throws Exception {
    }

    private void executeInitialize(TestCaseScenario scenario, String errorMessage) throws Exception {
        setupTest(scenario, errorMessage);
        try {
            oceanSchedulesS3FileGrabberTask.initialize();
        } catch (Exception e) {
            if (e instanceof NullPointerException) {
                throw e;
            } else {
                assertTrue(e.getMessage().contains(errorMessage));
            }
        }
    }

    /**
     * Test initialize without Exception
     */
    @Test
    public void testInitializePassed() throws Exception {
        executeInitialize(TestCaseScenario.INITIALIZE_PASS,null);
    }

    /**
     * Test initialize with null s3 client
     */
    @Test()
    public void testInitializeFailedNullS3Client() throws Exception {
        executeInitialize(TestCaseScenario.INITIALIZE_NULL_S3_CLIENT, ErrorMessages.INITIALIZE_NULL_S3_CLIENT.getMessage());
    }

    /**
     * Test initialize with Any Exception
     */
    @Test()
    public void testInitializeFailed() throws Exception {
        executeInitialize(TestCaseScenario.INITIALIZE_ANY_EXCEPTION, ErrorMessages.INITIALIZE_ANY_EXCEPTION.getMessage());
    }

    private File executeGetAndDeleteFile(TestCaseScenario scenario, String errorMessage) throws Exception {
        setupTest(scenario, errorMessage);
        try {
            String path = "C:\\THIS_IS_THE_PATH";
            String filename = "THIS IS THE FILE NAME";
            return invoke(oceanSchedulesS3FileGrabberTask,
                    "getAndDeleteFile",
                    new Class<?>[]{String.class, String.class},
                    path, filename);
        } catch (Exception e) {
            if (e instanceof NullPointerException) {
                throw e;
            } else {
                assertTrue(e.getMessage().contains(errorMessage));
            }
            return null;
        }
    }

    /**
     * Test getAndDeleteFile - Valid
     */
    @Test()
    public void testGetAndDeleteFileValid() throws Exception {
        File sourceFile = executeGetAndDeleteFile(TestCaseScenario.GET_AND_DELETE_PASS,null);
        assertNotNull("File should be returned: ",sourceFile);
    }

    /**
     * Test getAndDeleteFile - Fail on Exception
     */
    @Test()
    public void testGetAndDeleteFileFailException() throws Exception {
        executeGetAndDeleteFile(TestCaseScenario.GET_AND_DELETE_EXCEPTION, ErrorMessages.GET_AND_DELETE_EXCEPTION.getMessage());
    }

    private void executeCopyS3ObjectToFile(TestCaseScenario scenario, String errorMessage) throws Exception {
        setupTest(scenario, errorMessage);
        try {
            File destinationFile = new File("c:\\remove_me_now.txt");
            invoke(oceanSchedulesS3FileGrabberTask,
                    "copyS3ObjectToFile",
                    new Class<?>[]{String.class, String.class, File.class},
                    S3_OBJ_PATH, S3_OBJ_NAME, destinationFile);
        } catch (Exception e) {
            if (e instanceof NullPointerException) {
                throw e;
            } else {
                assertTrue(e.getMessage().contains(errorMessage));
            }
        }
    }

    /**
     * Test copyS3ObjectToFile - Valid
     */
    @Test()
    public void testCopyS3ObjectToFileValid() throws Exception {
        executeCopyS3ObjectToFile(TestCaseScenario.COPY_S3_TO_FILE_PASS, null);
    }

    /**
     * Test copyS3ObjectToFile - Failed - null S3 Object
     */
    @Test(expected = NullPointerException.class)
    public void testCopyS3ObjectToFileFailureNullObject() throws Exception {
        executeCopyS3ObjectToFile(TestCaseScenario.COPY_S3_TO_FILE_NULL_S3_OBJECT, null);
    }

    /**
     * Test copyS3ObjectToFile - Failed - missing S3 Input Stream
     */
    @Test(expected = NullPointerException.class)
    public void testCopyS3ObjectToFileFailureNullInputStream() throws Exception {
        executeCopyS3ObjectToFile(TestCaseScenario.COPY_S3_TO_FILE_NULL_S3_INPUT_STREAM, null);
    }

    /**
     * Test copyS3ObjectToFile - Failed - IOException
     */
    @Test()
    public void testCopyS3ObjectToFileFailureIOException() throws Exception {
        executeCopyS3ObjectToFile(TestCaseScenario.COPY_S3_TO_FILE_IO_EXCEPTION, ErrorMessages.COPY_S3_TO_FILE_IO_EXCEPTION.getMessage());
    }

    private String executeCreateBackupObjectName(TestCaseScenario scenario, String errorMessage) throws Exception {
        setupTest(scenario, errorMessage);
        try {
            return invoke(oceanSchedulesS3FileGrabberTask,
                    "createBackupObjectName",
                    new Class<?>[]{String.class, String.class},
                    S3_OBJ_PATH, S3_OBJ_NAME);
        } catch (Exception e) {
            if (e instanceof NullPointerException) {
                throw e;
            } else {
                assertTrue(e.getMessage().contains(errorMessage));
            }
            return null;
        }
    }
    
    /**
     * Test createBackupObjectName - Passed without version
     */
    @Test()
    public void testCreateBackupObjectNamePassedNoVersion() throws Exception {
        String object = executeCreateBackupObjectName(TestCaseScenario.CREATE_BACKUP_PASS_WITHOUT_VERSION, null);
        assertTrue("Returned object does not have any version", !object.contains("-v"));
    }

    /**
     * Test createBackupObjectName - Passed with version
     */
    @Test()
    public void testCreateBackupObjectNamePassedWithVersion() throws Exception {
        String object = executeCreateBackupObjectName(TestCaseScenario.CREATE_BACKUP_PASS_WITH_VERSION, null);
        assertTrue("Returned object name does not have version '-v1' " + object, object.contains("-v1"));
    }

    /**
     * Test createBackupObjectName - Failed due to some kind of exception
     */
    @Test()
    public void testCreateBackupObjectNameFailed() throws Exception {
        executeCreateBackupObjectName(TestCaseScenario.CREATE_BACKUP_FAIL, ErrorMessages.CREATE_BACKUP_FAIL.getMessage());
    }

    private void executeRenameS3ObjectWithCurrentDate(TestCaseScenario scenario, String errorMessage) throws Exception {
        setupTest(scenario, errorMessage);
        try {
            invoke(oceanSchedulesS3FileGrabberTask,
                    "renameS3ObjectWithCurrentDate",
                    new Class<?>[]{String.class, String.class},
                    S3_OBJ_PATH, S3_OBJ_NAME);
        } catch (Exception e) {
            if (e instanceof NullPointerException) {
                throw e;
            } else {
                assertTrue(e.getMessage().contains(errorMessage));
            }
        }
    }

    /**
     * Test renameS3ObjectWithCurrentDate - Passed
     */
    @Test()
    public void testRenameS3ObjectWithCurrentDatePass() throws Exception {
        executeRenameS3ObjectWithCurrentDate(TestCaseScenario.RENAME_S3_OBJECT_PASS, null);
    }

    /**
     * Test renameS3ObjectWithCurrentDate - Fail on createBackupObjectName
     */
    @Test()
    public void testRenameS3ObjectWithCurrentDateFailOnBackup() throws Exception {
        executeRenameS3ObjectWithCurrentDate(TestCaseScenario.RENAME_S3_OBJECT_FAIL_ON_BACKUP, ErrorMessages.RENAME_S3_OBJECT_FAIL_ON_BACKUP.getMessage());
    }

    /**
     * Test renameS3ObjectWithCurrentDate - IOException on s3Client.copyObject
     */
    @Test()
    public void testRenameS3ObjectWithCurrentDateExceptionOnS3Copy() throws Exception {
        executeRenameS3ObjectWithCurrentDate(TestCaseScenario.RENAME_S3_OBJECT_EXCEPTION_ON_S3_COPY, ErrorMessages.RENAME_S3_OBJECT_EXCEPTION_ON_S3_COPY.getMessage());
    }

    /**
     * Test renameS3ObjectWithCurrentDate - Failed to copy on s3Client.copyObject
     */
    @Test()
    public void testRenameS3ObjectWithCurrentDateFailOnS3Copy() throws Exception {
        executeRenameS3ObjectWithCurrentDate(TestCaseScenario.RENAME_S3_OBJECT_FAIL_ON_S3_COPY, ErrorMessages.RENAME_S3_OBJECT_FAIL_ON_S3_COPY.getMessage());
    }

    /**
     * Test renameS3ObjectWithCurrentDate - Exception on s3Client.deleteObject
     */
    @Test()
    public void testRenameS3ObjectWithCurrentDateExceptionOnDelete() throws Exception {
        executeRenameS3ObjectWithCurrentDate(TestCaseScenario.RENAME_S3_OBJECT_EXCEPTION_ON_S3_DELETE, ErrorMessages.RENAME_S3_OBJECT_EXCEPTION_ON_S3_DELETE.getMessage());
    }

    /**
     * Test renameS3ObjectWithCurrentDate - Failed to delete file on s3Client.deleteObject
     */
    @Test()
    public void testRenameS3ObjectWithCurrentDateFailOnDelete() throws Exception {
        executeRenameS3ObjectWithCurrentDate(TestCaseScenario.RENAME_S3_OBJECT_FAIL_ON_S3_DELETE, ErrorMessages.RENAME_S3_OBJECT_FAIL_ON_S3_DELETE.getMessage());
    }

    private void setupTest(TestCaseScenario scenario, String errorMessage) {
        switch (scenario) {
            case INITIALIZE_PASS:
                new MockUp<AmazonS3ClientBuilder>(){
                    @Mock
                    public AmazonS3 defaultClient() {
                        return s3client;
                    }
                };
                break;

            case INITIALIZE_NULL_S3_CLIENT:
                new MockUp<AmazonS3ClientBuilder>(){
                    @Mock
                    public AmazonS3 defaultClient() {
                        return null;
                    }
                };
                break;

            case INITIALIZE_ANY_EXCEPTION:
                new MockUp<AmazonS3ClientBuilder>(){
                    @Mock
                    public AmazonS3 defaultClient() throws Exception{
                        throw new RuntimeException(errorMessage);
                    }
                };
                break;


            case GET_AND_DELETE_PASS:
                new MockUp<Files>(){
                    @Mock
                    public boolean deleteIfExists(Path path) {
                        return true;
                    }
                };
                break;

            case GET_AND_DELETE_EXCEPTION:
                new MockUp<Files>(){
                    @Mock
                    public boolean deleteIfExists(Path path) throws IOException{
                        throw new IOException(errorMessage);
                    }
                };
                break;


            case COPY_S3_TO_FILE_PASS:
                new MockUp<Files>() {
                    @Mock
                    public long copy(InputStream in, Path target, CopyOption... options) {
                        return 1;
                    }
                };

                new MockUp<S3Object>() {
                    @Mock
                    public S3ObjectInputStream getObjectContent() {
                        InputStream fakeStream = new ByteArrayInputStream("MyTestString".getBytes(StandardCharsets.UTF_8));
                        return new S3ObjectInputStream(fakeStream, null);
                    }
                };
                break;

            case COPY_S3_TO_FILE_NULL_S3_OBJECT:
                new Expectations() {{
                    s3client.getObject(anyString,anyString); result = null;
                }};
                break;

            case COPY_S3_TO_FILE_NULL_S3_INPUT_STREAM:
                new MockUp<S3Object>() {
                    @Mock
                    public S3ObjectInputStream getObjectContent() {
                        return null;
                    }
                };
                break;

            case COPY_S3_TO_FILE_IO_EXCEPTION:
                    new MockUp<Files>() {
                        @Mock
                        public long copy(InputStream in, Path target, CopyOption... options) throws IOException{
                            throw new IOException(errorMessage);
                        }
                    };

                    new MockUp<S3Object>() {
                        @Mock
                        public S3ObjectInputStream getObjectContent() {
                            InputStream fakeStream = new ByteArrayInputStream("MyTestString".getBytes(StandardCharsets.UTF_8));
                            return new S3ObjectInputStream(fakeStream, null);
                        }
                    };
                    break;

            case CREATE_BACKUP_PASS_WITHOUT_VERSION:
                new Expectations() {{
                    s3client.doesObjectExist(anyString,anyString); result = false;
                }};
                break;

            case CREATE_BACKUP_PASS_WITH_VERSION:
                new Expectations() {{
                    s3client.doesObjectExist(anyString,anyString); returns(true, false);
                }};
                break;

            case CREATE_BACKUP_FAIL:
                new Expectations() {{
                    s3client.doesObjectExist(anyString,anyString);
                    result = new AmazonServiceException(errorMessage);
                }};
                break;

            case RENAME_S3_OBJECT_PASS:
                new MockUp<OceanSchedulesS3FileGrabberTask>() {
                    @Mock
                    String createBackupObjectName(String s3BucketPath, String s3ObjectName) {
                        return S3_OBJ_BKUP_NAME;
                    }
                };
                new Expectations() {{
                    s3client.copyObject(anyString, anyString, anyString, anyString);
                    result = new CopyObjectResult();

                    s3client.doesObjectExist(anyString,anyString);
                    returns(true, false);

                    s3client.deleteObject(anyString,anyString);
                }};
                break;

            case RENAME_S3_OBJECT_FAIL_ON_BACKUP:
                new MockUp<OceanSchedulesS3FileGrabberTask>() {
                    @Mock
                    String createBackupObjectName(String s3BucketPath, String s3ObjectName) throws IOException{
                        throw new IOException(errorMessage);
                    }
                };
                break;

            case RENAME_S3_OBJECT_EXCEPTION_ON_S3_COPY:
                new Expectations() {{
                    s3client.copyObject(anyString, anyString, anyString, anyString);
                    result = new IOException(errorMessage);
                }};
                new MockUp<OceanSchedulesS3FileGrabberTask>() {
                    @Mock
                    String createBackupObjectName(String s3BucketPath, String s3ObjectName) throws IOException{
                        return S3_OBJ_BKUP_NAME;
                    }
                };
                break;

            case RENAME_S3_OBJECT_FAIL_ON_S3_COPY:
                new Expectations() {{
                    s3client.copyObject(anyString, anyString, anyString, anyString);
                    result = new CopyObjectResult();

                    s3client.doesObjectExist(anyString,anyString);
                    result = false;

                }};
                new MockUp<OceanSchedulesS3FileGrabberTask>() {
                    @Mock
                    String createBackupObjectName(String s3BucketPath, String s3ObjectName) throws IOException{
                        return S3_OBJ_BKUP_NAME;
                    }
                };
                break;

            case RENAME_S3_OBJECT_EXCEPTION_ON_S3_DELETE:
                new Expectations() {{
                    s3client.copyObject(anyString, anyString, anyString, anyString);
                    result = new CopyObjectResult();

                    s3client.doesObjectExist(anyString,anyString);
                    result = true;

                    s3client.deleteObject(anyString,anyString);
                    result = new IOException(errorMessage);
                }};
                new MockUp<OceanSchedulesS3FileGrabberTask>() {
                    @Mock
                    String createBackupObjectName(String s3BucketPath, String s3ObjectName) throws IOException{
                        return S3_OBJ_BKUP_NAME;
                    }
                };
                break;

            case RENAME_S3_OBJECT_FAIL_ON_S3_DELETE:
                new Expectations() {{
                    s3client.copyObject(anyString, anyString, anyString, anyString);
                    result = new CopyObjectResult();

                    s3client.doesObjectExist(anyString,anyString);
                    returns(true, true);

                    s3client.deleteObject(anyString,anyString);
                }};
                new MockUp<OceanSchedulesS3FileGrabberTask>() {
                    @Mock
                    String createBackupObjectName(String s3BucketPath, String s3ObjectName) throws IOException{
                        return S3_OBJ_BKUP_NAME;
                    }
                };
                break;
        }
    }

}