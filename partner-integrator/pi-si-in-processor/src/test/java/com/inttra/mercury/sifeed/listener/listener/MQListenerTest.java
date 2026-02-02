package com.inttra.mercury.sifeed.listener.listener;

import com.inttra.mercury.common.exception.EException;
import com.inttra.mercury.common.listener.mq.MQConfig;
import com.inttra.mercury.common.listener.mq.MQService;
import com.inttra.mercury.sifeed.config.SIApplicationConfig;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class MQListenerTest {

    @Mock
    private SIApplicationConfig mockConfiguration;

    @Mock
    private MQService mockMQService;

    @Mock
    private SIFeedTask mockTask;

    @Mock
    private MQConfig mockMQPickupConfig;

    private MQListener mqListener;

    @Before
    public void setUp() {
        when(mockConfiguration.getMqPickupConfig()).thenReturn(mockMQPickupConfig);
        mqListener = new MQListener(mockConfiguration, mockMQService, mockTask);
    }

    @Test
    public void process_WithValidContent_ShouldCallTaskProcessMessage() throws Exception {
        // Arrange
        String content = "<SI>test message</SI>";
        doNothing().when(mockTask).processMessage(content, null);

        // Act
        mqListener.process(content);

        // Assert
        verify(mockTask).processMessage(content, null);
    }

    @Test(expected = EException.class)
    public void process_WhenTaskThrowsEException_ShouldPropagateException() throws Exception {
        // Arrange
        String content = "<SI>test</SI>";
        doThrow(new EException("Task processing failed")).when(mockTask).processMessage(content, null);

        // Act
        mqListener.process(content);

        // Assert - exception expected
    }

    @Test
    public void process_MultipleInvocations_ShouldProcessEachIndependently() throws Exception {
        // Arrange
        String content1 = "<SI>message1</SI>";
        String content2 = "<SI>message2</SI>";
        String content3 = "<SI>message3</SI>";
        
        doNothing().when(mockTask).processMessage(anyString(), isNull());

        // Act
        mqListener.process(content1);
        mqListener.process(content2);
        mqListener.process(content3);

        // Assert
        verify(mockTask).processMessage(content1, null);
        verify(mockTask).processMessage(content2, null);
        verify(mockTask).processMessage(content3, null);
        verify(mockTask, times(3)).processMessage(anyString(), isNull());
    }

    @Test
    public void process_VerifyNoInteractionWithConfiguration() throws Exception {
        // Arrange
        String content = "<SI>test</SI>";
        doNothing().when(mockTask).processMessage(content, null);
        reset(mockConfiguration);

        // Act
        mqListener.process(content);

        // Assert
        verify(mockTask).processMessage(content, null);
        verifyNoInteractions(mockConfiguration);
    }
}
