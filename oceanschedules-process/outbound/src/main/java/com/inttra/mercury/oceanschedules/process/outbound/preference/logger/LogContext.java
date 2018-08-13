package com.inttra.mercury.oceanschedules.process.outbound.preference.logger;

import java.io.Serializable;

/**
 * This class will hold the required attributes to generate a log context so assimilation of logs can be performed
 *
 */
public class LogContext implements Serializable {

    private String workflowId;
    private String scac;
    private String inttraCompanyId;

    public String getWorkflowId() {
        return workflowId;
    }

    public void setWorkflowId(String workflowId) {
        this.workflowId = workflowId;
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

    @Override
    public String toString() {
        return "LogContext{" + "workflowId=" + workflowId + ", inttraCompanyId=" + inttraCompanyId + '}';
    }

}
