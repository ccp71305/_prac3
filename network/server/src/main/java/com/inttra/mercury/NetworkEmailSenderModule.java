package com.inttra.mercury;

import com.google.inject.AbstractModule;
import com.inttra.mercury.cloudsdk.email.factory.EmailClientFactory;
import com.google.inject.Provides;
import com.google.inject.Singleton;
import com.inttra.mercury.cloudsdk.email.api.EmailService;
import io.dropwizard.core.setup.Environment;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.List;
import com.inttra.mercury.connections.utils.ConnectionsEmailConstants;
import com.inttra.mercury.networkparticipant.Utils.NetworkParticipantConstants;
import com.inttra.mercury.user.service.UserService;

@Slf4j
public final class NetworkEmailSenderModule extends AbstractModule {

    

    // Keep an explicit list of templates required by network features
    private final List<String> emailTemplateList = new ArrayList<>();

    public NetworkEmailSenderModule(final NetworkServicesConfig config, final Environment environment) {
        if (config == null) {
            throw new IllegalArgumentException("config must not be null");
        }
        if (environment == null) {
            throw new IllegalArgumentException("environment must not be null");
        }
        emailTemplateList.addAll(UserService.EMAIL_TEMPLATE_LIST);
        emailTemplateList.addAll(NetworkParticipantConstants.NETWORK_PARTICIPANT_NOTIFICATION_TEMPLATE_LIST);
        emailTemplateList.addAll(ConnectionsEmailConstants.CARRIER_CONNECTIONS_EMAIL_TEMPLATE_LIST);
    }

    @Provides
    @Singleton
    public EmailService provideEmailService() {
        log.info("Creating Network EmailService with templates list size={}", emailTemplateList.size());
        return EmailClientFactory.createDefaultSesClient(emailTemplateList);
    }
}
