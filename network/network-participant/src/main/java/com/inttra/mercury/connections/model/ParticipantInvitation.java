package com.inttra.mercury.connections.model;

import com.inttra.mercury.networkparticipant.model.Address;
import io.dropwizard.validation.ValidationMethod;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;
import org.hibernate.validator.constraints.NotEmpty;

@Data
public class ParticipantInvitation {
    @NotEmpty
    private String name;
    @NotEmpty
    private String alias;
    private Address address;
    private boolean globalParent;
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
