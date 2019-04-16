package com.inttra.mercury.cam.bookingnotice;

import com.amazonaws.services.dynamodbv2.AcquireLockOptions;
import com.amazonaws.services.dynamodbv2.AmazonDynamoDBLockClient;
import com.amazonaws.services.dynamodbv2.LockItem;
import com.amazonaws.services.dynamodbv2.ReleaseLockOptions;
import org.assertj.core.api.Assertions;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.nio.ByteBuffer;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.willThrow;
import static org.mockito.Mockito.verify;

@RunWith(MockitoJUnitRunner.class)
public class LockClientTest {

    private static final String LOCK_NAME = "mylock";
    private static final String DATA_VALUE = "mydata";

    @Mock
    private AmazonDynamoDBLockClient amazonDynamoDBLockClientMock;
    @Mock
    private LockItem lockItemMock;

    @Captor
    private ArgumentCaptor<ReleaseLockOptions> releaseOptionsCaptor;
    @Captor
    private ArgumentCaptor<AcquireLockOptions> acquireOptionsCaptor;

    private LockClient lockClient;

    @Before
    public void setUp() {
        lockClient = new LockClient(amazonDynamoDBLockClientMock);
        Assertions.setAllowExtractingPrivateFields(true);
    }

    @Test
    public void shouldNeverDeleteLockOnRelease1() {
        //when
        lockClient.release(lockItemMock);

        //then
        verify(amazonDynamoDBLockClientMock).releaseLock(releaseOptionsCaptor.capture());
        assertThat(releaseOptionsCaptor.getValue())
                .hasFieldOrPropertyWithValue("deleteLock", false)
                .hasFieldOrPropertyWithValue("data", Optional.empty());
    }

    @Test
    public void shouldNeverDeleteLockOnRelease2() {
        //when
        lockClient.release(lockItemMock, DATA_VALUE);

        //then
        verify(amazonDynamoDBLockClientMock).releaseLock(releaseOptionsCaptor.capture());
        assertThat(releaseOptionsCaptor.getValue())
                .hasFieldOrPropertyWithValue("deleteLock", false);
    }

    @Test
    public void shouldNeverDeleteLockOnRelease3() throws Exception {
        //when
        lockClient.tryAcquireLock(LOCK_NAME);

        //then
        verify(amazonDynamoDBLockClientMock).tryAcquireLock(acquireOptionsCaptor.capture());
        assertThat(acquireOptionsCaptor.getValue())
                .hasFieldOrPropertyWithValue("deleteLockOnRelease", false);
    }

    @Test
    public void shouldUpdateLockDataOnRelease() {
        //when
        lockClient.release(lockItemMock, DATA_VALUE);

        //then
        verify(amazonDynamoDBLockClientMock).releaseLock(releaseOptionsCaptor.capture());
        assertData(releaseOptionsCaptor.getValue(), DATA_VALUE);
    }

    @Test
    public void shouldKeepExistingLockDataIfNoNewAvaliable() {
        //when
        lockClient.release(lockItemMock);

        //then
        verify(amazonDynamoDBLockClientMock).releaseLock(releaseOptionsCaptor.capture());
        assertThat(releaseOptionsCaptor.getValue())
                .hasFieldOrPropertyWithValue("data", Optional.empty());
    }

    @Test
    public void shouldNeverReplaceStoredLockDataOnAcquisition() throws Exception {
        //when
        lockClient.tryAcquireLock(LOCK_NAME);

        //then
        verify(amazonDynamoDBLockClientMock).tryAcquireLock(acquireOptionsCaptor.capture());
        assertThat(acquireOptionsCaptor.getValue())
                .hasFieldOrPropertyWithValue("replaceData", false);
    }

    @Test
    public void shouldNotReturnLockIfExceptionOccurred() throws Exception {
        //given
        willThrow(new RuntimeException()).given(amazonDynamoDBLockClientMock).tryAcquireLock(any());

        //when
        Optional<LockItem> optionalLockItem = lockClient.tryAcquireLock(LOCK_NAME);

        //then
        assertThat(optionalLockItem).isEmpty();
    }

    private void assertData(ReleaseLockOptions actualReleaseLockOptions, String expectedData) {
        assertThat(actualReleaseLockOptions)
                .extracting("data")
                .satisfies(objects -> {
                    Optional<ByteBuffer> optionalByteBuffer = (Optional<ByteBuffer>) objects.get(0);
                    assertThat(optionalByteBuffer).isPresent();
                    optionalByteBuffer.ifPresent(value ->
                            assertThat(new String(value.array())).isEqualTo(expectedData));
                });
    }
}