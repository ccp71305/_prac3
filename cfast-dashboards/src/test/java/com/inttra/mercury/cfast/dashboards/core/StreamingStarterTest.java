package com.inttra.mercury.cfast.dashboards.core;

import com.amazonaws.services.kinesis.clientlibrary.lib.worker.Worker;
import com.inttra.mercury.cfast.dashboards.input.TableReader;
import io.dropwizard.lifecycle.setup.LifecycleEnvironment;
import io.dropwizard.setup.Environment;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;
import java.util.concurrent.Semaphore;

import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@RunWith(MockitoJUnitRunner.class)
public class StreamingStarterTest {

    @Mock
    private Environment environmentMock;
    @Mock
    private Reactor reactorMock;
    @Mock
    private ExecutorService executorServiceMock;
    @Mock
    private TableReader tableReaderMock;
    @Mock
    private Worker workerMock;
    @Mock
    private LifecycleEnvironment lifecycleEnvironmentMock;
    @Mock
    private Future futureMock;

    private StreamingStarter testInstance;

    @Before
    public void setUp() {
        given(executorServiceMock.submit(tableReaderMock)).willReturn(futureMock);
        given(environmentMock.lifecycle()).willReturn(lifecycleEnvironmentMock);

        testInstance = new StreamingStarter(environmentMock, reactorMock, executorServiceMock,
                tableReaderMock, tableReaderMock, tableReaderMock,
                workerMock, workerMock, workerMock);
    }

    @Test(timeout = 2000)
    public void shouldNotRunStreamWorkersUntilReadAllTables() throws Exception {
        //given
        final Semaphore semaphore = new Semaphore(1);
        semaphore.acquire();

        given(futureMock.get()).willAnswer(invocation -> {
            semaphore.acquire();
            return null;
        });

        //when
        CompletableFuture.runAsync(() -> testInstance.start());
        Thread.sleep(500);

        //then
        verify(executorServiceMock).submit(tableReaderMock);
        verify(executorServiceMock, never()).submit(workerMock);
    }

    @Test
    public void shouldStartTableReadersAndStreamWorkers() {
        //when
        testInstance.start();

        //then
        verify(executorServiceMock, times(3)).submit(tableReaderMock);
        verify(executorServiceMock, times(3)).submit(workerMock);
    }

}