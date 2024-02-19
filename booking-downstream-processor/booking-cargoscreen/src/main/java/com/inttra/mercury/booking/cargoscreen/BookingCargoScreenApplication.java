package com.inttra.mercury.booking.cargoscreen;

import com.google.inject.Injector;
import com.google.inject.Key;
import com.google.inject.TypeLiteral;
import com.inttra.mercury.InttraServer;
import com.inttra.mercury.booking.cargoscreen.config.BookingCargoScreenApplicationConfig;
import com.inttra.mercury.booking.cargoscreen.config.BookingCargoScreenApplicationInjector;
import com.inttra.mercury.booking.cargoscreen.processor.Processor;
import com.inttra.mercury.booking.cargoscreen.processor.CargoScreenProcessorManagedHandler;
import com.inttra.mercury.messaging.config.SNSModule;
import com.inttra.mercury.messaging.config.SQSModule;
import io.dropwizard.core.setup.Environment;
import lombok.extern.slf4j.Slf4j;

import java.util.Set;

@Slf4j
public class BookingCargoScreenApplication {

	public static void main(final String[] args) throws Exception {
        log.info("Starting booking cargoscreen application ...");

        InttraServer<BookingCargoScreenApplicationConfig> server = InttraServer.<BookingCargoScreenApplicationConfig>builder()
                .configurationClass(BookingCargoScreenApplicationConfig.class)
                .moduleGenerator((c, e) -> new SQSModule(e))
                .moduleGenerator((c, e) -> new SNSModule(e))
                .moduleGenerator(BookingCargoScreenApplicationInjector::generator)
                .postSetupHook(BookingCargoScreenApplication::startListeners)
                .build();
        server.run(args);

	}

	private static void startListeners(BookingCargoScreenApplicationConfig config, Environment env, Injector injector)
            throws Exception {

        {
            final TypeLiteral<Set<Processor>> lit = new TypeLiteral<Set<Processor>>() {};
            final Key<Set<Processor>> key = Key.get(lit);
            final Set<Processor> processors = injector.getInstance(key);

            if (processors != null) {
                for (Processor processor : processors) {
                    if (processor.isEnabled()) {
                        CargoScreenProcessorManagedHandler handler = new CargoScreenProcessorManagedHandler(processor);
                        env.lifecycle().manage(handler);
                    }
                }
            }
        }
    }

}
