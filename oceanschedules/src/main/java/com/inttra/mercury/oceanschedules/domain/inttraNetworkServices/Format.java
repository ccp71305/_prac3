package com.inttra.mercury.oceanschedules.domain.inttraNetworkServices;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.util.Date;

@JsonInclude(JsonInclude.Include.NON_NULL)
@Data
public class Format {

    /**
     * Unique Identifier
     */
    private int id;

    /**
     * Specific code for a variant of a format, often the same as format
     */
    private String code;

    /**
     * e.g., IFTMBF
     */
    private String format;

    /**
     * Inbound, Outbound, Synchronous
     */
    private String directionCode;

    /**
     * e.g. Edifact, X.12, XML, JSON ...
     */
    private String envelopeCode;

    /**
     * FK to Context. e.g. Booking Request, PortToPort Inquiry...
     */
    private String contextCode;

    /**
     * Full description of the code/format/version combination
     */
    private String description;

    /**
     * Envelope standard if exists
     */
    private String envelopeVersion;

    /**
     * Internal App Version BK1 vs BK2
     */
    private String inttraVersion;

    /**
     * Controls grouped handling.
     */
    private boolean grouped;
    private boolean active;
    private Date createdDateUtc;
    private String createdBy;
    private Date lastModifiedDateUtc;
    private String lastModifiedBy;

}
