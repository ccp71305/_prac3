package com.inttra.mercury.booking.config;

import com.google.inject.AbstractModule;
import com.google.inject.name.Names;
import com.inttra.mercury.booking.common.event.DummyEventPublisher;
import com.inttra.mercury.booking.common.event.EventPublisher;
import com.inttra.mercury.booking.common.event.SNSEventPublisher;
import com.inttra.mercury.booking.outbound.services.DummyOutboundService;
import com.inttra.mercury.booking.outbound.services.OutboundService;
import com.inttra.mercury.booking.outbound.services.OutboundServiceImpl;
import io.dropwizard.core.setup.Environment;
import io.dropwizard.util.Duration;
import lombok.AllArgsConstructor;

import java.util.Queue;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ThreadPoolExecutor;

@AllArgsConstructor
public class OutboundServiceModule extends AbstractModule {

	public static final String NAME = "outbound";

	private AppianWayConfig appianWayConfig;
	
	private Environment environment;

	@SuppressWarnings({ "rawtypes", "unchecked" })
	@Override
	protected void configure() {
		// Assume in worst case each record takes 10s to process, then within 30s it can process (30/10)*32 = 96 records
		// So choose any number smaller than 96 for the queue size should be safe to finish within 30s, here we choose 60.
		ArrayBlockingQueue outboundWorkQueue = new ArrayBlockingQueue<>(60);
		bind(Queue.class).annotatedWith(Names.named(NAME)).toInstance(outboundWorkQueue);
		ExecutorService outboundExecutor;
		if (appianWayConfig.isOutboundEnabled()) {
			outboundExecutor = environment.lifecycle().executorService(NAME)
					.minThreads(32)
					.maxThreads(32)
					.keepAliveTime(Duration.seconds(0))
					.workQueue(outboundWorkQueue)
					.shutdownTime(Duration.seconds(30))
					.rejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy())
					.build();
			bind(ExecutorService.class).annotatedWith(Names.named(NAME)).toInstance(outboundExecutor);
			bind(OutboundService.class).to(OutboundServiceImpl.class);
			bind(EventPublisher.class).to(SNSEventPublisher.class);

		} else {
			//Reluctantly adding this as integration tests instantiate OutboundServiceImpl even though PR config 
			//disables Outbound.
			outboundExecutor = environment.lifecycle().executorService(NAME).maxThreads(10).workQueue(outboundWorkQueue).build();
			bind(ExecutorService.class).annotatedWith(Names.named(NAME)).toInstance(outboundExecutor);
			bind(OutboundService.class).to(DummyOutboundService.class);
			bind(EventPublisher.class).to(DummyEventPublisher.class);
		}
	}

}
