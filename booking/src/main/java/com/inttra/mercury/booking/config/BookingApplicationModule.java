package com.inttra.mercury.booking.config;

import com.google.inject.AbstractModule;
import com.inttra.mercury.security.XSSFilter;
import com.inttra.mercury.security.XSSInterceptor;
import io.dropwizard.setup.Environment;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class BookingApplicationModule extends AbstractModule {

    private Environment environment;
    public BookingApplicationModule(Environment environment) {
        this.environment =  environment;
    }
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
    }
}
