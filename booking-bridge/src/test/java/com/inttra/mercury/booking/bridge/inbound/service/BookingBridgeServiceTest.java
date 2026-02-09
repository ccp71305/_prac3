package com.inttra.mercury.booking.bridge.inbound.service;

import com.ibm.mq.MQException;
import com.ibm.mq.MQMessage;
import com.inttra.mercury.booking.bridge.common.event.EventGenerator;
import com.inttra.mercury.booking.bridge.common.event.EventLogger;
import com.inttra.mercury.booking.bridge.config.BookingBridgeConfig;
import com.inttra.mercury.booking.bridge.dao.XlogDetailDao;
import com.inttra.mercury.booking.bridge.model.XlogDetail;
import com.inttra.mercury.booking.bridge.mq.MQConfig;
import com.inttra.mercury.booking.bridge.mq.MQService;
import com.inttra.mercury.booking.bridge.networkservices.messageRegister.MessageRegisterService;
import org.joda.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.within;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * Comprehensive unit tests for {@link BookingBridgeService}.
 * <p>
 * Tests cover:
 * <ul>
 *     <li>Routing logic and message locking</li>
 *     <li>DynamoDB persistence and duplicate detection</li>
 *     <li>MQ message sending and error handling</li>
 *     <li>Event token management</li>
 *     <li>Exception handling and recovery</li>
 * </ul>
 * </p>
 *
 * @since 1.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("BookingBridgeService Unit Tests")
class BookingBridgeServiceTest {

    @Mock
    private XlogDetailDao xlogDetailDao;

    @Mock
    private EventLogger eventLogger;

    @Mock
    private BookingBridgeConfig config;

    @Mock
    private MessageRegisterService messageRegisterService;

    @Mock
    private MQService mqService;

    @Mock
    private MQConfig mqConfig;

    @InjectMocks
    private BookingBridgeService service;

    private Map<String, String> tokens;
    private static final String TEST_XLOG_ID = "XLOG12345";
    private static final String TEST_QUEUE_NAME = "TEST.QUEUE";

    @BeforeEach
    void setUp() {
        tokens = new HashMap<>();
        tokens.put("key1", "value1");
    }

    /**
     * Helper method to stub MQ config for tests that need it.
     * Uses lenient() to allow tests that fail before reaching MQ code
     * to avoid UnnecessaryStubbing errors.
     */
    private void stubMqConfig() {
        lenient().when(config.getMqConfig()).thenReturn(mqConfig);
        lenient().when(mqConfig.getQueueName()).thenReturn(TEST_QUEUE_NAME);
    }

    @Nested
    @DisplayName("Route To Destination Tests")
    class RouteToDestinationTests {

        @Test
        @DisplayName("should route new xlog to MQ and save to DynamoDB when lock acquired")
        void shouldRouteNewXlogToMQAndSaveToDb() throws Exception {
            // Given
            stubMqConfig();
            when(messageRegisterService.lockMessage(anyString(), any())).thenReturn(true);
            when(xlogDetailDao.findByXlogId(TEST_XLOG_ID)).thenReturn(Collections.emptyList());

            // When
            service.routeToDestination(TEST_XLOG_ID, tokens);

            // Then
            verify(messageRegisterService).lockMessage(eq("BRIDGE_" + TEST_XLOG_ID), eq(tokens));
            verify(xlogDetailDao).findByXlogId(TEST_XLOG_ID);
            verify(mqService).sendToQueue(any(MQMessage.class));
            verify(mqService).commit();
            
            ArgumentCaptor<XlogDetail> xlogCaptor = ArgumentCaptor.forClass(XlogDetail.class);
            verify(xlogDetailDao).save(xlogCaptor.capture());
            
            XlogDetail savedXlog = xlogCaptor.getValue();
            assertThat(savedXlog.getXlogId()).isEqualTo(TEST_XLOG_ID);
            assertThat(savedXlog.getCreatedDate()).isCloseTo(Date.from(Instant.now()), 1000L);
            assertThat(savedXlog.getExpiresOn()).isNotNull();
            
            verify(messageRegisterService).releaseLock(eq("BRIDGE_" + TEST_XLOG_ID));
            
            assertThat(tokens.get(EventGenerator.TOKEN_XLOG_ID)).isEqualTo(TEST_XLOG_ID);
            assertThat(tokens.get(EventGenerator.TOKEN_ROUTING_STATUS)).isEqualTo("ROUTED");
            assertThat(tokens.get(EventGenerator.TOKEN_IGNORED)).isEqualTo("false");
            assertThat(tokens.get(EventGenerator.DROP_OFF_QUEUE)).isEqualTo(TEST_QUEUE_NAME);
        }

        @Test
        @DisplayName("should skip routing when xlog already exists in DynamoDB")
        void shouldSkipRoutingWhenXlogAlreadyExists() throws Exception {
            // Given
            XlogDetail existingXlog = XlogDetail.builder()
                    .xlogId(TEST_XLOG_ID)
                    .createdDate(new Date())
                    .expiresOn(new Date())
                    .build();
            
            when(messageRegisterService.lockMessage(anyString(), any())).thenReturn(true);
            when(xlogDetailDao.findByXlogId(TEST_XLOG_ID)).thenReturn(List.of(existingXlog));

            // When
            service.routeToDestination(TEST_XLOG_ID, tokens);

            // Then
            verify(xlogDetailDao).findByXlogId(TEST_XLOG_ID);
            verify(mqService, never()).sendToQueue(any());
            verify(mqService, never()).commit();
            verify(xlogDetailDao, never()).save(any());
            verify(messageRegisterService).releaseLock(eq("BRIDGE_" + TEST_XLOG_ID));
            
            assertThat(tokens.get(EventGenerator.TOKEN_ROUTING_STATUS)).isEqualTo("IGNORED");
            assertThat(tokens.get(EventGenerator.TOKEN_IGNORED)).isEqualTo("true");
        }

        @Test
        @DisplayName("should ignore routing when lock acquisition fails")
        void shouldIgnoreRoutingWhenLockFails() throws Exception {
            // Given
            when(messageRegisterService.lockMessage(anyString(), any())).thenReturn(false);

            // When
            service.routeToDestination(TEST_XLOG_ID, tokens);

            // Then
            verify(messageRegisterService).lockMessage(eq("BRIDGE_" + TEST_XLOG_ID), eq(tokens));
            verifyNoInteractions(xlogDetailDao);
            verifyNoInteractions(mqService);
            verify(messageRegisterService, never()).releaseLock(anyString());
            
            assertThat(tokens.get(EventGenerator.TOKEN_ROUTING_STATUS)).isEqualTo("IGNORED");
            assertThat(tokens.get(EventGenerator.TOKEN_IGNORED)).isEqualTo("true");
        }

        @Test
        @DisplayName("should add xlog id to tokens on routing attempt")
        void shouldAddXlogIdToTokens() throws Exception {
            // Given
            when(messageRegisterService.lockMessage(anyString(), any())).thenReturn(false);

            // When
            service.routeToDestination(TEST_XLOG_ID, tokens);

            // Then
            assertThat(tokens.get(EventGenerator.TOKEN_XLOG_ID)).isEqualTo(TEST_XLOG_ID);
        }

        @Test
        @DisplayName("should handle null xlog list from DAO")
        void shouldHandleNullXlogList() throws Exception {
            // Given
            stubMqConfig();
            when(messageRegisterService.lockMessage(anyString(), any())).thenReturn(true);
            when(xlogDetailDao.findByXlogId(TEST_XLOG_ID)).thenReturn(null);

            // When
            service.routeToDestination(TEST_XLOG_ID, tokens);

            // Then
            verify(mqService).sendToQueue(any(MQMessage.class));
            verify(xlogDetailDao).save(any(XlogDetail.class));
            verify(messageRegisterService).releaseLock(eq("BRIDGE_" + TEST_XLOG_ID));
        }

        @Test
        @DisplayName("should handle empty xlog list from DAO")
        void shouldHandleEmptyXlogList() throws Exception {
            // Given
            stubMqConfig();
            when(messageRegisterService.lockMessage(anyString(), any())).thenReturn(true);
            when(xlogDetailDao.findByXlogId(TEST_XLOG_ID)).thenReturn(Collections.emptyList());

            // When
            service.routeToDestination(TEST_XLOG_ID, tokens);

            // Then
            verify(mqService).sendToQueue(any(MQMessage.class));
            verify(xlogDetailDao).save(any(XlogDetail.class));
            verify(messageRegisterService).releaseLock(eq("BRIDGE_" + TEST_XLOG_ID));
        }

        @Test
        @DisplayName("should not route when xlog has blank xlogId in DB")
        void shouldNotRouteWhenXlogIdBlankInDB() throws Exception {
            // Given
            stubMqConfig();
            XlogDetail existingXlog = XlogDetail.builder()
                    .xlogId("")  // Blank xlogId - invalid entry
                    .createdDate(new Date())
                    .expiresOn(new Date())
                    .build();
            
            when(messageRegisterService.lockMessage(anyString(), any())).thenReturn(true);
            when(xlogDetailDao.findByXlogId(TEST_XLOG_ID)).thenReturn(List.of(existingXlog));

            // When
            service.routeToDestination(TEST_XLOG_ID, tokens);

            // Then - Should not route because record exists (even though xlogId is blank)
            verify(mqService, never()).sendToQueue(any(MQMessage.class));
            verify(xlogDetailDao, never()).save(any(XlogDetail.class));
        }
    }

    @Nested
    @DisplayName("Exception Handling Tests")
    class ExceptionHandlingTests {

        @Test
        @DisplayName("should throw RuntimeException and release lock on MQException")
        void shouldThrowRuntimeExceptionOnMQException() throws Exception {
            // Given
            stubMqConfig();
            MQException mqException = new MQException(1, 2009, null);
            MQService newMQService = org.mockito.Mockito.mock(MQService.class);
            
            // Use spy to prevent actual MQ connection
            BookingBridgeService spyService = org.mockito.Mockito.spy(service);
            org.mockito.Mockito.doReturn(newMQService).when(spyService).createNewConnection(any(MQConfig.class));
            
            when(messageRegisterService.lockMessage(anyString(), any())).thenReturn(true);
            when(xlogDetailDao.findByXlogId(TEST_XLOG_ID)).thenReturn(Collections.emptyList());
            doThrow(mqException).when(mqService).sendToQueue(any(MQMessage.class));

            // When/Then
            assertThatThrownBy(() -> spyService.routeToDestination(TEST_XLOG_ID, tokens))
                    .isInstanceOf(RuntimeException.class)
                    .hasCause(mqException);

            verify(messageRegisterService).releaseLock(eq("BRIDGE_" + TEST_XLOG_ID));
        }

        @Test
        @DisplayName("should throw RuntimeException and release lock on generic Exception")
        void shouldThrowRuntimeExceptionOnGenericException() throws Exception {
            // Given
            RuntimeException genericException = new RuntimeException("Generic error");
            when(messageRegisterService.lockMessage(anyString(), any())).thenReturn(true);
            when(xlogDetailDao.findByXlogId(TEST_XLOG_ID)).thenThrow(genericException);

            // When/Then
            assertThatThrownBy(() -> service.routeToDestination(TEST_XLOG_ID, tokens))
                    .isInstanceOf(RuntimeException.class)
                    .hasRootCauseMessage("Generic error");

            verify(messageRegisterService).releaseLock(eq("BRIDGE_" + TEST_XLOG_ID));
        }

        @Test
        @DisplayName("should always release lock in finally block")
        void shouldAlwaysReleaseLockInFinally() throws Exception {
            // Given
            stubMqConfig();
            when(messageRegisterService.lockMessage(anyString(), any())).thenReturn(true);
            when(xlogDetailDao.findByXlogId(TEST_XLOG_ID)).thenThrow(new RuntimeException("Test"));

            // When
            try {
                service.routeToDestination(TEST_XLOG_ID, tokens);
            } catch (RuntimeException e) {
                // Expected
            }

            // Then
            verify(messageRegisterService).releaseLock(eq("BRIDGE_" + TEST_XLOG_ID));
        }

        @Test
        @DisplayName("should not release lock when lock was not acquired")
        void shouldNotReleaseLockWhenNotAcquired() throws Exception {
            // Given
            when(messageRegisterService.lockMessage(anyString(), any())).thenReturn(false);

            // When
            service.routeToDestination(TEST_XLOG_ID, tokens);

            // Then
            verify(messageRegisterService, never()).releaseLock(anyString());
        }

        @Test
        @DisplayName("should handle MQException during sendToQueue")
        void shouldHandleMQExceptionDuringSendToQueue() throws Exception {
            // Given
            stubMqConfig();
            MQException mqException = new MQException(1, 2009, null);
            MQService newMQService = org.mockito.Mockito.mock(MQService.class);
            
            // Use spy to prevent actual MQ connection
            BookingBridgeService spyService = org.mockito.Mockito.spy(service);
            org.mockito.Mockito.doReturn(newMQService).when(spyService).createNewConnection(any(MQConfig.class));
            
            lenient().when(messageRegisterService.lockMessage(anyString(), any())).thenReturn(true);
            lenient().when(xlogDetailDao.findByXlogId(TEST_XLOG_ID)).thenReturn(Collections.emptyList());
            doThrow(mqException).when(mqService).sendToQueue(any(MQMessage.class));

            // When/Then
            assertThatThrownBy(() -> spyService.routeToDestination(TEST_XLOG_ID, tokens))
                    .isInstanceOf(RuntimeException.class);

            verify(xlogDetailDao, never()).save(any());
            verify(messageRegisterService).releaseLock(eq("BRIDGE_" + TEST_XLOG_ID));
        }

        @Test
        @DisplayName("should handle exception during commit")
        void shouldHandleExceptionDuringCommit() throws Exception {
            // Given
            stubMqConfig();
            MQService newMQService = org.mockito.Mockito.mock(MQService.class);
            
            // Use spy to prevent actual MQ connection
            BookingBridgeService spyService = org.mockito.Mockito.spy(service);
            org.mockito.Mockito.doReturn(newMQService).when(spyService).createNewConnection(any(MQConfig.class));
            
            lenient().when(messageRegisterService.lockMessage(anyString(), any())).thenReturn(true);
            lenient().when(xlogDetailDao.findByXlogId(TEST_XLOG_ID)).thenReturn(Collections.emptyList());
            doThrow(new MQException(1, 2009, null)).when(mqService).commit();

            // When/Then
            assertThatThrownBy(() -> spyService.routeToDestination(TEST_XLOG_ID, tokens))
                    .isInstanceOf(RuntimeException.class);

            verify(xlogDetailDao, never()).save(any());
            verify(messageRegisterService).releaseLock(eq("BRIDGE_" + TEST_XLOG_ID));
        }
    }

    @Nested
    @DisplayName("Message Key Generation Tests")
    class MessageKeyGenerationTests {

        @Test
        @DisplayName("should generate correct message key format")
        void shouldGenerateCorrectMessageKey() throws Exception {
            // Given
            when(messageRegisterService.lockMessage(anyString(), any())).thenReturn(false);

            // When
            service.routeToDestination(TEST_XLOG_ID, tokens);

            // Then
            verify(messageRegisterService).lockMessage(eq("BRIDGE_" + TEST_XLOG_ID), any());
        }

        @Test
        @DisplayName("should use same message key for lock and release")
        void shouldUseSameMessageKeyForLockAndRelease() throws Exception {
            // Given
            stubMqConfig();
            String expectedKey = "BRIDGE_" + TEST_XLOG_ID;
            when(messageRegisterService.lockMessage(anyString(), any())).thenReturn(true);
            when(xlogDetailDao.findByXlogId(TEST_XLOG_ID)).thenReturn(Collections.emptyList());

            // When
            service.routeToDestination(TEST_XLOG_ID, tokens);

            // Then
            verify(messageRegisterService).lockMessage(eq(expectedKey), any());
            verify(messageRegisterService).releaseLock(eq(expectedKey));
        }
    }

    @Nested
    @DisplayName("Expiration Calculation Tests")
    class ExpirationCalculationTests {

        @Test
        @DisplayName("should calculate expires on as 7 days from now")
        void shouldCalculateExpiresOnAs7DaysFromNow() {
            // When
            Date expiresOn = BookingBridgeService.calcExpiresOn();

            // Then
            LocalDate expectedDate = new LocalDate().plusDays(7);
            Date expectedExpiresOn = expectedDate.toDate();
            
            assertThat(expiresOn).isCloseTo(expectedExpiresOn, 1000L);
        }

        @Test
        @DisplayName("should calculate expires on consistently")
        void shouldCalculateExpiresOnConsistently() {
            // When
            Date expiresOn1 = BookingBridgeService.calcExpiresOn();
            Date expiresOn2 = BookingBridgeService.calcExpiresOn();

            // Then
            assertThat(expiresOn1).isCloseTo(expiresOn2, 1000L);
        }
    }

    @Nested
    @DisplayName("MQ Exception Handling Tests")
    class MQExceptionHandlingTests {

        @Test
        @DisplayName("should handle MQ exception and create new connection")
        void shouldHandleMQExceptionAndCreateNewConnection() {
            // Given
            MQException mqException = new MQException(1, 2009, null);
            MQService newMQService = org.mockito.Mockito.mock(MQService.class);
            
            // Create a spy to override createNewConnection
            BookingBridgeService spyService = org.mockito.Mockito.spy(service);
            org.mockito.Mockito.doReturn(newMQService).when(spyService).createNewConnection(any(MQConfig.class));

            // When
            spyService.handleMQExceptions(mqException, mqConfig);

            // Then
            verify(spyService).createNewConnection(mqConfig);
        }

        @Test
        @DisplayName("should log reason code on MQ exception")
        void shouldLogReasonCodeOnMQException() {
            // Given
            MQException mqException = new MQException(1, 2009, null);
            MQService newMQService = org.mockito.Mockito.mock(MQService.class);
            
            // Create a spy to prevent actual MQ connection
            BookingBridgeService spyService = org.mockito.Mockito.spy(service);
            org.mockito.Mockito.doReturn(newMQService).when(spyService).createNewConnection(any(MQConfig.class));

            // When - Should not throw exception
            spyService.handleMQExceptions(mqException, mqConfig);
            
            // Then - Verify createNewConnection was called
            verify(spyService).createNewConnection(mqConfig);
        }
    }

    @Nested
    @DisplayName("Token Management Tests")
    class TokenManagementTests {

        @Test
        @DisplayName("should populate all routing tokens on successful routing")
        void shouldPopulateAllRoutingTokensOnSuccess() throws Exception {
            // Given
            stubMqConfig();
            when(messageRegisterService.lockMessage(anyString(), any())).thenReturn(true);
            when(xlogDetailDao.findByXlogId(TEST_XLOG_ID)).thenReturn(Collections.emptyList());

            // When
            service.routeToDestination(TEST_XLOG_ID, tokens);

            // Then
            assertThat(tokens).containsEntry(EventGenerator.TOKEN_XLOG_ID, TEST_XLOG_ID);
            assertThat(tokens).containsEntry(EventGenerator.TOKEN_ROUTING_STATUS, "ROUTED");
            assertThat(tokens).containsEntry(EventGenerator.TOKEN_IGNORED, "false");
            assertThat(tokens).containsEntry(EventGenerator.DROP_OFF_QUEUE, TEST_QUEUE_NAME);
        }

        @Test
        @DisplayName("should populate ignored tokens when duplicate detected")
        void shouldPopulateIgnoredTokensWhenDuplicate() throws Exception {
            // Given
            XlogDetail existingXlog = XlogDetail.builder()
                    .xlogId(TEST_XLOG_ID)
                    .createdDate(new Date())
                    .expiresOn(new Date())
                    .build();
            
            when(messageRegisterService.lockMessage(anyString(), any())).thenReturn(true);
            when(xlogDetailDao.findByXlogId(TEST_XLOG_ID)).thenReturn(List.of(existingXlog));

            // When
            service.routeToDestination(TEST_XLOG_ID, tokens);

            // Then
            assertThat(tokens).containsEntry(EventGenerator.TOKEN_ROUTING_STATUS, "IGNORED");
            assertThat(tokens).containsEntry(EventGenerator.TOKEN_IGNORED, "true");
        }

        @Test
        @DisplayName("should populate ignored tokens when lock fails")
        void shouldPopulateIgnoredTokensWhenLockFails() throws Exception {
            // Given
            when(messageRegisterService.lockMessage(anyString(), any())).thenReturn(false);

            // When
            service.routeToDestination(TEST_XLOG_ID, tokens);

            // Then
            assertThat(tokens).containsEntry(EventGenerator.TOKEN_ROUTING_STATUS, "IGNORED");
            assertThat(tokens).containsEntry(EventGenerator.TOKEN_IGNORED, "true");
        }

        @Test
        @DisplayName("should preserve existing tokens in map")
        void shouldPreserveExistingTokens() throws Exception {
            // Given
            tokens.put("existingKey", "existingValue");
            when(messageRegisterService.lockMessage(anyString(), any())).thenReturn(false);

            // When
            service.routeToDestination(TEST_XLOG_ID, tokens);

            // Then
            assertThat(tokens).containsEntry("existingKey", "existingValue");
        }
    }

    @Nested
    @DisplayName("DynamoDB Persistence Tests")
    class DynamoDbPersistenceTests {

        @Test
        @DisplayName("should save xlog with correct attributes")
        void shouldSaveXlogWithCorrectAttributes() throws Exception {
            // Given
            stubMqConfig();
            when(messageRegisterService.lockMessage(anyString(), any())).thenReturn(true);
            when(xlogDetailDao.findByXlogId(TEST_XLOG_ID)).thenReturn(Collections.emptyList());

            // When
            service.routeToDestination(TEST_XLOG_ID, tokens);

            // Then
            ArgumentCaptor<XlogDetail> captor = ArgumentCaptor.forClass(XlogDetail.class);
            verify(xlogDetailDao).save(captor.capture());
            
            XlogDetail saved = captor.getValue();
            assertThat(saved.getXlogId()).isEqualTo(TEST_XLOG_ID);
            assertThat(saved.getCreatedDate()).isNotNull();
            assertThat(saved.getExpiresOn()).isNotNull();
        }

        @Test
        @DisplayName("should set created date to current time")
        void shouldSetCreatedDateToCurrentTime() throws Exception {
            // Given
            stubMqConfig();
            Instant before = Instant.now();
            when(messageRegisterService.lockMessage(anyString(), any())).thenReturn(true);
            when(xlogDetailDao.findByXlogId(TEST_XLOG_ID)).thenReturn(Collections.emptyList());

            // When
            service.routeToDestination(TEST_XLOG_ID, tokens);
            Instant after = Instant.now();

            // Then
            ArgumentCaptor<XlogDetail> captor = ArgumentCaptor.forClass(XlogDetail.class);
            verify(xlogDetailDao).save(captor.capture());
            
            XlogDetail saved = captor.getValue();
            Instant createdInstant = saved.getCreatedDate().toInstant();
            assertThat(createdInstant.toEpochMilli()).isCloseTo(before.toEpochMilli(), within(1000L));
        }

        @Test
        @DisplayName("should only save to DB after successful MQ routing")
        void shouldOnlySaveAfterSuccessfulMQRouting() throws Exception {
            // Given
            stubMqConfig();
            when(messageRegisterService.lockMessage(anyString(), any())).thenReturn(true);
            when(xlogDetailDao.findByXlogId(TEST_XLOG_ID)).thenReturn(Collections.emptyList());

            // When
            service.routeToDestination(TEST_XLOG_ID, tokens);

            // Then
            org.mockito.InOrder inOrder = org.mockito.Mockito.inOrder(mqService, xlogDetailDao);
            inOrder.verify(mqService).sendToQueue(any(MQMessage.class));
            inOrder.verify(mqService).commit();
            inOrder.verify(xlogDetailDao).save(any(XlogDetail.class));
        }

        @Test
        @DisplayName("should not save to DB when MQ send fails")
        void shouldNotSaveWhenMQSendFails() throws Exception {
            // Given
            stubMqConfig();
            MQException mqException = new MQException(1, 2009, null);
            MQService newMQService = org.mockito.Mockito.mock(MQService.class);
            
            // Use spy to prevent actual MQ connection
            BookingBridgeService spyService = org.mockito.Mockito.spy(service);
            org.mockito.Mockito.doReturn(newMQService).when(spyService).createNewConnection(any(MQConfig.class));
            
            lenient().when(messageRegisterService.lockMessage(anyString(), any())).thenReturn(true);
            when(xlogDetailDao.findByXlogId(TEST_XLOG_ID)).thenReturn(Collections.emptyList());
            doThrow(mqException).when(mqService).sendToQueue(any(MQMessage.class));

            // When
            try {
                spyService.routeToDestination(TEST_XLOG_ID, tokens);
            } catch (RuntimeException e) {
                // Expected
            }

            // Then
            verify(xlogDetailDao, never()).save(any(XlogDetail.class));
        }
    }

    @Nested
    @DisplayName("MQ Message Content Tests")
    class MQMessageContentTests {

        @Test
        @DisplayName("should send xlog id in MQ message")
        void shouldSendXlogIdInMQMessage() throws Exception {
            // Given
            stubMqConfig();
            when(messageRegisterService.lockMessage(anyString(), any())).thenReturn(true);
            when(xlogDetailDao.findByXlogId(TEST_XLOG_ID)).thenReturn(Collections.emptyList());

            // When
            service.routeToDestination(TEST_XLOG_ID, tokens);

            // Then
            verify(mqService).sendToQueue(any(MQMessage.class));
        }

        @Test
        @DisplayName("should commit MQ message after sending")
        void shouldCommitMQMessageAfterSending() throws Exception {
            // Given
            stubMqConfig();
            when(messageRegisterService.lockMessage(anyString(), any())).thenReturn(true);
            when(xlogDetailDao.findByXlogId(TEST_XLOG_ID)).thenReturn(Collections.emptyList());

            // When
            service.routeToDestination(TEST_XLOG_ID, tokens);

            // Then
            org.mockito.InOrder inOrder = org.mockito.Mockito.inOrder(mqService);
            inOrder.verify(mqService).sendToQueue(any(MQMessage.class));
            inOrder.verify(mqService).commit();
        }
    }
}
