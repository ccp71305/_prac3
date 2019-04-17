package com.inttra.mercury.common.ilog;

import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.util.Date;
import java.util.HashMap;

// TODO: Auto-generated Javadoc

/**
 * The Class CILogContext.
 *
 * @author rvk002
 */

@Slf4j
public class CILogContext {


    /**
     * The Constant ILOG_RESC_FILE.
     */
    private static final String ILOG_RESC_FILE = "ilog";
    /**
     * The _i log.
     */
    private CILog iLog;

    /** The _i log service. */
    //private CILogService iLogService;
    /**
     * The _data feed type.
     */
    private String dataFeedType;

    /** The _module. */
    //private CModule _module;

    /** The i log id. *//*
    private BigDecimal iLogId;
*/
    /** Resoruce group. */
    //private CResourceGroup _resources = null;
    /**
     * The _i log event.
     */
    private CILogEvent iLogEvent;

    // private String ;

    /**
     * Instantiates a new cI log context.
     */
    private CILogContext() {
        // TODO check the impl for find module. Should this be passed from
        // caller?
        //_module = CModule.findModule(this.getClass().getName()); JPV
    }

    /**
     * 1. New iLog with new ilog Id created and set.
     * <p>
     * <p>
     * <p>
     * New instance.
     *
     * @return the cI log context
     */
    public static CILogContext newInstance() {
        CILogContext ctx = new CILogContext();
        ctx.initializeContext(null, true);
        return ctx;
    }

    /**
     * New instance w ill be created : ilog id is not generated if passed null.
     *
     * @param iLogId the i log id
     * @return the cI log context
     */
    public static CILogContext getInstance(BigDecimal iLogId) {

        CILogContext ctx = new CILogContext();
        ctx.initializeContext(iLogId, false);
        return ctx;
    }

    /**
     * New instance w ill be created : ilog id is not generated.
     *
     * @return the cI log context
     */
    public static CILogContext getInstance() {

        CILogContext ctx = new CILogContext();
        ctx.initializeContext(null, false);
        return ctx;
    }

    /**
     * Initialize context.
     *
     * @param iLogId the i log id
     * @param createID the create id
     */
    /**
     *
     */
    private void initializeContext(BigDecimal iLogId, boolean createID) {
        log.debug("[Method Entry][initializeContext]");
        // Initializing services
        /*
        iLogService = CILogService.getInstance();
		if (iLogId == null && createID) {
			iLogId = iLogService.getILogID();
			iLog = new CILog(iLogId);
		} else if (iLogId != null) {
			iLog = iLogService.getILog(iLogId);

		} else {
			// Creating new iLog . If ILog Id is null new id will be populated
			// at the time of insertion

			iLog = new CILog(iLogId);
		}
*/
        // loading resources
        //loadResources(); JPV
        log.debug("[Method Exit][initializeContext]");
    }

    /**
     * Start event.
     *
     * @param eventType the event type
     */
    public void startEvent(NIEventType eventType) {
        log.debug("[Method Entry][startEvent] " + eventType);
        if (iLogEvent != null) {
            throw new EIlog("Cannot start new event since one event is already open");
        }
        CILogEvent iLogEvent = new CILogEvent(eventType);
        this.iLogEvent = iLogEvent;
        iLogEvent.setCreatedDate(new Date());
        this.iLog.getEventList().add(iLogEvent);
        log.debug("[Method Exit][startEvent]");
    }

    public void startEvent(int eventTypeCode, String description) {
        log.debug("[Method Entry][startEvent] " + description);
        if (iLogEvent != null) {
            throw new EIlog("Cannot start new event since one event is already open");
        }
        CILogEvent iLogEvent = new CILogEvent(eventTypeCode);
        this.iLogEvent = iLogEvent;
        iLogEvent.setCreatedDate(new Date());
        this.iLog.getEventList().add(iLogEvent);
        log.debug("[Method Exit][startEvent]");
    }

    /**
     * End event.
     */
    public void endEvent() {
        log.debug("[Method Entry][endEvent] " + iLogEvent.getiLogEventTypeId());
        iLogEvent.setUpdatedDate(new Date());

        endEvent(NXLogStatus.Success);
        log.debug("[Method Exit][endEvent] ");

    }

    /**
     * Common method to end event End event.
     *
     * @param status the status
     */
    private void endEvent(NXLogStatus status) {
        log.debug("[Method Entry][endEvent] ");
        this.iLogEvent.setUpdatedDate(new Date());
        this.iLogEvent.setLogStatusId(status.getCode());
        this.iLogEvent = null;
        log.debug("[Method Exit][endEvent] ");

    }

    /**
     * End event.
     *
     * @param status   the status
     * @param comments the comments
     */
    public void endEvent(NXLogStatus status, String comments) {
        log.debug("[Method Entry][updateEvent]");
        this.iLogEvent.setComments(comments);
        endEvent(status);
        log.debug("[Method Exit][updateEvent]");

    }

    /**
     * Pass params as follows (errCode,[ placeholder1,msg1].[
     * placeholder2,msg2]....)
     * <p>
     * Sample :icx.updateEventWithError(new BigDecimal("1000001"),"arg","test");
     * <p>
     * If the message for the errcode is 'This is {arg}' .. Output of this
     * method will be returned as 'This is test'
     *
     * @param errorCode the error code
     * @param strParams the str params
     */
    public void endEventWithError(BigDecimal errorCode, String... strParams) {
        log.debug("[Method Entry][updateEventWithError]");

        int errStatusId = NXLogStatus.Failure.getCode();
        //JPV
        //String errMsg = _resources.getMessage(Locale.getDefault(), errorCode.toString(), strParams);
        String errMsg = null;
        iLogEvent.setLogErrorCode(errorCode);
        iLogEvent.setComments(errMsg);
        iLogEvent.setLogStatusId(errStatusId);
        iLogEvent.setUpdatedDate(new Date());
        iLog.setLogStatusId(errStatusId);
        this.iLogEvent = null;
        log.debug("[Method Entry][updateEventWithError]");

    }

    /**
     * Gets the _i log event.
     *
     * @return the _iLogEvent
     */
    public CILogEvent getLogEvent() {
        return iLogEvent;
    }

    /**
     * Sets the _i log event.
     *
     * @param _iLogEvent the _iLogEvent to set
     */
    public void setLogEvent(CILogEvent _iLogEvent) {
        this.iLogEvent = _iLogEvent;
    }

    /**
     * Sets the archive.
     *
     * @param msg the new archive
     */
    public void setArchive(String msg) {
        log.debug("[Method Entry][setArchive]");

        iLogEvent.getNewLogArchive().setContent(msg);
    }

    /**
     * Gets the data feed type.
     *
     * @return the dataFeedType
     */
    public String getDataFeedType() {
        return dataFeedType;
    }

    /**
     * Sets the data feed type.
     *
     * @param dataFeedType the dataFeedType to set
     */
    public void setDataFeedType(String dataFeedType) {
        this.dataFeedType = dataFeedType;
    }

    /**
     * Sets the log status.
     *
     * @param status the new log status
     */
    public void setLogStatus(NXLogStatus status) {
        this.iLog.setLogStatusId(status.getCode());
    }

    /**
     * Flush the log data to DB.
     */
    public void flush() {
        log.debug("[Method Entry][flush]");

        //iLogService.submitILog(this.iLog);
        iLog.clearEvents();
        log.debug("[Method Exit][flush]");

    }

    /**
     * Gets the log.
     *
     * @return the iLog
     */
    public CILog getLog() {
        return iLog;
    }

/*
	private void loadResources() throws EResourceGroupNotFound {
		if (_resources == null)
			_resources = CResourceFactory.getInstance().getResourceGroup(_module, ILOG_RESC_FILE);
	}
*/

    /**
     * Gets all the ILog Events for an ILog ID.
     *
     * @param iLogId
     * @return
     */
    public HashMap<Integer, Boolean> getILogEventStatusList(BigDecimal iLogId) {

        log.debug("[Inside The Method][getILogEventList]");
        //return iLogService.getILogEventStatusList(iLogId);
        return null;
    }
}
