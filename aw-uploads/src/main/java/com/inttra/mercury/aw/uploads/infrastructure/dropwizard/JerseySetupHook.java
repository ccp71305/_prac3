package com.inttra.mercury.aw.uploads.infrastructure.dropwizard;

import com.google.inject.Injector;
import com.inttra.mercury.PostSetupHook;
import io.dropwizard.setup.Environment;
import org.glassfish.jersey.media.multipart.MultiPartFeature;

public final class JerseySetupHook implements PostSetupHook<AwUploadsApplicationConfiguration> {
    @Override
    public void apply(AwUploadsApplicationConfiguration configuration, Environment environment, Injector injector) {
        environment.jersey().register(MultiPartFeature.class);
    }
}

