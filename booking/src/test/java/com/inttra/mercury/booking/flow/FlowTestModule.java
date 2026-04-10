package com.inttra.mercury.booking.flow;

import com.google.common.util.concurrent.MoreExecutors;
import com.google.inject.AbstractModule;
import com.google.inject.TypeLiteral;
import com.google.inject.name.Names;
import com.inttra.mercury.booking.common.event.DummyEventPublisher;
import com.inttra.mercury.booking.common.event.EventPublisher;
import com.inttra.mercury.booking.common.s3.S3WorkspaceService;
import com.inttra.mercury.booking.config.OutboundServiceModule;
import com.inttra.mercury.booking.outbound.services.OutboundService;
import com.inttra.mercury.booking.outbound.services.OutboundServiceImpl;
import com.inttra.mercury.booking.outbound.services.TransformerService;
import com.inttra.mercury.cloudsdk.email.api.EmailService;
import com.inttra.mercury.cloudsdk.messaging.api.MessagingClient;
import com.inttra.mercury.cloudsdk.storage.api.StorageClient;

import java.util.Queue;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ExecutorService;

import lombok.AllArgsConstructor;

import static org.mockito.Mockito.mock;

@AllArgsConstructor
public class FlowTestModule extends AbstractModule {

	private FlowStep<?> step;

	@SuppressWarnings({"rawtypes", "unchecked"})
	@Override
	public void configure() {

		bind(TransformerService.class).toInstance(step.getTransformerService());

		bind(EmailService.class).toInstance(step.getEmailService());

		bind(S3WorkspaceService.class).toInstance(step.getS3WorkspaceService());
		
		ArrayBlockingQueue outboundWorkQueue = new ArrayBlockingQueue<>(60);

		ExecutorService executorService = MoreExecutors.newDirectExecutorService();

		bind(Queue.class).annotatedWith(Names.named(OutboundServiceModule.NAME)).toInstance(outboundWorkQueue);
		bind(ExecutorService.class).annotatedWith(Names.named(OutboundServiceModule.NAME)).toInstance(executorService);
		bind(OutboundService.class).to(OutboundServiceImpl.class);
		bind(EventPublisher.class).to(DummyEventPublisher.class);

		// Mock AWS messaging and storage clients (not needed for flow tests)
		bind(new TypeLiteral<MessagingClient<String>>() {}).toInstance(mock(MessagingClient.class));
		bind(StorageClient.class).toInstance(mock(StorageClient.class));

	}
}
