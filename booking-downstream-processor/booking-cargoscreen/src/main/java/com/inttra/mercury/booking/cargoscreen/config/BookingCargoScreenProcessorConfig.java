package com.inttra.mercury.booking.cargoscreen.config;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class BookingCargoScreenProcessorConfig implements ProcessorConfig {
    private ThreadPoolConfig threadPoolConfig;
    private SQSConfig inboundSqsConfig;
    private boolean enabled = false;

}
