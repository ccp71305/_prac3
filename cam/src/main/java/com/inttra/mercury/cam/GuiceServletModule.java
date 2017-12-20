package com.inttra.mercury.cam;

import com.google.inject.Provider;
import com.google.inject.Provides;
import com.google.inject.servlet.ServletModule;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.cam.core.UserContext;
import io.dropwizard.setup.Environment;

import javax.servlet.http.HttpServletRequest;

import static com.inttra.mercury.cam.GuiceServletSupportFilter.PRINCIPAL_ATTRIBUTE;

public class GuiceServletModule extends ServletModule {

    private final Environment environment;

    public GuiceServletModule(Environment environment) {
        this.environment = environment;
    }

    @Override
    protected void configureServlets() {
        environment.jersey().register(GuiceServletSupportFilter.class);
    }

    @Provides
    public UserContext principalProvider(Provider<InttraPrincipal> principal) {
        return new UserContext(principal);
    }

    @Provides
    public InttraPrincipal principal(HttpServletRequest request) {
        return (InttraPrincipal) request.getAttribute(PRINCIPAL_ATTRIBUTE);
    }
}