/*
 * @author rvk002
 */
package com.inttra.mercury.bkfeed.vo;

import com.inttra.mercury.bkfeed.util.NChargeType;
import com.inttra.mercury.bkfeed.util.NLocationType;
import com.inttra.mercury.common.ilog.NDataFeedSubType;
import com.inttra.mercury.common.processor.CProcessorVO;
import com.inttra.mercury.common.schema.bkws.validate.v1.ValidateAdditionalSync;
import com.inttra.mercury.common.schema.visibility.export.v1.ExportCoreHeaderType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIDocumentType;

import java.math.BigDecimal;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The Booking VO class for holding the booking feed details.
 */
public class CBookingVO extends CProcessorVO {

    /**
     * The partner object.
     */
    private Object partnerObj = null;
    /**
     * The harmonization object.
     */
    private ValidateAdditionalSync harmObj = null;
    /**
     * The export header.
     */
    private ExportCoreHeaderType exportHeader = null;
    /**
     * The version id.
     */
    private BigDecimal versionId;
    /**
     * The version sequence.
     */
    private Integer versionSeq;
    /**
     * The booking id.
     */
    private BigDecimal bookingId;
    /**
     * The parent booking id.
     */
    private BigDecimal parentBookingId;
    /**
     * The inttra reference.
     */
    private String inttraReference;
    /**
     * The creation date.
     */
    private Date creationDate;
    /**
     * The message date.
     */
    private Date messageDate;
    /**
     * The parties with access.
     */
    private List<Integer> partiesWithAccess;
    /**
     * The transaction header contact.
     */
    private CContactVO transactionContact;
    /**
     * The header location literal map.
     */
    private HashMap<NLocationType, String> headerLocationLiteralMap;
    /**
     * The charge location literal map.
     */
    private HashMap<NChargeType, String> chargeLocationLiteralMap;
    /**
     * The transport location map.
     */
    private HashMap<Integer, CTransportLocationVO> transportLocationMap;
    /**
     * The reefer details map.
     */
    private HashMap<Integer, CLineItemReeferVO> reeferDetailsMap;
    /**
     * The party requested document.
     */
    private Map<String, List<PIDocumentType>> partyRequestedDocument = null;

    /**
     * Instantiates a new booking VO.
     *
     * @param proceesorType the proceesor type
     */
    public CBookingVO(NDataFeedSubType proceesorType) {
        super(proceesorType);
    }

    /**
     * @return the partyRequestedDocument
     */
    public Map<String, List<PIDocumentType>> getPartyRequestedDocument() {
        return partyRequestedDocument;
    }

    /**
     * @param partyRequestedDocument the partyRequestedDocument to set
     */
    public void setPartyRequestedDocument(
            Map<String, List<PIDocumentType>> partyRequestedDocument) {
        this.partyRequestedDocument = partyRequestedDocument;
    }

    /**
     * Gets the partner object.
     *
     * @return the partner object
     */
    public Object getPartnerObj() {
        return partnerObj;
    }

    /**
     * Sets the partner object.
     *
     * @param partnerObj the new partner object
     */
    public void setPartnerObj(Object partnerObj) {
        this.partnerObj = partnerObj;
    }

    /**
     * Gets the harm object.
     *
     * @return the harm object
     */
    public ValidateAdditionalSync getHarmObj() {
        return harmObj;
    }

    /**
     * Sets the harm object.
     *
     * @param harmObj the new harm object
     */
    public void setHarmObj(ValidateAdditionalSync harmObj) {
        this.harmObj = harmObj;
    }

    /**
     * Gets the export header.
     *
     * @return the export header
     */
    public ExportCoreHeaderType getExportHeader() {
        return exportHeader;
    }

    /**
     * Sets the export header.
     *
     * @param exportHeader the new export header
     */
    public void setExportHeader(ExportCoreHeaderType exportHeader) {
        this.exportHeader = exportHeader;
    }

    /**
     * Gets the version id.
     *
     * @return the version id
     */
    public BigDecimal getVersionId() {
        return versionId;
    }

    /**
     * Sets the version id.
     *
     * @param versionId the new version id
     */
    public void setVersionId(BigDecimal versionId) {
        this.versionId = versionId;
    }

    /**
     * Gets the version sequence.
     *
     * @return the version sequence
     */
    public Integer getVersionSeq() {
        return versionSeq;
    }

    /**
     * Sets the version sequence.
     *
     * @param versionSeq the new version sequence
     */
    public void setVersionSeq(Integer versionSeq) {
        this.versionSeq = versionSeq;
    }

    /**
     * Gets the booking id.
     *
     * @return the booking id
     */
    public BigDecimal getBookingId() {
        return bookingId;
    }

    /**
     * Sets the booking id.
     *
     * @param bookingId the new booking id
     */
    public void setBookingId(BigDecimal bookingId) {
        this.bookingId = bookingId;
    }

    /**
     * Gets the parent booking id.
     *
     * @return the parent booking id
     */
    public BigDecimal getParentBookingId() {
        return parentBookingId;
    }

    /**
     * Sets the parent booking id.
     *
     * @param parentBookingId the new parent booking id
     */
    public void setParentBookingId(BigDecimal parentBookingId) {
        this.parentBookingId = parentBookingId;
    }

    /**
     * Gets the inttra reference.
     *
     * @return the inttra reference
     */
    public String getInttraReference() {
        return inttraReference;
    }

    /**
     * Sets the inttra reference.
     *
     * @param inttraReference the new inttra reference
     */
    public void setInttraReference(String inttraReference) {
        this.inttraReference = inttraReference;
    }

    /**
     * Gets the creation date.
     *
     * @return the creation date
     */
    public Date getCreationDate() {
        return creationDate;
    }

    /**
     * Sets the creation date.
     *
     * @param creationDate the new creation date
     */
    public void setCreationDate(Date creationDate) {
        this.creationDate = creationDate;
    }

    /**
     * Gets the message date.
     *
     * @return the message date
     */
    public Date getMessageDate() {
        return messageDate;
    }

    /**
     * Sets the message date.
     *
     * @param cDate the new message date
     */
    public void setMessageDate(Date cDate) {
        this.messageDate = cDate;
    }

    /**
     * Gets the parties with access.
     *
     * @return the parties with access
     */
    public List<Integer> getPartiesWithAccess() {
        return partiesWithAccess;
    }

    /**
     * Sets the parties with access.
     *
     * @param partiesWithAccess the new parties with access
     */
    public void setPartiesWithAccess(List<Integer> partiesWithAccess) {
        this.partiesWithAccess = partiesWithAccess;
    }

    /**
     * Gets the transaction contact.
     *
     * @return the transaction contact
     */
    public CContactVO getTransactionContact() {
        return transactionContact;
    }

    /**
     * Sets the transaction contact.
     *
     * @param transactionContact the new transaction contact
     */
    public void setTransactionContact(CContactVO transactionContact) {
        this.transactionContact = transactionContact;
    }

    /**
     * Gets the header location literal map.
     *
     * @return the header location literal map
     */
    public HashMap<NLocationType, String> getHeaderLocationLiteralMap() {
        return headerLocationLiteralMap;
    }

    /**
     * Sets the header location literal map.
     *
     * @param headerLocationLiteralMap the header location literal map
     */
    public void setHeaderLocationLiteralMap(
            HashMap<NLocationType, String> headerLocationLiteralMap) {
        this.headerLocationLiteralMap = headerLocationLiteralMap;
    }

    /**
     * Gets the charge location literal map.
     *
     * @return the charge location literal map
     */
    public HashMap<NChargeType, String> getChargeLocationLiteralMap() {
        return chargeLocationLiteralMap;
    }

    /**
     * Sets the charge location literal map.
     *
     * @param chargeLocationLiteralMap the charge location literal map
     */
    public void setChargeLocationLiteralMap(
            HashMap<NChargeType, String> chargeLocationLiteralMap) {
        this.chargeLocationLiteralMap = chargeLocationLiteralMap;
    }

    /**
     * Gets the transport location map.
     *
     * @return the transport location map
     */
    public HashMap<Integer, CTransportLocationVO> getTransportLocationMap() {
        return transportLocationMap;
    }

    /**
     * Sets the transport location map.
     *
     * @param transportLocationMap the transport location map
     */
    public void setTransportLocationMap(
            HashMap<Integer, CTransportLocationVO> transportLocationMap) {
        this.transportLocationMap = transportLocationMap;
    }

    /**
     * Gets the reefer details map.
     *
     * @return the reefer details map
     */
    public HashMap<Integer, CLineItemReeferVO> getReeferDetailsMap() {
        return reeferDetailsMap;
    }

    /**
     * Sets the reefer details map.
     *
     * @param reeferDetailsMap the reefer details map
     */
    public void setReeferDetailsMap(
            HashMap<Integer, CLineItemReeferVO> reeferDetailsMap) {
        this.reeferDetailsMap = reeferDetailsMap;
    }

}
