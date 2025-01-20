package com.inttra.mercury.oceanschedules.process.outbound.preference.logger;

import java.io.Serializable;

/**
 * This class will hold the required attributes to generate a log context so assimilation of logs can be performed
 *
 */
public class LogContext implements Serializable {

    private String rootWorkflowId;
    private String scac;
    private String inttraCompanyId;
    private String aliasOrScac;
    private Boolean allowsRoroBb;


    public String getRootWorkflowId() {
        return rootWorkflowId;
    }

    public void setRootWorkflowId(String rootWorkflowId) {
        this.rootWorkflowId = rootWorkflowId;
    }

    public String getScac() {
        return scac;
    }

    public void setScac(String scac) {
        this.scac = scac;
    }

    public String getInttraCompanyId() {
        return inttraCompanyId;
    }

    public void setInttraCompanyId(String inttraCompanyId) {
        this.inttraCompanyId = inttraCompanyId;
    }

    public String getAliasOrScac() {
        return this.aliasOrScac;
    }

    public void setAliasOrScac(String aliasOrScac) {
        this.aliasOrScac = aliasOrScac;
    }
    public void setAllowsRoroBb(Boolean allowsRoroBb) {
        this.allowsRoroBb = allowsRoroBb;
    }
    @Override
    public String toString() {
        return "LogContext{" + "rootWorkflowId=" + rootWorkflowId + ", inttraCompanyId=" + inttraCompanyId + '}';
    }

}
