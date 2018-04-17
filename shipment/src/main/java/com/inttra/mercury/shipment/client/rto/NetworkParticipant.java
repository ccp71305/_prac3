package com.inttra.mercury.shipment.client.rto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class NetworkParticipant {

    private int id;

    private String name;

    private Integer inttraCompanyId;

    private String scacCode;

    private Integer globalParentId;

    private List<Identifier> identifier;

    public NetworkParticipant() {
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getInttraCompanyId() {
        return inttraCompanyId;
    }

    public void setInttraCompanyId(Integer inttraCompanyId) {
        this.inttraCompanyId = inttraCompanyId;
    }

    public String getScacCode() {
        return scacCode;
    }

    public void setScacCode(String scacCode) {
        this.scacCode = scacCode;
    }

    public Integer getGlobalParentId() {
        return globalParentId;
    }

    public void setGlobalParentId(Integer globalParentId) {
        this.globalParentId = globalParentId;
    }

    public List<Identifier> getIdentifier() {
        return identifier;
    }

    public void setIdentifier(List<Identifier> identifier) {
        this.identifier = identifier;
    }

}
