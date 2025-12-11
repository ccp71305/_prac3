package com.inttra.mercury.selfservicereportsengine.engine.common;

import com.inttra.mercury.selfservicereportsengine.engine.model.ReportRequest;
import com.inttra.mercury.selfservicereportsengine.engine.services.ReportRequestService;
import com.inttra.mercury.selfservicereportsengine.engine.services.ReportService;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class OracleDBListenerTest {

	@Mock
	private ReportRequestService reportRequestService;

	@Mock
	private ThreadPoolExecutor executorService;

	@Mock
	private ReportService reportService;

	@Mock
	private BlockingQueue<Runnable> queue;

	private OracleDBListener oracleDBListener;

	@Before
	public void setUp() {
		MockitoAnnotations.initMocks(this);
		when(executorService.getQueue()).thenReturn(queue);
		oracleDBListener = new OracleDBListener(reportRequestService, executorService, reportService);
	}

	@Test
	public void testConstructor() {
		ReportRequestService mockReportRequestService = mock(ReportRequestService.class);
		ThreadPoolExecutor mockExecutorService = mock(ThreadPoolExecutor.class);
		ReportService mockReportService = mock(ReportService.class);
		OracleDBListener listener = new OracleDBListener(mockReportRequestService, mockExecutorService, mockReportService);
		assertNotNull(listener);
		assertEquals(OracleDBListener.REPORT_PROCESSOR, "ReportProcessor");
		assertEquals(OracleDBListener.MAX_BATCH_SIZE, 15);
	}

	@Test
	public void testStartupWithAvailableRequestsAndCapacity() {
		when(queue.remainingCapacity()).thenReturn(20);
		ReportRequest request1 = createMockReportRequest(1L, "Report1");
		ReportRequest request2 = createMockReportRequest(2L, "Report2");
		List<ReportRequest> reportRequests = Arrays.asList(request1, request2);
		when(reportRequestService.getNewRequests(15)).thenReturn(reportRequests);
		oracleDBListener.startup();
		verify(reportRequestService, times(1)).getNewRequests(15);
		verify(executorService, times(2)).submit(any(Runnable.class));
	}

	@Test
	public void testStartupWithLimitedQueueCapacity() {
		when(queue.remainingCapacity()).thenReturn(5);
		ReportRequest request = createMockReportRequest(1L, "Report1");
		List<ReportRequest> reportRequests = Collections.singletonList(request);
		when(reportRequestService.getNewRequests(5)).thenReturn(reportRequests);
		oracleDBListener.startup();
		verify(reportRequestService, times(1)).getNewRequests(5);
		verify(executorService, times(1)).submit(any(Runnable.class));
	}

	@Test
	public void testStartupWithNoQueueCapacity() {
		when(queue.remainingCapacity()).thenReturn(0);
		oracleDBListener.startup();
		verify(reportRequestService, never()).getNewRequests(anyInt());
		verify(executorService, never()).submit(any(Runnable.class));
	}

	@Test
	public void testStartupWithNullRequestList() {
		when(queue.remainingCapacity()).thenReturn(10);
		when(reportRequestService.getNewRequests(10)).thenReturn(null);
		oracleDBListener.startup();
		verify(reportRequestService, times(1)).getNewRequests(10);
		verify(executorService, never()).submit(any(Runnable.class));
	}

	@Test
	public void testStartupWithEmptyRequestList() {
		when(queue.remainingCapacity()).thenReturn(10);
		when(reportRequestService.getNewRequests(10)).thenReturn(Collections.emptyList());
		oracleDBListener.startup();
		verify(reportRequestService, times(1)).getNewRequests(10);
		verify(executorService, never()).submit(any(Runnable.class));
	}

	@Test
	public void testStartupWithException() {
		when(queue.remainingCapacity()).thenThrow(new RuntimeException("Test exception"));
		try {
			oracleDBListener.startup();
		} catch (Exception e) {
			fail("Exception should not propagate");
		}
		verify(reportRequestService, never()).getNewRequests(anyInt());
	}

	@Test
	public void testStartupWhenThreadIsInterrupted() {
		Thread.currentThread().interrupt();
		oracleDBListener.startup();
		verify(reportRequestService, never()).getNewRequests(anyInt());
		verify(executorService, never()).submit(any(Runnable.class));
		Thread.interrupted(); // Clear interrupt flag
	}

	@Test
	public void testStartupWhenShutdownCalled() {
		oracleDBListener.shutdown();
		oracleDBListener.startup();
		verify(reportRequestService, never()).getNewRequests(anyInt());
		verify(executorService, never()).submit(any(Runnable.class));
	}

	@Test
	public void testShutdown() {
		oracleDBListener.shutdown();
		when(queue.remainingCapacity()).thenReturn(10);
		oracleDBListener.startup();
		verify(reportRequestService, never()).getNewRequests(anyInt());
	}

	@Test
	public void testStartupSubmitsCorrectTasks() throws Exception {
		when(queue.remainingCapacity()).thenReturn(10);
		ReportRequest request = createMockReportRequest(1L, "TestReport");
		List<ReportRequest> reportRequests = Collections.singletonList(request);
		when(reportRequestService.getNewRequests(10)).thenReturn(reportRequests);
		final Runnable[] capturedTask = new Runnable[1];
		doAnswer(new org.mockito.stubbing.Answer<Object>() {
			public Object answer(org.mockito.invocation.InvocationOnMock invocation) {
				capturedTask[0] = (Runnable) invocation.getArgument(0);
				return null;
			}
		}).when(executorService).submit(any(Runnable.class));
		oracleDBListener.startup();
		capturedTask[0].run();
		verify(executorService, times(1)).submit(any(Runnable.class));
		verify(reportService, times(1)).processReport(request);
	}

	@Test
	public void testStartupWithMaxBatchSize() {
		when(queue.remainingCapacity()).thenReturn(OracleDBListener.MAX_BATCH_SIZE);
		ReportRequest request = createMockReportRequest(1L, "Report1");
		List<ReportRequest> reportRequests = Collections.singletonList(request);
		when(reportRequestService.getNewRequests(OracleDBListener.MAX_BATCH_SIZE)).thenReturn(reportRequests);
		oracleDBListener.startup();
		verify(reportRequestService, times(1)).getNewRequests(OracleDBListener.MAX_BATCH_SIZE);
		verify(executorService, times(1)).submit(any(Runnable.class));
	}

	@Test
	public void testStartupWithCapacityGreaterThanMaxBatchSize() {
		when(queue.remainingCapacity()).thenReturn(25);
		ReportRequest request = createMockReportRequest(1L, "Report1");
		List<ReportRequest> reportRequests = Collections.singletonList(request);
		when(reportRequestService.getNewRequests(OracleDBListener.MAX_BATCH_SIZE)).thenReturn(reportRequests);
		oracleDBListener.startup();
		verify(reportRequestService, times(1)).getNewRequests(OracleDBListener.MAX_BATCH_SIZE);
		verify(executorService, times(1)).submit(any(Runnable.class));
	}

	@Test
	public void testStartupWithReportRequestServiceException() {
		when(queue.remainingCapacity()).thenReturn(10);
		when(reportRequestService.getNewRequests(10)).thenThrow(new RuntimeException("Database error"));
		try {
			oracleDBListener.startup();
		} catch (Exception e) {
			fail("Exception should not propagate");
		}
		verify(reportRequestService, times(1)).getNewRequests(10);
		verify(executorService, never()).submit(any(Runnable.class));
	}

	@Test
	public void testStartupWithExecutorServiceException() {
		when(queue.remainingCapacity()).thenReturn(10);
		ReportRequest request = createMockReportRequest(1L, "Report1");
		List<ReportRequest> reportRequests = Collections.singletonList(request);
		when(reportRequestService.getNewRequests(10)).thenReturn(reportRequests);
		when(executorService.submit(any(Runnable.class))).thenThrow(new RuntimeException("Executor error"));
		try {
			oracleDBListener.startup();
		} catch (Exception e) {
			fail("Exception should not propagate");
		}
		verify(reportRequestService, times(1)).getNewRequests(10);
		verify(executorService, times(1)).submit(any(Runnable.class));
	}

	@Test
	public void testMultipleStartupCallsAfterShutdown() {
		oracleDBListener.shutdown();
		when(queue.remainingCapacity()).thenReturn(10);
		oracleDBListener.startup();
		oracleDBListener.startup();
		oracleDBListener.startup();
		verify(reportRequestService, never()).getNewRequests(anyInt());
		verify(executorService, never()).submit(any(Runnable.class));
	}

	@Test
	public void testConstants() {
		assertEquals("ReportProcessor", OracleDBListener.REPORT_PROCESSOR);
		assertEquals(15, OracleDBListener.MAX_BATCH_SIZE);
	}

	/**
	 * Helper method to create mock ReportRequest objects
	 */
	private ReportRequest createMockReportRequest(Long requestId, String reportName) {
		return ReportRequest.builder()
				.requestId(requestId)
				.reportName(reportName)
				.reportShortName(reportName.toLowerCase())
				.emailAddress("test@example.com")
				.requestedByCompanyName("TestCompany")
				.userId("testuser")
				.build();
	}
}
