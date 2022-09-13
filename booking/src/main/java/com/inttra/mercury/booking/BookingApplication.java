package com.inttra.mercury.booking;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.google.inject.Injector;
import com.google.inject.Key;
import com.google.inject.name.Names;
import com.inttra.mercury.InttraServer;
import com.inttra.mercury.booking.carrierspotrates.resource.CarrierSpotRatesResource;
import com.inttra.mercury.booking.common.listener.Listener;
import com.inttra.mercury.booking.common.listener.support.ListenerManager;
import com.inttra.mercury.booking.config.AppianWayConfig;
import com.inttra.mercury.booking.config.BookingAppLifecycleListener;
import com.inttra.mercury.booking.config.BookingApplicationInjector;
import com.inttra.mercury.booking.config.BookingConfig;
import com.inttra.mercury.booking.config.InboundServiceModule;
import com.inttra.mercury.booking.config.LocalCacheModule;
import com.inttra.mercury.booking.config.OutboundServiceModule;
import com.inttra.mercury.booking.config.SystemUTCClockModule;
import com.inttra.mercury.booking.dynamodb.CreateTables;
import com.inttra.mercury.booking.dynamodb.DeleteTables;
import com.inttra.mercury.booking.dynamodb.S3Archive;
import com.inttra.mercury.booking.elasticsearch.CreateIndex;
import com.inttra.mercury.booking.elasticsearch.DeleteIndex;
import com.inttra.mercury.booking.elasticsearch.RebuildIndex;
import com.inttra.mercury.booking.exceptions.AuthorizationException;
import com.inttra.mercury.booking.exceptions.BookingNotFoundException;
import com.inttra.mercury.booking.exceptions.ResolutionException;
import com.inttra.mercury.booking.exceptions.StateTransitionException;
import com.inttra.mercury.booking.outbound.resources.OutboundResource;
import com.inttra.mercury.booking.rapidreservation.resource.RapidReservationResource;
import com.inttra.mercury.booking.resources.BookingExceptionMapper;
import com.inttra.mercury.booking.resources.BookingModelConverter;
import com.inttra.mercury.booking.resources.CarrierBookingResource;
import com.inttra.mercury.booking.resources.CustomerBookingResource;
import com.inttra.mercury.booking.resources.DangerousGoodsResource;
import com.inttra.mercury.booking.resources.SearchResource;
import com.inttra.mercury.booking.service.BookingValidationException;
import com.inttra.mercury.booking.template.TemplateResource;
import com.inttra.mercury.dynamo.respository.exception.DBRecordNotFoundException;
import com.inttra.mercury.email.module.EmailSenderModule;
import com.inttra.mercury.module.JestModule;
import com.inttra.mercury.util.CollectionSupport;
import com.palominolabs.metrics.guice.MetricsInstrumentationModule;
import io.dropwizard.assets.AssetsBundle;
import io.dropwizard.bundles.redirect.PathRedirect;
import io.dropwizard.bundles.redirect.RedirectBundle;
import io.dropwizard.forms.MultiPartBundle;
import io.dropwizard.server.DefaultServerFactory;
import io.dropwizard.setup.Environment;
import io.swagger.config.Scanner;
import io.swagger.config.SwaggerConfig;
import io.swagger.converter.ModelConverters;
import io.swagger.jaxrs.config.SwaggerContextService;
import io.swagger.models.Info;
import io.swagger.models.Swagger;
import org.eclipse.jetty.http.HttpStatus;
import org.glassfish.jersey.server.ResourceConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.ws.rs.ForbiddenException;
import javax.ws.rs.NotFoundException;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Queue;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.stream.Collectors;

public class BookingApplication {

	private static final Logger logger = LoggerFactory.getLogger(BookingApplication.class);

	@SuppressWarnings("rawtypes")
	static List<ExceptionMapper> getExceptionMappers() {
		List<ExceptionMapper> exceptionMappers = new ArrayList<ExceptionMapper>();
		exceptionMappers.add(
				new BookingExceptionMapper<BookingNotFoundException>() {
					@Override
					public Response toResponse(BookingNotFoundException e) {
						return genericToResponse(e, e.getCode(), HttpStatus.NOT_FOUND_404);
					}
				});
		exceptionMappers.add(
				new BookingExceptionMapper<NotFoundException>() {
					@Override
					public Response toResponse(NotFoundException e) {
						return genericToResponse(e, BookingExceptionMapper.CODE_000200, HttpStatus.NOT_FOUND_404);
					}
				});
		exceptionMappers.add(
				new BookingExceptionMapper<DBRecordNotFoundException>() {
					@Override
					public Response toResponse(DBRecordNotFoundException e) {
						return genericToResponse(e, BookingExceptionMapper.CODE_000200, HttpStatus.NOT_FOUND_404);
					}
				});
		exceptionMappers.add(
				new BookingExceptionMapper<JsonProcessingException>() {
					@Override
					public Response toResponse(JsonProcessingException e) {
						return genericToResponse(e, BookingExceptionMapper.CODE_000200, HttpStatus.BAD_REQUEST_400);
					}
				});
		exceptionMappers.add(
				new BookingExceptionMapper<IllegalStateException>() {
					@Override
					public Response toResponse(IllegalStateException e) {
						return genericToResponse(e, BookingExceptionMapper.CODE_000200, HttpStatus.CONFLICT_409);
					}
				});
		exceptionMappers.add(
				new BookingExceptionMapper<IllegalArgumentException>() {
					@Override
					public Response toResponse(IllegalArgumentException e) {
						return genericToResponse(e, BookingExceptionMapper.CODE_000200, HttpStatus.BAD_REQUEST_400);
					}
				});
		exceptionMappers.add(
				new BookingExceptionMapper<ForbiddenException>() {
					@Override
					public Response toResponse(ForbiddenException e) {
						return genericToResponse(e, BookingExceptionMapper.CODE_000200, HttpStatus.FORBIDDEN_403);
					}
				});
		exceptionMappers.add(
				new BookingExceptionMapper<AuthorizationException>() {
					@Override
					public Response toResponse(AuthorizationException e) {
						return genericToResponse(e, e.getCode(), HttpStatus.FORBIDDEN_403);
					}
				});
		exceptionMappers.add(
				new BookingExceptionMapper<ResolutionException>() {
					@Override
					public Response toResponse(ResolutionException e) {
						return genericToResponse(e, e.getCode(), HttpStatus.UNPROCESSABLE_ENTITY_422);
					}
				});
		exceptionMappers.add(
				new BookingExceptionMapper<StateTransitionException>() {
					@Override
					public Response toResponse(StateTransitionException e) {
						return genericToResponse(e, e.getCode(), HttpStatus.UNPROCESSABLE_ENTITY_422);
					}
				});
		exceptionMappers.add(
				new BookingExceptionMapper<BookingValidationException>() {
					@Override
					public Response toResponse(BookingValidationException e) {
						return validationErrorsToResponse(e.getErrors(), HttpStatus.UNPROCESSABLE_ENTITY_422);
					}
				});
		exceptionMappers.add(
				new BookingExceptionMapper<Exception>() {
					@Override
					public Response toResponse(Exception e) {
						logger.error(e.toString(), e);
						return genericToResponse(e, BookingExceptionMapper.CODE_000200, HttpStatus.INTERNAL_SERVER_ERROR_500);
					}
				});
		exceptionMappers.add(
				new BookingExceptionMapper<RuntimeException>() {
					@Override
					public Response toResponse(RuntimeException e) {
						logger.error(e.toString(), e);
						return genericToResponse(e, BookingExceptionMapper.CODE_000200, HttpStatus.INTERNAL_SERVER_ERROR_500);
					}
				});

		return exceptionMappers;
	}

	public static InttraServer<BookingConfig> newServer() {
		InttraServer server = InttraServer.<BookingConfig>builder()
				.moduleGenerator(BookingApplicationInjector::generator)
				.command(new CreateTables()) // Custom Commands
				.command(new DeleteTables())
				.command(new CreateIndex())
				.command(new DeleteIndex())
				.command(new S3Archive())
				.exceptionMappers(getExceptionMappers()) // Custom Exception Mappers
				.configurationClass(BookingConfig.class)
                .moduleGenerator((c, e) -> new LocalCacheModule(e))
                .moduleGenerator((c, e) -> MetricsInstrumentationModule.builder().withMetricRegistry(e.metrics()).build())
                .moduleGenerator((c, e) -> new JestModule(c.getElasticsearchConfig()))
				.moduleGenerator((c, e) -> new SystemUTCClockModule())
				.moduleGenerator((c, e) -> new EmailSenderModule(c.getEmailSenderConfig(), e))
				.moduleGenerator((c, e) -> new OutboundServiceModule(c.getAppianWayConfig(), e))
                .moduleGenerator((c, e) -> new InboundServiceModule(e)) // Manage processor service after outbound service into life cycle in order to be cleaned up first
				.resources(CollectionSupport.list(
						CarrierBookingResource.class,
						CustomerBookingResource.class,
						SearchResource.class,
						OutboundResource.class,
                        RapidReservationResource.class,
                        TemplateResource.class,
						CarrierSpotRatesResource.class,
						DangerousGoodsResource.class)) // Jersey Resources
				.postSetupHook(BookingApplication::configureLifecycle)
				.postSetupHook(BookingApplication::startListener)
				.build();
		
		return server;
	}

	private static void startListener(BookingConfig config, Environment env, Injector injector)
			throws Exception {

		AppianWayConfig appianWayConfig = config.getAppianWayConfig();

		if (appianWayConfig.isListenerEnabled()) {
			final ListenerManager listenerManager = new ListenerManager(injector.getInstance(Listener.class));
			env.lifecycle().manage(listenerManager);

			listenerManager.start();
		}
		else {
			logger.info("Not starting Appian Way listener");
		}

	}

	private static void configureLifecycle(BookingConfig bookingConfig, Environment environment, Injector injector) {
		environment.lifecycle().addLifeCycleListener(new BookingAppLifecycleListener(
				environment,
				injector.getInstance(Key.get(ExecutorService.class, Names.named(OutboundServiceModule.NAME))),
				injector.getInstance(Key.get(Queue.class, Names.named(OutboundServiceModule.NAME))),
				injector.getInstance(Key.get(ExecutorService.class, Names.named("processor"))),
				injector.getInstance(Key.get(Queue.class, Names.named("processor")))));
	}


	public static void main(final String[] args) throws Exception {
		logger.info("Cores available: " + Runtime.getRuntime().availableProcessors());
		InttraServer<BookingConfig> server = newServer();
		server.run(args);
	}
}
