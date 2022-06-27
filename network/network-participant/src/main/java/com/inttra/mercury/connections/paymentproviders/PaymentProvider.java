package com.inttra.mercury.connections.paymentproviders;

import com.google.inject.Inject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.connections.model.PaymentRegistrationRequest;
import com.inttra.mercury.model.ParticipantIdentifier;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.model.NetworkParticipantAttribute;
import com.inttra.mercury.networkparticipant.service.NetworkParticipantService;
import com.inttra.mercury.user.service.UserService;
import com.inttra.mercury.util.JsonSupport;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.NotFoundException;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Objects;

@Slf4j
public abstract class PaymentProvider {

    private static final String KEY_NAME_REG_PAYMENT_PROVIDER = "REGISTERED_PAYMENT_PROVIDER";
    private static final String DEFAULT_DATE_TIME_PATTERN = "yyyy-MM-dd HH:mm:ss.SS";
    public static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat(DEFAULT_DATE_TIME_PATTERN);

    private NetworkParticipantService networkParticipantService;
    private UserService userService;

    @Inject
    public PaymentProvider(NetworkParticipantService networkParticipantService, UserService userService) {
        this.networkParticipantService = networkParticipantService;
        this.userService = userService;
    }

    public void registerForPayment(InttraPrincipal inttraPrincipal, PaymentRegistrationRequest request) {
        String providerName = getProviderName();
        NetworkParticipant nParticipant = getNetworkParticipant(request.getParticipantIdentifier());
        if(!isRegisteredAtPaymentProvider(nParticipant.getId(), providerName)) {
            try{
                register(request);
                log.info(String.format("Registered %s for payment at %s", nParticipant.getInttraCompanyId(), providerName));
            }
            catch (Exception ex) {
                log.error("Error while registering for payment at : " + providerName, ex);
            }
        }
        else {
            log.info(String.format("Company %s already registered at %s, no action required", nParticipant.getInttraCompanyId(), providerName));
        }
    }

    protected abstract void register(PaymentRegistrationRequest request);

    public abstract String getProviderName();

    private boolean isRegisteredAtPaymentProvider(int networkParticipantId, String paymentProviderName) {
        return getParticipantAttributes(networkParticipantId).stream()
                .filter(Objects::nonNull)
                .filter(NetworkParticipantAttribute::isActive)
                .filter(attribute -> KEY_NAME_REG_PAYMENT_PROVIDER.equalsIgnoreCase(attribute.getName()))
                .anyMatch(attribute -> paymentProviderName.equalsIgnoreCase(attribute.getValue()));
    }

    private List<NetworkParticipantAttribute> getParticipantAttributes(int networkParticipantId) {
        return networkParticipantService.getParticipantAttributesByNetworkParticipantId(networkParticipantId);
    }

    protected NetworkParticipant getNetworkParticipant(ParticipantIdentifier participantIdentifier) {
        return networkParticipantService.getNetworkParticipant(participantIdentifier)
                .orElseThrow(() -> new NotFoundException("Participant not found for the identifider: "
                        + JsonSupport.toJson(participantIdentifier)));
    }

    protected User getUser(InttraPrincipal loggedInUser, Integer userId) {
        User user = userService.getUser(loggedInUser, userId);
        if(user == null) {
            throw new NotFoundException("No user found for userId: " + userId);
        }
        return user;
    }
}
