package com.inttra.mercury.registration.common;

import com.google.inject.AbstractModule;
import com.google.inject.name.Names;
import com.inttra.mercury.email.module.EmailSenderConfig;
import com.inttra.mercury.email.service.EmailTemplatesLoader;
import com.inttra.mercury.registration.config.RegistrationConfig;
import com.inttra.mercury.security.XSSFilter;
import com.inttra.mercury.security.XSSInterceptor;
import io.dropwizard.core.setup.Environment;
import io.dropwizard.util.Duration;

import java.util.Arrays;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ThreadPoolExecutor;

public class ApplicationModule extends AbstractModule {

    public static final String NAME = "processor";

    private Environment environment;
    private RegistrationConfig registrationConfig;

    private final List<String> emailTemplateList = Arrays.asList("WelcomeEmailTemplate.json",
                                                    "OnHoldEmailTemplate.json",
                                                    "ApprovedEmailTemplate.json",
                                                    "Declined_Duplicate_AccountEmailTemplate.json",
                                                    "Declined_No_ResponseEmailTemplate.json",
                                                    "Declined_UserAddedEmailTemplate.json");

    public ApplicationModule(RegistrationConfig registrationConfig, Environment environment) {
        this.registrationConfig = registrationConfig;
        this.environment = environment;
    }

    /**
     * Configures a {@link Binder} via the exposed methods.
     */
    @Override
    protected void configure() {

        /**
         * Adding XSS Validation implementation
         * XSS Interceptor validates the Post/Put message payloads.
         * XSS Filter validates Headers & Query String parameters.
         *
         * In case the values match XSS patterns, IllegalArgumentException is thrown
         */
        this.environment.jersey().register(XSSInterceptor.class);
        this.environment.jersey().register(XSSFilter.class);

        // Assume in worst case each record takes 10s to process, then within 30s it can process (30/10)*30 = 90 records
        // So choose any number smaller than 90 for the queue size should be safe to finish within 30s, here we choose 75.
        ArrayBlockingQueue outboundWorkQueue = new ArrayBlockingQueue<>(75);
        bind(Queue.class).annotatedWith(Names.named(NAME)).toInstance(outboundWorkQueue);
        ExecutorService processExecutor = environment.lifecycle().executorService(NAME)
                .minThreads(15)
                .maxThreads(30)
                .keepAliveTime(Duration.seconds(0))
                .workQueue(outboundWorkQueue)
                .shutdownTime(Duration.seconds(30))
                .rejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy())
                .build();
        bind(ExecutorService.class).annotatedWith(Names.named(NAME)).toInstance(processExecutor);

        bind(EmailSenderConfig.class).toInstance(registrationConfig.getEmailSenderConfig());
        bind(EmailTemplatesLoader.class).toInstance(new EmailTemplatesLoader(emailTemplateList));
    }
}
