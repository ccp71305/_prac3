/*
 * Cognizant PROPRIETARY/CONFIDENTIAL. Copyright � 2010, Cognizant Technology
 * Solutions. All rights reserved. Unauthorized use, review, disclosure is
 * strictly prohibited and may be unlawful.
 */

package com.inttra.mercury.sifeed.util;

import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.util.Strings;

import java.sql.CallableStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


/**
 * Helper class to set values retrieved from DB to value objects
 *
 * @author kmc002
 * @version last updated : Jul 9, 2013
 * @see
 */
public class CSIFeedHelper {


    private static final CSIFeedHelper _SELF = new CSIFeedHelper();

    public static CSIFeedHelper getInstance() {

        return _SELF;
    }

    /**
     * setting values to SI value object
     *
     * @param stmt
     * @return
     */

    public void setCSIBuilderObject(CallableStatement stmt, CSIBuilderVO csiBuilderVO) throws Exception {

        ResultSet companyId = null;
        ResultSet reeferInd = null;
        ResultSet details = null;
        ResultSet location = null;
        ResultSet payTerms = null;
        ResultSet packageDetails = null;
        ResultSet containerLocation = null;
        ResultSet vesselDetails = null;
        ResultSet blClause = null;
        ResultSet compId = null;
        ResultSet reportDetails = null;

        try {
            /* result set from cursor P_SI_ACCESSKEY */
            companyId = (ResultSet) stmt.getObject(2);
            /* setting values to value object */
            if (null != companyId) {
                List<String> companyIdList = new ArrayList<String>();
                while (companyId.next()) {
                    if (!StringUtils.isEmpty(companyId.getString(CSIFeedConstants.COMPANY_ID))) {
                        companyIdList.add(companyId.getString(CSIFeedConstants.COMPANY_ID));
                    }
                }
                csiBuilderVO.setCompanyId(companyIdList);
            }
            
            /* result set from cursor P_SI_REEFER_IND */
            reeferInd = (ResultSet) stmt.getObject(3);
            CSIReeferIndVO reeferIndVO = null;
            if (null != reeferInd) {

                String equipmentIdentifier = null;
                Map<String, CSIReeferIndVO> reeferMap = new HashMap<String, CSIReeferIndVO>();
                while (reeferInd.next()) {

                    reeferIndVO = new CSIReeferIndVO();
                    //if (!StringUtils.isEmpty(reeferInd.getLong(CSIFeedConstants.SIID))) {
                    reeferIndVO.setSiid(reeferInd.getLong(CSIFeedConstants.SIID) + "");
                    //}
                    //if (!StringUtils.isEmpty(reeferInd.getLong(CSIFeedConstants.CONTAINERID).toString())) {
                    reeferIndVO.setContainerId(reeferInd.getLong(CSIFeedConstants.CONTAINERID) + "");
                    //}
                    if (!StringUtils.isEmpty(reeferInd.getString(CSIFeedConstants.REEFERID))) {
                        reeferIndVO.setReeferId(reeferInd.getString(CSIFeedConstants.REEFERID));
                    }
                    if (!StringUtils.isEmpty(reeferInd.getString(CSIFeedConstants.REEFER_CHECK))) {
                        reeferIndVO.setReeferCheck(reeferInd.getString(CSIFeedConstants.REEFER_CHECK));
                    }
                    if (!StringUtils.isEmpty(reeferInd.getString(CSIFeedConstants.CONTAINER_PROFILE_CODE))) {
                        reeferIndVO.setContainerProfileCode(reeferInd
                                .getString(CSIFeedConstants.CONTAINER_PROFILE_CODE));
                    }
                    String reeferContInitial = null;
                    if (!StringUtils.isEmpty(reeferInd.getString(CSIFeedConstants.CONTAINER_INITIAL))) {
                        reeferContInitial = reeferInd.getString(CSIFeedConstants.CONTAINER_INITIAL).substring(0, 4);
                        reeferIndVO.setContainerInitial(reeferInd.getString(CSIFeedConstants.CONTAINER_INITIAL));
                    }
                    String containerNumber = null;
                    if (!StringUtils.isEmpty(reeferInd.getString(CSIFeedConstants.CONTAINER_NUMBER))) {
                        containerNumber = reeferInd.getString(CSIFeedConstants.CONTAINER_NUMBER);
                        reeferIndVO.setContainerNumber(reeferInd.getString(CSIFeedConstants.CONTAINER_NUMBER));
                    }
                    if (!StringUtils.isEmpty(reeferInd.getString(CSIFeedConstants.CONTAINER_DESCRIPTION))) {
                        reeferIndVO.setContDescription(reeferInd.getString(CSIFeedConstants.CONTAINER_DESCRIPTION));
                    }
                    if (!StringUtils.isEmpty(reeferInd.getString(CSIFeedConstants.UI_DESCRIPTION))) {
                        reeferIndVO.setUiDescription(reeferInd.getString(CSIFeedConstants.UI_DESCRIPTION));
                    }
                    
                    /*
                     * Equipment Identifier is the first 4 characters of
                     * container initial + container number
                     */
                    if (null != reeferContInitial && null != containerNumber) {
                        equipmentIdentifier = reeferContInitial + containerNumber;
                        reeferMap.put(equipmentIdentifier, reeferIndVO);
                    }
                }
                csiBuilderVO.setReeferInd(reeferMap);
            }
            
            /* result set from cursor P_SI_DETAILS */
            details = (ResultSet) stmt.getObject(4);
            if (null != details) {
                CSIDetailsVO detailsVO = new CSIDetailsVO();
                while (details.next()) {
                    //if (!StringUtils.isEmpty(details.getLong(CSIFeedConstants.SI_TRANS_SEQUENCE).toString())) {
                    detailsVO.setTransactionSeq(details.getLong(CSIFeedConstants.SI_TRANS_SEQUENCE) + "");
                    //}
                    //if (!StringUtils.isEmpty(details.getLong(CSIFeedConstants.ORG_SI_ID).toString())) {
                    detailsVO.setOriginalSIId(details.getLong(CSIFeedConstants.ORG_SI_ID) + "");
                    //}
                    if (!StringUtils.isEmpty(details.getString(CSIFeedConstants.SI_TYPE))) {
                        detailsVO.setSiType(details.getString(CSIFeedConstants.SI_TYPE));
                    }
                    if (!StringUtils.isEmpty(details.getString(CSIFeedConstants.MSG_DATE_FORMAT))) {
                        detailsVO.setMessageDateFormat(details.getString(CSIFeedConstants.MSG_DATE_FORMAT));
                    }
                    if (!StringUtils.isEmpty(details.getString(CSIFeedConstants.MSG_DATE))) {
                        detailsVO.setMessageDate(details.getString(CSIFeedConstants.MSG_DATE));
                    }
                    if (!StringUtils.isEmpty(details.getString(CSIFeedConstants.CREATIONDATE_FORMAT))) {
                        detailsVO.setCreationDateFormat(details.getString(CSIFeedConstants.CREATIONDATE_FORMAT));
                    }
                    if (!StringUtils.isEmpty(details.getString(CSIFeedConstants.CREATIONDATE))) {
                        detailsVO.setCreationDate(details.getString(CSIFeedConstants.CREATIONDATE));
                    }
                }
                csiBuilderVO.setDetailsVO(detailsVO);
            }
            
            /* result set from cursor P_SI_LOCATION */
            location = (ResultSet) stmt.getObject(5);
            if (null != location) {
                CSILocationVO csiLocationVO = null;
                Map<String, CSILocationVO> csiLocationVOMap = new HashMap<String, CSILocationVO>();
                while (location.next()) {
                    csiLocationVO = new CSILocationVO();
                    String cityUnCode = null;
                    if (!StringUtils.isEmpty(location.getString(CSIFeedConstants.CITY_UN_CODE))) {
                        cityUnCode = location.getString(CSIFeedConstants.CITY_UN_CODE).trim();
                        csiLocationVO.setCityUnCode(cityUnCode);
                    }
                    if (!StringUtils.isEmpty(location.getString(CSIFeedConstants.LOCATION_TYPE))) {
                        csiLocationVO.setLocationType(location.getString(CSIFeedConstants.LOCATION_TYPE));
                    }
                    if (!StringUtils.isEmpty(location.getString(CSIFeedConstants.LOCATION_LITERAL))) {
                        csiLocationVO.setLocationLiteral(location.getString(CSIFeedConstants.LOCATION_LITERAL));
                    }
                    if (!StringUtils.isEmpty(location.getString(CSIFeedConstants.CITY_NAME))) {
                        csiLocationVO.setCity(location.getString(CSIFeedConstants.CITY_NAME).trim());
                    }
                    if (!StringUtils.isEmpty(location.getString(CSIFeedConstants.COUNTRY_UN_CODE))) {
                        csiLocationVO.setCountry(location.getString(CSIFeedConstants.COUNTRY_UN_CODE));
                    }
                    if (!StringUtils.isEmpty(location.getString(CSIFeedConstants.GEOGRAPHY_AREA_ID))) {
                        csiLocationVO.setEntityId(location.getString(CSIFeedConstants.GEOGRAPHY_AREA_ID));
                    }
                    if (null != cityUnCode) {
                        csiLocationVOMap.put(cityUnCode, csiLocationVO);
                    }
                }
                csiBuilderVO.setCsiLocationVO(csiLocationVOMap);
            }
            
            /* result set from cursor P_SI_PAYTERM_DTLS */
            payTerms = (ResultSet) stmt.getObject(6);
            if (null != payTerms) {
                Map<String, String> paymntTerm = new HashMap<String, String>();
                while (payTerms.next()) {
                    if (!StringUtils.isEmpty(payTerms.getString(CSIFeedConstants.PAYMENT_TERM))
                            && !StringUtils.isEmpty(payTerms.getString(CSIFeedConstants.CHARGETYPE))) {
                        paymntTerm.put(payTerms.getString(CSIFeedConstants.CHARGETYPE),
                                payTerms.getString(CSIFeedConstants.PAYMENT_TERM));
                    }
                }
                csiBuilderVO.setPaymentTerm(paymntTerm);
            }
            
            /* result set from cursor P_SI_ES_COMP_ID */
            compId = (ResultSet) stmt.getObject(7);
            if (null != compId) {
                CSICompanyVO companyVO = null;
                Map<String, CSICompanyVO> companyVOMap = new HashMap<String, CSICompanyVO>();
                while (compId.next()) {
                    companyVO = new CSICompanyVO();
                    if (!StringUtils.isEmpty(compId.getString(CSIFeedConstants.ES_COMPANY_ID))) {
                        companyVO.setEsCompanyId(compId.getString(CSIFeedConstants.ES_COMPANY_ID));
                    }
                    if (!StringUtils.isEmpty(compId.getString(CSIFeedConstants.COMPANY_NAME))) {
                        companyVO.setCompanyName(compId.getString(CSIFeedConstants.COMPANY_NAME));
                    }
                    String companyType = null;
                    if (!StringUtils.isEmpty(compId.getString(CSIFeedConstants.COMPANY_TYPE))) {
                        companyType = compId.getString(CSIFeedConstants.COMPANY_TYPE);
                        companyVO.setCompanyTypeId(companyType);
                    }
                    if (null != companyType) {
                        companyVOMap.put(companyType, companyVO);
                    }
                }
                csiBuilderVO.setCompanyVO(companyVOMap);
            }
            
            /* result set from cursor P_SI_PACKAG_DTLS */
            packageDetails = (ResultSet) stmt.getObject(8);
            if (null != packageDetails) {
                CSIPackageDetailVO csiPackageDetailVO = null;
                List<CSIPackageDetailVO> packageList = new ArrayList<CSIPackageDetailVO>();
                while (packageDetails.next()) {
                    csiPackageDetailVO = new CSIPackageDetailVO();
                    if (!StringUtils.isEmpty(packageDetails.getString(CSIFeedConstants.ES_COMPANY_ID))) {
                        csiPackageDetailVO.setCompanyId(packageDetails.getString(CSIFeedConstants.ES_COMPANY_ID));
                    }
                    if (!StringUtils.isEmpty(packageDetails.getString(CSIFeedConstants.PACKAGE_LEVEL))) {
                        csiPackageDetailVO.setPackageLevel(packageDetails.getString(CSIFeedConstants.PACKAGE_LEVEL));
                    }
                    if (!StringUtils.isEmpty(packageDetails.getString(CSIFeedConstants.COMPANY_TYPE))) {
                        csiPackageDetailVO.setCompanyType(packageDetails.getString(CSIFeedConstants.COMPANY_TYPE));
                    }
                    packageList.add(csiPackageDetailVO);
                }
                csiBuilderVO.setPackageDetailVO(packageList);
            }
            
            /* result set from cursor P_SI_CONTAINER_LOCATION */
            containerLocation = (ResultSet) stmt.getObject(9);
            if (null != containerLocation) {
                Map<String, CSIContainerVO> containerMap = new HashMap<String, CSIContainerVO>();
                CSIContainerVO containerVO = null;
                while (containerLocation.next()) {
                    containerVO = new CSIContainerVO();
                    String uncode = null;
                    if (!StringUtils.isEmpty(containerLocation.getString(CSIFeedConstants.CITY_UN_CODE))) {
                        uncode = containerLocation.getString(CSIFeedConstants.CITY_UN_CODE).trim();
                        containerVO.setCityUnCode(containerLocation.getString(CSIFeedConstants.CITY_UN_CODE));
                    }
                    if (!StringUtils.isEmpty(containerLocation.getString(CSIFeedConstants.LOCATION_LITERAL))) {
                        containerVO.setLocationLiteral(containerLocation.getString(CSIFeedConstants.LOCATION_LITERAL));
                    }
                    if (!StringUtils.isEmpty(containerLocation.getString(CSIFeedConstants.GEOGRAPHY_AREA_ID))) {
                        containerVO.setEntityId(containerLocation.getString(CSIFeedConstants.GEOGRAPHY_AREA_ID));
                    }
                    String ctyName = null;
                    if (!StringUtils.isEmpty(containerLocation.getString(CSIFeedConstants.CITY_NAME))) {
                        ctyName = containerLocation.getString(CSIFeedConstants.CITY_NAME).trim();
                        containerVO.setCityName(containerLocation.getString(CSIFeedConstants.CITY_NAME));
                    }
                    if (null != uncode) {
                        containerMap.put(uncode, containerVO);
                    }
                }
                csiBuilderVO.setContainerVO(containerMap);
            }
            
            /* result set from the cursor P_SI_VESSEL_DETAILS */
            vesselDetails = (ResultSet) stmt.getObject(10);
            if (null != vesselDetails) {
                Map<String, String> vesselDetailsMap = new HashMap<String, String>();
                while (vesselDetails.next()) {
                    if (!StringUtils.isBlank(vesselDetails.getString(CSIFeedConstants.COUNTRYCODE))
                            && !StringUtils.isBlank(vesselDetails.getString(CSIFeedConstants.LLOYDSCODE))) {
                        vesselDetailsMap.put(vesselDetails.getString(CSIFeedConstants.LLOYDSCODE).trim(),
                                vesselDetails.getString(CSIFeedConstants.COUNTRYCODE));
                    }
                }
                csiBuilderVO.setVesselDetails(vesselDetailsMap);
            }
            
            /* result set from the cursor P_SI_CLAUSE */
            blClause = (ResultSet) stmt.getObject(11);
            if (null != blClause) {
                Map<String, String> blClauseMap = new HashMap<String, String>();
                while (blClause.next()) {
                    if (!StringUtils.isBlank(blClause.getString(CSIFeedConstants.DESCRIPTION))
                            && !StringUtils.isBlank(blClause.getString(CSIFeedConstants.ANSI_CODE))) {
                        blClauseMap.put(blClause.getString(CSIFeedConstants.ANSI_CODE),
                                blClause.getString(CSIFeedConstants.DESCRIPTION));
                    }
                }
                csiBuilderVO.setBlClause(blClauseMap);
            }

            /* result set from the cursor P_SI_REPORT_DETAILS */
            reportDetails = (ResultSet) stmt.getObject(12);
            if (null != reportDetails) {
                CSIReportDetails csiReportDetails = new CSIReportDetails();
                while (reportDetails.next()) {
                    if (Strings.isNotBlank(reportDetails.getString(CSIFeedConstants.DATA_SOURCE))) {
                        csiReportDetails.setDataSource(reportDetails.getString(CSIFeedConstants.DATA_SOURCE));
                    }
                    if (Strings.isNotBlank(reportDetails.getString(CSIFeedConstants.SHIPMENT_ID))) {
                        csiReportDetails.setShipmentId(reportDetails.getString(CSIFeedConstants.SHIPMENT_ID));
                    }
                    if (Strings.isNotBlank(reportDetails.getString(CSIFeedConstants.ISSUE_DATETIME))) {
                        csiReportDetails.setIssueDatetime(reportDetails.getString(CSIFeedConstants.ISSUE_DATETIME));
                    }
                    if (Strings.isNotBlank(reportDetails.getString(CSIFeedConstants.ISSUE_DATETIME_FORMAT))) {
                        csiReportDetails.setIssueDatetimeFormat(reportDetails.getString(CSIFeedConstants.ISSUE_DATETIME_FORMAT));
                    }
                    if (Strings.isNotBlank(reportDetails.getString(CSIFeedConstants.ROUTING_INSTRUCTIONS))) {
                        csiReportDetails.setRoutingInstructions(reportDetails.getString(CSIFeedConstants.ROUTING_INSTRUCTIONS));
                    }
                    if (Strings.isNotBlank(reportDetails.getString(CSIFeedConstants.CREATION_METHOD))) {
                        csiReportDetails.setCreationMethod(reportDetails.getString(CSIFeedConstants.CREATION_METHOD));
                    }
                    if (Strings.isNotBlank(reportDetails.getString(CSIFeedConstants.TRANSACTION_VERSION))) {
                        csiReportDetails.setTransactionVersion(reportDetails.getString(CSIFeedConstants.TRANSACTION_VERSION));
                    }
                    if (Strings.isNotBlank(reportDetails.getString(CSIFeedConstants.PRODUCT_VERSION))) {
                        csiReportDetails.setProductVersion(reportDetails.getString(CSIFeedConstants.PRODUCT_VERSION));
                    }
                    if (Strings.isNotBlank(reportDetails.getString(CSIFeedConstants.TRANSACTION_FORMAT))) {
                        csiReportDetails.setTransactionFormat(reportDetails.getString(CSIFeedConstants.TRANSACTION_FORMAT));
                    }
                    if (Strings.isNotBlank(reportDetails.getString(CSIFeedConstants.TRANSACTION_FORMAT_VERSION))) {
                        csiReportDetails.setTransactionFormatVersion(reportDetails.getString(CSIFeedConstants.TRANSACTION_FORMAT_VERSION));
                    }
                    CSISubscriptionDetail subscriptionDetail = new CSISubscriptionDetail();
                    if (Strings.isNotBlank(reportDetails.getString(CSIFeedConstants.SUBSCRIPTION_DETAILS_ID))) {
                        subscriptionDetail.setId(reportDetails.getString(CSIFeedConstants.SUBSCRIPTION_DETAILS_ID));
                    }
                    if (Strings.isNotBlank(reportDetails.getString(CSIFeedConstants.SUBSCRIPTION_DETAILS_COMPANY_ID))) {
                        subscriptionDetail.setInttraCompanyId(reportDetails.getString(CSIFeedConstants.SUBSCRIPTION_DETAILS_COMPANY_ID));
                    }
                    if (Strings.isNotBlank(reportDetails.getString(CSIFeedConstants.SUBSCRIPTION_DETAILS_COMPANY_NAME))) {
                        subscriptionDetail.setInttraCompanyName(reportDetails.getString(CSIFeedConstants.SUBSCRIPTION_DETAILS_COMPANY_NAME));
                    }
                    if (Strings.isNotBlank(reportDetails.getString(CSIFeedConstants.SUBSCRIPTION_DETAILS_SENDER_DETAIL))) {
                        subscriptionDetail.setSenderDetail(reportDetails.getString(CSIFeedConstants.SUBSCRIPTION_DETAILS_SENDER_DETAIL));
                    }
                    if (Strings.isNotBlank(reportDetails.getString(CSIFeedConstants.SUBSCRIPTION_DETAILS_SENDER_EDIID))) {
                        subscriptionDetail.setSenderEdiId(reportDetails.getString(CSIFeedConstants.SUBSCRIPTION_DETAILS_SENDER_EDIID));
                    }
                    csiReportDetails.setCsiSubscriptionDetail(subscriptionDetail);
                }
                csiBuilderVO.setReportDetails(csiReportDetails);
            }
        } finally {
            if(reportDetails != null)
                reportDetails.close();
            if(blClause != null)
                blClause.close();
            if(vesselDetails != null)
                vesselDetails.close();
            if(containerLocation != null)
                containerLocation.close();
            if(packageDetails != null)
                packageDetails.close();
            if(compId != null)
                compId.close();
            if(payTerms != null)
                payTerms.close();
            if(location != null)
                location.close();
            if(details != null)
                details.close();
            if(reeferInd != null)
                reeferInd.close();
            if(companyId != null)
                companyId.close();
        }
    }


    /**
     * sets the package description details
     *
     * @param stmt
     * @return
     */

    public CSIPackageDescVO getPackageDescription(CallableStatement stmt) throws Exception {
        CSIPackageDescVO packageDescVO = new CSIPackageDescVO();
        ResultSet packageDescription = null;
        try {
            packageDescription = (ResultSet) stmt.getObject(3);
            if (null != packageDescription) {
                while (packageDescription.next()) {
                    //if (packageDescription.getInt(CSIFeedConstants.PCKG_TYPE_ID)!= null) {
                    packageDescVO.setPackageTypeId(packageDescription.getInt(CSIFeedConstants.PCKG_TYPE_ID));
                    //}
                    if (!StringUtils.isEmpty(packageDescription.getString(CSIFeedConstants.DESCRIPTION))) {
                        packageDescVO.setDescription(packageDescription.getString(CSIFeedConstants.DESCRIPTION));
                    }
                    if (!StringUtils.isEmpty(packageDescription.getString(CSIFeedConstants.EDIFACTCODE))) {
                        packageDescVO.setEdifactCode(packageDescription.getString(CSIFeedConstants.EDIFACTCODE));
                    }
                    if (!StringUtils.isEmpty(packageDescription.getString(CSIFeedConstants.ANSICODE))) {
                        packageDescVO.setAnsiCode(packageDescription.getString(CSIFeedConstants.ANSICODE));
                    }
                }
            }
        } finally {
            packageDescription.close();
        }
        return packageDescVO;
    }
}
