package com.inttra.mercury.connections.service;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.validator.AccountValidator;

import javax.ws.rs.NotFoundException;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;

import static com.inttra.mercury.util.CommonConstants.COMPANY_USER_ADMIN_ROLE;
import static com.inttra.mercury.util.CommonConstants.INTTRA_COMPANY_ID;
import static com.inttra.mercury.util.CommonConstants.NETWORK_ADMIN_ROLE;

public class Utils {

    public static final String INDIA_COUNTRY_CODE = "IN";
    public static final String BRAZIL_COUNTRY_CODE = "BR";
    public static final String INDIA_GST_REGULAR_EXPRESSION = "\\d{2}[A-Z]{5}\\d{4}[A-Z]{1}[A-Z\\d]{1}[Z]{1}[A-Z\\d]{1}";

    public static void validateLoggedInUser(InttraPrincipal loggedInUser, NetworkParticipant networkParticipant) {
        Map<String, String> rolesCompanyIdMap = new HashMap<>();
        rolesCompanyIdMap.put(NETWORK_ADMIN_ROLE, INTTRA_COMPANY_ID);
        rolesCompanyIdMap.put(COMPANY_USER_ADMIN_ROLE, networkParticipant.getInttraCompanyId().toString());
        AccountValidator.validateUserAuthorization(loggedInUser, rolesCompanyIdMap);
    }

    public static NetworkParticipant validateAndGetNetworkParticipantAsCustomer(Supplier<Optional<NetworkParticipant>> networkParticipantSupplier) {
        NetworkParticipant networkParticipant = networkParticipantSupplier.get()
                .orElseThrow(() -> new NotFoundException("Participant not found for the id: "));
        if(networkParticipant.hasVesselOperatingCarrierRole() || networkParticipant.hasNonVesselOperatingCarrierRole()) {
            throw new IllegalArgumentException("Invalid roles - Customer NetworkParticipant has Carrier Roles : " + networkParticipant.getId());
        }
        return networkParticipant;
    }

    public static NetworkParticipant validateAndGetNetworkParticipantAsCarrier(Supplier<Optional<NetworkParticipant>> networkParticipantSupplier) {
        NetworkParticipant networkParticipant = networkParticipantSupplier.get()
                .orElseThrow(() -> new NotFoundException("Participant not found for the id: "));
        if(!(networkParticipant.hasVesselOperatingCarrierRole() || networkParticipant.hasNonVesselOperatingCarrierRole())) {
            throw new IllegalArgumentException("Invalid roles - Carrier NetworkParticipant has no Carrier Roles : " + networkParticipant.getId());
        }
        return networkParticipant;
    }

    public static NetworkParticipant validateLoggedInUserAsAdmin(InttraPrincipal loggedInUser, Supplier<Optional<NetworkParticipant>> loggedInUserNpSupplier) {
        NetworkParticipant networkParticipant = loggedInUserNpSupplier.get().orElseThrow(() -> new NotFoundException("Participant not found for the id: "));
        validateLoggedInUserAsAdmin(loggedInUser, networkParticipant);
        return networkParticipant;
    }


    public static void validateLoggedInUserAsAdmin(InttraPrincipal loggedInUser, NetworkParticipant networkParticipant) {
        Map<String, String> rolesCompanyIdMap = new HashMap<>();
        rolesCompanyIdMap.put(NETWORK_ADMIN_ROLE, INTTRA_COMPANY_ID);
        rolesCompanyIdMap.put(COMPANY_USER_ADMIN_ROLE, networkParticipant.getInttraCompanyId().toString());
        AccountValidator.validateUserAuthorization(loggedInUser, rolesCompanyIdMap);
    }


}
