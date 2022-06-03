package com.inttra.mercury.connections.paymentproviders;

import com.google.inject.Inject;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.model.NetworkParticipantAttribute;
import com.inttra.mercury.networkparticipant.service.NetworkParticipantService;
import lombok.extern.slf4j.Slf4j;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Objects;

@Slf4j
public abstract class PaymentProvider {

    private static final String KEY_NAME_REG_PAYMENT_PROVIDER = "REGISTER_PAYMENT_PROVIDER";
    private static final String DEFAULT_DATE_TIME_PATTERN = "yyyy-MM-dd HH:mm:ss.SS";
    public static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern(DEFAULT_DATE_TIME_PATTERN);

    private NetworkParticipantService networkParticipantService;

    @Inject
    public PaymentProvider(NetworkParticipantService networkParticipantService) {
        this.networkParticipantService = networkParticipantService;
    }

    public void registerForPayment(NetworkParticipant networkParticipant) {
        String providerName = getProviderName();
        if(!isRegisteredAtPaymentProvider(networkParticipant.getId(), providerName)) {
            try{
                register(networkParticipant);
                log.info(String.format("Registered %s for payment at %s", networkParticipant.getInttraCompanyId(), providerName));
            }
            catch (Exception ex) {
                log.error("Error while registering for payment at : " + providerName, ex);
            }
        }
        else {
            log.info(String.format("Company %s already registered at %s, no action required", networkParticipant.getInttraCompanyId(), providerName));
        }
    }

    protected abstract void register(NetworkParticipant networkParticipant);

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
}
