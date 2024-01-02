package com.inttra.mercury.connections.model;

import com.inttra.mercury.networkparticipant.model.Address;
import io.dropwizard.validation.ValidationMethod;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;
import org.hibernate.validator.constraints.NotBlank;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Size;

@Data
public class ParticipantInvitation {
    @NotBlank
    @Size(min=1, max = 80)
    private String name;

    @NotBlank
    @Size(min=1, max = 35)
    private String alias;

    @Valid
    private Address address;

    /**
     * true if new Participant is parent itself
     */
    private boolean globalParent;

    /**
     * Global Parent of new Participant
     */
    private int globalParticipantId;

    private int managingParticipantId;

    @ValidationMethod(message = "city may not be blank")
    public boolean isCityValid() {
        return address != null && StringUtils.isNotBlank(address.getCity());
    }

    @ValidationMethod(message = "country may not be blank")
    public boolean isCountryValid() {
        return address != null && StringUtils.isNotBlank(address.getCountry());
    }

    @ValidationMethod(message = "street1 may not be blank")
    public boolean isStreet1Valid() {
        return address != null && StringUtils.isNotBlank(address.getStreet1());
    }
}
