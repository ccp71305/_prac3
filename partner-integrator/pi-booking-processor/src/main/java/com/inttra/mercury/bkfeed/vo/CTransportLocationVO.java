package com.inttra.mercury.bkfeed.vo;

import com.inttra.mercury.bkfeed.util.NTransportStageType;

public class CTransportLocationVO {

    private Integer stageSeq;
    private NTransportStageType stageType;
    private String startLocationLiteral;
    private String endLocationLiteral;


    public Integer getStageSeq() {
        return stageSeq;
    }

    public void setStageSeq(Integer stageSeq) {
        this.stageSeq = stageSeq;
    }

    /*public NTransportStageType getStageType() {
        return stageType;
    }
    public void setStageType(NTransportStageType stageType) {
        this.stageType = stageType;
    }*/
    public String getStartLocationLiteral() {
        return startLocationLiteral;
    }

    public void setStartLocationLiteral(String startLocationLiteral) {
        this.startLocationLiteral = startLocationLiteral;
    }

    public String getEndLocationLiteral() {
        return endLocationLiteral;
    }

    public void setEndLocationLiteral(String endLocationLiteral) {
        this.endLocationLiteral = endLocationLiteral;
    }

}
