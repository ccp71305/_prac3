package com.inttra.mercury.booking.cargoscreen.config;

import com.inttra.mercury.config.ApplicationConfiguration;

public class BookingCargoScreenApplicationConfig extends ApplicationConfiguration {

    private BookingCargoScreenProcessorConfig cargoScreenProcessorConfig;
    private ESConfiguration esConfiguration;
    private EventLoggingConfig eventLoggingConfig;

    public BookingCargoScreenProcessorConfig getCargoScreenProcessorConfig() {
        return cargoScreenProcessorConfig;
    }

    public void setCargoScreenProcessorConfig(BookingCargoScreenProcessorConfig cargoScreenProcessorConfig) {
        this.cargoScreenProcessorConfig = cargoScreenProcessorConfig;
    }

    public EventLoggingConfig getEventLoggingConfig() {
        return eventLoggingConfig;
    }

    public void setEventLoggingConfig(EventLoggingConfig eventLoggingConfig) {
        this.eventLoggingConfig = eventLoggingConfig;
    }

    public ESConfiguration getEsConfiguration() {
        return esConfiguration;
    }

    public void setEsConfiguration(ESConfiguration esConfiguration) {
        this.esConfiguration = esConfiguration;
    }

}
