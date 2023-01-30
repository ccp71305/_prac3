package com.inttra.mercury.oceanschedules.portpair.generator.networkservices.participant.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.inttra.mercury.oceanschedules.process.common.networkservices.participant.model.Identifier;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
@Builder
public class NetworkParticipant {

    private int id;

    private String name;

    private String name1;

    private String name2;

    private String inttraCompanyId;

    private Integer globalParentId;

    private List<Address> address;

    private String scacCode;

    private List<ParticipantModule> moduleStatus;

    private List<Identifier> identifier;

    @JsonIgnore
    public Integer getCarrierId() {
        return (identifier == null || identifier.isEmpty())
                ? null
                : identifier.stream()
                    .filter(id -> "carrierId".equalsIgnoreCase(id.getType()))
                    .map(id -> Integer.parseInt(id.getValue()))
                    .findFirst()
                    .orElse(null);
    }
    //Sales Force Global ID not the same as GlobalParentID
    private String globalId;

    public NetworkParticipant(int id, String name, String inttraCompanyId, Integer globalParentId) {
        this.id = id;
        this.name = name;
        this.inttraCompanyId = inttraCompanyId;
        this.globalParentId = globalParentId;
        this.address = new ArrayList<>();
    }
}
