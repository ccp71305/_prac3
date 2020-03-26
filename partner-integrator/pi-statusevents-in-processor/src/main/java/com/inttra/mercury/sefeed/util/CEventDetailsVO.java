package com.inttra.mercury.sefeed.util;

import java.io.Serializable;
import java.util.List;

/**
 * The Class CEventDetailsVO.
 */
public class CEventDetailsVO implements Serializable {

    /**
     * The Constant serialVersionUID.
     */
    private static final long serialVersionUID = 1L;

    /**
     * The event category.
     */
    private String eventCategory;

    /**
     * The event source.
     */
    private String eventSource;

    /**
     * The event code type.
     */
    private String eventCodeType;

    /**
     * The event code value.
     */
    private String eventCodeValue;

    /**
     * The event description.
     */
    private String eventDescription;

    /**
     * The event location type.
     */
    private String eventLocationType;

    /**
     * The event location identifier type.
     */
    private String eventLocationIdentifierType;

    /**
     * The event location identifier value.
     */
    private String eventLocationIdentifierValue;

    /**
     * The event location name.
     */
    private String eventLocationName;

    /**
     * The event location literal.
     */
    private String eventLocationLiteral;

    /**
     * The event dates.
     */
    private List<CEventDateVO> eventDates;

    /**
     * The event references.
     */
    private List<CEventReferenceVO> eventReferences;

    /**
     * The reporting entity.
     */
    private String reportingEntity;


    private String reportingEntityIdentifier;

    /**
     * Gets the event category.
     *
     * @return the event category
     */
    public String getEventCategory() {
        return eventCategory;
    }

    /**
     * Sets the event category.
     *
     * @param eventCategory the new event category
     */
    public void setEventCategory(String eventCategory) {
        this.eventCategory = eventCategory;
    }

    /**
     * Gets the event source.
     *
     * @return the event source
     */
    public String getEventSource() {
        return eventSource;
    }

    /**
     * Sets the event source.
     *
     * @param eventSource the new event source
     */
    public void setEventSource(String eventSource) {
        this.eventSource = eventSource;
    }

    /**
     * Gets the event code type.
     *
     * @return the event code type
     */
    public String getEventCodeType() {
        return eventCodeType;
    }

    /**
     * Sets the event code type.
     *
     * @param eventCodeType the new event code type
     */
    public void setEventCodeType(String eventCodeType) {
        this.eventCodeType = eventCodeType;
    }

    /**
     * Gets the event code value.
     *
     * @return the event code value
     */
    public String getEventCodeValue() {
        return eventCodeValue;
    }

    /**
     * Sets the event code value.
     *
     * @param eventCodeValue the new event code value
     */
    public void setEventCodeValue(String eventCodeValue) {
        this.eventCodeValue = eventCodeValue;
    }

    /**
     * Gets the event description.
     *
     * @return the event description
     */
    public String getEventDescription() {
        return eventDescription;
    }

    /**
     * Sets the event description.
     *
     * @param eventDescription the new event description
     */
    public void setEventDescription(String eventDescription) {
        this.eventDescription = eventDescription;
    }

    /**
     * Gets the event location type.
     *
     * @return the event location type
     */
    public String getEventLocationType() {
        return eventLocationType;
    }

    /**
     * Sets the event location type.
     *
     * @param eventLocationType the new event location type
     */
    public void setEventLocationType(String eventLocationType) {
        this.eventLocationType = eventLocationType;
    }

    /**
     * Gets the event location identifier type.
     *
     * @return the event location identifier type
     */
    public String getEventLocationIdentifierType() {
        return eventLocationIdentifierType;
    }

    /**
     * Sets the event location identifier type.
     *
     * @param eventLocationIdentifierType the new event location identifier type
     */
    public void setEventLocationIdentifierType(String eventLocationIdentifierType) {
        this.eventLocationIdentifierType = eventLocationIdentifierType;
    }

    /**
     * Gets the event location identifier value.
     *
     * @return the event location identifier value
     */
    public String getEventLocationIdentifierValue() {
        return eventLocationIdentifierValue;
    }

    /**
     * Sets the event location identifier value.
     *
     * @param eventLocationIdentifierValue the new event location identifier value
     */
    public void setEventLocationIdentifierValue(String eventLocationIdentifierValue) {
        this.eventLocationIdentifierValue = eventLocationIdentifierValue;
    }

    /**
     * Gets the event location name.
     *
     * @return the event location name
     */
    public String getEventLocationName() {
        return eventLocationName;
    }

    /**
     * Sets the event location name.
     *
     * @param eventLocationName the new event location name
     */
    public void setEventLocationName(String eventLocationName) {
        this.eventLocationName = eventLocationName;
    }

    /**
     * Gets the event location literal.
     *
     * @return the event location literal
     */
    public String getEventLocationLiteral() {
        return eventLocationLiteral;
    }

    /**
     * Sets the event location literal.
     *
     * @param eventLocationLiteral the new event location literal
     */
    public void setEventLocationLiteral(String eventLocationLiteral) {
        this.eventLocationLiteral = eventLocationLiteral;
    }

    /**
     * Gets the reporting entity.
     *
     * @return the reporting entity
     */
    public String getReportingEntity() {
        return reportingEntity;
    }

    /**
     * Sets the reporting entity.
     *
     * @param reportingEntity the new reporting entity
     */
    public void setReportingEntity(String reportingEntity) {
        this.reportingEntity = reportingEntity;
    }


    public String getReportingEntityIdentifier() {
        return reportingEntityIdentifier;
    }

    /**
     * Sets the reporting entity.
     *
     * @param reportingEntityIdentifier the new reporting entity
     */
    public void setReportingEntityIdentifier(String reportingEntityIdentifier) {
        this.reportingEntityIdentifier = reportingEntityIdentifier;
    }


    /**
     * Gets the event references.
     *
     * @return the event references
     */
    public List<CEventReferenceVO> getEventReferences() {
        return eventReferences;
    }

    /**
     * Sets the event references.
     *
     * @param eventReferences the new event references
     */
    public void setEventReferences(List<CEventReferenceVO> eventReferences) {
        this.eventReferences = eventReferences;
    }

    /**
     * Gets the event dates.
     *
     * @return the event dates
     */
    public List<CEventDateVO> getEventDates() {
        return eventDates;
    }

    /**
     * Sets the event dates.
     *
     * @param eventDates the new event dates
     */
    public void setEventDates(List<CEventDateVO> eventDates) {
        this.eventDates = eventDates;
    }
}