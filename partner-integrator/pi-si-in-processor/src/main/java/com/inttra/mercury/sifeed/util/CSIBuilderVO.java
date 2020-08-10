/*
 * Cognizant PROPRIETARY/CONFIDENTIAL.
 * Copyright � 2010, Cognizant Technology Solutions. All rights reserved.  
 * Unauthorized use, review, disclosure is strictly prohibited and may be unlawful.
 */
package com.inttra.mercury.sifeed.util;

import java.util.List;
import java.util.Map;


/**
 * VO class to hold values from db
 *
 * @author kmc002
 * @version last updated : Jul 9, 2013
 * @see
 */
public class CSIBuilderVO {

    String sid;
    List<String> companyId;
    Map<String, CSIReeferIndVO> reeferInd;
    CSIDetailsVO detailsVO;
    Map<String, CSILocationVO> csiLocationVO;
    Map<String, String> paymentTerm;
    Map<String, CSICompanyVO> companyVO;
    List<CSIPackageDetailVO> packageDetailVO;
    Map<String, CSIContainerVO> containerVO;
    Map<String, String> vesselDetails;
    Map<String, String> blClause;
    CSIReportDetails reportDetails;

    /**
     * @return the sid
     */
    public String getSid() {

        return sid;
    }


    /**
     * @param sid the sid to set
     */
    public void setSid(String sid) {

        this.sid = sid;
    }


    /**
     * @return the companyId
     */
    public List<String> getCompanyId() {

        return companyId;
    }


    /**
     * @param companyId the companyId to set
     */
    public void setCompanyId(List<String> companyId) {

        this.companyId = companyId;
    }


    /**
     * @return the reeferInd
     */
    public Map<String, CSIReeferIndVO> getReeferInd() {

        return reeferInd;
    }


    /**
     * @param reeferInd the reeferInd to set
     */
    public void setReeferInd(Map<String, CSIReeferIndVO> reeferInd) {

        this.reeferInd = reeferInd;
    }


    /**
     * @return the detailsVO
     */
    public CSIDetailsVO getDetailsVO() {

        return detailsVO;
    }


    /**
     * @param detailsVO the detailsVO to set
     */
    public void setDetailsVO(CSIDetailsVO detailsVO) {

        this.detailsVO = detailsVO;
    }


    /**
     * @return the csiLocationVO
     */
    public Map<String, CSILocationVO> getCsiLocationVO() {

        return csiLocationVO;
    }


    /**
     * @param csiLocationVO the csiLocationVO to set
     */
    public void setCsiLocationVO(Map<String, CSILocationVO> csiLocationVO) {

        this.csiLocationVO = csiLocationVO;
    }


    /**
     * @return the packageDetailVO
     */
    public List<CSIPackageDetailVO> getPackageDetailVO() {

        return packageDetailVO;
    }


    /**
     * @param packageDetailVO the packageDetailVO to set
     */
    public void setPackageDetailVO(List<CSIPackageDetailVO> packageDetailVO) {

        this.packageDetailVO = packageDetailVO;
    }


    /**
     * @return the containerVO
     */
    public Map<String, CSIContainerVO> getContainerVO() {

        return containerVO;
    }


    /**
     * @param containerVO the containerVO to set
     */
    public void setContainerVO(Map<String, CSIContainerVO> containerVO) {

        this.containerVO = containerVO;
    }


    /**
     * @return the paymentTerm
     */
    public Map<String, String> getPaymentTerm() {

        return paymentTerm;
    }


    /**
     * @param paymentTerm the paymentTerm to set
     */
    public void setPaymentTerm(Map<String, String> paymentTerm) {

        this.paymentTerm = paymentTerm;
    }


    /**
     * @return the companyVO
     */
    public Map<String, CSICompanyVO> getCompanyVO() {

        return companyVO;
    }


    /**
     * @param companyVO the companyVO to set
     */
    public void setCompanyVO(Map<String, CSICompanyVO> companyVO) {

        this.companyVO = companyVO;
    }


    /**
     * @return the vesselDetails
     */
    public Map<String, String> getVesselDetails() {

        return vesselDetails;
    }


    /**
     * @param vesselDetails the vesselDetails to set
     */
    public void setVesselDetails(Map<String, String> vesselDetails) {

        this.vesselDetails = vesselDetails;
    }


    /**
     * @return the blClause
     */
    public Map<String, String> getBlClause() {

        return blClause;
    }


    /**
     * @param blClause the blClause to set
     */
    public void setBlClause(Map<String, String> blClause) {

        this.blClause = blClause;
    }

    /**
     * @return the reportDetails
     */
    public CSIReportDetails getReportDetails() {
        return reportDetails;
    }


    /**
     * @param reportDetails the reportDetails to set
     */
    public void setReportDetails(CSIReportDetails reportDetails) {
        this.reportDetails = reportDetails;
    }

}
